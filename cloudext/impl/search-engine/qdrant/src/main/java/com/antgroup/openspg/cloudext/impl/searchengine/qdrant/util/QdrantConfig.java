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
import org.springframework.util.StringUtils;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

public class QdrantConfig {

  private static final int DEFAULT_PORT = 6333;

  private final String connUrl;
  private final String httpScheme;
  private final String host;
  private final int port;
  private final String apiKey;
  private final String collectionPrefix;
  private final String namespace;
  private final Integer vectorDimension;
  private final String distance;

  private QdrantConfig(
      String connUrl,
      String httpScheme,
      String host,
      int port,
      String apiKey,
      String collectionPrefix,
      String namespace,
      Integer vectorDimension,
      String distance) {
    this.connUrl = connUrl;
    this.httpScheme = httpScheme;
    this.host = host;
    this.port = port;
    this.apiKey = apiKey;
    this.collectionPrefix = collectionPrefix;
    this.namespace = namespace;
    this.vectorDimension = vectorDimension;
    this.distance = distance;
  }

  public static QdrantConfig parse(String connUrl) {
    UriComponents uriComponents = UriComponentsBuilder.fromUriString(connUrl).build();

    return new QdrantConfig(
        connUrl,
        firstNonBlank(
            uriComponents.getQueryParams().getFirst(QdrantConstants.HTTP_SCHEME),
            QdrantConstants.DEFAULT_HTTP_SCHEME),
        uriComponents.getHost(),
        uriComponents.getPort() < 0 ? DEFAULT_PORT : uriComponents.getPort(),
        uriComponents.getQueryParams().getFirst(QdrantConstants.API_KEY),
        firstNonBlank(
            uriComponents.getQueryParams().getFirst(QdrantConstants.COLLECTION_PREFIX),
            QdrantConstants.DEFAULT_COLLECTION_PREFIX),
        uriComponents.getQueryParams().getFirst(QdrantConstants.NAMESPACE),
        parseInteger(uriComponents.getQueryParams().getFirst(QdrantConstants.VECTOR_DIMENSION)),
        firstNonBlank(
            uriComponents.getQueryParams().getFirst(QdrantConstants.DISTANCE),
            QdrantConstants.DEFAULT_DISTANCE));
  }

  public String getConnUrl() {
    return connUrl;
  }

  public String getHttpScheme() {
    return httpScheme;
  }

  public String getHost() {
    return host;
  }

  public int getPort() {
    return port;
  }

  public String getApiKey() {
    return apiKey;
  }

  public String getCollectionPrefix() {
    return collectionPrefix;
  }

  public String getNamespace() {
    return namespace;
  }

  public Integer getVectorDimension() {
    return vectorDimension;
  }

  public String getDistance() {
    return distance;
  }

  private static String firstNonBlank(String value, String defaultValue) {
    return StringUtils.hasText(value) ? value : defaultValue;
  }

  private static Integer parseInteger(String value) {
    return StringUtils.hasText(value) ? Integer.valueOf(value) : null;
  }
}
