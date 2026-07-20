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
 * or implied.
 */

package com.antgroup.openspg.server.biz.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.antgroup.openspg.cloudext.interfaces.graphstore.GraphStoreClientDriverManager;
import com.antgroup.openspg.cloudext.interfaces.graphstore.LPGDataQueryService;
import com.antgroup.openspg.cloudext.interfaces.graphstore.cmd.OneHopLPGRecordQuery;
import com.antgroup.openspg.cloudext.interfaces.graphstore.cmd.ScanLPGRecordQuery;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.Direction;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.record.EdgeRecord;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.record.VertexRecord;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.record.struct.BaseLPGRecordStruct;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.record.struct.GraphLPGRecordStruct;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.record.struct.TableLPGRecordStruct;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.idx.record.IdxRecord;
import com.antgroup.openspg.common.constants.BuilderConstant;
import com.antgroup.openspg.common.constants.SpgAppConstant;
import com.antgroup.openspg.common.util.neo4j.Neo4jCommonUtils;
import com.antgroup.openspg.common.util.pemja.PemjaUtils;
import com.antgroup.openspg.common.util.pemja.PythonInvokeMethod;
import com.antgroup.openspg.common.util.pemja.model.PemjaConfig;
import com.antgroup.openspg.server.api.facade.dto.service.request.GetAllLabelsRequest;
import com.antgroup.openspg.server.api.facade.dto.service.request.KBRetrievalRequest;
import com.antgroup.openspg.server.api.facade.dto.service.request.TextSearchRequest;
import com.antgroup.openspg.server.api.facade.dto.service.request.VectorSearchRequest;
import com.antgroup.openspg.server.api.facade.dto.service.response.KBRetrievalResponse;
import com.antgroup.openspg.server.biz.common.ProjectManager;
import com.antgroup.openspg.server.biz.service.GraphManager;
import com.antgroup.openspg.server.biz.service.KBRetrievalManager;
import com.antgroup.openspg.server.biz.service.SearchManager;
import com.antgroup.openspg.server.common.model.CommonConstants;
import com.antgroup.openspg.server.common.model.project.Project;
import com.antgroup.openspg.server.common.service.config.DefaultValue;
import com.antgroup.openspg.server.common.service.project.ProjectService;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class KBRetrievalManagerImpl implements KBRetrievalManager {

  private static final int DEFAULT_TOP_K = 10;
  private static final int MAX_TOP_K = 50;
  private static final int MAX_GRAPH_SEEDS = 10;
  private static final int MAX_GRAPH_ENTITIES = 500;
  private static final int MAX_GRAPH_RELATIONSHIPS = 1000;
  private static final int MAX_STRUCTURED_SCAN = 5000;
  private static final int RRF_RANK_CONSTANT = 60;
  private static final String DEFAULT_VECTOR_PROPERTY_KEY = "name";
  private static final String MODE_TEXT = "text";
  private static final String MODE_VECTOR = "vector";
  private static final String MODE_GRAPH = "graph";
  private static final String MODE_HYBRID = "hybrid";
  private static final String MODE_STRUCTURED = "structured";

  @Autowired private SearchManager searchManager;
  @Autowired private GraphManager graphManager;
  @Autowired private ProjectManager projectManager;
  @Autowired private ProjectService projectService;
  @Autowired private DefaultValue defaultValue;

  private final Cache<String, KBRetrievalResponse> resultCache =
      CacheBuilder.newBuilder().maximumSize(128).expireAfterWrite(10, TimeUnit.MINUTES).build();

  @Override
  public KBRetrievalResponse retrieve(String mode, KBRetrievalRequest request) {
    long start = System.currentTimeMillis();
    if (request == null) {
      request = new KBRetrievalRequest();
    }
    String normalizedMode = normalizeMode(mode, request.getMode());
    int topK = normalizeTopK(request.getTopK());
    KBRetrievalResponse response = new KBRetrievalResponse();
    response.setMode(normalizedMode);

    List<Long> projectIds = resolveProjectIds(request);
    response.getRankTrace().setProjectIds(projectIds);
    response
        .getRankTrace()
        .setFilters(
            request.getFilters() == null
                ? Collections.emptyMap()
                : new LinkedHashMap<>(request.getFilters()));
    if (CollectionUtils.isEmpty(projectIds)) {
      response.setMessage("projectIds or kbIds is required");
      finish(response, request, topK, start);
      return response;
    }

    if (MODE_STRUCTURED.equals(normalizedMode)) {
      retrieveStructured(projectIds, request, topK, response);
      finish(response, request, topK, start);
      return response;
    }

    List<KBRetrievalResponse.Chunk> seedChunks = new ArrayList<>();
    Map<String, float[]> vectorCache = new LinkedHashMap<>();
    if (shouldRunText(normalizedMode, request)) {
      List<KBRetrievalResponse.Chunk> textChunks =
          retrieveText(projectIds, request, topK, response);
      response.getChunks().addAll(textChunks);
      seedChunks.addAll(textChunks);
      addModeCount(response, MODE_TEXT, textChunks.size());
    }
    if (shouldRunVector(normalizedMode, request)) {
      List<KBRetrievalResponse.Chunk> vectorChunks =
          retrieveVector(projectIds, request, topK, response, vectorCache);
      response.getChunks().addAll(vectorChunks);
      seedChunks.addAll(vectorChunks);
      addModeCount(response, MODE_VECTOR, vectorChunks.size());
    }
    if (shouldRunGraph(normalizedMode, request)) {
      int beforeEntities = response.getEntities().size();
      int beforeRelationships = response.getRelationships().size();
      retrieveGraph(projectIds, request, seedChunks, topK, response);
      addModeCount(response, MODE_GRAPH, response.getEntities().size() - beforeEntities);
      addModeCount(
          response,
          MODE_GRAPH + ".relationships",
          response.getRelationships().size() - beforeRelationships);
    }

    finish(response, request, topK, start);
    return response;
  }

  @Override
  public KBRetrievalResponse getResult(String resultId) {
    if (StringUtils.isBlank(resultId)) {
      return null;
    }
    return resultCache.getIfPresent(resultId);
  }

  private List<KBRetrievalResponse.Chunk> retrieveText(
      List<Long> projectIds, KBRetrievalRequest request, int topK, KBRetrievalResponse response) {
    List<KBRetrievalResponse.Chunk> chunks = new ArrayList<>();
    String query = effectiveQuery(request);
    for (Long projectId : projectIds) {
      try {
        TextSearchRequest searchRequest = new TextSearchRequest();
        searchRequest.setProjectId(projectId);
        searchRequest.setQueryString(query);
        searchRequest.setLabelConstraints(request.getLabelConstraints());
        searchRequest.setTopk(topK);
        List<IdxRecord> records = searchManager.textSearch(searchRequest);
        chunks.addAll(toChunks(projectId, MODE_TEXT, records));
      } catch (Exception e) {
        warn(
            response,
            "text retrieval failed, projectId=" + projectId + ", reason=" + e.getMessage());
        log.warn("text retrieval failed, projectId={}", projectId, e);
      }
    }
    return chunks;
  }

  private List<KBRetrievalResponse.Chunk> retrieveVector(
      List<Long> projectIds,
      KBRetrievalRequest request,
      int topK,
      KBRetrievalResponse response,
      Map<String, float[]> vectorCache) {
    List<KBRetrievalResponse.Chunk> chunks = new ArrayList<>();
    for (Long projectId : projectIds) {
      List<VectorTarget> targets = resolveVectorTargets(projectId, request, response);
      if (CollectionUtils.isEmpty(targets)) {
        warn(response, "vector targets not found, projectId=" + projectId);
        continue;
      }
      for (VectorTarget target : targets) {
        try {
          float[] queryVector =
              resolveQueryVector(projectId, target, request, response, vectorCache);
          if (queryVector == null || queryVector.length == 0) {
            continue;
          }
          VectorSearchRequest searchRequest =
              new VectorSearchRequest(
                  target.label, target.propertyKey, queryVector, request.getEfSearch(), topK);
          searchRequest.setProjectId(projectId);
          List<IdxRecord> records = searchManager.vectorSearch(searchRequest);
          chunks.addAll(toChunks(projectId, MODE_VECTOR, records));
        } catch (Exception e) {
          warn(
              response,
              "vector retrieval failed, projectId="
                  + projectId
                  + ", label="
                  + target.label
                  + ", propertyKey="
                  + target.propertyKey
                  + ", reason="
                  + e.getMessage());
          log.warn("vector retrieval failed, projectId={}, target={}", projectId, target, e);
        }
      }
    }
    return chunks;
  }

  private void retrieveStructured(
      List<Long> projectIds, KBRetrievalRequest request, int topK, KBRetrievalResponse response) {
    List<String> labels = resolveStructuredLabels(request);
    if (CollectionUtils.isEmpty(labels)) {
      warn(response, "structured labels not found");
      return;
    }
    for (Long projectId : projectIds) {
      LPGDataQueryService graphStoreClient = getGraphStoreClient(projectId);
      for (String label : labels) {
        try {
          BaseLPGRecordStruct struct =
              graphStoreClient.queryRecord(new ScanLPGRecordQuery(label, MAX_STRUCTURED_SCAN));
          GraphLPGRecordStruct graphStruct = toGraphStruct(struct);
          int matched = 0;
          for (VertexRecord vertex : graphStruct.getVertices()) {
            Map<String, Object> properties = stripVectorFields(vertex.toPropertyMapWithId());
            if (!matchesFilters(properties, request.getFilters())) {
              continue;
            }
            appendStructuredVertex(projectId, vertex, properties, matched, response);
            matched++;
            if (matched >= topK) {
              break;
            }
          }
          addModeCount(response, MODE_STRUCTURED + "." + label, matched);
        } catch (Exception e) {
          warn(
              response,
              "structured retrieval failed, projectId="
                  + projectId
                  + ", label="
                  + label
                  + ", reason="
                  + e.getMessage());
          log.warn("structured retrieval failed, projectId={}, label={}", projectId, label, e);
        }
      }
    }
  }

  private List<String> resolveStructuredLabels(KBRetrievalRequest request) {
    LinkedHashSet<String> labels = new LinkedHashSet<>();
    addIfNotBlank(labels, request.getEntityType());
    addIfNotBlank(labels, request.getVectorLabel());
    if (CollectionUtils.isNotEmpty(request.getLabelConstraints())) {
      request.getLabelConstraints().forEach(label -> addIfNotBlank(labels, label));
    }
    return new ArrayList<>(labels);
  }

  private void appendStructuredVertex(
      Long projectId,
      VertexRecord vertex,
      Map<String, Object> properties,
      int rank,
      KBRetrievalResponse response) {
    KBRetrievalResponse.Entity entity = new KBRetrievalResponse.Entity();
    entity.setProjectId(projectId);
    entity.setId(vertex.getId());
    entity.setType(vertex.getVertexType());
    entity.setName(firstNotBlank(stringValue(properties.get("name")), vertex.getId()));
    entity.setProperties(properties);
    response.getEntities().add(entity);

    KBRetrievalResponse.Chunk chunk = new KBRetrievalResponse.Chunk();
    chunk.setProjectId(projectId);
    chunk.setMode(MODE_STRUCTURED);
    chunk.setScore(Math.max(0.0d, 1.0d - rank * 0.0001d));
    chunk.setRecordId(vertex.getId());
    chunk.setLabel(vertex.getVertexType());
    chunk.setId(projectId + ":" + vertex.getVertexType() + ":" + vertex.getId());
    chunk.setContent(
        firstNotBlank(
            stringValue(properties.get("description")),
            stringValue(properties.get("content")),
            stringValue(properties.get("text")),
            stringValue(properties.get("projectName")),
            stringValue(properties.get("name")),
            JSON.toJSONString(properties)));
    chunk.setDocumentName(
        firstNotBlank(
            stringValue(properties.get("documentName")),
            stringValue(properties.get("projectName")),
            stringValue(properties.get("name"))));
    chunk.setMetadata(properties);
    response.getChunks().add(chunk);
  }

  private boolean matchesFilters(Map<String, Object> properties, Map<String, Object> filters) {
    if (filters == null || filters.isEmpty()) {
      return true;
    }
    for (Map.Entry<String, Object> entry : filters.entrySet()) {
      String key = entry.getKey();
      if (StringUtils.isBlank(key) || key.startsWith("_")) {
        continue;
      }
      if (!matchesFilterValue(fieldValue(properties, key), entry.getValue())) {
        return false;
      }
    }
    return true;
  }

  @SuppressWarnings("unchecked")
  private boolean matchesFilterValue(Object actual, Object expected) {
    if (expected instanceof Map) {
      Map<String, Object> spec = (Map<String, Object>) expected;
      String op = StringUtils.defaultIfBlank(stringValue(spec.get("op")), "eq").toLowerCase();
      Object value = spec.containsKey("value") ? spec.get("value") : spec.get("values");
      if ("contains".equals(op)) {
        return actual != null
            && stringValue(actual).contains(StringUtils.defaultString(stringValue(value)));
      }
      if ("in".equals(op)) {
        return matchesAny(actual, value);
      }
      if ("ne".equals(op) || "neq".equals(op)) {
        return !matchesEquals(actual, value);
      }
      if ("gt".equals(op) || "gte".equals(op) || "lt".equals(op) || "lte".equals(op)) {
        return matchesComparable(actual, value, op);
      }
      return matchesEquals(actual, value);
    }
    if (expected instanceof Iterable || (expected != null && expected.getClass().isArray())) {
      return matchesAny(actual, expected);
    }
    return matchesEquals(actual, expected);
  }

  private boolean matchesAny(Object actual, Object expectedValues) {
    if (expectedValues instanceof Iterable) {
      for (Object value : (Iterable<?>) expectedValues) {
        if (matchesEquals(actual, value)) {
          return true;
        }
      }
      return false;
    }
    if (expectedValues != null && expectedValues.getClass().isArray()) {
      int length = java.lang.reflect.Array.getLength(expectedValues);
      for (int i = 0; i < length; i++) {
        if (matchesEquals(actual, java.lang.reflect.Array.get(expectedValues, i))) {
          return true;
        }
      }
      return false;
    }
    return matchesEquals(actual, expectedValues);
  }

  private boolean matchesEquals(Object actual, Object expected) {
    if (expected == null) {
      return actual == null;
    }
    if (actual == null) {
      return false;
    }
    return stringValue(actual).equalsIgnoreCase(stringValue(expected));
  }

  private boolean matchesComparable(Object actual, Object expected, String op) {
    Double actualNumber = numberValue(actual);
    Double expectedNumber = numberValue(expected);
    if (actualNumber == null || expectedNumber == null) {
      return false;
    }
    switch (op) {
      case "gt":
        return actualNumber > expectedNumber;
      case "gte":
        return actualNumber >= expectedNumber;
      case "lt":
        return actualNumber < expectedNumber;
      case "lte":
        return actualNumber <= expectedNumber;
      default:
        return false;
    }
  }

  private Double numberValue(Object value) {
    if (value instanceof Number) {
      return ((Number) value).doubleValue();
    }
    try {
      return value == null ? null : Double.valueOf(stringValue(value));
    } catch (Exception ignored) {
      return null;
    }
  }

  private Object fieldValue(Map<String, Object> properties, String key) {
    if (properties.containsKey(key)) {
      return properties.get(key);
    }
    String snakeKey = Neo4jCommonUtils.toSnakeCase(key);
    if (properties.containsKey(snakeKey)) {
      return properties.get(snakeKey);
    }
    String camelKey = toCamelCase(key);
    if (properties.containsKey(camelKey)) {
      return properties.get(camelKey);
    }
    return null;
  }

  private void retrieveGraph(
      List<Long> projectIds,
      KBRetrievalRequest request,
      List<KBRetrievalResponse.Chunk> seedChunks,
      int topK,
      KBRetrievalResponse response) {
    if (request.getDepth() != null && request.getDepth() > 1) {
      warn(response, "graph depth > 1 is capped to one-hop in this version");
    }
    if (topK > MAX_GRAPH_SEEDS) {
      warn(response, "graph seeds were capped at " + MAX_GRAPH_SEEDS);
    }
    Direction direction = resolveDirection(request.getDirection());
    for (Long projectId : projectIds) {
      try {
        List<GraphSeed> seeds = resolveGraphSeeds(projectId, request, seedChunks, topK, response);
        if (CollectionUtils.isEmpty(seeds)) {
          warn(response, "no graph seeds found, projectId=" + projectId);
          continue;
        }
        LPGDataQueryService graphStoreClient = getGraphStoreClient(projectId);
        for (GraphSeed seed : seeds) {
          if (StringUtils.isBlank(seed.id) || StringUtils.isBlank(seed.label)) {
            continue;
          }
          BaseLPGRecordStruct struct =
              graphStoreClient.queryRecord(
                  new OneHopLPGRecordQuery(seed.id, seed.label, null, direction));
          appendGraph(projectId, toGraphStruct(struct), response);
          if (response.getEntities().size() >= MAX_GRAPH_ENTITIES
              || response.getRelationships().size() >= MAX_GRAPH_RELATIONSHIPS) {
            break;
          }
        }
      } catch (Exception e) {
        warn(
            response,
            "graph retrieval failed, projectId=" + projectId + ", reason=" + e.getMessage());
        log.warn("graph retrieval failed, projectId={}", projectId, e);
      }
    }
  }

  private List<GraphSeed> resolveGraphSeeds(
      Long projectId,
      KBRetrievalRequest request,
      List<KBRetrievalResponse.Chunk> seedChunks,
      int topK,
      KBRetrievalResponse response) {
    int seedLimit = Math.min(topK, MAX_GRAPH_SEEDS);
    List<GraphSeed> seeds = new ArrayList<>();
    if (CollectionUtils.isNotEmpty(request.getEntityIds())) {
      String entityType = firstNotBlank(request.getEntityType(), request.getVectorLabel());
      if (StringUtils.isBlank(entityType)) {
        warn(response, "entityType is required when entityIds is provided, projectId=" + projectId);
        return seeds;
      }
      request.getEntityIds().stream()
          .filter(StringUtils::isNotBlank)
          .limit(seedLimit)
          .forEach(id -> seeds.add(new GraphSeed(id, entityType)));
      return seeds;
    }

    if (CollectionUtils.isNotEmpty(seedChunks)) {
      seedChunks.stream()
          .filter(chunk -> projectId.equals(chunk.getProjectId()))
          .filter(chunk -> StringUtils.isNotBlank(chunk.getRecordId()))
          .filter(chunk -> StringUtils.isNotBlank(chunk.getLabel()))
          .limit(seedLimit)
          .forEach(chunk -> seeds.add(new GraphSeed(chunk.getRecordId(), chunk.getLabel())));
    }
    if (CollectionUtils.isNotEmpty(seeds)) {
      return dedupeSeeds(seeds, seedLimit);
    }

    List<KBRetrievalResponse.Chunk> textSeeds =
        retrieveText(Collections.singletonList(projectId), request, seedLimit, response);
    response.getChunks().addAll(textSeeds);
    return dedupeSeeds(
        textSeeds.stream()
            .filter(chunk -> StringUtils.isNotBlank(chunk.getRecordId()))
            .filter(chunk -> StringUtils.isNotBlank(chunk.getLabel()))
            .map(chunk -> new GraphSeed(chunk.getRecordId(), chunk.getLabel()))
            .collect(Collectors.toList()),
        seedLimit);
  }

  private List<VectorTarget> resolveVectorTargets(
      Long projectId, KBRetrievalRequest request, KBRetrievalResponse response) {
    String propertyKey =
        StringUtils.defaultIfBlank(request.getVectorPropertyKey(), DEFAULT_VECTOR_PROPERTY_KEY);
    LinkedHashSet<String> labels = new LinkedHashSet<>();
    addIfNotBlank(labels, request.getVectorLabel());
    addIfNotBlank(labels, request.getEntityType());
    if (CollectionUtils.isNotEmpty(request.getLabelConstraints())) {
      request.getLabelConstraints().forEach(label -> addIfNotBlank(labels, label));
    }
    if (labels.isEmpty()) {
      try {
        GetAllLabelsRequest labelsRequest = new GetAllLabelsRequest();
        labelsRequest.setProjectId(projectId);
        List<String> allLabels = graphManager.getAllLabels(labelsRequest);
        if (CollectionUtils.isNotEmpty(allLabels)) {
          allLabels.forEach(label -> addIfNotBlank(labels, label));
        }
      } catch (Exception e) {
        warn(
            response,
            "resolve vector labels failed, projectId=" + projectId + ", reason=" + e.getMessage());
      }
    }
    return labels.stream()
        .map(label -> new VectorTarget(label, propertyKey))
        .collect(Collectors.toList());
  }

  private float[] resolveQueryVector(
      Long projectId,
      VectorTarget target,
      KBRetrievalRequest request,
      KBRetrievalResponse response,
      Map<String, float[]> vectorCache) {
    if (request.getQueryVector() != null && request.getQueryVector().length > 0) {
      return request.getQueryVector();
    }
    String query = effectiveQuery(request);
    if (StringUtils.isBlank(query)) {
      warn(response, "query is required when queryVector is absent, projectId=" + projectId);
      return null;
    }
    String cacheKey = projectId + "|" + target.propertyKey;
    if (vectorCache.containsKey(cacheKey)) {
      return vectorCache.get(cacheKey);
    }
    float[] queryVector = embedQuery(projectId, target, query, response);
    if (queryVector != null && queryVector.length > 0) {
      vectorCache.put(cacheKey, queryVector);
    }
    return queryVector;
  }

  private float[] embedQuery(
      Long projectId, VectorTarget target, String query, KBRetrievalResponse response) {
    try {
      Project project = projectService.queryById(projectId);
      if (project == null || StringUtils.isBlank(project.getConfig())) {
        warn(response, "project vectorizer config not found, projectId=" + projectId);
        return null;
      }
      JSONObject projectConfig = JSON.parseObject(project.getConfig());
      JSONObject vectorizer = projectConfig.getJSONObject(CommonConstants.VECTORIZER);
      if (vectorizer == null) {
        vectorizer = projectConfig.getJSONObject(SpgAppConstant.VECTORIZER);
      }
      if (vectorizer == null) {
        warn(response, "project vectorizer config not found, projectId=" + projectId);
        return null;
      }
      JSONObject pyConfig = new JSONObject();
      pyConfig.put(BuilderConstant.TYPE, BuilderConstant.BATCH);
      pyConfig.put(BuilderConstant.VECTORIZE_MODEL, vectorizer);
      PemjaConfig pemjaConfig =
          new PemjaConfig(
              defaultValue.getPythonExec(),
              defaultValue.getPythonPaths(),
              defaultValue.getPythonEnv(),
              defaultValue.getSchemaUrlHost(),
              projectId,
              PythonInvokeMethod.BRIDGE_COMPONENT,
              Maps.newHashMap());
      Object result =
          PemjaUtils.invoke(
              pemjaConfig,
              BuilderConstant.VECTORIZER_ABC,
              pyConfig.toJSONString(),
              buildQuerySubGraph(target, query));
      return extractQueryVector(result, target.propertyKey);
    } catch (Exception e) {
      warn(
          response,
          "query embedding failed, projectId=" + projectId + ", reason=" + e.getMessage());
      log.warn("query embedding failed, projectId={}, target={}", projectId, target, e);
      return null;
    }
  }

  private Map<String, Object> buildQuerySubGraph(VectorTarget target, String query) {
    Map<String, Object> properties = new LinkedHashMap<>();
    properties.put(target.propertyKey, query);
    Map<String, Object> node = new LinkedHashMap<>();
    node.put("id", "__query__" + UUID.nameUUIDFromBytes(query.getBytes()).toString());
    node.put("name", query);
    node.put("label", vectorizerLabel(target.label));
    node.put("properties", properties);
    Map<String, Object> subGraph = new LinkedHashMap<>();
    subGraph.put("resultNodes", Collections.singletonList(node));
    subGraph.put("resultEdges", Collections.emptyList());
    return subGraph;
  }

  private String vectorizerLabel(String label) {
    if (StringUtils.isBlank(label)) {
      return label;
    }
    int index = label.lastIndexOf('.');
    if (index >= 0 && index < label.length() - 1) {
      return label.substring(index + 1);
    }
    return label;
  }

  private float[] extractQueryVector(Object result, String propertyKey) {
    if (result == null) {
      return null;
    }
    String vectorField = createVectorFieldName(propertyKey);
    JSONArray graphs = JSON.parseArray(JSON.toJSONString(result));
    for (Object graphObject : graphs) {
      JSONObject graph = (JSONObject) graphObject;
      JSONArray nodes = graph.getJSONArray("resultNodes");
      if (nodes == null) {
        continue;
      }
      for (Object nodeObject : nodes) {
        JSONObject node = (JSONObject) nodeObject;
        JSONObject properties = node.getJSONObject("properties");
        if (properties == null) {
          continue;
        }
        Object vector = properties.get(vectorField);
        if (vector == null) {
          vector = firstVectorProperty(properties);
        }
        float[] queryVector = toFloatArray(vector);
        if (queryVector != null && queryVector.length > 0) {
          return queryVector;
        }
      }
    }
    return null;
  }

  private Object firstVectorProperty(JSONObject properties) {
    for (String key : properties.keySet()) {
      if (key.endsWith("_vector")) {
        return properties.get(key);
      }
    }
    return null;
  }

  private float[] toFloatArray(Object value) {
    if (value == null) {
      return null;
    }
    List<?> values;
    if (value instanceof JSONArray) {
      values = (JSONArray) value;
    } else if (value instanceof List) {
      values = (List<?>) value;
    } else if (value instanceof String) {
      values = JSON.parseArray((String) value);
    } else {
      return null;
    }
    float[] result = new float[values.size()];
    for (int i = 0; i < values.size(); i++) {
      Object item = values.get(i);
      if (!(item instanceof Number)) {
        return null;
      }
      result[i] = ((Number) item).floatValue();
    }
    return result;
  }

  private List<KBRetrievalResponse.Chunk> toChunks(
      Long projectId, String mode, List<IdxRecord> records) {
    if (CollectionUtils.isEmpty(records)) {
      return Collections.emptyList();
    }
    List<KBRetrievalResponse.Chunk> chunks = new ArrayList<>();
    for (IdxRecord record : records) {
      Map<String, Object> fields = safeFields(record.getFields());
      KBRetrievalResponse.Chunk chunk = new KBRetrievalResponse.Chunk();
      chunk.setProjectId(projectId);
      chunk.setMode(mode);
      chunk.setScore(record.getScore());
      chunk.setRecordId(firstNotBlank(stringValue(fields.get("id")), record.getDocId()));
      chunk.setLabel(resolveLabel(record, fields));
      chunk.setId(
          projectId
              + ":"
              + StringUtils.defaultIfBlank(chunk.getLabel(), "_")
              + ":"
              + chunk.getRecordId());
      chunk.setContent(
          firstNotBlank(
              stringValue(fields.get("content")),
              stringValue(fields.get("text")),
              stringValue(fields.get("chunk")),
              stringValue(fields.get("summary")),
              stringValue(fields.get("desc")),
              stringValue(fields.get("name")),
              JSON.toJSONString(stripVectorFields(fields))));
      chunk.setDocumentId(
          firstNotBlank(stringValue(fields.get("documentId")), stringValue(fields.get("docId"))));
      chunk.setDocumentName(
          firstNotBlank(
              stringValue(fields.get("document")),
              stringValue(fields.get("documentName")),
              stringValue(fields.get("fileName")),
              stringValue(fields.get("source"))));
      chunk.setMetadata(stripVectorFields(fields));
      chunks.add(chunk);
    }
    return chunks;
  }

  private void appendGraph(
      Long projectId, GraphLPGRecordStruct graphStruct, KBRetrievalResponse response) {
    if (graphStruct == null || graphStruct.isEmpty()) {
      return;
    }
    for (VertexRecord vertex : graphStruct.getVertices()) {
      if (response.getEntities().size() >= MAX_GRAPH_ENTITIES) {
        warn(response, "graph entities were capped at " + MAX_GRAPH_ENTITIES);
        break;
      }
      KBRetrievalResponse.Entity entity = new KBRetrievalResponse.Entity();
      entity.setProjectId(projectId);
      entity.setId(vertex.getId());
      entity.setType(vertex.getVertexType());
      Map<String, Object> properties = stripVectorFields(vertex.toPropertyMapWithId());
      entity.setName(firstNotBlank(stringValue(properties.get("name")), vertex.getId()));
      entity.setProperties(properties);
      response.getEntities().add(entity);
    }
    for (EdgeRecord edge : graphStruct.getEdges()) {
      if (response.getRelationships().size() >= MAX_GRAPH_RELATIONSHIPS) {
        warn(response, "graph relationships were capped at " + MAX_GRAPH_RELATIONSHIPS);
        break;
      }
      KBRetrievalResponse.Relationship relationship = new KBRetrievalResponse.Relationship();
      relationship.setProjectId(projectId);
      relationship.setSourceId(edge.getSrcId());
      relationship.setTargetId(edge.getDstId());
      relationship.setSourceType(edge.getEdgeType().getStartVertexType());
      relationship.setTargetType(edge.getEdgeType().getEndVertexType());
      relationship.setType(edge.getEdgeType().getEdgeLabel());
      relationship.setVersion(edge.getVersion());
      relationship.setId(edge.generateUniqueString());
      relationship.setProperties(stripVectorFields(edge.toPropertyMap()));
      response.getRelationships().add(relationship);
    }
  }

  private void finish(
      KBRetrievalResponse response, KBRetrievalRequest request, int topK, long start) {
    response.setChunks(rankChunks(response.getChunks(), topK));
    if (Boolean.FALSE.equals(request.getIncludeChunkContent())) {
      for (KBRetrievalResponse.Chunk chunk : response.getChunks()) {
        chunk.setContent(null);
        chunk.setMetadata(withoutContentFields(chunk.getMetadata()));
      }
    }
    List<KBRetrievalResponse.Entity> entities = dedupeEntities(response.getEntities());
    if (entities.size() > MAX_GRAPH_ENTITIES) {
      warn(response, "graph entities were capped at " + MAX_GRAPH_ENTITIES);
      entities = new ArrayList<>(entities.subList(0, MAX_GRAPH_ENTITIES));
    }
    response.setEntities(entities);
    LinkedHashSet<String> entityKeys =
        entities.stream()
            .map(entity -> entityKey(entity.getProjectId(), entity.getType(), entity.getId()))
            .collect(Collectors.toCollection(LinkedHashSet::new));
    List<KBRetrievalResponse.Relationship> relationships =
        dedupeRelationships(response.getRelationships()).stream()
            .filter(
                relationship ->
                    entityKeys.contains(
                            entityKey(
                                relationship.getProjectId(),
                                relationship.getSourceType(),
                                relationship.getSourceId()))
                        && entityKeys.contains(
                            entityKey(
                                relationship.getProjectId(),
                                relationship.getTargetType(),
                                relationship.getTargetId())))
            .collect(Collectors.toList());
    if (relationships.size() > MAX_GRAPH_RELATIONSHIPS) {
      warn(response, "graph relationships were capped at " + MAX_GRAPH_RELATIONSHIPS);
      relationships = new ArrayList<>(relationships.subList(0, MAX_GRAPH_RELATIONSHIPS));
    }
    response.setRelationships(relationships);
    response.getGraph().setEntities(response.getEntities());
    response.getGraph().setRelationships(response.getRelationships());
    if (!Boolean.FALSE.equals(request.getIncludeReferences())) {
      response.setReferences(buildReferences(response.getChunks(), request));
    }
    response.setRecords(buildRecords(response.getChunks()));
    response.getRankTrace().setElapsedMs(System.currentTimeMillis() - start);
    response.setResultId(UUID.randomUUID().toString());
    resultCache.put(response.getResultId(), response);
  }

  private List<KBRetrievalResponse.Reference> buildReferences(
      List<KBRetrievalResponse.Chunk> chunks, KBRetrievalRequest request) {
    List<KBRetrievalResponse.Reference> references = new ArrayList<>();
    for (KBRetrievalResponse.Chunk chunk : chunks) {
      KBRetrievalResponse.Reference reference = new KBRetrievalResponse.Reference();
      reference.setId(chunk.getId() + "#ref");
      reference.setProjectId(chunk.getProjectId());
      reference.setChunkId(chunk.getId());
      reference.setDocumentId(chunk.getDocumentId());
      reference.setTitle(
          firstNotBlank(chunk.getDocumentName(), chunk.getLabel(), chunk.getRecordId()));
      reference.setUri(
          firstNotBlank(
              stringValue(chunk.getMetadata().get("url")),
              stringValue(chunk.getMetadata().get("uri"))));
      if (!Boolean.FALSE.equals(request.getIncludeChunkContent())) {
        reference.setContent(chunk.getContent());
      }
      reference.setMetadata(chunk.getMetadata());
      references.add(reference);
    }
    return references;
  }

  private List<KBRetrievalResponse.Record> buildRecords(List<KBRetrievalResponse.Chunk> chunks) {
    List<KBRetrievalResponse.Record> records = new ArrayList<>();
    for (KBRetrievalResponse.Chunk chunk : chunks) {
      KBRetrievalResponse.Record record = new KBRetrievalResponse.Record();
      record.setProjectId(chunk.getProjectId());
      record.setScore(chunk.getScore());
      record.getSegment().setId(chunk.getId());
      record.getSegment().setContent(chunk.getContent());
      record.getSegment().setDocument(chunk.getDocumentName());
      record.getSegment().setDocumentId(chunk.getDocumentId());
      record.getSegment().setMetadata(chunk.getMetadata());
      records.add(record);
    }
    return records;
  }

  private List<KBRetrievalResponse.Chunk> dedupeChunks(
      List<KBRetrievalResponse.Chunk> chunks, int topK) {
    Map<String, KBRetrievalResponse.Chunk> byId = new LinkedHashMap<>();
    for (KBRetrievalResponse.Chunk chunk : chunks) {
      String key = chunkKey(chunk);
      KBRetrievalResponse.Chunk existing = byId.get(key);
      if (existing == null || nullToZero(chunk.getScore()) > nullToZero(existing.getScore())) {
        byId.put(key, chunk);
      }
    }
    return byId.values().stream()
        .sorted((a, b) -> Double.compare(nullToZero(b.getScore()), nullToZero(a.getScore())))
        .limit(topK)
        .collect(Collectors.toList());
  }

  private List<KBRetrievalResponse.Chunk> rankChunks(
      List<KBRetrievalResponse.Chunk> chunks, int topK) {
    Map<String, List<KBRetrievalResponse.Chunk>> bySource = new LinkedHashMap<>();
    for (KBRetrievalResponse.Chunk chunk : chunks) {
      String source = chunk.getMode() + "|" + chunk.getProjectId();
      bySource.computeIfAbsent(source, key -> new ArrayList<>()).add(chunk);
    }
    if (bySource.size() <= 1) {
      return dedupeChunks(chunks, topK);
    }

    Map<String, Double> fusedScores = new LinkedHashMap<>();
    Map<String, KBRetrievalResponse.Chunk> representatives = new LinkedHashMap<>();
    for (List<KBRetrievalResponse.Chunk> sourceChunks : bySource.values()) {
      List<KBRetrievalResponse.Chunk> ranked = dedupeChunks(sourceChunks, Integer.MAX_VALUE);
      for (int index = 0; index < ranked.size(); index++) {
        KBRetrievalResponse.Chunk chunk = ranked.get(index);
        String key = chunkKey(chunk);
        fusedScores.merge(key, 1.0d / (RRF_RANK_CONSTANT + index + 1), Double::sum);
        KBRetrievalResponse.Chunk existing = representatives.get(key);
        if (existing == null || nullToZero(chunk.getScore()) > nullToZero(existing.getScore())) {
          representatives.put(key, chunk);
        }
      }
    }

    return fusedScores.entrySet().stream()
        .sorted(
            Comparator.<Map.Entry<String, Double>>comparingDouble(Map.Entry::getValue)
                .reversed()
                .thenComparing(Map.Entry::getKey))
        .limit(topK)
        .map(
            entry -> {
              KBRetrievalResponse.Chunk chunk = representatives.get(entry.getKey());
              Map<String, Object> metadata = new LinkedHashMap<>(safeFields(chunk.getMetadata()));
              metadata.put("rankScore", entry.getValue());
              chunk.setMetadata(metadata);
              return chunk;
            })
        .collect(Collectors.toList());
  }

  private String chunkKey(KBRetrievalResponse.Chunk chunk) {
    return chunk.getProjectId()
        + "|"
        + StringUtils.defaultString(chunk.getLabel())
        + "|"
        + firstNotBlank(chunk.getRecordId(), chunk.getId());
  }

  private String entityKey(Long projectId, String type, String id) {
    return projectId + "|" + StringUtils.defaultString(type) + "|" + id;
  }

  private Map<String, Object> withoutContentFields(Map<String, Object> metadata) {
    Map<String, Object> result = new LinkedHashMap<>();
    safeFields(metadata)
        .forEach(
            (key, value) -> {
              if (!Arrays.asList("content", "text", "chunk").contains(key.toLowerCase())) {
                result.put(key, value);
              }
            });
    return result;
  }

  private List<KBRetrievalResponse.Entity> dedupeEntities(
      List<KBRetrievalResponse.Entity> entities) {
    Map<String, KBRetrievalResponse.Entity> byId = new LinkedHashMap<>();
    for (KBRetrievalResponse.Entity entity : entities) {
      byId.putIfAbsent(
          entity.getProjectId() + "|" + entity.getType() + "|" + entity.getId(), entity);
    }
    return new ArrayList<>(byId.values());
  }

  private List<KBRetrievalResponse.Relationship> dedupeRelationships(
      List<KBRetrievalResponse.Relationship> relationships) {
    Map<String, KBRetrievalResponse.Relationship> byId = new LinkedHashMap<>();
    for (KBRetrievalResponse.Relationship relationship : relationships) {
      byId.putIfAbsent(relationship.getProjectId() + "|" + relationship.getId(), relationship);
    }
    return new ArrayList<>(byId.values());
  }

  private List<GraphSeed> dedupeSeeds(List<GraphSeed> seeds, int topK) {
    Map<String, GraphSeed> byId = new LinkedHashMap<>();
    for (GraphSeed seed : seeds) {
      byId.putIfAbsent(seed.label + "|" + seed.id, seed);
    }
    return byId.values().stream().limit(topK).collect(Collectors.toList());
  }

  private GraphLPGRecordStruct toGraphStruct(BaseLPGRecordStruct struct) {
    if (struct instanceof GraphLPGRecordStruct) {
      return (GraphLPGRecordStruct) struct;
    }
    if (struct instanceof TableLPGRecordStruct) {
      return ((TableLPGRecordStruct) struct).toGraphLpgRecordStruct();
    }
    return new GraphLPGRecordStruct();
  }

  private LPGDataQueryService getGraphStoreClient(Long projectId) {
    return (LPGDataQueryService)
        GraphStoreClientDriverManager.getClient(projectManager.getGraphStoreUrl(projectId));
  }

  private String resolveLabel(IdxRecord record, Map<String, Object> fields) {
    String label = firstLabel(fields.get(Neo4jCommonUtils.LABELS_KEY));
    if (StringUtils.isNotBlank(label)) {
      return label;
    }
    return firstNotBlank(
        record.getLabel(), firstLabel(fields.get("labels")), stringValue(fields.get("label")));
  }

  private String firstLabel(Object labels) {
    if (labels == null) {
      return null;
    }
    if (labels instanceof String[]) {
      return Arrays.stream((String[]) labels)
          .filter(StringUtils::isNotBlank)
          .findFirst()
          .orElse(null);
    }
    if (labels instanceof Iterable) {
      for (Object item : (Iterable<?>) labels) {
        String label = stringValue(item);
        if (StringUtils.isNotBlank(label)) {
          return label;
        }
      }
      return null;
    }
    return stringValue(labels);
  }

  private List<Long> resolveProjectIds(KBRetrievalRequest request) {
    LinkedHashSet<Long> ids = new LinkedHashSet<>();
    addAll(ids, request.getProjectIds());
    addAll(ids, request.getKbIds());
    addAll(ids, request.getKnowledgeIds());
    return new ArrayList<>(ids);
  }

  private void addAll(LinkedHashSet<Long> target, List<Long> source) {
    if (CollectionUtils.isNotEmpty(source)) {
      target.addAll(source);
    }
  }

  private int normalizeTopK(Integer topK) {
    if (topK == null || topK <= 0) {
      return DEFAULT_TOP_K;
    }
    return Math.min(topK, MAX_TOP_K);
  }

  private String normalizeMode(String endpointMode, String requestMode) {
    return StringUtils.defaultIfBlank(
            endpointMode, StringUtils.defaultIfBlank(requestMode, MODE_TEXT))
        .toLowerCase();
  }

  private boolean shouldRunText(String mode, KBRetrievalRequest request) {
    return MODE_TEXT.equals(mode)
        || (MODE_HYBRID.equals(mode) && hybridModeEnabled(request, MODE_TEXT, true));
  }

  private boolean shouldRunVector(String mode, KBRetrievalRequest request) {
    return MODE_VECTOR.equals(mode)
        || (MODE_HYBRID.equals(mode) && hybridModeEnabled(request, MODE_VECTOR, true));
  }

  private boolean shouldRunGraph(String mode, KBRetrievalRequest request) {
    return MODE_GRAPH.equals(mode)
        || (MODE_HYBRID.equals(mode)
            && hybridModeEnabled(
                request, MODE_GRAPH, !Boolean.FALSE.equals(request.getReturnGraph())));
  }

  private boolean hybridModeEnabled(
      KBRetrievalRequest request, String candidate, boolean defaultValue) {
    if (CollectionUtils.isNotEmpty(request.getModes())) {
      return request.getModes().stream().anyMatch(item -> candidate.equalsIgnoreCase(item));
    }
    if (StringUtils.isNotBlank(request.getMode())) {
      if (MODE_HYBRID.equalsIgnoreCase(request.getMode())) {
        return defaultValue;
      }
      return candidate.equalsIgnoreCase(request.getMode());
    }
    return defaultValue;
  }

  private String effectiveQuery(KBRetrievalRequest request) {
    return firstNotBlank(request.getQuery(), request.getQueryString(), request.getQuestion(), "");
  }

  private Direction resolveDirection(String direction) {
    if (StringUtils.isBlank(direction)) {
      return Direction.BOTH;
    }
    try {
      return Direction.valueOf(direction.toUpperCase());
    } catch (Exception ignored) {
      return Direction.BOTH;
    }
  }

  private Map<String, Object> safeFields(Map<String, Object> fields) {
    return fields == null ? Collections.emptyMap() : fields;
  }

  private Map<String, Object> stripVectorFields(Map<String, Object> fields) {
    Map<String, Object> stripped = new LinkedHashMap<>();
    if (fields == null) {
      return stripped;
    }
    for (Map.Entry<String, Object> entry : fields.entrySet()) {
      String key = entry.getKey();
      if (key != null && key.endsWith("_vector")) {
        continue;
      }
      stripped.put(key, entry.getValue());
    }
    return stripped;
  }

  private String createVectorFieldName(String propertyKey) {
    String name = String.format("%s_vector", propertyKey);
    return "_" + Neo4jCommonUtils.toSnakeCase(name);
  }

  private String stringValue(Object value) {
    return value == null ? null : String.valueOf(value);
  }

  private String firstNotBlank(String... values) {
    for (String value : values) {
      if (StringUtils.isNotBlank(value)) {
        return value;
      }
    }
    return null;
  }

  private void addIfNotBlank(LinkedHashSet<String> target, String value) {
    if (StringUtils.isNotBlank(value)) {
      target.add(value);
    }
  }

  private String toCamelCase(String value) {
    if (StringUtils.isBlank(value) || !value.contains("_")) {
      return value;
    }
    StringBuilder builder = new StringBuilder();
    boolean upperNext = false;
    for (char ch : value.toCharArray()) {
      if (ch == '_') {
        upperNext = true;
        continue;
      }
      builder.append(upperNext ? Character.toUpperCase(ch) : ch);
      upperNext = false;
    }
    return builder.toString();
  }

  private double nullToZero(Double value) {
    return value == null ? 0.0d : value;
  }

  private void warn(KBRetrievalResponse response, String warning) {
    if (!response.getRankTrace().getWarnings().contains(warning)) {
      response.getRankTrace().getWarnings().add(warning);
    }
  }

  private void addModeCount(KBRetrievalResponse response, String mode, int count) {
    response.getRankTrace().getPerModeCounts().merge(mode, Math.max(count, 0), Integer::sum);
  }

  private static class VectorTarget {
    private final String label;
    private final String propertyKey;

    private VectorTarget(String label, String propertyKey) {
      this.label = label;
      this.propertyKey = propertyKey;
    }

    @Override
    public String toString() {
      return label + "." + propertyKey;
    }
  }

  private static class GraphSeed {
    private final String id;
    private final String label;

    private GraphSeed(String id, String label) {
      this.id = id;
      this.label = label;
    }
  }
}
