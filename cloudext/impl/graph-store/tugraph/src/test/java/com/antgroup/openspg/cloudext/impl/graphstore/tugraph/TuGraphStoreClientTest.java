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

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.EdgeTypeName;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.operation.CreateEdgeTypeOperation;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.operation.CreateIndexOperation;
import com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.operation.SchemaAtomicOperationEnum;
import com.antgroup.openspg.core.schema.model.type.BasicTypeEnum;
import org.junit.jupiter.api.Test;

class TuGraphStoreClientTest {

  @Test
  void preProcessCreatesGlobalUniqueEdgeInternalIdIndexOnly() {
    CreateEdgeTypeOperation operation =
        new CreateEdgeTypeOperation(new EdgeTypeName("Chunk", "similar", "Chunk"));

    TuGraphStoreClient.preProcess(operation);

    CreateIndexOperation indexOperation =
        operation.getAtomicOperations().stream()
            .filter(
                operationRecord ->
                    SchemaAtomicOperationEnum.CREATE_INDEX.equals(
                        operationRecord.getOperationTypeEnum()))
            .map(operationRecord -> (CreateIndexOperation) operationRecord)
            .findFirst()
            .orElseThrow(AssertionError::new);

    assertEquals(TuGraphConstants.TUGRAPH_EDGE_INTERNAL_ID, indexOperation.getPropertyName());
    assertEquals(Boolean.TRUE, indexOperation.getIsUnique());
    assertEquals(Boolean.FALSE, indexOperation.getIsGlobal());
    assertEquals(
        BasicTypeEnum.TEXT,
        operation.getAtomicOperations().stream()
            .filter(
                operationRecord ->
                    SchemaAtomicOperationEnum.ADD_PROPERTY.equals(
                        operationRecord.getOperationTypeEnum()))
            .map(
                operationRecord ->
                    ((com.antgroup.openspg.cloudext.interfaces.graphstore.model.lpg.schema.operation
                                .AddPropertyOperation)
                            operationRecord)
                        .getProperty())
            .filter(
                property -> TuGraphConstants.TUGRAPH_EDGE_INTERNAL_ID.equals(property.getName()))
            .findFirst()
            .orElseThrow(AssertionError::new)
            .getType());
  }
}
