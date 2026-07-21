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

import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model.QdrantFieldCondition;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model.QdrantFilter;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model.QdrantMatch;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.request.query.BaseQuery;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.request.query.MatchQuery;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.request.query.OperatorType;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.request.query.QueryGroup;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class QdrantQueryConvertor {

  private QdrantQueryConvertor() {}

  public static QdrantFilter toFilter(BaseQuery query) {
    if (query == null) {
      return emptyFilter();
    }
    if (query instanceof MatchQuery) {
      return new QdrantFilter(
          Collections.singletonList(toCondition((MatchQuery) query)),
          Collections.<QdrantFieldCondition>emptyList(),
          Collections.<QdrantFieldCondition>emptyList());
    }
    if (query instanceof QueryGroup) {
      return toFilter((QueryGroup) query);
    }
    throw new IllegalArgumentException("Unsupported query type: " + query.getClass().getName());
  }

  private static QdrantFilter toFilter(QueryGroup queryGroup) {
    List<QdrantFieldCondition> conditions = toConditions(queryGroup);
    OperatorType operator = queryGroup.getOperator();
    if (operator == OperatorType.AND) {
      return new QdrantFilter(
          conditions,
          Collections.<QdrantFieldCondition>emptyList(),
          Collections.<QdrantFieldCondition>emptyList());
    }
    if (operator == OperatorType.OR) {
      return new QdrantFilter(
          Collections.<QdrantFieldCondition>emptyList(),
          conditions,
          Collections.<QdrantFieldCondition>emptyList());
    }
    if (operator == OperatorType.NOT) {
      return new QdrantFilter(
          Collections.<QdrantFieldCondition>emptyList(),
          Collections.<QdrantFieldCondition>emptyList(),
          conditions);
    }
    throw new IllegalArgumentException("Unsupported query group operator: " + operator);
  }

  private static List<QdrantFieldCondition> toConditions(QueryGroup queryGroup) {
    if (queryGroup.getQueries() == null || queryGroup.getQueries().isEmpty()) {
      return Collections.emptyList();
    }

    List<QdrantFieldCondition> conditions = new ArrayList<>(queryGroup.getQueries().size());
    for (BaseQuery query : queryGroup.getQueries()) {
      if (!(query instanceof MatchQuery)) {
        String type = query == null ? "null" : query.getClass().getName();
        throw new IllegalArgumentException("Unsupported nested query type: " + type);
      }
      conditions.add(toCondition((MatchQuery) query));
    }
    return conditions;
  }

  private static QdrantFieldCondition toCondition(MatchQuery query) {
    return new QdrantFieldCondition(query.getName(), QdrantMatch.value(query.getValue()));
  }

  private static QdrantFilter emptyFilter() {
    return new QdrantFilter(
        Collections.<QdrantFieldCondition>emptyList(),
        Collections.<QdrantFieldCondition>emptyList(),
        Collections.<QdrantFieldCondition>emptyList());
  }
}
