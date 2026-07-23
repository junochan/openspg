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

package com.antgroup.openspg.server.biz.common.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.alibaba.fastjson.JSONObject;
import com.antgroup.openspg.server.common.model.CommonConstants;
import com.antgroup.openspg.server.common.model.project.Project;
import com.antgroup.openspg.server.common.service.config.DefaultValue;
import java.lang.reflect.Field;
import org.junit.jupiter.api.Test;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

class ProjectManagerImplTest {

  @Test
  void shouldCompleteTuGraphConfigFromDefaultGraphStoreUrl() {
    ProjectManagerImpl manager = new ProjectManagerImpl();
    DefaultValue defaultValue = new DefaultValue();
    setField(
        defaultValue,
        "graphStoreUrl",
        "tugraph://default-host:9090?accessId=admin&accessKey=secret&graphName=default&timeout=30");
    setField(manager, "defaultValue", defaultValue);

    JSONObject config = new JSONObject();
    JSONObject graphStore = new JSONObject();
    graphStore.put("database", "smartims");
    config.put(CommonConstants.GRAPH_STORE, graphStore);

    manager.setGraphStore("smartims", config, false);

    JSONObject completedGraphStore = config.getJSONObject(CommonConstants.GRAPH_STORE);
    assertEquals("tugraph://default-host:9090", completedGraphStore.getString("uri"));
    assertEquals("admin", completedGraphStore.getString("accessId"));
    assertEquals("secret", completedGraphStore.getString("accessKey"));
    assertEquals("smartims", completedGraphStore.getString("graphName"));
    assertEquals("30", completedGraphStore.getString("timeout"));
  }

  @Test
  void shouldResolveTuGraphUrlForProjectDeleteFromStoredConfig() {
    ProjectManagerImpl manager = new ProjectManagerImpl();
    DefaultValue defaultValue = new DefaultValue();
    setField(
        defaultValue,
        "graphStoreUrl",
        "tugraph://default-host:9090?accessId=admin&accessKey=secret&graphName=default&timeout=30");
    setField(manager, "defaultValue", defaultValue);

    JSONObject config = new JSONObject();
    JSONObject graphStore = new JSONObject();
    graphStore.put("uri", "tugraph://default-host:9090");
    graphStore.put("accessId", "admin");
    graphStore.put("accessKey", "secret");
    graphStore.put("database", "smartims");
    config.put(CommonConstants.GRAPH_STORE, graphStore);
    Project project =
        new Project(1L, "Smart IMS", "desc", "SmartIMS", 1L, config.toJSONString(), "LOCAL");

    UriComponents uri =
        UriComponentsBuilder.fromUriString(manager.getProjectGraphStoreUrl(project)).build();

    assertEquals("tugraph", uri.getScheme());
    assertEquals("default-host", uri.getHost());
    assertEquals("admin", uri.getQueryParams().getFirst("accessId"));
    assertEquals("secret", uri.getQueryParams().getFirst("accessKey"));
    assertEquals("smartims", uri.getQueryParams().getFirst("graphName"));
  }

  @Test
  void shouldResolveOldNeo4jProjectToCurrentTuGraphStore() {
    ProjectManagerImpl manager = new ProjectManagerImpl();
    DefaultValue defaultValue = new DefaultValue();
    setField(
        defaultValue,
        "graphStoreUrl",
        "tugraph://default-host:9090?accessId=admin&accessKey=secret&graphName=default&timeout=30");
    setField(manager, "defaultValue", defaultValue);

    JSONObject config = new JSONObject();
    JSONObject graphStore = new JSONObject();
    graphStore.put("uri", "neo4j://release-openspg-neo4j:7687");
    graphStore.put("user", "neo4j");
    graphStore.put("password", "neo4j@openspg");
    graphStore.put("database", "smartims");
    config.put(CommonConstants.GRAPH_STORE, graphStore);
    Project project =
        new Project(1L, "Smart IMS", "desc", "SmartIMS", 1L, config.toJSONString(), "LOCAL");

    UriComponents uri =
        UriComponentsBuilder.fromUriString(manager.getProjectGraphStoreUrl(project)).build();

    assertEquals("tugraph", uri.getScheme());
    assertEquals("default-host", uri.getHost());
    assertEquals("admin", uri.getQueryParams().getFirst("accessId"));
    assertEquals("secret", uri.getQueryParams().getFirst("accessKey"));
    assertEquals("smartims", uri.getQueryParams().getFirst("graphName"));
  }

  private static void setField(Object target, String fieldName, Object value) {
    try {
      Field field = target.getClass().getDeclaredField(fieldName);
      field.setAccessible(true);
      field.set(target, value);
    } catch (ReflectiveOperationException e) {
      throw new RuntimeException(e);
    }
  }
}
