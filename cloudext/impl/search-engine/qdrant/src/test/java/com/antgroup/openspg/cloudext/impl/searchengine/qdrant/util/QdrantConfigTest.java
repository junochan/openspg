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
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class QdrantConfigTest {

  @Test
  void shouldParseQdrantUrlWithDefaults() {
    QdrantConfig config = QdrantConfig.parse("qdrant://localhost:6333");

    assertEquals("qdrant://localhost:6333", config.getConnUrl());
    assertEquals("http", config.getHttpScheme());
    assertEquals("localhost", config.getHost());
    assertEquals(6333, config.getPort());
    assertNull(config.getApiKey());
    assertEquals("openspg", config.getCollectionPrefix());
    assertNull(config.getNamespace());
    assertNull(config.getVectorDimension());
    assertEquals("Cosine", config.getDistance());
  }

  @Test
  void shouldParseQdrantUrlWithOptions() {
    QdrantConfig config =
        QdrantConfig.parse(
            "qdrant://qdrant:6333?scheme=https&collectionPrefix=kg&namespace=SmartIMS&apiKey=secret&vectorDimension=1536&distance=Dot");

    assertEquals(
        "qdrant://qdrant:6333?scheme=https&collectionPrefix=kg&namespace=SmartIMS&apiKey=secret&vectorDimension=1536&distance=Dot",
        config.getConnUrl());
    assertEquals("https", config.getHttpScheme());
    assertEquals("qdrant", config.getHost());
    assertEquals(6333, config.getPort());
    assertEquals("secret", config.getApiKey());
    assertEquals("kg", config.getCollectionPrefix());
    assertEquals("SmartIMS", config.getNamespace());
    assertEquals(Integer.valueOf(1536), config.getVectorDimension());
    assertEquals("Dot", config.getDistance());
  }
}
