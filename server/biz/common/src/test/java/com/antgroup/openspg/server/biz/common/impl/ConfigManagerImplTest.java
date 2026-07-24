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

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.antgroup.openspg.common.constants.SpgAppConstant;
import com.antgroup.openspg.server.common.model.config.Config;
import com.antgroup.openspg.server.common.service.config.ConfigRepository;
import com.antgroup.openspg.server.common.service.config.DefaultValue;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ConfigManagerImplTest {

  @Test
  void shouldFillKagEnvGraphStoreDefaultsFromCurrentServiceConfig() {
    ConfigManagerImpl manager = new ConfigManagerImpl();
    setField(manager, "configRepository", new StaticConfigRepository(kagEnvConfig()));
    DefaultValue defaultValue = new DefaultValue();
    setField(
        defaultValue,
        "graphStoreUrl",
        "tugraph://graph-host:9090?accessId=admin&accessKey=secret&graphName=default&timeout=30");
    setField(manager, "defaultValue", defaultValue);

    Config config = manager.query(SpgAppConstant.KAG_ENV, "1");

    Map<String, String> graphStoreDefaults = graphStoreDefaults((JSONObject) config.getConfig());
    assertEquals("tugraph://graph-host:9090", graphStoreDefaults.get("uri"));
    assertEquals("admin", graphStoreDefaults.get("user"));
    assertEquals("secret", graphStoreDefaults.get("password"));
    assertEquals("default", graphStoreDefaults.get("database"));
  }

  private static Config kagEnvConfig() {
    JSONObject config =
        JSON.parseObject(
            "{\"configTitle\":{\"graph_store\":{\"title\":["
                + "{\"ename\":\"database\",\"defaultValue\":\"neo4j\"},"
                + "{\"ename\":\"password\",\"defaultValue\":\"neo4j@openspg\"},"
                + "{\"ename\":\"uri\",\"defaultValue\":\"neo4j://release-openspg-neo4j:7687\"},"
                + "{\"ename\":\"user\",\"defaultValue\":\"neo4j\"}"
                + "]}}}");
    return new Config(
        3L, "KAG Environment Configuration", SpgAppConstant.KAG_ENV, config, "SYSTEM_CONFIG");
  }

  private static Map<String, String> graphStoreDefaults(JSONObject config) {
    JSONArray title =
        config
            .getJSONObject("configTitle")
            .getJSONObject(SpgAppConstant.GRAPH_STORE)
            .getJSONArray("title");
    Map<String, String> values = new HashMap<>();
    for (int i = 0; i < title.size(); i++) {
      JSONObject item = title.getJSONObject(i);
      values.put(item.getString("ename"), item.getString("defaultValue"));
    }
    return values;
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

  private static class StaticConfigRepository implements ConfigRepository {

    private final Config config;

    private StaticConfigRepository(Config config) {
      this.config = config;
    }

    @Override
    public Config query(String configId, String version) {
      return config;
    }

    @Override
    public Config getById(Long id) {
      return null;
    }

    @Override
    public Integer save(Config config) {
      return 0;
    }

    @Override
    public Integer update(Config config) {
      return 0;
    }
  }
}
