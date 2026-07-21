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
package com.antgroup.openspg.common.util;

import com.alibaba.fastjson.JSONObject;
import com.antgroup.openspg.common.constants.BuilderConstant;
import com.antgroup.openspg.server.common.model.CommonConstants;
import com.antgroup.openspg.server.common.model.bulider.BuilderJob;
import com.antgroup.openspg.server.common.model.project.Project;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class CommonUtilsTest {

  @Test
  public void getKagBuilderConfigCanGloballyDisableAutoSchema() {
    JSONObject pipeline =
        CommonUtils.getKagBuilderConfig(project(), builderJob(true), "http://127.0.0.1:8887", false)
            .getJSONObject(BuilderConstant.KAG_BUILDER_PIPELINE);

    JSONObject extractor =
        pipeline.getJSONObject(BuilderConstant.CHAIN).getJSONObject(BuilderConstant.EXTRACTOR);

    Assertions.assertEquals(
        BuilderConstant.SCHEMA_CONSTRAINT_EXTRACTOR, extractor.getString(BuilderConstant.TYPE));
  }

  @Test
  public void getKagBuilderConfigKeepsTaskAutoSchemaWhenGlobalSwitchEnabled() {
    JSONObject pipeline =
        CommonUtils.getKagBuilderConfig(project(), builderJob(true), "http://127.0.0.1:8887", true)
            .getJSONObject(BuilderConstant.KAG_BUILDER_PIPELINE);

    JSONObject extractor =
        pipeline.getJSONObject(BuilderConstant.CHAIN).getJSONObject(BuilderConstant.EXTRACTOR);

    Assertions.assertEquals(BuilderConstant.SCHEMA_FREE, extractor.getString(BuilderConstant.TYPE));
  }

  private static Project project() {
    JSONObject prompt = new JSONObject();
    prompt.put(BuilderConstant.LANGUAGE, "zh");
    JSONObject projectConfig = new JSONObject();
    projectConfig.put(CommonConstants.PROMPT, prompt);
    projectConfig.put(CommonConstants.LLM, new JSONObject());
    projectConfig.put(CommonConstants.VECTORIZER, new JSONObject());
    return new Project(12L, "kb", "kb", "kb", 1L, projectConfig.toJSONString(), "");
  }

  private static BuilderJob builderJob(boolean autoSchema) {
    JSONObject dataSourceConfig = new JSONObject();
    dataSourceConfig.put(BuilderConstant.STRUCTURE, false);
    JSONObject extractConfig = new JSONObject();
    extractConfig.put(BuilderConstant.AUTO_SCHEMA, autoSchema);
    JSONObject extension = new JSONObject();
    extension.put(BuilderConstant.DATASOURCE_CONFIG, dataSourceConfig);
    extension.put(BuilderConstant.EXTRACT_CONFIG, extractConfig);
    extension.put(BuilderConstant.SPLIT_CONFIG, new JSONObject());

    BuilderJob job = new BuilderJob();
    job.setExtension(extension.toJSONString());
    job.setDataSourceType(BuilderConstant.TXT);
    job.setFileUrl("file:///tmp/test.txt");
    return job;
  }
}
