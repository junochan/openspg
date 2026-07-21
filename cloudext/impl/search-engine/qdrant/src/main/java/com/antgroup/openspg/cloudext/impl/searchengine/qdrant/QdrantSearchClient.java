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

import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.client.QdrantCollectionClient;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.client.QdrantPointClient;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model.QdrantCreateCollectionRequest;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model.QdrantPoint;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model.QdrantUpsertRequest;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.util.QdrantCollectionNameUtils;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.util.QdrantConfig;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.util.QdrantForestConfig;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.util.QdrantPointIdUtils;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.util.QdrantRecordConvertor;
import com.antgroup.openspg.cloudext.interfaces.searchengine.BaseIdxSearchEngineClient;
import com.antgroup.openspg.cloudext.interfaces.searchengine.IdxNameConvertor;
import com.antgroup.openspg.cloudext.interfaces.searchengine.cmd.IdxGetQuery;
import com.antgroup.openspg.cloudext.interfaces.searchengine.cmd.IdxRecordManipulateCmd;
import com.antgroup.openspg.cloudext.interfaces.searchengine.cmd.IdxSchemaAlterCmd;
import com.antgroup.openspg.cloudext.interfaces.searchengine.impl.DefaultIdxNameConvertor;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.idx.record.IdxRecord;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.idx.schema.IdxSchema;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.request.SearchRequest;
import com.dtflys.forest.config.ForestConfiguration;
import com.dtflys.forest.http.ForestResponse;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.apache.commons.collections4.CollectionUtils;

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
    throw new UnsupportedOperationException("mGet is not implemented yet for " + getConnUrl());
  }

  @Override
  public List<IdxRecord> search(SearchRequest request) {
    throw new UnsupportedOperationException("search is not implemented yet for " + getConnUrl());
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
