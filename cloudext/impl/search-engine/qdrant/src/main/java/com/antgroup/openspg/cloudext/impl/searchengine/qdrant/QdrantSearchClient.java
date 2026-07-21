/*
 * Copyright 2023 OpenSPG Authors
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License
 * is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express
 * or implied. See the License for the specific language governing permissions and limitations under
 * the License.
 */

package com.antgroup.openspg.cloudext.impl.searchengine.qdrant;

import com.alibaba.fastjson.JSONObject;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.client.QdrantCollectionClient;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.client.QdrantPointClient;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model.QdrantCreateCollectionRequest;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model.QdrantFieldCondition;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model.QdrantFilter;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model.QdrantMatch;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model.QdrantPoint;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model.QdrantSearchRequest;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model.QdrantUpsertRequest;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.util.QdrantCollectionNameUtils;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.util.QdrantConfig;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.util.QdrantForestConfig;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.util.QdrantPointIdUtils;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.util.QdrantQueryConvertor;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.util.QdrantRecordConvertor;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.util.QdrantResponseConvertor;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.util.QdrantVectorUtils;
import com.antgroup.openspg.cloudext.interfaces.searchengine.BaseIdxSearchEngineClient;
import com.antgroup.openspg.cloudext.interfaces.searchengine.IdxNameConvertor;
import com.antgroup.openspg.cloudext.interfaces.searchengine.cmd.IdxGetQuery;
import com.antgroup.openspg.cloudext.interfaces.searchengine.cmd.IdxRecordManipulateCmd;
import com.antgroup.openspg.cloudext.interfaces.searchengine.cmd.IdxSchemaAlterCmd;
import com.antgroup.openspg.cloudext.interfaces.searchengine.impl.DefaultIdxNameConvertor;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.idx.record.IdxRecord;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.idx.schema.IdxSchema;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.request.SearchRequest;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.request.query.CustomSearchQuery;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.request.query.FullTextSearchQuery;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.request.query.VectorSearchQuery;
import com.dtflys.forest.config.ForestConfiguration;
import com.dtflys.forest.http.ForestResponse;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

public class QdrantSearchClient extends BaseIdxSearchEngineClient {

  private final QdrantConfig config;
  private final QdrantCollectionClient collectionClient;
  private final QdrantPointClient pointClient;
  private final IdxNameConvertor idxNameConvertor = new DefaultIdxNameConvertor();

  public QdrantSearchClient(String connUrl) {
    this.config = QdrantConfig.parse(connUrl);
    ForestConfiguration configuration = QdrantForestConfig.apply(config);
    this.collectionClient = configuration.client(QdrantCollectionClient.class);
    this.pointClient = configuration.client(QdrantPointClient.class);
  }

  @Override
  public String getConnUrl() {
    return config.getConnUrl();
  }

  @Override
  public List<IdxSchema> querySchema() {
    return Collections.emptyList();
  }

  @Override
  public int alterSchema(IdxSchemaAlterCmd cmd) {
    return 0;
  }

  @Override
  public int manipulateRecord(IdxRecordManipulateCmd cmd) {
    int updated = 0;
    for (Map.Entry<String, List<IdxRecord>> entry : cmd.getUpsertIdxRecords().entrySet()) {
      updated += upsertRecords(entry.getKey(), entry.getValue());
    }
    for (Map.Entry<String, List<IdxRecord>> entry : cmd.getDeleteIdxRecords().entrySet()) {
      deleteRecords(entry.getKey(), entry.getValue());
    }
    return updated;
  }

  @Override
  public void close() {}

  @Override
  public IdxNameConvertor getIdxNameConvertor() {
    return idxNameConvertor;
  }

  @Override
  public List<IdxRecord> mGet(IdxGetQuery query) {
    List<String> pointIds =
        query.getDocIds().stream()
            .map(docId -> QdrantPointIdUtils.toPointId(query.getIdxName(), docId))
            .collect(Collectors.toList());
    ForestResponse<String> response =
        pointClient.get(collectionName(query.getIdxName()), pointIds, true);
    ensureSuccess(response, "get qdrant points");
    return QdrantResponseConvertor.toIdxRecords(response.getContent());
  }

  @Override
  public List<IdxRecord> search(SearchRequest request) {
    if (request.getQuery() instanceof VectorSearchQuery) {
      return vectorSearch(request, (VectorSearchQuery) request.getQuery());
    }
    if (request.getQuery() instanceof FullTextSearchQuery) {
      return scrollSearch(request, fullTextFilter((FullTextSearchQuery) request.getQuery()));
    }
    if (request.getQuery() instanceof CustomSearchQuery) {
      return customSearch(request, (CustomSearchQuery) request.getQuery());
    }
    return scrollSearch(request, QdrantQueryConvertor.toFilter(request.getQuery()));
  }

  private List<IdxRecord> vectorSearch(SearchRequest request, VectorSearchQuery query) {
    Map<String, Object> vector = new HashMap<>();
    vector.put("name", QdrantVectorUtils.toVectorName(query.getPropertyKey()));
    vector.put("vector", query.getQueryVector());
    int limit = limit(request);
    QdrantSearchRequest qdrantRequest =
        new QdrantSearchRequest(vector, labelFilter(query.getLabel()), limit, true);
    List<IdxRecord> records = new ArrayList<>();
    for (String collectionName : collectionNames(request)) {
      ForestResponse<String> response = pointClient.search(collectionName, qdrantRequest);
      ensureSuccess(response, "search qdrant points");
      records.addAll(QdrantResponseConvertor.toIdxRecords(response.getContent()));
    }
    records.sort(Comparator.comparingDouble(IdxRecord::getScore).reversed());
    return cap(records, limit);
  }

  private List<IdxRecord> scrollSearch(SearchRequest request, QdrantFilter filter) {
    int limit = limit(request);
    Map<String, Object> body = new HashMap<>();
    body.put("filter", filter);
    body.put("limit", limit);
    body.put("with_payload", true);
    List<IdxRecord> records = new ArrayList<>();
    for (String collectionName : collectionNames(request)) {
      ForestResponse<String> response = pointClient.scroll(collectionName, body);
      ensureSuccess(response, "scroll qdrant points");
      records.addAll(QdrantResponseConvertor.toIdxRecords(response.getContent()));
    }
    return cap(records, limit);
  }

  static QdrantFilter fullTextFilter(FullTextSearchQuery query) {
    List<QdrantFieldCondition> must = new ArrayList<>();
    List<QdrantFieldCondition> should = new ArrayList<>();
    String propertyKey = query.getPropertyKey() == null ? "name" : query.getPropertyKey();
    must.add(new QdrantFieldCondition(propertyKey, QdrantMatch.text(query.getQueryString())));
    if (query.getLabelConstraints() != null) {
      for (String label : query.getLabelConstraints()) {
        should.add(new QdrantFieldCondition(QdrantConstants.LABEL, QdrantMatch.value(label)));
      }
    }
    return new QdrantFilter(must, should, Collections.<QdrantFieldCondition>emptyList());
  }

  private QdrantFilter labelFilter(String label) {
    if (StringUtils.isBlank(label)) {
      return new QdrantFilter(
          Collections.<QdrantFieldCondition>emptyList(),
          Collections.<QdrantFieldCondition>emptyList(),
          Collections.<QdrantFieldCondition>emptyList());
    }
    return new QdrantFilter(
        Collections.singletonList(
            new QdrantFieldCondition(QdrantConstants.LABEL, QdrantMatch.value(label))),
        Collections.<QdrantFieldCondition>emptyList(),
        Collections.<QdrantFieldCondition>emptyList());
  }

  private List<IdxRecord> customSearch(SearchRequest request, CustomSearchQuery query) {
    JSONObject body = JSONObject.parseObject(query.getCustomQuery());
    if (!body.containsKey("with_payload")) {
      body.put("with_payload", true);
    }
    int limit = limit(request);
    if (!body.containsKey("limit")) {
      body.put("limit", limit);
    }
    List<IdxRecord> records = new ArrayList<>();
    for (String collectionName : collectionNames(request)) {
      ForestResponse<String> response = pointClient.scroll(collectionName, body);
      ensureSuccess(response, "custom qdrant search");
      records.addAll(QdrantResponseConvertor.toIdxRecords(response.getContent()));
    }
    return cap(records, limit);
  }

  private List<String> collectionNames(SearchRequest request) {
    if (StringUtils.isNotBlank(request.getIndexName())) {
      return Collections.singletonList(collectionName(request.getIndexName()));
    }
    ForestResponse<String> response = collectionClient.listCollections();
    ensureSuccess(response, "list qdrant collections");
    return QdrantCollectionNameUtils.filterCollectionNames(
        config.getCollectionPrefix(),
        config.getNamespace(),
        QdrantResponseConvertor.toCollectionNames(response.getContent()));
  }

  private int limit(SearchRequest request) {
    return request.getSize() == null ? 10 : request.getSize();
  }

  private List<IdxRecord> cap(List<IdxRecord> records, int limit) {
    if (records.size() <= limit) {
      return records;
    }
    return new ArrayList<>(records.subList(0, limit));
  }

  private int upsertRecords(String idxName, List<IdxRecord> records) {
    if (CollectionUtils.isEmpty(records)) {
      return 0;
    }

    String collectionName = collectionName(idxName);
    ensureCollection(collectionName, records);

    List<QdrantUpsertRequest.PointStruct> points = new ArrayList<>();
    for (IdxRecord record : records) {
      QdrantPoint point = QdrantRecordConvertor.toPoint(record, config.getNamespace());
      points.add(
          new QdrantUpsertRequest.PointStruct(
              point.getId(), point.getVectors(), point.getPayload()));
    }

    ForestResponse<String> response =
        pointClient.upsert(collectionName, new QdrantUpsertRequest(points));
    ensureSuccess(response, "upsert qdrant points");
    return records.size();
  }

  private void deleteRecords(String idxName, List<IdxRecord> records) {
    if (CollectionUtils.isEmpty(records)) {
      return;
    }

    List<String> pointIds =
        records.stream()
            .map(record -> QdrantPointIdUtils.toPointId(record.getIdxName(), record.getDocId()))
            .collect(Collectors.toList());
    ForestResponse<String> response = pointClient.delete(collectionName(idxName), pointIds);
    ensureSuccess(response, "delete qdrant points");
  }

  private String collectionName(String idxName) {
    return QdrantCollectionNameUtils.toCollectionName(
        config.getCollectionPrefix(), config.getNamespace(), idxName);
  }

  private void ensureSuccess(ForestResponse<String> response, String action) {
    if (response == null || !response.isSuccess()) {
      String content = response == null ? null : response.getContent();
      throw new RuntimeException(action + " failed: " + content);
    }
  }

  private void ensureCollection(String collectionName, List<IdxRecord> records) {
    ForestResponse<String> existed = collectionClient.getCollection(collectionName);
    if (existed != null && existed.isSuccess()) {
      return;
    }

    Integer dimension = firstVectorDimension(records);
    if (dimension == null) {
      dimension = config.getVectorDimension();
    }
    if (dimension == null) {
      throw new IllegalArgumentException(
          "qdrant collection requires vectorDimension or at least one vector field");
    }

    Map<String, QdrantCreateCollectionRequest.VectorConfig> vectors = new HashMap<>();
    for (IdxRecord record : records) {
      QdrantPoint point = QdrantRecordConvertor.toPoint(record, config.getNamespace());
      for (Map.Entry<String, float[]> entry : point.getVectors().entrySet()) {
        vectors.put(
            entry.getKey(),
            new QdrantCreateCollectionRequest.VectorConfig(
                entry.getValue().length, config.getDistance()));
      }
    }
    if (vectors.isEmpty()) {
      vectors.put(
          "default",
          new QdrantCreateCollectionRequest.VectorConfig(dimension, config.getDistance()));
    }

    ForestResponse<String> created =
        collectionClient.createCollection(
            collectionName, new QdrantCreateCollectionRequest(vectors));
    if (!isCreateCollectionSuccess(created)) {
      ensureSuccess(created, "create qdrant collection");
    }
  }

  private Integer firstVectorDimension(List<IdxRecord> records) {
    for (IdxRecord record : records) {
      QdrantPoint point = QdrantRecordConvertor.toPoint(record, config.getNamespace());
      for (float[] vector : point.getVectors().values()) {
        return vector.length;
      }
    }
    return null;
  }

  static boolean isCreateCollectionSuccess(ForestResponse<String> response) {
    if (response == null) {
      return false;
    }
    if (response.isSuccess()) {
      return true;
    }
    String content = response.getContent();
    return response.getStatusCode() == 409
        || (content != null && content.toLowerCase().contains("already exists"));
  }
}
