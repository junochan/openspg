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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.QdrantConstants;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model.QdrantUpsertRequest;
import com.dtflys.forest.annotation.Headers;
import com.dtflys.forest.annotation.Post;
import com.dtflys.forest.annotation.Put;
import java.lang.reflect.Method;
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

  @Test
  void shouldUseQdrantUpsertEndpointVerb() throws Exception {
    Method upsert =
        QdrantPointClient.class.getMethod("upsert", String.class, QdrantUpsertRequest.class);

    Put put = upsert.getAnnotation(Put.class);

    assertNotNull(put);
    assertEquals("/collections/{collectionName}/points?wait=true", put.value());
    assertFalse(upsert.isAnnotationPresent(Post.class));
  }
}
