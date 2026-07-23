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
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

public class GraphStoreUrlUtilsTest {

  @Test
  public void buildProjectGraphStoreUrlKeepsNeo4jCompatibility() {
    JSONObject graphStore = new JSONObject();
    graphStore.put("uri", "neo4j://neo4j-host:7687");
    graphStore.put("user", "neo4j");
    graphStore.put("password", "neo4j@openspg");
    graphStore.put("database", "smartims");

    String url =
        GraphStoreUrlUtils.buildProjectGraphStoreUrl(
            "neo4j://default-host:7687?user=default&password=default&database=neo4j",
            graphStore,
            "SmartIMS");

    UriComponents uri = UriComponentsBuilder.fromUriString(url).build();
    Assertions.assertEquals("neo4j", uri.getScheme());
    Assertions.assertEquals("neo4j-host", uri.getHost());
    Assertions.assertEquals(7687, uri.getPort());
    Assertions.assertEquals("neo4j", uri.getQueryParams().getFirst("user"));
    Assertions.assertEquals("neo4j@openspg", uri.getQueryParams().getFirst("password"));
    Assertions.assertEquals("smartims", uri.getQueryParams().getFirst("database"));
    Assertions.assertEquals("SmartIMS", uri.getQueryParams().getFirst("namespace"));
  }

  @Test
  public void buildProjectGraphStoreUrlPreservesTuGraphParams() {
    JSONObject graphStore = new JSONObject();
    graphStore.put("uri", "tugraph://tugraph-host:7070");
    graphStore.put("accessId", "admin");
    graphStore.put("accessKey", "secret");
    graphStore.put("graphName", "smartims");
    graphStore.put("timeout", "60");

    String url =
        GraphStoreUrlUtils.buildProjectGraphStoreUrl(
            "tugraph://default-host:7070?accessId=default&accessKey=default&graphName=default&timeout=30",
            graphStore,
            "SmartIMS");

    UriComponents uri = UriComponentsBuilder.fromUriString(url).build();
    Assertions.assertEquals("tugraph", uri.getScheme());
    Assertions.assertEquals("tugraph-host", uri.getHost());
    Assertions.assertEquals(7070, uri.getPort());
    Assertions.assertEquals("admin", uri.getQueryParams().getFirst("accessId"));
    Assertions.assertEquals("secret", uri.getQueryParams().getFirst("accessKey"));
    Assertions.assertEquals("smartims", uri.getQueryParams().getFirst("graphName"));
    Assertions.assertEquals("60", uri.getQueryParams().getFirst("timeout"));
    Assertions.assertEquals("SmartIMS", uri.getQueryParams().getFirst("namespace"));
    Assertions.assertNull(uri.getQueryParams().getFirst("user"));
    Assertions.assertNull(uri.getQueryParams().getFirst("password"));
  }

  @Test
  public void buildProjectGraphStoreUrlMapsLegacyFieldsForTuGraph() {
    JSONObject graphStore = new JSONObject();
    graphStore.put("uri", "tugraph://tugraph-host:7070");
    graphStore.put("user", "admin");
    graphStore.put("password", "secret");
    graphStore.put("database", "smartims");

    String url =
        GraphStoreUrlUtils.buildProjectGraphStoreUrl(
            "tugraph://default-host:7070", graphStore, "SmartIMS");

    UriComponents uri = UriComponentsBuilder.fromUriString(url).build();
    Assertions.assertEquals("admin", uri.getQueryParams().getFirst("accessId"));
    Assertions.assertEquals("secret", uri.getQueryParams().getFirst("accessKey"));
    Assertions.assertEquals("smartims", uri.getQueryParams().getFirst("graphName"));
    Assertions.assertEquals("30", uri.getQueryParams().getFirst("timeout"));
  }

  @Test
  public void buildProjectGraphStoreUrlUsesAutoDatabaseAsTuGraphGraphName() {
    JSONObject graphStore = new JSONObject();
    graphStore.put("database", "smartims");

    String url =
        GraphStoreUrlUtils.buildProjectGraphStoreUrl(
            "tugraph://default-host:9090?accessId=admin&accessKey=secret&graphName=default&timeout=30",
            graphStore,
            "SmartIMS");

    UriComponents uri = UriComponentsBuilder.fromUriString(url).build();
    Assertions.assertEquals("tugraph", uri.getScheme());
    Assertions.assertEquals("default-host", uri.getHost());
    Assertions.assertEquals(9090, uri.getPort());
    Assertions.assertEquals("admin", uri.getQueryParams().getFirst("accessId"));
    Assertions.assertEquals("secret", uri.getQueryParams().getFirst("accessKey"));
    Assertions.assertEquals("smartims", uri.getQueryParams().getFirst("graphName"));
    Assertions.assertEquals("SmartIMS", uri.getQueryParams().getFirst("namespace"));
  }

  @Test
  public void buildProjectGraphStoreUrlMergesDefaultTuGraphAuthForCustomUri() {
    JSONObject graphStore = new JSONObject();
    graphStore.put("uri", "tugraph://custom-host:9090");
    graphStore.put("database", "smartims");

    String url =
        GraphStoreUrlUtils.buildProjectGraphStoreUrl(
            "tugraph://default-host:9090?accessId=admin&accessKey=secret&graphName=default&timeout=30",
            graphStore,
            "SmartIMS");

    UriComponents uri = UriComponentsBuilder.fromUriString(url).build();
    Assertions.assertEquals("custom-host", uri.getHost());
    Assertions.assertEquals("admin", uri.getQueryParams().getFirst("accessId"));
    Assertions.assertEquals("secret", uri.getQueryParams().getFirst("accessKey"));
    Assertions.assertEquals("smartims", uri.getQueryParams().getFirst("graphName"));
    Assertions.assertEquals("30", uri.getQueryParams().getFirst("timeout"));
  }

  @Test
  public void buildProjectGraphStoreUrlUsesDefaultTuGraphWhenStoredProjectIsNeo4j() {
    JSONObject graphStore = new JSONObject();
    graphStore.put("uri", "neo4j://release-openspg-neo4j:7687");
    graphStore.put("user", "neo4j");
    graphStore.put("password", "neo4j@openspg");
    graphStore.put("database", "smartims");

    String url =
        GraphStoreUrlUtils.buildProjectGraphStoreUrl(
            "tugraph://default-host:9090?accessId=admin&accessKey=secret&graphName=default&timeout=30",
            graphStore,
            "SmartIMS");

    UriComponents uri = UriComponentsBuilder.fromUriString(url).build();
    Assertions.assertEquals("tugraph", uri.getScheme());
    Assertions.assertEquals("default-host", uri.getHost());
    Assertions.assertEquals(9090, uri.getPort());
    Assertions.assertEquals("admin", uri.getQueryParams().getFirst("accessId"));
    Assertions.assertEquals("secret", uri.getQueryParams().getFirst("accessKey"));
    Assertions.assertEquals("smartims", uri.getQueryParams().getFirst("graphName"));
    Assertions.assertEquals("SmartIMS", uri.getQueryParams().getFirst("namespace"));
    Assertions.assertNull(uri.getQueryParams().getFirst("user"));
    Assertions.assertNull(uri.getQueryParams().getFirst("password"));
  }

  @Test
  public void buildProjectSearchEngineUrlPreservesQdrantParams() {
    String url =
        GraphStoreUrlUtils.buildProjectSearchEngineUrl(
            "qdrant://qdrant-host:6333?scheme=http&collectionPrefix=openspg", "SmartIMS");

    UriComponents uri = UriComponentsBuilder.fromUriString(url).build();
    Assertions.assertEquals("qdrant", uri.getScheme());
    Assertions.assertEquals("qdrant-host", uri.getHost());
    Assertions.assertEquals(6333, uri.getPort());
    Assertions.assertEquals("http", uri.getQueryParams().getFirst("scheme"));
    Assertions.assertEquals("SmartIMS", uri.getQueryParams().getFirst("namespace"));
    Assertions.assertEquals("openspg", uri.getQueryParams().getFirst("collectionPrefix"));
  }

  @Test
  public void buildProjectSearchEngineUrlKeepsBlankDefaultUrl() {
    Assertions.assertEquals("", GraphStoreUrlUtils.buildProjectSearchEngineUrl("", "SmartIMS"));
    Assertions.assertNull(GraphStoreUrlUtils.buildProjectSearchEngineUrl(null, "SmartIMS"));
  }
}
