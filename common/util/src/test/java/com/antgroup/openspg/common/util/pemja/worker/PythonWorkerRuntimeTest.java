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

package com.antgroup.openspg.common.util.pemja.worker;

import com.antgroup.openspg.common.util.pemja.PythonInvokeMethod;
import com.antgroup.openspg.common.util.pemja.model.PemjaConfig;
import java.util.Collections;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class PythonWorkerRuntimeTest {

  @AfterEach
  public void tearDown() {
    PythonWorkerRuntime.shutdown();
  }

  @Test
  public void disabledRuntimeDoesNotInvokeWorkers() {
    PythonWorkerProperties properties = new PythonWorkerProperties();
    properties.setEnabled(false);
    RecordingInvoker invoker = new RecordingInvoker("unused");

    PythonWorkerRuntime.configure(properties, invoker);

    Assertions.assertFalse(PythonWorkerRuntime.isEnabled());
    Assertions.assertThrows(
        PythonWorkerException.class, () -> PythonWorkerRuntime.invoke(config(), "input"));
    Assertions.assertEquals(0, invoker.invocations);
  }

  @Test
  public void enabledRuntimeDelegatesToConfiguredWorkerInvoker() {
    PythonWorkerProperties properties = new PythonWorkerProperties();
    properties.setEnabled(true);
    properties.setFallbackToPemja(false);
    RecordingInvoker invoker = new RecordingInvoker("worker-result");

    PythonWorkerRuntime.configure(properties, invoker);
    Object result = PythonWorkerRuntime.invoke(config(), "doc-1", "{\"task\":\"builder\"}");

    Assertions.assertTrue(PythonWorkerRuntime.isEnabled());
    Assertions.assertFalse(PythonWorkerRuntime.isFallbackToPemja());
    Assertions.assertEquals("worker-result", result);
    Assertions.assertEquals(1, invoker.invocations);
    Assertions.assertEquals("doc-1", invoker.lastInput[0]);
    Assertions.assertEquals("SPGServerBridge", invoker.lastConfig.getClassName());
  }

  @Test
  public void shutdownClosesActiveInvoker() {
    PythonWorkerProperties properties = new PythonWorkerProperties();
    properties.setEnabled(true);
    RecordingInvoker invoker = new RecordingInvoker("worker-result");

    PythonWorkerRuntime.configure(properties, invoker);
    PythonWorkerRuntime.shutdown();

    Assertions.assertTrue(invoker.closed);
    Assertions.assertFalse(PythonWorkerRuntime.isEnabled());
  }

  @Test
  public void nullPropertiesDisableRuntime() {
    PythonWorkerRuntime.configure(null);

    Assertions.assertFalse(PythonWorkerRuntime.isEnabled());
  }

  private static PemjaConfig config() {
    return new PemjaConfig(
        "/usr/bin/python3",
        "",
        "kag.",
        "http://127.0.0.1:8887",
        2L,
        PythonInvokeMethod.BRIDGE_COMPONENT,
        Collections.emptyMap());
  }

  private static class RecordingInvoker implements WorkerInvoker {
    private final Object result;
    private int invocations;
    private boolean closed;
    private PemjaConfig lastConfig;
    private Object[] lastInput;

    private RecordingInvoker(Object result) {
      this.result = result;
    }

    @Override
    public Object invoke(PemjaConfig config, Object... input) {
      invocations++;
      lastConfig = config;
      lastInput = input;
      return result;
    }

    @Override
    public void shutdown() {
      closed = true;
    }
  }
}
