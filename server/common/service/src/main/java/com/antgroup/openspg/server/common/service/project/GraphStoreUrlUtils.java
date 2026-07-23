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
 * or implied.
 */

package com.antgroup.openspg.server.common.service.project;

import com.alibaba.fastjson.JSONObject;
import com.antgroup.openspg.cloudext.impl.graphstore.neo4j.Neo4jConstants;
import com.antgroup.openspg.common.util.StringUtils;
import java.util.Collections;
import java.util.Map;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

public final class GraphStoreUrlUtils {

  private static final String NEO4J_SCHEME = "neo4j";
  private static final String TUGRAPH_SCHEME = "tugraph";
  private static final String URI = "uri";
  private static final String NAMESPACE = "namespace";
  private static final String ACCESS_ID = "accessId";
  private static final String ACCESS_KEY = "accessKey";
  private static final String GRAPH_NAME = "graphName";
  private static final String TIMEOUT = "timeout";

  private GraphStoreUrlUtils() {}

  public static String buildProjectGraphStoreUrl(
      String defaultUrl, JSONObject graphStore, String namespace) {
    String baseUrl = defaultUrl;
    boolean explicitTuGraphGraphName = false;
    boolean switchingProvider = false;
    if (graphStore != null && StringUtils.isNotBlank(graphStore.getString(URI))) {
      String graphStoreUrl = graphStore.getString(URI);
      switchingProvider = isSwitchingBetweenEmbeddedGraphStores(defaultUrl, graphStoreUrl);
      if (!switchingProvider) {
        baseUrl = graphStoreUrl;
        explicitTuGraphGraphName = hasQueryParam(baseUrl, GRAPH_NAME);
      }
    }

    MultiValueMap<String, String> queryParams = getQueryParams(defaultUrl);
    if (!StringUtils.equals(defaultUrl, baseUrl)) {
      queryParams.putAll(getQueryParams(baseUrl));
    }
    if (graphStore != null) {
      for (Map.Entry<String, Object> entry : graphStore.entrySet()) {
        String key = entry.getKey();
        Object value = entry.getValue();
        if (URI.equals(key) || value == null) {
          continue;
        }
        if (switchingProvider && isProviderCredential(key)) {
          continue;
        }
        if (GRAPH_NAME.equals(key) && StringUtils.isNotBlank(String.valueOf(value))) {
          explicitTuGraphGraphName = true;
        }
        queryParams.put(key, Collections.singletonList(String.valueOf(value)));
      }
    }
    fillTuGraphCompatibleParams(baseUrl, queryParams, namespace, explicitTuGraphGraphName);
    putIfNotBlank(queryParams, NAMESPACE, namespace);
    return rebuildUrl(baseUrl, queryParams);
  }

  public static String buildProjectSearchEngineUrl(String defaultUrl, String namespace) {
    if (StringUtils.isBlank(defaultUrl)) {
      return defaultUrl;
    }
    MultiValueMap<String, String> queryParams = getQueryParams(defaultUrl);
    UriComponents uriComponents = UriComponentsBuilder.fromUriString(defaultUrl).build();
    if (NEO4J_SCHEME.equalsIgnoreCase(uriComponents.getScheme())
        && StringUtils.isNotBlank(namespace)) {
      queryParams.put(Neo4jConstants.DATABASE, Collections.singletonList(namespace.toLowerCase()));
    }
    putIfNotBlank(queryParams, NAMESPACE, namespace);
    return rebuildUrl(defaultUrl, queryParams);
  }

  private static MultiValueMap<String, String> getQueryParams(String url) {
    MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<>();
    UriComponents uriComponents = UriComponentsBuilder.fromUriString(url).build();
    queryParams.putAll(uriComponents.getQueryParams());
    return queryParams;
  }

  private static boolean hasQueryParam(String url, String key) {
    UriComponents uriComponents = UriComponentsBuilder.fromUriString(url).build();
    return StringUtils.isNotBlank(uriComponents.getQueryParams().getFirst(key));
  }

  private static boolean isSwitchingBetweenEmbeddedGraphStores(
      String defaultUrl, String storedUrl) {
    if (StringUtils.isBlank(defaultUrl) || StringUtils.isBlank(storedUrl)) {
      return false;
    }
    String defaultScheme = UriComponentsBuilder.fromUriString(defaultUrl).build().getScheme();
    String storedScheme = UriComponentsBuilder.fromUriString(storedUrl).build().getScheme();
    return isEmbeddedGraphStore(defaultScheme)
        && isEmbeddedGraphStore(storedScheme)
        && !StringUtils.equalsIgnoreCase(defaultScheme, storedScheme);
  }

  private static boolean isEmbeddedGraphStore(String scheme) {
    return NEO4J_SCHEME.equalsIgnoreCase(scheme) || TUGRAPH_SCHEME.equalsIgnoreCase(scheme);
  }

  private static boolean isProviderCredential(String key) {
    return Neo4jConstants.USER.equals(key)
        || Neo4jConstants.PASSWORD.equals(key)
        || ACCESS_ID.equals(key)
        || ACCESS_KEY.equals(key)
        || GRAPH_NAME.equals(key)
        || TIMEOUT.equals(key);
  }

  private static void fillTuGraphCompatibleParams(
      String url,
      MultiValueMap<String, String> queryParams,
      String namespace,
      boolean explicitGraphName) {
    UriComponents uriComponents = UriComponentsBuilder.fromUriString(url).build();
    if (!TUGRAPH_SCHEME.equalsIgnoreCase(uriComponents.getScheme())) {
      return;
    }
    copyFirstPresent(queryParams, Neo4jConstants.USER, ACCESS_ID);
    copyFirstPresent(queryParams, Neo4jConstants.PASSWORD, ACCESS_KEY);
    if (!explicitGraphName) {
      String graphName = queryParams.getFirst(Neo4jConstants.DATABASE);
      if (StringUtils.isBlank(graphName) && StringUtils.isNotBlank(namespace)) {
        graphName = namespace.toLowerCase();
      }
      putIfNotBlank(queryParams, GRAPH_NAME, graphName);
    }
    if (StringUtils.isBlank(queryParams.getFirst(TIMEOUT))) {
      queryParams.put(TIMEOUT, Collections.singletonList("30"));
    }
  }

  private static void copyFirstPresent(
      MultiValueMap<String, String> queryParams, String fromKey, String toKey) {
    if (StringUtils.isBlank(queryParams.getFirst(toKey))
        && StringUtils.isNotBlank(queryParams.getFirst(fromKey))) {
      queryParams.put(toKey, Collections.singletonList(queryParams.getFirst(fromKey)));
    }
  }

  private static void putIfNotBlank(
      MultiValueMap<String, String> queryParams, String key, String value) {
    if (StringUtils.isNotBlank(value)) {
      queryParams.put(key, Collections.singletonList(value));
    }
  }

  private static String rebuildUrl(String url, MultiValueMap<String, String> queryParams) {
    UriComponents uriComponents = UriComponentsBuilder.fromUriString(url).build();
    UriComponentsBuilder builder =
        UriComponentsBuilder.newInstance()
            .scheme(uriComponents.getScheme())
            .host(uriComponents.getHost());
    if (uriComponents.getPort() >= 0) {
      builder.port(uriComponents.getPort());
    }
    if (StringUtils.isNotBlank(uriComponents.getPath())) {
      builder.path(uriComponents.getPath());
    }
    return builder.queryParams(queryParams).build(false).toUriString();
  }
}
