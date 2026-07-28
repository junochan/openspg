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

package com.antgroup.openspg.cloudext.impl.graphstore.tugraph;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.antgroup.openspg.cloudext.impl.graphstore.tugraph.convertor.TuGraphRecordConvertor;
import com.antgroup.openspg.cloudext.impl.graphstore.tugraph.model.PluginConfig;
import com.antgroup.openspg.cloudext.impl.graphstore.tugraph.model.ProcedureInformation;
import com.antgroup.openspg.cloudext.impl.graphstore.tugraph.util.TuGraphRecordUtils;
import com.antgroup.openspg.cloudext.impl.graphstore.tugraph.util.TuGraphSchemaUtils;
import com.antgroup.openspg.cloudext.interfaces.graphstore.BaseLPGGraphStoreClient;
import com.antgroup.openspg.cloudext.interfaces.graphstore.LPGInternalIdGenerator;
import com.antgroup.openspg.cloudext.interfaces.graphstore.LPGTypeNameConvertor;
import com.antgroup.openspg.cloudext.interfaces.graphstore.cmd.BaseLPGRecordQuery;
import com.antgroup.openspg.cloudext.interfaces.graphstore.cmd.PageRankCompete;
import com.antgroup.openspg.cloudext.interfaces.graphstore.impl.NoChangedIdGenerator;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.ComputeResultRow;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.record.BaseLPGRecord;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.record.EdgeRecord;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.record.LPGPropertyRecord;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.record.VertexRecord;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.record.struct.BaseLPGRecordStruct;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.record.struct.LPGRecordStructEnum;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.record.struct.TableLPGRecordStruct;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.EdgeType;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.EdgeTypeName;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.LPGProperty;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.LPGSchema;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.VertexType;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.operation.AlterEdgeTypeOperation;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.operation.AlterVertexTypeOperation;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.operation.BaseLPGSchemaOperation;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.operation.CreateEdgeTypeOperation;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.operation.CreateIndexOperation;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.operation.CreateVertexTypeOperation;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.operation.DropEdgeTypeOperation;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.operation.DropVertexTypeOperation;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.operation.SchemaAtomicOperationEnum;
import com.antgroup.openspg.cloudext.interfaces.graphstore.util.TypeNameUtils;
import com.antgroup.openspg.core.schema.model.type.BasicTypeEnum;
import com.antgroup.tugraph.TuGraphDbRpcClient;
import com.google.common.collect.Lists;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;
import lgraph.Lgraph;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

@Slf4j
public class TuGraphStoreClient extends BaseLPGGraphStoreClient {

  private final String graphName;
  private final Double timeout;
  private final TuGraphDbRpcClient client;
  @Getter private final LPGInternalIdGenerator internalIdGenerator;
  @Getter private final LPGTypeNameConvertor typeNameConvertor;
  @Getter private final String connUrl;
  private final ConcurrentMap<String, Set<String>> vertexPropertyNames = new ConcurrentHashMap<>();
  private final ConcurrentMap<String, Set<String>> edgePropertyNames = new ConcurrentHashMap<>();

  private static final String ACCESS_ID = "accessId";
  private static final String ACCESS_KEY = "accessKey";
  private static final String TIMEOUT = "timeout";

  public TuGraphStoreClient(String connUrl, LPGTypeNameConvertor typeNameConvertor) {
    UriComponents uriComponents = UriComponentsBuilder.fromUriString(connUrl).build();
    this.connUrl = connUrl;
    this.graphName = uriComponents.getQueryParams().getFirst(TuGraphConstants.GRAPH_NAME);
    this.timeout =
        Double.parseDouble(String.valueOf(uriComponents.getQueryParams().getFirst(TIMEOUT)));
    this.client = initTuGraphClient(uriComponents);
    this.internalIdGenerator = new NoChangedIdGenerator();
    this.typeNameConvertor = typeNameConvertor;
  }

  @Override
  public LPGSchema querySchema() {
    List<VertexType> vertexTypes = null;
    List<EdgeType> edgeTypes = null;
    try {
      vertexTypes = TuGraphSchemaUtils.getVertexTypes(client, graphName, timeout);
      edgeTypes = TuGraphSchemaUtils.getEdgeTypes(client, graphName, timeout);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
    LPGSchema lpgSchema = new LPGSchema(vertexTypes, edgeTypes);
    TypeNameUtils.restoreTypeName(lpgSchema, typeNameConvertor);
    return lpgSchema;
  }

  @Override
  public List<String> queryAllVertexLabels() {
    LPGSchema lpgSchema = querySchema();
    if (CollectionUtils.isEmpty(lpgSchema.getVertexTypes())) {
      return Lists.newArrayList();
    } else {
      return lpgSchema.getVertexTypes().stream()
          .map(
              vertexType -> typeNameConvertor.restoreVertexTypeName(vertexType.getVertexTypeName()))
          .collect(Collectors.toList());
    }
  }

  @Override
  public BaseLPGRecordStruct queryRecord(BaseLPGRecordQuery query) {
    String script = query.toScript(typeNameConvertor);
    String gqlResult = null;
    try {
      gqlResult = client.callCypher(script, graphName, timeout);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }

    TableLPGRecordStruct tableStruct = TuGraphRecordConvertor.toTable(gqlResult, typeNameConvertor);
    LPGRecordStructEnum structType = query.getQueryType().getStruct();
    switch (structType) {
      case TABLE:
        return tableStruct;
      case GRAPH:
        return tableStruct.toGraphLpgRecordStruct();
      default:
        throw new IllegalArgumentException("illegal structType=" + structType);
    }
  }

  @Override
  public void close() throws Exception {
    if (client != null) {
      client.logout();
    }
  }

  private TuGraphDbRpcClient initTuGraphClient(UriComponents uriComponents) {
    String host = String.format("%s:%s", uriComponents.getHost(), uriComponents.getPort());
    String accessId = uriComponents.getQueryParams().getFirst(ACCESS_ID);
    String accessKey = uriComponents.getQueryParams().getFirst(ACCESS_KEY);
    TuGraphDbRpcClient client = null;
    try {
      client = new TuGraphDbRpcClient(host, accessId, accessKey);
      loadCppPlugin(client);
    } catch (Exception e) {
      throw new RuntimeException("init TuGraph Client failed", e);
    }
    return client;
  }

  private void loadCppPlugin(TuGraphDbRpcClient client) throws Exception {
    InputStream inputStream =
        getClass().getClassLoader().getResourceAsStream("plugins/plugin_config.properties");
    Properties properties = new Properties();
    properties.load(inputStream);
    String config = properties.getProperty("config");
    List<PluginConfig> pluginConfigs =
        JSON.parseObject(config, new TypeReference<List<PluginConfig>>() {});

    String procedures =
        client.listProcedures(Lgraph.PluginRequest.PluginType.CPP.name(), "v1", graphName);
    List<ProcedureInformation> procedureInformationList =
        JSONObject.parseObject(procedures, new TypeReference<List<ProcedureInformation>>() {});
    Set<String> loadedPluginNames =
        procedureInformationList.stream()
            .filter(Objects::nonNull)
            .map(procedure -> procedure.getPluginDescription().getName())
            .collect(Collectors.toSet());

    for (PluginConfig pluginConfig : pluginConfigs) {
      String pluginConfigName = pluginConfig.getName();
      if (loadedPluginNames.contains(pluginConfigName)) {
        try {
          client.deleteProcedure(pluginConfig.getType().name(), pluginConfigName, graphName);
        } catch (Exception e) {
          log.warn("failed to delete existing TuGraph procedure, name={}", pluginConfigName, e);
        }
      }

      InputStream pluginFileStream =
          getClass().getClassLoader().getResourceAsStream(pluginConfig.getFilePath());
      Path tempFile = Files.createTempFile("temp", "");
      Files.copy(pluginFileStream, tempFile, StandardCopyOption.REPLACE_EXISTING);

      boolean loadProcedure =
          client.loadProcedure(
              tempFile.toAbsolutePath().toString(),
              pluginConfig.getType().name(),
              pluginConfig.getName(),
              pluginConfig.getCodeType().name(),
              pluginConfig.getDescription(),
              pluginConfig.isReadOnly(),
              pluginConfig.getVersion(),
              graphName);
      pluginFileStream.close();
      Files.deleteIfExists(tempFile);
      if (!loadProcedure) {
        throw new RuntimeException("tugraph load plugin failed");
      }
    }
  }

  @Override
  public boolean createVertexType(CreateVertexTypeOperation operation) {
    TypeNameUtils.convertTypeName(operation, typeNameConvertor);
    try {
      TuGraphSchemaUtils.createLabel(client, graphName, operation, timeout);

      TuGraphSchemaUtils.addVertexIndexes(
          client,
          graphName,
          TuGraphSchemaUtils.getLabelName(operation),
          getCreateIndexOperations(operation),
          timeout);

    } catch (Exception e) {
      throw new RuntimeException(e);
    }
    clearPropertyNameCache();
    return true;
  }

  @Override
  public boolean createEdgeType(CreateEdgeTypeOperation operation) {
    preProcess(operation);

    TypeNameUtils.convertTypeName(operation, typeNameConvertor);
    try {
      TuGraphSchemaUtils.createLabel(client, graphName, operation, timeout);

      TuGraphSchemaUtils.addEdgeIndexes(
          client,
          graphName,
          TuGraphSchemaUtils.getLabelName(operation),
          getCreateIndexOperations(operation),
          timeout);

    } catch (Exception e) {
      throw new RuntimeException(e);
    }
    clearPropertyNameCache();
    return true;
  }

  private <T extends BaseLPGSchemaOperation> List<CreateIndexOperation> getCreateIndexOperations(
      T operationRecord) {
    if (operationRecord == null) {
      return Collections.emptyList();
    }
    return operationRecord.getAtomicOperations().stream()
        .filter(
            atomicOperation ->
                SchemaAtomicOperationEnum.CREATE_INDEX.equals(
                    atomicOperation.getOperationTypeEnum()))
        .map(atomicOperation -> (CreateIndexOperation) atomicOperation)
        .collect(Collectors.toList());
  }

  static void preProcess(CreateEdgeTypeOperation operation) {
    operation.addProperty(
        new LPGProperty(TuGraphConstants.TUGRAPH_EDGE_INTERNAL_ID, BasicTypeEnum.TEXT, false));
    operation.createIndex(TuGraphConstants.TUGRAPH_EDGE_INTERNAL_ID, true, false);
  }

  @Override
  public boolean alterVertexType(AlterVertexTypeOperation operation) {
    TypeNameUtils.convertTypeName(operation, typeNameConvertor);
    try {
      TuGraphSchemaUtils.alterLabelDelFields(client, graphName, operation, timeout);
      TuGraphSchemaUtils.alterLabelAddFields(client, graphName, operation, timeout);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
    clearPropertyNameCache();
    return true;
  }

  @Override
  public boolean alterEdgeType(AlterEdgeTypeOperation operation) {
    TypeNameUtils.convertTypeName(operation, typeNameConvertor);
    try {
      TuGraphSchemaUtils.alterLabelDelFields(client, graphName, operation, timeout);
      TuGraphSchemaUtils.alterLabelAddFields(client, graphName, operation, timeout);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
    clearPropertyNameCache();
    return true;
  }

  @Override
  public boolean dropVertexType(DropVertexTypeOperation operation) {
    TypeNameUtils.convertTypeName(operation, typeNameConvertor);
    try {
      TuGraphSchemaUtils.deleteLabel(client, graphName, operation, timeout);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
    clearPropertyNameCache();
    return true;
  }

  @Override
  public boolean dropEdgeType(DropEdgeTypeOperation operation) {
    TypeNameUtils.convertTypeName(operation, typeNameConvertor);
    try {
      TuGraphSchemaUtils.deleteLabel(client, graphName, operation, timeout);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
    clearPropertyNameCache();
    return true;
  }

  @Override
  public boolean batchTransactionalSchemaOperations(List<BaseLPGSchemaOperation> operations) {
    return false;
  }

  @Override
  public void upsertVertex(String vertexTypeName, List<VertexRecord> vertexRecords)
      throws Exception {
    TypeNameUtils.convertTypeName(vertexRecords, typeNameConvertor);
    Set<String> propertyNames = getVertexPropertyNames(vertexRecords);
    TuGraphRecordUtils.upsertVertexRecords(
        vertexRecords, client, graphName, timeout, propertyNames);
  }

  @Override
  public void deleteVertex(String vertexTypeName, List<VertexRecord> vertexRecords)
      throws Exception {
    TypeNameUtils.convertTypeName(vertexRecords, typeNameConvertor);
    TuGraphRecordUtils.deleteVertexRecords(vertexRecords, client, graphName, timeout);
  }

  @Override
  public void upsertEdge(String edgeTypeName, List<EdgeRecord> edgeRecords) throws Exception {
    TypeNameUtils.convertTypeName(edgeRecords, typeNameConvertor);
    Set<String> propertyNames = getEdgePropertyNames(edgeRecords);
    TuGraphRecordUtils.upsertEdgeRecords(edgeRecords, client, graphName, timeout, propertyNames);
  }

  @Override
  public void upsertEdge(
      String edgeTypeName, List<EdgeRecord> edgeRecords, boolean upsertAdjacentVertices)
      throws Exception {
    if (upsertAdjacentVertices) {
      throw new RuntimeException(
          "upsert both edges and adjacent vertices is not supported by tugraph driver yet.");
    }
    upsertEdge(edgeTypeName, edgeRecords);
  }

  @Override
  public void deleteEdge(String edgeTypeName, List<EdgeRecord> edgeRecords) throws Exception {
    TypeNameUtils.convertTypeName(edgeRecords, typeNameConvertor);
    TuGraphRecordUtils.deleteEdgeRecords(edgeRecords, client, graphName, timeout);
  }

  @Override
  public List<ComputeResultRow> runPageRank(PageRankCompete compete) {
    throw new RuntimeException("page rank is not supported by tugraph driver yet.");
  }

  private synchronized Set<String> getVertexPropertyNames(List<VertexRecord> vertexRecords)
      throws Exception {
    if (CollectionUtils.isEmpty(vertexRecords)) {
      return Collections.emptySet();
    }
    String vertexTypeName = vertexRecords.get(0).getVertexType();
    Set<String> propertyNames = this.vertexPropertyNames.get(vertexTypeName);
    if (propertyNames == null) {
      VertexType vertexType =
          TuGraphSchemaUtils.getVertexSchemaByLabel(vertexTypeName, client, graphName, timeout);
      if (vertexType == null || vertexType.getProperties() == null) {
        return Collections.emptySet();
      }
      propertyNames = new HashSet<>(vertexType.getProperties().keySet());
      this.vertexPropertyNames.put(vertexTypeName, propertyNames);
    }

    Map<String, Object> missingProperties = collectMissingProperties(vertexRecords, propertyNames);
    if (!missingProperties.isEmpty()) {
      AlterVertexTypeOperation operation = new AlterVertexTypeOperation(vertexTypeName);
      missingProperties.forEach(
          (name, value) -> operation.addProperty(new LPGProperty(name, inferBasicType(value))));
      TuGraphSchemaUtils.alterLabelAddFields(client, graphName, operation, timeout);
      propertyNames.addAll(missingProperties.keySet());
    }
    return propertyNames;
  }

  private synchronized Set<String> getEdgePropertyNames(List<EdgeRecord> edgeRecords)
      throws Exception {
    if (CollectionUtils.isEmpty(edgeRecords)) {
      return Collections.emptySet();
    }
    String edgeTypeName = edgeRecords.get(0).getEdgeType().getEdgeLabel();
    Set<String> propertyNames = this.edgePropertyNames.get(edgeTypeName);
    if (propertyNames == null) {
      EdgeType edgeType = getEdgeSchemaByLabel(edgeTypeName);
      if (edgeType == null || edgeType.getProperties() == null) {
        propertyNames = createMissingEdgeType(edgeRecords);
        this.edgePropertyNames.put(edgeTypeName, propertyNames);
        return propertyNames;
      }
      propertyNames = new HashSet<>(edgeType.getProperties().keySet());
      this.edgePropertyNames.put(edgeTypeName, propertyNames);
    }

    Map<String, Object> missingProperties = collectMissingProperties(edgeRecords, propertyNames);
    if (!missingProperties.isEmpty()) {
      AlterEdgeTypeOperation operation =
          new AlterEdgeTypeOperation(edgeRecords.get(0).getEdgeType());
      missingProperties.forEach(
          (name, value) -> operation.addProperty(new LPGProperty(name, inferBasicType(value))));
      TuGraphSchemaUtils.alterLabelAddFields(client, graphName, operation, timeout);
      propertyNames.addAll(missingProperties.keySet());
    }
    return propertyNames;
  }

  private EdgeType getEdgeSchemaByLabel(String edgeTypeName) throws Exception {
    try {
      return TuGraphSchemaUtils.getEdgeSchemaByLabel(edgeTypeName, client, graphName, timeout);
    } catch (Exception e) {
      if (isEdgeLabelNotExist(edgeTypeName, e)) {
        return null;
      }
      throw e;
    }
  }

  private Set<String> createMissingEdgeType(List<EdgeRecord> edgeRecords) throws Exception {
    EdgeTypeName edgeTypeName = edgeRecords.get(0).getEdgeType();
    CreateEdgeTypeOperation operation = new CreateEdgeTypeOperation(edgeTypeName);
    operation.addProperty(new LPGProperty(EdgeType.SRC_ID, BasicTypeEnum.TEXT, false));
    operation.addProperty(new LPGProperty(EdgeType.DST_ID, BasicTypeEnum.TEXT, false));
    operation.addProperty(new LPGProperty(EdgeType.VERSION, BasicTypeEnum.LONG, false));

    Set<String> propertyNames = new HashSet<>();
    propertyNames.add(EdgeType.SRC_ID);
    propertyNames.add(EdgeType.DST_ID);
    propertyNames.add(EdgeType.VERSION);
    collectMissingProperties(edgeRecords, propertyNames)
        .forEach(
            (name, value) -> {
              operation.addProperty(new LPGProperty(name, inferBasicType(value)));
              propertyNames.add(name);
            });

    preProcess(operation);
    propertyNames.add(TuGraphConstants.TUGRAPH_EDGE_INTERNAL_ID);
    TuGraphSchemaUtils.createLabel(client, graphName, operation, timeout);
    TuGraphSchemaUtils.addEdgeIndexes(
        client,
        graphName,
        TuGraphSchemaUtils.getLabelName(operation),
        getCreateIndexOperations(operation),
        timeout);
    return propertyNames;
  }

  private Map<String, Object> collectMissingProperties(
      List<? extends BaseLPGRecord> records, Set<String> propertyNames) {
    return records.stream()
        .filter(Objects::nonNull)
        .flatMap(record -> record.getProperties().stream())
        .filter(property -> property.getValue() != null)
        .filter(property -> !TuGraphRecordConvertor.isVectorField(property.getName()))
        .filter(property -> !propertyNames.contains(property.getName()))
        .collect(
            Collectors.toMap(
                LPGPropertyRecord::getName,
                LPGPropertyRecord::getValue,
                (existing, ignored) -> existing));
  }

  private BasicTypeEnum inferBasicType(Object value) {
    if (value instanceof Float || value instanceof Double || value instanceof BigDecimal) {
      return BasicTypeEnum.DOUBLE;
    }
    if (value instanceof Number) {
      return BasicTypeEnum.LONG;
    }
    return BasicTypeEnum.TEXT;
  }

  private boolean isEdgeLabelNotExist(String edgeTypeName, Throwable throwable) {
    while (throwable != null) {
      String message = throwable.getMessage();
      if (StringUtils.contains(message, "edge label " + edgeTypeName + " does not exist")
          || StringUtils.contains(message, "Label [" + edgeTypeName + "] does not exist")) {
        return true;
      }
      throwable = throwable.getCause();
    }
    return false;
  }

  private void clearPropertyNameCache() {
    vertexPropertyNames.clear();
    edgePropertyNames.clear();
  }
}
