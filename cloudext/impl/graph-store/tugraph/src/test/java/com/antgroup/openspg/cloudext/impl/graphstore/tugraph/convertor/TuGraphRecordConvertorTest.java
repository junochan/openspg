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

package com.antgroup.openspg.cloudext.impl.graphstore.tugraph.convertor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.antgroup.openspg.cloudext.impl.graphstore.tugraph.TuGraphConstants;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.record.EdgeRecord;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.record.LPGPropertyRecord;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.record.VertexRecord;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.EdgeType;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.EdgeTypeName;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.VertexType;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class TuGraphRecordConvertorTest {

  @Test
  void shouldConvertVerticesToBuiltInUpsertJsonRows() {
    Map<String, Object> params =
        TuGraphRecordConvertor.toUpsertTuGraphVertices(
            "Product",
            Arrays.asList(
                new VertexRecord(
                    "p1",
                    "Product",
                    Arrays.asList(
                        new LPGPropertyRecord("name", "shirt"),
                        new LPGPropertyRecord("_name_vector", Arrays.asList(0.1D, 0.2D)),
                        new LPGPropertyRecord("stock", 12L)))));

    List<Map<String, Object>> rows =
        (List<Map<String, Object>>) params.get(TuGraphConstants.KEY_NODES);
    assertEquals(1, rows.size());
    assertEquals("Product", params.get(TuGraphConstants.KEY_TYPE));
    assertEquals("p1", rows.get(0).get(VertexType.ID));
    Map<String, Object> properties =
        (Map<String, Object>) rows.get(0).get(TuGraphConstants.KEY_PROPERTIES);
    assertEquals("shirt", properties.get("name"));
    assertEquals(12L, properties.get("stock"));
    assertFalse(properties.containsKey("_name_vector"));
  }

  @Test
  void shouldFilterUnsupportedVertexProperties() {
    Map<String, Object> params =
        TuGraphRecordConvertor.toUpsertTuGraphVertices(
            "Product",
            Arrays.asList(
                new VertexRecord(
                    "p1",
                    "Product",
                    Arrays.asList(
                        new LPGPropertyRecord("name", "shirt"),
                        new LPGPropertyRecord("category", "apparel"),
                        new LPGPropertyRecord("stock", 12L)))),
            new HashSet<>(Arrays.asList(VertexType.ID, "name", "stock")));

    List<Map<String, Object>> rows =
        (List<Map<String, Object>>) params.get(TuGraphConstants.KEY_NODES);
    Map<String, Object> properties =
        (Map<String, Object>) rows.get(0).get(TuGraphConstants.KEY_PROPERTIES);
    assertEquals("shirt", properties.get("name"));
    assertEquals(12L, properties.get("stock"));
    assertFalse(properties.containsKey("category"));
  }

  @Test
  void shouldConvertEdgesToCypherPropertyRows() {
    EdgeTypeName edgeType = new EdgeTypeName("Product", "storedIn", "Warehouse");
    Map<String, Object> params =
        TuGraphRecordConvertor.toUpsertTuGraphEdges(
            edgeType,
            Arrays.asList(
                new EdgeRecord(
                    "p1",
                    "w1",
                    edgeType,
                    Arrays.asList(
                        new LPGPropertyRecord("quantity", 7L),
                        new LPGPropertyRecord("_name_vector", Arrays.asList(0.1D, 0.2D))),
                    2L)));

    List<Map<String, Object>> rows =
        (List<Map<String, Object>>) params.get(TuGraphConstants.KEY_EDGES);
    assertEquals(1, rows.size());
    assertEquals("storedIn", params.get(TuGraphConstants.KEY_TYPE));
    assertEquals("p1", rows.get(0).get(EdgeType.SRC_ID));
    assertEquals("w1", rows.get(0).get(EdgeType.DST_ID));
    assertEquals(2L, rows.get(0).get(EdgeType.VERSION));
    Map<String, Object> properties =
        (Map<String, Object>) rows.get(0).get(TuGraphConstants.KEY_PROPERTIES);
    assertEquals(7L, properties.get("quantity"));
    assertEquals("p1", properties.get(EdgeType.SRC_ID));
    assertEquals("w1", properties.get(EdgeType.DST_ID));
    assertFalse(properties.containsKey("_name_vector"));
  }

  @Test
  void shouldFilterUnsupportedEdgeProperties() {
    EdgeTypeName edgeType = new EdgeTypeName("Product", "storedIn", "Warehouse");
    Map<String, Object> params =
        TuGraphRecordConvertor.toUpsertTuGraphEdges(
            edgeType,
            Arrays.asList(
                new EdgeRecord(
                    "p1",
                    "w1",
                    edgeType,
                    Arrays.asList(
                        new LPGPropertyRecord("quantity", 7L),
                        new LPGPropertyRecord("category", "overflow")),
                    2L)),
            new HashSet<>(
                Arrays.asList(EdgeType.SRC_ID, EdgeType.DST_ID, EdgeType.VERSION, "quantity")));

    List<Map<String, Object>> rows =
        (List<Map<String, Object>>) params.get(TuGraphConstants.KEY_EDGES);
    Map<String, Object> properties =
        (Map<String, Object>) rows.get(0).get(TuGraphConstants.KEY_PROPERTIES);
    assertEquals(7L, properties.get("quantity"));
    assertEquals("p1", properties.get(EdgeType.SRC_ID));
    assertEquals("w1", properties.get(EdgeType.DST_ID));
    assertFalse(properties.containsKey("category"));
  }
}
