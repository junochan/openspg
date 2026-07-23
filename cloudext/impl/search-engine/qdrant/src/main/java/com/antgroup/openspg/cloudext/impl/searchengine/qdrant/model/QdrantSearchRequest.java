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

public class QdrantSearchRequest {

  private final Object vector;
  private final QdrantFilter filter;
  private final int limit;
  private final boolean with_payload;

  public QdrantSearchRequest(Object vector, QdrantFilter filter, int limit, boolean with_payload) {
    this.vector = vector;
    this.filter = filter;
    this.limit = limit;
    this.with_payload = with_payload;
  }

  public Object getVector() {
    return vector;
  }

  public QdrantFilter getFilter() {
    return filter;
  }

  public int getLimit() {
    return limit;
  }

  public boolean isWith_payload() {
    return with_payload;
  }
}
