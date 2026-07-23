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

package com.antgroup.openspg.cloudext.impl.graphstore.tugraph.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TuGraphAdminUtilsTest {

  @Test
  void shouldBuildCreateGraphCypher() {
    assertEquals(
        "CALL dbms.graph.createGraph('smartims', '', 4096);",
        TuGraphAdminUtils.buildCreateGraphCypher("smartims"));
  }

  @Test
  void shouldBuildDropGraphCypher() {
    assertEquals(
        "CALL dbms.graph.deleteGraph('smartims');",
        TuGraphAdminUtils.buildDropGraphCypher("smartims"));
  }

  @Test
  void shouldReadGraphNamesFromListGraphsResult() {
    String listGraphsResult =
        "[{\"graph_name\":\"default\",\"configuration\":\"{}\"},"
            + "{\"graph_name\":\"smartims\",\"configuration\":\"{}\"}]";

    assertTrue(TuGraphAdminUtils.hasGraph(listGraphsResult, "smartims"));
    assertFalse(TuGraphAdminUtils.hasGraph(listGraphsResult, "missing"));
  }
}
