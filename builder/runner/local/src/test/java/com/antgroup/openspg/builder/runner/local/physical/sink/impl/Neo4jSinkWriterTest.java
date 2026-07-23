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

package com.antgroup.openspg.builder.runner.local.physical.sink.impl;

import com.antgroup.openspg.builder.core.physical.BasePhysicalNode;
import com.antgroup.openspg.builder.core.runtime.BuilderContext;
import com.antgroup.openspg.builder.model.pipeline.config.Neo4jSinkNodeConfig;
import com.antgroup.openspg.builder.model.record.RecordAlterOperationEnum;
import com.antgroup.openspg.builder.model.record.SubGraphRecord;
import com.antgroup.openspg.cloudext.interfaces.graphstore.BaseLPGGraphStoreClient;
import com.antgroup.openspg.cloudext.interfaces.graphstore.cmd.BaseLPGRecordQuery;
import com.antgroup.openspg.cloudext.interfaces.graphstore.cmd.PageRankCompete;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.ComputeResultRow;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.record.EdgeRecord;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.record.VertexRecord;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.record.struct.BaseLPGRecordStruct;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.LPGSchema;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.operation.AlterEdgeTypeOperation;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.operation.AlterVertexTypeOperation;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.operation.BaseLPGSchemaOperation;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.operation.CreateEdgeTypeOperation;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.operation.CreateVertexTypeOperation;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.operation.DropEdgeTypeOperation;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.operation.DropVertexTypeOperation;
import com.antgroup.openspg.server.common.model.project.Project;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class Neo4jSinkWriterTest {

  @Test
  public void writeEdgeDisablesAdjacentVertexUpsert() throws Exception {
    Neo4jSinkWriter writer =
        new Neo4jSinkWriter("neo4j-sink", "neo4j-sink", new Neo4jSinkNodeConfig(true));
    RecordingGraphStoreClient client = new RecordingGraphStoreClient();
    setField(writer, Neo4jSinkWriter.class, "client", client);
    setField(
        writer,
        Neo4jSinkWriter.class,
        "project",
        new Project(1L, "SmartIMS", "SmartIMS", "SmartIMS", 1L, null, null));
    setField(
        writer,
        BasePhysicalNode.class,
        "context",
        new BuilderContext().setOperation(RecordAlterOperationEnum.UPSERT));

    SubGraphRecord.Edge edge = new SubGraphRecord.Edge();
    edge.setFrom("product-1");
    edge.setTo("warehouse-1");
    edge.setFromType("Product");
    edge.setToType("Warehouse");
    edge.setLabel("storedIn");

    SubGraphRecord record =
        new SubGraphRecord(Collections.emptyList(), Collections.singletonList(edge));

    Assertions.assertDoesNotThrow(() -> writer.writeToNeo4j(record));
    Assertions.assertTrue(client.threeArgUpsertCalled);
    Assertions.assertFalse(client.upsertAdjacentVertices);
    Assertions.assertEquals("storedIn", client.edgeTypeName);
    Assertions.assertEquals(1, client.edgeRecords.size());
    EdgeRecord writtenEdge = client.edgeRecords.get(0);
    Assertions.assertEquals("product-1", writtenEdge.getSrcId());
    Assertions.assertEquals("warehouse-1", writtenEdge.getDstId());
    Assertions.assertEquals("SmartIMS.Product", writtenEdge.getEdgeType().getStartVertexType());
    Assertions.assertEquals("storedIn", writtenEdge.getEdgeType().getEdgeLabel());
    Assertions.assertEquals("SmartIMS.Warehouse", writtenEdge.getEdgeType().getEndVertexType());
  }

  private static void setField(Object target, Class<?> owner, String name, Object value)
      throws Exception {
    Field field = owner.getDeclaredField(name);
    field.setAccessible(true);
    field.set(target, value);
  }

  private static class RecordingGraphStoreClient extends BaseLPGGraphStoreClient {
    private boolean threeArgUpsertCalled;
    private boolean upsertAdjacentVertices;
    private String edgeTypeName;
    private List<EdgeRecord> edgeRecords = Collections.emptyList();

    @Override
    public LPGSchema querySchema() {
      return null;
    }

    @Override
    public List<String> queryAllVertexLabels() {
      return Collections.emptyList();
    }

    @Override
    public boolean createVertexType(CreateVertexTypeOperation operation) {
      return true;
    }

    @Override
    public boolean createEdgeType(CreateEdgeTypeOperation operation) {
      return true;
    }

    @Override
    public boolean alterVertexType(AlterVertexTypeOperation operation) {
      return true;
    }

    @Override
    public boolean alterEdgeType(AlterEdgeTypeOperation operation) {
      return true;
    }

    @Override
    public boolean dropVertexType(DropVertexTypeOperation operation) {
      return true;
    }

    @Override
    public boolean dropEdgeType(DropEdgeTypeOperation operation) {
      return true;
    }

    @Override
    public boolean batchTransactionalSchemaOperations(List<BaseLPGSchemaOperation> operations) {
      return true;
    }

    @Override
    public void upsertVertex(String vertexTypeName, List<VertexRecord> vertexRecords) {}

    @Override
    public void deleteVertex(String vertexTypeName, List<VertexRecord> vertexRecords) {}

    @Override
    public void upsertEdge(String edgeTypeName, List<EdgeRecord> edgeRecords) throws Exception {
      throw new UnsupportedOperationException("deprecated edge upsert path");
    }

    @Override
    public void upsertEdge(
        String edgeTypeName, List<EdgeRecord> edgeRecords, boolean upsertAdjacentVertices) {
      this.threeArgUpsertCalled = true;
      this.upsertAdjacentVertices = upsertAdjacentVertices;
      this.edgeTypeName = edgeTypeName;
      this.edgeRecords = edgeRecords;
    }

    @Override
    public void deleteEdge(String edgeTypeName, List<EdgeRecord> edgeRecords) {}

    @Override
    public BaseLPGRecordStruct queryRecord(BaseLPGRecordQuery query) {
      return null;
    }

    @Override
    public List<ComputeResultRow> runPageRank(PageRankCompete compete) {
      return Collections.emptyList();
    }

    @Override
    public void close() {}

    @Override
    public String getConnUrl() {
      return "test://graph-store";
    }
  }
}
