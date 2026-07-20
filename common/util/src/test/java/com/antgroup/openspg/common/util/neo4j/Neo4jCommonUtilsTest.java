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

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class Neo4jCommonUtilsTest {

  @Test
  public void makeLuceneQueryCapsWhitespaceSeparatedTermsBelowClauseLimit() {
    StringBuilder query = new StringBuilder();
    for (int i = 0; i < 1100; i++) {
      if (i > 0) {
        query.append(' ');
      }
      query.append("Token").append(i);
    }

    String luceneQuery = Neo4jCommonUtils.makeLuceneQuery(query.toString());

    Assertions.assertEquals(1000, luceneQuery.split("\\s+").length);
    Assertions.assertTrue(luceneQuery.startsWith("token0 token1"));
    Assertions.assertFalse(luceneQuery.contains("token1000"));
  }

  @Test
  public void makeLuceneQueryCapsLongUnbrokenTextBelowClauseLimit() {
    StringBuilder query = new StringBuilder();
    for (int i = 0; i < 1100; i++) {
      query.append('检');
    }

    String luceneQuery = Neo4jCommonUtils.makeLuceneQuery(query.toString());

    Assertions.assertEquals(1000, luceneQuery.length());
  }

  @Test
  public void makeLuceneQueryStillEscapesLuceneSpecialCharacters() {
    String luceneQuery = Neo4jCommonUtils.makeLuceneQuery("A+B && C:D");

    Assertions.assertEquals("a\\+b \\&\\& c\\:d", luceneQuery);
  }
}
