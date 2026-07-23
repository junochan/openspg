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

package com.antgroup.openspg.cloudext.impl.graphstore.tugraph.procedure;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.LPGProperty;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.VertexType;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.operation.AlterVertexTypeOperation;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.operation.CreateVertexTypeOperation;
import com.antgroup.openspg.core.schema.model.type.BasicTypeEnum;
import org.junit.jupiter.api.Test;

class TuGraphSchemaProcedureTest {

  @Test
  void createLabelQuotesFieldTypesForTuGraph45() {
    CreateVertexTypeOperation operation = new CreateVertexTypeOperation("TestGraph.Chunk");
    operation.addProperty(new LPGProperty(VertexType.ID, BasicTypeEnum.TEXT, false));
    operation.addProperty(new LPGProperty("content", BasicTypeEnum.TEXT));
    operation.addProperty(new LPGProperty("rank", BasicTypeEnum.DOUBLE));

    assertEquals(
        "CALL db.createLabel('vertex', 'TestGraph.Chunk', 'id', ['id','string',false],"
            + " ['content','string',true], ['rank','double',true]);",
        CreateLabelProcedure.of(operation).getCypher());
  }

  @Test
  void alterLabelAddFieldsQuotesFieldTypesForTuGraph45() {
    AlterVertexTypeOperation operation = new AlterVertexTypeOperation("TestGraph.Chunk");
    operation.addProperty(new LPGProperty("tokens", BasicTypeEnum.LONG));

    assertEquals(
        "CALL db.alterLabelAddFields('vertex', 'TestGraph.Chunk', ['tokens','int64',null,true])",
        AlterLabelAddFieldsProcedure.of(operation).getCypher());
  }
}
