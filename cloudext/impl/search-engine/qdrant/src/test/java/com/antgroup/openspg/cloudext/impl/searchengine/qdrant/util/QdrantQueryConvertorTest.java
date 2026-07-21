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
 * or implied. See the License for the specific language governing permissions and limitations under
 * the License.
 */

package com.antgroup.openspg.cloudext.impl.searchengine.qdrant.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model.QdrantFieldCondition;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model.QdrantFilter;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.request.query.BaseQuery;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.request.query.MatchQuery;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.request.query.OperatorType;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.request.query.QueryGroup;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.request.query.TermQuery;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class QdrantQueryConvertorTest {

  @Test
  void shouldConvertMatchQueryToMustCondition() {
    QdrantFilter filter = QdrantQueryConvertor.toFilter(new MatchQuery("name", "Alice"));

    assertEquals(1, filter.getMust().size());
    QdrantFieldCondition condition = filter.getMust().get(0);
    assertEquals("name", condition.getKey());
    assertEquals("Alice", condition.getMatch().getValue());
    assertTrue(filter.getShould().isEmpty());
    assertTrue(filter.getMust_not().isEmpty());
  }

  @Test
  void shouldConvertTermQueryToMustCondition() {
    QdrantFilter filter = QdrantQueryConvertor.toFilter(new TermQuery("status", "active"));

    assertEquals(1, filter.getMust().size());
    QdrantFieldCondition condition = filter.getMust().get(0);
    assertEquals("status", condition.getKey());
    assertEquals("active", condition.getMatch().getValue());
    assertTrue(filter.getShould().isEmpty());
    assertTrue(filter.getMust_not().isEmpty());
  }

  @Test
  void shouldConvertOrQueryGroupToShouldConditions() {
    QueryGroup group =
        new QueryGroup(
            Arrays.asList(new MatchQuery("name", "Alice"), new MatchQuery("city", "Hangzhou")),
            OperatorType.OR);

    QdrantFilter filter = QdrantQueryConvertor.toFilter(group);

    assertEquals(2, filter.getShould().size());
    assertTrue(filter.getMust().isEmpty());
    assertEquals("name", filter.getShould().get(0).getKey());
    assertEquals("Alice", filter.getShould().get(0).getMatch().getValue());
    assertEquals("city", filter.getShould().get(1).getKey());
    assertEquals("Hangzhou", filter.getShould().get(1).getMatch().getValue());
  }

  @Test
  void shouldReturnEmptyFilterForNullQuery() {
    QdrantFilter filter = QdrantQueryConvertor.toFilter(null);

    assertTrue(filter.getMust().isEmpty());
    assertTrue(filter.getShould().isEmpty());
    assertTrue(filter.getMust_not().isEmpty());
  }

  @Test
  void shouldConvertAndQueryGroupToMustConditions() {
    QueryGroup group =
        new QueryGroup(
            Arrays.asList(new MatchQuery("name", "Alice"), new MatchQuery("city", "Hangzhou")),
            OperatorType.AND);

    QdrantFilter filter = QdrantQueryConvertor.toFilter(group);

    assertEquals(2, filter.getMust().size());
    assertTrue(filter.getShould().isEmpty());
    assertTrue(filter.getMust_not().isEmpty());
  }

  @Test
  void shouldConvertQueryGroupContainingTermQueryAndMatchQuery() {
    QueryGroup group =
        new QueryGroup(
            Arrays.asList(new TermQuery("status", "active"), new MatchQuery("city", "Hangzhou")),
            OperatorType.AND);

    QdrantFilter filter = QdrantQueryConvertor.toFilter(group);

    assertEquals(2, filter.getMust().size());
    assertEquals("status", filter.getMust().get(0).getKey());
    assertEquals("active", filter.getMust().get(0).getMatch().getValue());
    assertEquals("city", filter.getMust().get(1).getKey());
    assertEquals("Hangzhou", filter.getMust().get(1).getMatch().getValue());
    assertTrue(filter.getShould().isEmpty());
    assertTrue(filter.getMust_not().isEmpty());
  }

  @Test
  void shouldConvertNotQueryGroupToMustNotConditions() {
    QueryGroup group =
        new QueryGroup(
            Arrays.asList(new MatchQuery("name", "Alice"), new MatchQuery("city", "Hangzhou")),
            OperatorType.NOT);

    QdrantFilter filter = QdrantQueryConvertor.toFilter(group);

    assertEquals(2, filter.getMust_not().size());
    assertTrue(filter.getMust().isEmpty());
    assertTrue(filter.getShould().isEmpty());
  }

  @Test
  void shouldRejectNestedQueryGroups() {
    QueryGroup nestedGroup =
        new QueryGroup(Arrays.asList(new MatchQuery("city", "Hangzhou")), OperatorType.AND);
    QueryGroup group = new QueryGroup(Arrays.asList(nestedGroup), OperatorType.OR);

    assertThrows(IllegalArgumentException.class, () -> QdrantQueryConvertor.toFilter(group));
  }

  @Test
  void shouldRejectUnsupportedQueries() {
    BaseQuery unsupportedQuery = new BaseQuery() {};

    assertThrows(
        IllegalArgumentException.class, () -> QdrantQueryConvertor.toFilter(unsupportedQuery));
  }
}
