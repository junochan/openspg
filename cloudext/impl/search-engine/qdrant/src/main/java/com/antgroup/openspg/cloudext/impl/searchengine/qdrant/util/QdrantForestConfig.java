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

import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.QdrantConstants;
import com.dtflys.forest.config.ForestConfiguration;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public final class QdrantForestConfig {

  private QdrantForestConfig() {}

  public static ForestConfiguration apply(QdrantConfig config) {
    ForestConfiguration configuration = ForestConfiguration.configuration(configurationId(config));
    configuration.setVariableValue(QdrantConstants.FOREST_SCHEME, config.getHttpScheme());
    configuration.setVariableValue(QdrantConstants.FOREST_HOST, config.getHost());
    configuration.setVariableValue(QdrantConstants.FOREST_PORT, config.getPort());
    configuration.setVariableValue(QdrantConstants.FOREST_API_KEY, config.getApiKey());
    configuration.setReadTimeout(30, TimeUnit.SECONDS);
    configuration.setLogEnabled(false);
    configuration.setBackendName("httpclient");
    return configuration;
  }

  private static String configurationId(QdrantConfig config) {
    return "qdrant-"
        + UUID.nameUUIDFromBytes(config.getConnUrl().getBytes(StandardCharsets.UTF_8)).toString();
  }
}
