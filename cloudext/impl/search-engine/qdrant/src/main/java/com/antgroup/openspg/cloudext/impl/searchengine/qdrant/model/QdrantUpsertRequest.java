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

public class QdrantUpsertRequest {

  private final List<PointStruct> points;

  public QdrantUpsertRequest(List<PointStruct> points) {
    this.points = points;
  }

  public List<PointStruct> getPoints() {
    return points;
  }

  public static class PointStruct {

    private final String id;
    private final Object vector;
    private final Object payload;

    public PointStruct(String id, Object vector, Object payload) {
      this.id = id;
      this.vector = vector;
      this.payload = payload;
    }

    public String getId() {
      return id;
    }

    public Object getVector() {
      return vector;
    }

    public Object getPayload() {
      return payload;
    }
  }
}
