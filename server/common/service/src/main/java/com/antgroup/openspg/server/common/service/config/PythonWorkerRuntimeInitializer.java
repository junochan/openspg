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

package com.antgroup.openspg.server.common.service.config;

import com.antgroup.openspg.common.util.pemja.worker.PythonWorkerProperties;
import com.antgroup.openspg.common.util.pemja.worker.PythonWorkerRuntime;
import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PythonWorkerRuntimeInitializer {

  @Autowired private DefaultValue defaultValue;

  @PostConstruct
  public void init() {
    PythonWorkerRuntime.configure(
        buildProperties(
            defaultValue.getPythonWorkerEnabled(),
            defaultValue.getPythonWorkerHost(),
            defaultValue.getPythonWorkerBasePort(),
            defaultValue.getPythonWorkerSize(),
            defaultValue.getPythonWorkerInvokeTimeoutSeconds(),
            defaultValue.getPythonWorkerStartTimeoutSeconds(),
            defaultValue.getPythonWorkerFallbackToPemja()));
  }

  @PreDestroy
  public void destroy() {
    PythonWorkerRuntime.shutdown();
  }

  static PythonWorkerProperties buildProperties(
      Boolean enabled,
      String host,
      Integer basePort,
      Integer size,
      Integer invokeTimeoutSeconds,
      Integer startTimeoutSeconds,
      Boolean fallbackToPemja) {
    PythonWorkerProperties properties = new PythonWorkerProperties();
    properties.setEnabled(Boolean.TRUE.equals(enabled));
    properties.setHost(host);
    properties.setBasePort(basePort);
    properties.setSize(size);
    properties.setInvokeTimeoutSeconds(invokeTimeoutSeconds);
    properties.setStartTimeoutSeconds(startTimeoutSeconds);
    properties.setFallbackToPemja(!Boolean.FALSE.equals(fallbackToPemja));
    return properties;
  }
}
