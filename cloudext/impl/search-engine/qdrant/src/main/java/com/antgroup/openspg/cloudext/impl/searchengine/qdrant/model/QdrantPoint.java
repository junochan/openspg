/*
 * Copyright 2023 OpenSPG Authors
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the
 * License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either
 * express or implied. See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model;

import java.util.Map;

public class QdrantPoint {

  private final String id;
  private final Map<String, Object> payload;
  private final Map<String, float[]> vectors;

  public QdrantPoint(String id, Map<String, Object> payload, Map<String, float[]> vectors) {
    this.id = id;
    this.payload = payload;
    this.vectors = vectors;
  }

  public String getId() {
    return id;
  }

  public Map<String, Object> getPayload() {
    return payload;
  }

  public Map<String, float[]> getVectors() {
    return vectors;
  }
}
