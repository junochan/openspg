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

package com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model;

import java.util.List;

public class QdrantFilter {

  private final List<QdrantFieldCondition> must;
  private final List<QdrantFieldCondition> should;
  private final List<QdrantFieldCondition> must_not;

  public QdrantFilter(
      List<QdrantFieldCondition> must,
      List<QdrantFieldCondition> should,
      List<QdrantFieldCondition> must_not) {
    this.must = must;
    this.should = should;
    this.must_not = must_not;
  }

  public List<QdrantFieldCondition> getMust() {
    return must;
  }

  public List<QdrantFieldCondition> getShould() {
    return should;
  }

  public List<QdrantFieldCondition> getMust_not() {
    return must_not;
  }
}
