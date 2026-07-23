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

package com.antgroup.openspg.cloudext.impl.searchengine.qdrant.client;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.QdrantConstants;
import com.dtflys.forest.annotation.Headers;
import org.junit.jupiter.api.Test;

class QdrantClientAnnotationTest {

  @Test
  void shouldBindApiKeyHeaderOnCollectionClient() {
    Headers headers = QdrantCollectionClient.class.getAnnotation(Headers.class);

    assertArrayEquals(
        new String[] {"api-key: " + QdrantConstants.FOREST_API_KEY_VAR}, headers.value());
  }

  @Test
  void shouldBindApiKeyHeaderOnPointClient() {
    Headers headers = QdrantPointClient.class.getAnnotation(Headers.class);

    assertArrayEquals(
        new String[] {"api-key: " + QdrantConstants.FOREST_API_KEY_VAR}, headers.value());
  }
}
