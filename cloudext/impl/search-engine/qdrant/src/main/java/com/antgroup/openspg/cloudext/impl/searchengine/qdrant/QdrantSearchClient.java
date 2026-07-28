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
import com.antgroup.openspg.common.constants.SpgAppConstant;
import com.dtflys.forest.config.ForestConfiguration;
import com.dtflys.forest.http.ForestResponse;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

@Slf4j
public class QdrantSearchClient extends BaseIdxSearchEngineClient {

  private static final String MISSING_VECTOR_NAME_ERROR = "Vector with name";
  private static final String VECTOR_NOT_CONFIGURED_ERROR = "is not configured in this collection";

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
    int offset = offset(request);
    int fetchLimit = fetchLimit(offset, limit);
    QdrantSearchRequest qdrantRequest =
        new QdrantSearchRequest(vector, labelFilter(query.getLabel()), fetchLimit, true);
    List<IdxRecord> records = new ArrayList<>();
    for (String collectionName : collectionNames(request)) {
      ForestResponse<String> response = pointClient.search(collectionName, qdrantRequest);
      if (isMissingVectorNameError(response)) {
        log.warn(
            "qdrant vector field not configured, skip collection. collectionName={}, vectorName={}",
            collectionName,
            vector.get("name"));
        continue;
      }
      ensureSuccess(response, "search qdrant points");
      records.addAll(QdrantResponseConvertor.toIdxRecords(response.getContent()));
    }
    records.sort(Comparator.comparingDouble(IdxRecord::getScore).reversed());
    return page(records, offset, limit);
  }

  private List<IdxRecord> scrollSearch(SearchRequest request, QdrantFilter filter) {
    int limit = limit(request);
    int offset = offset(request);
    Map<String, Object> body = new HashMap<>();
    body.put("filter", filter);
    body.put("limit", fetchLimit(offset, limit));
    body.put("with_payload", true);
    List<IdxRecord> records = new ArrayList<>();
    for (String collectionName : collectionNames(request)) {
      ForestResponse<String> response = pointClient.scroll(collectionName, body);
      ensureSuccess(response, "scroll qdrant points");
      records.addAll(QdrantResponseConvertor.toIdxRecords(response.getContent()));
    }
    return page(records, offset, limit);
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
    PageParams pageParams = customPageParams(body, request);
    List<IdxRecord> records = new ArrayList<>();
    for (String collectionName : collectionNames(request)) {
      ForestResponse<String> response = pointClient.scroll(collectionName, body);
      ensureSuccess(response, "custom qdrant search");
      records.addAll(QdrantResponseConvertor.toIdxRecords(response.getContent()));
    }
    return page(records, pageParams.getOffset(), pageParams.getLimit());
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

  static int limit(SearchRequest request) {
    Integer size = request.getSize();
    return size == null || size <= 0 ? 10 : size;
  }

  static int offset(SearchRequest request) {
    Integer from = request.getFrom();
    return from == null || from <= 0 ? 0 : from;
  }

  static int fetchLimit(int offset, int limit) {
    if (offset <= 0) {
      return limit <= 0 ? 10 : limit;
    }
    return limit <= 0 ? offset + 10 : offset + limit;
  }

  static <T> List<T> page(List<T> records, int offset, int limit) {
    int normalizedOffset = Math.max(0, offset);
    if (normalizedOffset >= records.size()) {
      return Collections.emptyList();
    }
    int toIndex = records.size();
    if (limit > 0) {
      toIndex = Math.min(records.size(), normalizedOffset + limit);
    }
    return new ArrayList<>(records.subList(normalizedOffset, toIndex));
  }

  static PageParams customPageParams(JSONObject body, SearchRequest request) {
    int requestLimit = limit(request);
    int requestOffset = offset(request);

    Integer customLimit = positiveInteger(body.get("limit"));
    int pageLimit = customLimit == null ? requestLimit : customLimit;

    Integer customOffset = positiveInteger(body.get("offset"));
    if (customOffset != null) {
      body.put("limit", pageLimit);
      return new PageParams(0, pageLimit);
    }
    if (body.containsKey("offset")) {
      body.put("offset", 0);
      body.put("limit", pageLimit);
      return new PageParams(0, pageLimit);
    }

    if (requestOffset > 0) {
      body.put("limit", fetchLimit(requestOffset, pageLimit));
    } else {
      body.put("limit", pageLimit);
    }
    return new PageParams(requestOffset, pageLimit);
  }

  private static Integer positiveInteger(Object value) {
    if (!(value instanceof Number)) {
      return null;
    }
    int number = ((Number) value).intValue();
    if (number <= 0) {
      return null;
    }
    return number;
  }

  static class PageParams {
    private final int offset;
    private final int limit;

    PageParams(int offset, int limit) {
      this.offset = offset;
      this.limit = limit;
    }

    int getOffset() {
      return offset;
    }

    int getLimit() {
      return limit;
    }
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

  static boolean isMissingVectorNameError(ForestResponse<String> response) {
    if (response == null || response.isSuccess()) {
      return false;
    }
    String content = response.getContent();
    return content != null
        && content.contains(MISSING_VECTOR_NAME_ERROR)
        && content.contains(VECTOR_NOT_CONFIGURED_ERROR);
  }

  private void ensureCollection(String collectionName, List<IdxRecord> records) {
    ForestResponse<String> existed = collectionClient.getCollection(collectionName);
    if (existed != null && existed.isSuccess()) {
      ensureExistingCollectionVectors(collectionName, records, existed.getContent());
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

    Map<String, QdrantCreateCollectionRequest.VectorConfig> vectors = new LinkedHashMap<>();
    for (String vectorName : defaultVectorNames()) {
      vectors.put(
          vectorName,
          new QdrantCreateCollectionRequest.VectorConfig(dimension, config.getDistance()));
    }
    for (IdxRecord record : records) {
      QdrantPoint point = QdrantRecordConvertor.toPoint(record, config.getNamespace());
      for (Map.Entry<String, float[]> entry : point.getVectors().entrySet()) {
        vectors.put(
            entry.getKey(),
            new QdrantCreateCollectionRequest.VectorConfig(
                entry.getValue().length, config.getDistance()));
      }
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

  private void ensureExistingCollectionVectors(
      String collectionName, List<IdxRecord> records, String collectionInfo) {
    Set<String> configuredVectorNames = configuredVectorNames(collectionInfo);
    if (configuredVectorNames.isEmpty()) {
      return;
    }

    Set<String> requiredVectorNames = recordVectorNames(records);
    requiredVectorNames.removeAll(configuredVectorNames);
    if (!requiredVectorNames.isEmpty()) {
      throw new IllegalStateException(
          "qdrant collection "
              + collectionName
              + " is missing vector names "
              + requiredVectorNames
              + ", configured vector names "
              + configuredVectorNames
              + ". Delete and rebuild this collection so all document vectors can be written.");
    }
  }

  static Set<String> configuredVectorNames(String collectionInfo) {
    Set<String> vectorNames = new HashSet<>();
    try {
      JSONObject root = JSONObject.parseObject(collectionInfo);
      JSONObject result = root == null ? null : root.getJSONObject("result");
      JSONObject config = result == null ? null : result.getJSONObject("config");
      JSONObject params = config == null ? null : config.getJSONObject("params");
      Object vectors = params == null ? null : params.get("vectors");
      if (vectors instanceof JSONObject) {
        JSONObject vectorObject = (JSONObject) vectors;
        if (!vectorObject.containsKey("size")) {
          vectorNames.addAll(vectorObject.keySet());
        }
      }
    } catch (Exception e) {
      log.warn("parse qdrant collection vectors failed", e);
    }
    return vectorNames;
  }

  private Set<String> recordVectorNames(List<IdxRecord> records) {
    Set<String> vectorNames = new HashSet<>();
    if (records == null) {
      return vectorNames;
    }
    for (IdxRecord record : records) {
      vectorNames.addAll(
          QdrantRecordConvertor.toPoint(record, config.getNamespace()).getVectors().keySet());
    }
    return vectorNames;
  }

  private List<String> defaultVectorNames() {
    List<String> vectorNames = new ArrayList<>(SpgAppConstant.HIDDEN_PROPERTY);
    Collections.sort(vectorNames);
    return vectorNames;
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
