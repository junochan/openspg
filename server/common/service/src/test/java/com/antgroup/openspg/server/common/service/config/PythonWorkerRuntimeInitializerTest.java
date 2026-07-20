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
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class PythonWorkerRuntimeInitializerTest {

  @Test
  public void buildPropertiesMapsDefaultValueFields() {
    PythonWorkerProperties properties =
        PythonWorkerRuntimeInitializer.buildProperties(true, "0.0.0.0", 18887, 8, 600, 40, false);

    Assertions.assertTrue(properties.isEnabled());
    Assertions.assertEquals("0.0.0.0", properties.getHost());
    Assertions.assertEquals(18887, properties.getBasePort());
    Assertions.assertEquals(8, properties.getSize());
    Assertions.assertEquals(600, properties.getInvokeTimeoutSeconds());
    Assertions.assertEquals(40, properties.getStartTimeoutSeconds());
    Assertions.assertFalse(properties.isFallbackToPemja());
  }
}
