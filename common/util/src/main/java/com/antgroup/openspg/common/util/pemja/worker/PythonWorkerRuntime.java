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

import com.antgroup.openspg.common.util.pemja.model.PemjaConfig;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public final class PythonWorkerRuntime {

  private static volatile PythonWorkerProperties properties = new PythonWorkerProperties();
  private static volatile WorkerInvoker invoker;

  private PythonWorkerRuntime() {}

  public static synchronized void configure(PythonWorkerProperties newProperties) {
    PythonWorkerProperties effective =
        newProperties == null ? new PythonWorkerProperties() : newProperties;
    configure(effective, effective.isEnabled() ? new PythonWorkerPool(effective) : null);
  }

  static synchronized void configure(
      PythonWorkerProperties newProperties, WorkerInvoker newInvoker) {
    shutdown();
    properties = newProperties == null ? new PythonWorkerProperties() : newProperties;
    if (properties.isEnabled()) {
      invoker = newInvoker;
      log.info(
          "Python worker runtime enabled host:{} basePort:{} size:{} fallbackToPemja:{}",
          properties.getHost(),
          properties.getBasePort(),
          properties.normalizedSize(),
          properties.isFallbackToPemja());
    } else {
      invoker = null;
      log.info("Python worker runtime disabled");
    }
  }

  public static boolean isEnabled() {
    return properties.isEnabled() && invoker != null;
  }

  public static boolean isFallbackToPemja() {
    return properties.isFallbackToPemja();
  }

  public static Object invoke(PemjaConfig config, Object... input) {
    WorkerInvoker current = invoker;
    if (!isEnabled() || current == null) {
      throw new PythonWorkerException("Python worker runtime is not enabled");
    }
    return current.invoke(config, input);
  }

  public static synchronized void shutdown() {
    WorkerInvoker current = invoker;
    invoker = null;
    if (current != null) {
      current.shutdown();
    }
  }
}
