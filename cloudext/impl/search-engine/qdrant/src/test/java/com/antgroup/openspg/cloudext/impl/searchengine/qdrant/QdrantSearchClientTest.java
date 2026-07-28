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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.alibaba.fastjson.JSONObject;
import com.antgroup.openspg.builder.model.record.RecordAlterOperationEnum;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.client.QdrantCollectionClient;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.client.QdrantPointClient;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model.QdrantCreateCollectionRequest;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model.QdrantFilter;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model.QdrantSearchRequest;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model.QdrantUpsertRequest;
import com.antgroup.openspg.cloudext.interfaces.searchengine.cmd.IdxRecordManipulateCmd;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.idx.record.IdxRecord;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.idx.record.IdxRecordAlterItem;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.request.SearchRequest;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.request.query.CustomSearchQuery;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.request.query.FullTextSearchQuery;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.request.query.VectorSearchQuery;
import com.dtflys.forest.http.ForestResponse;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class QdrantSearchClientTest {

  @Test
  void shouldTreatCreateCollectionConflictAsSuccess() throws Exception {
    FakeForestResponse conflict = new FakeForestResponse();
    conflict.setStatusCode(409);
    conflict.setContent("{\"status\":{\"error\":\"Collection already exists\"}}");

    assertTrue(QdrantSearchClient.isCreateCollectionSuccess(conflict));
  }

  @Test
  void shouldNotTreatOtherCreateCollectionErrorsAsSuccess() throws Exception {
    FakeForestResponse error = new FakeForestResponse();
    error.setStatusCode(500);
    error.setContent("{\"status\":{\"error\":\"boom\"}}");

    assertFalse(QdrantSearchClient.isCreateCollectionSuccess(error));
  }

  @Test
  void shouldPutFullTextLabelConstraintsInShouldConditions() {
    QdrantFilter filter =
        QdrantSearchClient.fullTextFilter(
            new FullTextSearchQuery("alice", Arrays.asList("Person", "Company"), "description"));

    assertEquals(1, filter.getMust().size());
    assertEquals("description", filter.getMust().get(0).getKey());
    assertEquals("alice", filter.getMust().get(0).getMatch().getText());
    assertEquals(2, filter.getShould().size());
    assertEquals(QdrantConstants.LABEL, filter.getShould().get(0).getKey());
    assertEquals("Person", filter.getShould().get(0).getMatch().getValue());
    assertEquals(QdrantConstants.LABEL, filter.getShould().get(1).getKey());
    assertEquals("Company", filter.getShould().get(1).getMatch().getValue());
    assertTrue(filter.getMust_not().isEmpty());
  }

  @Test
  void shouldDefaultNonPositiveLimitToTen() {
    assertEquals(10, QdrantSearchClient.limit(new SearchRequest(null, null, 0, null)));
    assertEquals(10, QdrantSearchClient.limit(new SearchRequest(null, null, 0, 0)));
    assertEquals(10, QdrantSearchClient.limit(new SearchRequest(null, null, 0, -1)));
    assertEquals(3, QdrantSearchClient.limit(new SearchRequest(null, null, 0, 3)));
  }

  @Test
  void shouldPageWithOffsetAndLimitAndIgnoreNegativeInputs() {
    List<String> values = Arrays.asList("a", "b", "c", "d");

    assertEquals(Arrays.asList("b", "c"), QdrantSearchClient.page(values, 1, 2));
    assertEquals(Arrays.asList("a", "b"), QdrantSearchClient.page(values, -1, 2));
    assertEquals(Arrays.asList("a", "b", "c", "d"), QdrantSearchClient.page(values, 0, -1));
    assertTrue(QdrantSearchClient.page(values, 10, 2).isEmpty());
  }

  @Test
  void shouldResolveCustomPageParamsFromBodyBeforeRequestDefaults() {
    SearchRequest request = new SearchRequest(null, null, 5, 3);
    JSONObject body = JSONObject.parseObject("{\"limit\":2,\"offset\":1}");

    QdrantSearchClient.PageParams params = QdrantSearchClient.customPageParams(body, request);

    assertEquals(2, params.getLimit());
    assertEquals(0, params.getOffset());
    assertEquals(2, body.getInteger("limit"));
    assertEquals(1, body.getInteger("offset"));
  }

  @Test
  void shouldResolveCustomPageParamsFromRequestDefaultsWhenBodyValuesAreMissingOrNonPositive() {
    SearchRequest request = new SearchRequest(null, null, 4, -1);
    JSONObject body = JSONObject.parseObject("{\"limit\":0,\"offset\":-2}");

    QdrantSearchClient.PageParams params = QdrantSearchClient.customPageParams(body, request);

    assertEquals(10, params.getLimit());
    assertEquals(0, params.getOffset());
    assertEquals(10, body.getInteger("limit"));
    assertEquals(0, body.getInteger("offset"));

    JSONObject missing = new JSONObject();
    QdrantSearchClient.PageParams missingParams =
        QdrantSearchClient.customPageParams(missing, new SearchRequest(null, null, 4, 3));

    assertEquals(3, missingParams.getLimit());
    assertEquals(4, missingParams.getOffset());
    assertEquals(7, missing.getInteger("limit"));
    assertFalse(missing.containsKey("offset"));
  }

  @Test
  void shouldFetchEnoughForRequestOffsetWhenCustomBodyHasPositiveLimitWithoutOffset() {
    SearchRequest request = new SearchRequest(null, null, 4, 3);
    JSONObject body = JSONObject.parseObject("{\"limit\":2}");

    QdrantSearchClient.PageParams params = QdrantSearchClient.customPageParams(body, request);

    assertEquals(2, params.getLimit());
    assertEquals(4, params.getOffset());
    assertEquals(6, body.getInteger("limit"));
    assertFalse(body.containsKey("offset"));
  }

  @Test
  void shouldNotDoublePageExplicitCustomOffset() throws Exception {
    QdrantSearchClient client =
        new QdrantSearchClient(
            "qdrant://localhost:6333?collectionPrefix=openspg&namespace=SmartIMS");
    FakePointClient pointClient = new FakePointClient();
    pointClient.customDocIds = Arrays.asList("doc-1", "doc-2", "doc-3", "doc-4");
    setField(client, "pointClient", pointClient);

    SearchRequest request =
        new SearchRequest("PersonIdx", new CustomSearchQuery("{\"offset\":1,\"limit\":2}"), 0, 10);

    List<IdxRecord> records = client.search(request);

    assertEquals(2, records.size());
    assertEquals("doc-2", records.get(0).getDocId());
    assertEquals("doc-3", records.get(1).getDocId());
    assertEquals(1, pointClient.lastScrollRequest.get("offset"));
    assertEquals(2, pointClient.lastScrollRequest.get("limit"));
  }

  @Test
  void shouldSearchAllCollectionsForBlankIndexName() throws Exception {
    QdrantSearchClient client =
        new QdrantSearchClient(
            "qdrant://localhost:6333?collectionPrefix=openspg&namespace=SmartIMS");
    FakeCollectionClient collectionClient = new FakeCollectionClient();
    FakePointClient pointClient = new FakePointClient();
    setField(client, "collectionClient", collectionClient);
    setField(client, "pointClient", pointClient);

    SearchRequest request = new SearchRequest(null, new FullTextSearchQuery("alice"), 0, 2);

    List<IdxRecord> records = client.search(request);

    assertEquals(
        Arrays.asList("openspg_smartims_person", "openspg_smartims_company"),
        pointClient.scrolledCollections);
    assertEquals(2, records.size());
    assertEquals("person-1", records.get(0).getDocId());
    assertEquals("company-1", records.get(1).getDocId());
  }

  @Test
  void shouldSkipCollectionWhenRequestedVectorIsNotConfigured() throws Exception {
    QdrantSearchClient client =
        new QdrantSearchClient(
            "qdrant://localhost:6333?collectionPrefix=openspg&namespace=SmartIMS");
    FakePointClient pointClient = new FakePointClient();
    setField(client, "pointClient", pointClient);

    SearchRequest missingVectorRequest =
        new SearchRequest(
            "Chunk", new VectorSearchQuery("Chunk", "content", new float[] {0.1F, 0.2F}), 0, 3);

    List<IdxRecord> missingVectorRecords = client.search(missingVectorRequest);

    assertTrue(missingVectorRecords.isEmpty());
    assertEquals(Arrays.asList("openspg_smartims_chunk"), pointClient.searchedCollections);

    SearchRequest existingVectorRequest =
        new SearchRequest(
            "Chunk", new VectorSearchQuery("Chunk", "name", new float[] {0.1F, 0.2F}), 0, 3);

    List<IdxRecord> existingVectorRecords = client.search(existingVectorRequest);

    assertEquals(1, existingVectorRecords.size());
    assertEquals("chunk-1", existingVectorRecords.get(0).getDocId());
  }

  @Test
  void shouldCreateCollectionWithCommonVectorNamesFromFirstVectorDimension() throws Exception {
    QdrantSearchClient client =
        new QdrantSearchClient(
            "qdrant://localhost:6333?collectionPrefix=openspg&namespace=SmartIMS");
    FakeCollectionClient collectionClient = new FakeCollectionClient();
    FakePointClient pointClient = new FakePointClient();
    setField(client, "collectionClient", collectionClient);
    setField(client, "pointClient", pointClient);

    Map<String, Object> fields = new HashMap<>();
    fields.put("name", "Chunk One");
    fields.put("_name_vector", Arrays.asList(0.1D, 0.2D));
    IdxRecord record = new IdxRecord("Chunk", "Chunk", "chunk-1", 0.0D, fields);

    int updated =
        client.manipulateRecord(
            new IdxRecordManipulateCmd(
                Arrays.asList(new IdxRecordAlterItem(RecordAlterOperationEnum.UPSERT, record))));

    assertEquals(1, updated);
    assertEquals("openspg_smartims_chunk", collectionClient.lastCreatedCollectionName);
    Map<String, QdrantCreateCollectionRequest.VectorConfig> vectors =
        collectionClient.lastCreateRequest.getVectors();
    assertTrue(vectors.containsKey("_content_vector"));
    assertTrue(vectors.containsKey("_name_vector"));
    assertEquals(2, vectors.get("_content_vector").getSize());
    assertEquals(2, vectors.get("_name_vector").getSize());
  }

  private static void setField(Object target, String name, Object value) throws Exception {
    Field field = QdrantSearchClient.class.getDeclaredField(name);
    field.setAccessible(true);
    field.set(target, value);
  }

  private static class FakeCollectionClient implements QdrantCollectionClient {

    private String lastCreatedCollectionName;
    private QdrantCreateCollectionRequest lastCreateRequest;

    @Override
    public ForestResponse<String> listCollections() {
      return FakeForestResponse.success(
          "{"
              + "\"result\":{"
              + "\"collections\":["
              + "{\"name\":\"openspg_smartims_person\"},"
              + "{\"name\":\"openspg_smartims_company\"},"
              + "{\"name\":\"openspg_other_person\"},"
              + "{\"name\":\"other_smartims_person\"}"
              + "]"
              + "}"
              + "}");
    }

    @Override
    public ForestResponse<String> getCollection(String collectionName) {
      return null;
    }

    @Override
    public ForestResponse<String> createCollection(
        String collectionName, QdrantCreateCollectionRequest request) {
      lastCreatedCollectionName = collectionName;
      lastCreateRequest = request;
      return FakeForestResponse.success("{\"result\":true}");
    }

    @Override
    public ForestResponse<String> deleteCollection(String collectionName) {
      return null;
    }
  }

  private static class FakePointClient implements QdrantPointClient {

    private final List<String> scrolledCollections = new ArrayList<>();
    private final List<String> searchedCollections = new ArrayList<>();
    private List<String> customDocIds = new ArrayList<>();
    private Map<String, Object> lastScrollRequest;

    @Override
    public ForestResponse<String> upsert(String collectionName, QdrantUpsertRequest request) {
      return FakeForestResponse.success(
          "{\"result\":{\"operation_id\":1,\"status\":\"completed\"}}");
    }

    @Override
    public ForestResponse<String> delete(String collectionName, List<String> pointIds) {
      return null;
    }

    @Override
    public ForestResponse<String> get(
        String collectionName, List<String> pointIds, boolean withPayload) {
      return null;
    }

    @Override
    public ForestResponse<String> search(String collectionName, QdrantSearchRequest request) {
      searchedCollections.add(collectionName);
      if ("_content_vector".equals(vectorName(request.getVector()))) {
        return FakeForestResponse.failure(
            400,
            "{\"status\":{\"error\":\"Wrong input: Vector with name `_content_vector` "
                + "is not configured in this collection, available names: _name_vector\"}}}");
      }
      return FakeForestResponse.success(
          "{\"result\":[{\"score\":0.8,\"payload\":{\"idxName\":\"Chunk\",\"label\":\"Chunk\",\"id\":\"chunk-1\"}}]}");
    }

    private String vectorName(Object vector) {
      if (vector instanceof Map) {
        Object name = ((Map<?, ?>) vector).get("name");
        return name == null ? null : String.valueOf(name);
      }
      return null;
    }

    @Override
    public ForestResponse<String> scroll(String collectionName, Map<String, Object> request) {
      scrolledCollections.add(collectionName);
      lastScrollRequest = request;
      if (!customDocIds.isEmpty()) {
        int offset =
            request.get("offset") instanceof Number
                ? ((Number) request.get("offset")).intValue()
                : 0;
        int limit =
            request.get("limit") instanceof Number
                ? ((Number) request.get("limit")).intValue()
                : customDocIds.size();
        return FakeForestResponse.success(
            pointsResponse(QdrantSearchClient.page(customDocIds, offset, limit)));
      }
      if ("openspg_smartims_person".equals(collectionName)) {
        return FakeForestResponse.success(
            "{\"result\":{\"points\":[{\"payload\":{\"idxName\":\"PersonIdx\",\"label\":\"Person\",\"id\":\"person-1\"}}]}}");
      }
      return FakeForestResponse.success(
          "{\"result\":{\"points\":[{\"payload\":{\"idxName\":\"CompanyIdx\",\"label\":\"Company\",\"id\":\"company-1\"}}]}}");
    }

    private String pointsResponse(List<String> docIds) {
      StringBuilder builder = new StringBuilder("{\"result\":{\"points\":[");
      for (int i = 0; i < docIds.size(); i++) {
        if (i > 0) {
          builder.append(",");
        }
        builder
            .append("{\"payload\":{\"idxName\":\"PersonIdx\",\"label\":\"Person\",\"id\":\"")
            .append(docIds.get(i))
            .append("\"}}");
      }
      return builder.append("]}}").toString();
    }
  }

  private static class FakeForestResponse extends ForestResponse<String> {

    private final boolean success;

    FakeForestResponse() {
      this(false);
    }

    FakeForestResponse(boolean success) {
      super(null, new Date(), new Date());
      this.success = success;
    }

    static FakeForestResponse success(String content) {
      FakeForestResponse response = new FakeForestResponse(true);
      response.setStatusCode(200);
      response.setContent(content);
      return response;
    }

    static FakeForestResponse failure(int statusCode, String content) {
      FakeForestResponse response = new FakeForestResponse(false);
      response.setStatusCode(statusCode);
      response.setContent(content);
      return response;
    }

    @Override
    public boolean isSuccess() {
      return success;
    }

    @Override
    public boolean isReceivedResponseData() {
      return true;
    }

    @Override
    public byte[] getByteArray() {
      return new byte[0];
    }

    @Override
    public InputStream getInputStream() {
      return null;
    }

    @Override
    public void close() {}
  }
}
