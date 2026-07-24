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

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import lgraph.Lgraph;
import org.junit.jupiter.api.Test;

class ExtendedProcedureTest {

  @Test
  void extendedProcedureEscapesJsonForCypherStringLiteral() {
    String paramsJsonString =
        "{\"type\":\"Doc\",\"nodes\":[{\"properties\":{\"content\":\"\\\"财务\\\" supplier's note\"}}]}";

    String cypher =
        ExtendedProcedure.of(
                Lgraph.PluginRequest.PluginType.CPP, "upsertVertices", paramsJsonString)
            .getCypher();

    assertTrue(cypher.contains("\\\\\"财务\\\\\""), cypher);
    assertTrue(cypher.contains("supplier\\'s note"), cypher);
    assertFalse(cypher.contains("supplier's note"));
  }
}
