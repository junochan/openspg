/*
 * Copyright 2023 OpenSPG Authors
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the
 * License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
 * either express or implied.
 */

package com.antgroup.openspg.cloudext.impl.graphstore.tugraph.util;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.junit.jupiter.api.Test;

class TuGraphPluginSourceTest {

  @Test
  void upsertVertexPluginShouldNormalizeQuotedJsonRequest() throws IOException {
    assertNormalizedRequest(
        "src/main/resources/plugins/upsert_vertices.cpp",
        "src/test/resources/plugins/upsert_vertices.cpp");
  }

  @Test
  void upsertEdgePluginShouldNormalizeQuotedJsonRequest() throws IOException {
    assertNormalizedRequest(
        "src/main/resources/plugins/upsert_edges.cpp",
        "src/test/resources/plugins/upsert_edges.cpp");
  }

  private void assertNormalizedRequest(String mainResourcePath, String testResourcePath)
      throws IOException {
    assertSourceNormalized(mainResourcePath);
    assertSourceNormalized(testResourcePath);
  }

  private void assertSourceNormalized(String relativePath) throws IOException {
    String source = new String(Files.readAllBytes(Paths.get(relativePath)), StandardCharsets.UTF_8);
    assertTrue(source.contains("static json parseRequest(const string& request)"));
    assertTrue(source.contains("parseRequest(request)"));
    assertTrue(source.contains("parsed.is_string()"));
    assertTrue(source.contains("request.front() == '" + '"' + "'"));
    assertTrue(source.contains("request.back() == '" + '"' + "'"));
  }
}
