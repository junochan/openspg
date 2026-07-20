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

package com.antgroup.openspg.common.util.neo4j;

import java.util.Arrays;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class Neo4jIndexUtilsTest {

  @Test
  public void buildTextSearchFallbackQueryUsesPropertyContainsAndLabelConstraints() {
    String query =
        Neo4jIndexUtils.buildTextSearchFallbackQuery(
            "武汉市大数据管理局",
            Arrays.asList("PolicyDocument", "PolicyClause"),
            Arrays.asList("name", "content"),
            10,
            50);

    Assertions.assertTrue(query.startsWith("MATCH (node)"));
    Assertions.assertTrue(query.contains("WHERE (node:PolicyDocument|PolicyClause)"));
    Assertions.assertTrue(query.contains("any(key IN [\"name\", \"content\"] WHERE"));
    Assertions.assertTrue(query.contains("toString(node[key]) CONTAINS"));
    Assertions.assertTrue(
        query.contains("\\u6B66\\u6C49\\u5E02\\u5927\\u6570\\u636E\\u7BA1\\u7406\\u5C40"));
    Assertions.assertTrue(query.contains("RETURN node, 1.0 AS score"));
    Assertions.assertTrue(query.endsWith("SKIP 10 LIMIT 50"));
  }
}
