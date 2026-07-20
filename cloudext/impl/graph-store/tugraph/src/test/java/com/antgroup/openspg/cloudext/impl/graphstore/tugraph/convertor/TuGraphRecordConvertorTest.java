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

import com.antgroup.openspg.cloudext.impl.graphstore.tugraph.TuGraphConstants;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.record.EdgeRecord;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.record.LPGPropertyRecord;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.record.VertexRecord;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.EdgeType;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.EdgeTypeName;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.VertexType;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class TuGraphRecordConvertorTest {

  @Test
  void shouldConvertVerticesToBuiltInUpsertJsonRows() {
    List<Map<String, Object>> rows =
        TuGraphRecordConvertor.toBuiltInUpsertVertexRows(
            Arrays.asList(
                new VertexRecord(
                    "p1",
                    "Product",
                    Arrays.asList(
                        new LPGPropertyRecord("name", "shirt"),
                        new LPGPropertyRecord("stock", 12L)))));

    assertEquals(1, rows.size());
    assertEquals("p1", rows.get(0).get(VertexType.ID));
    assertEquals("shirt", rows.get(0).get("name"));
    assertEquals(12L, rows.get(0).get("stock"));
  }

  @Test
  void shouldConvertEdgesToCypherPropertyRows() {
    EdgeTypeName edgeType = new EdgeTypeName("Product", "storedIn", "Warehouse");
    List<Map<String, Object>> rows =
        TuGraphRecordConvertor.toBuiltInUpsertEdgeRows(
            Arrays.asList(
                new EdgeRecord(
                    "p1",
                    "w1",
                    edgeType,
                    Arrays.asList(new LPGPropertyRecord("quantity", 7L)),
                    2L)));

    assertEquals(1, rows.size());
    assertEquals("p1", rows.get(0).get(EdgeType.SRC_ID));
    assertEquals("w1", rows.get(0).get(EdgeType.DST_ID));
    assertEquals(2L, rows.get(0).get(EdgeType.VERSION));
    assertEquals(7L, rows.get(0).get("quantity"));
    assertEquals("p1|w1|2", rows.get(0).get(TuGraphConstants.TUGRAPH_EDGE_INTERNAL_ID));
  }
}
