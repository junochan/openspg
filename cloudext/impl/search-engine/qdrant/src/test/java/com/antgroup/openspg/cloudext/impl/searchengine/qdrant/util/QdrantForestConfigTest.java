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
import static org.junit.jupiter.api.Assertions.assertNotSame;

import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.QdrantConstants;
import com.dtflys.forest.config.ForestConfiguration;
import org.junit.jupiter.api.Test;

class QdrantForestConfigTest {

  @Test
  void shouldKeepVariablesIsolatedPerConnectionUrl() {
    QdrantConfig first = QdrantConfig.parse("qdrant://first-host:6333?scheme=http&apiKey=one");
    QdrantConfig second = QdrantConfig.parse("qdrant://second-host:7333?scheme=https&apiKey=two");

    ForestConfiguration firstConfiguration = QdrantForestConfig.apply(first);
    ForestConfiguration secondConfiguration = QdrantForestConfig.apply(second);

    assertNotSame(firstConfiguration, secondConfiguration);
    assertEquals("http", firstConfiguration.getVariableValue(QdrantConstants.FOREST_SCHEME));
    assertEquals("first-host", firstConfiguration.getVariableValue(QdrantConstants.FOREST_HOST));
    assertEquals(6333, firstConfiguration.getVariableValue(QdrantConstants.FOREST_PORT));
    assertEquals("one", firstConfiguration.getVariableValue(QdrantConstants.FOREST_API_KEY));
    assertEquals("https", secondConfiguration.getVariableValue(QdrantConstants.FOREST_SCHEME));
    assertEquals("second-host", secondConfiguration.getVariableValue(QdrantConstants.FOREST_HOST));
    assertEquals(7333, secondConfiguration.getVariableValue(QdrantConstants.FOREST_PORT));
    assertEquals("two", secondConfiguration.getVariableValue(QdrantConstants.FOREST_API_KEY));
  }
}
