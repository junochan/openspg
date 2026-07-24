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
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

@Slf4j
class PythonWorkerProcess {

  private static final String WORKER_RESOURCE = "/pemja-worker/worker.py";

  @Getter private final PythonWorkerClient client;
  private final Process process;
  private final int port;

  private PythonWorkerProcess(Process process, PythonWorkerClient client, int port) {
    this.process = process;
    this.client = client;
    this.port = port;
  }

  static PythonWorkerProcess start(
      PythonWorkerProperties properties, PemjaConfig config, int port) {
    try {
      Path workerScript = extractWorkerScript();
      String pythonExec = StringUtils.defaultIfBlank(config.getPythonExec(), "python3");
      List<String> command = new ArrayList<>();
      command.add(pythonExec);
      command.add(workerScript.toString());
      command.add("--host");
      command.add(properties.getHost());
      command.add("--port");
      command.add(String.valueOf(port));
      command.add("--parent-pid");
      command.add(String.valueOf(currentProcessId()));

      ProcessBuilder builder = new ProcessBuilder(command);
      builder.redirectErrorStream(true);
      addPythonPath(builder, config.getPythonPaths());
      Process process = builder.start();
      drainOutput(process, port);

      PythonWorkerClient client =
          new PythonWorkerClient(
              properties.getHost(), port, properties.normalizedInvokeTimeoutSeconds());
      waitUntilReady(process, client, properties.normalizedStartTimeoutSeconds(), port);
      return new PythonWorkerProcess(process, client, port);
    } catch (IOException e) {
      throw new PythonWorkerException("Failed to start Python worker on port " + port, e);
    }
  }

  void shutdown() {
    try {
      client.shutdown();
    } catch (RuntimeException e) {
      log.warn("Python worker shutdown endpoint failed on port {}", port, e);
    }
    process.destroy();
    try {
      if (!process.waitFor(5, TimeUnit.SECONDS)) {
        process.destroyForcibly();
      }
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      process.destroyForcibly();
    }
  }

  private static Path extractWorkerScript() throws IOException {
    try (InputStream input = PythonWorkerProcess.class.getResourceAsStream(WORKER_RESOURCE)) {
      if (input == null) {
        throw new PythonWorkerException("Python worker resource not found: " + WORKER_RESOURCE);
      }
      Path workerScript = Files.createTempFile("openspg-python-worker-", ".py");
      Files.copy(input, workerScript, StandardCopyOption.REPLACE_EXISTING);
      workerScript.toFile().deleteOnExit();
      return workerScript;
    }
  }

  private static void addPythonPath(ProcessBuilder builder, String pythonPaths) {
    if (StringUtils.isBlank(pythonPaths)) {
      return;
    }
    String normalized = pythonPaths.replace(";", File.pathSeparator);
    String existing = builder.environment().get("PYTHONPATH");
    builder
        .environment()
        .put(
            "PYTHONPATH",
            StringUtils.isBlank(existing)
                ? normalized
                : normalized + File.pathSeparator + existing);
  }

  private static long currentProcessId() {
    String runtimeName = java.lang.management.ManagementFactory.getRuntimeMXBean().getName();
    int separator = runtimeName.indexOf('@');
    if (separator > 0) {
      try {
        return Long.parseLong(runtimeName.substring(0, separator));
      } catch (NumberFormatException e) {
        log.warn("Failed to parse current JVM pid from {}", runtimeName, e);
      }
    }
    return -1L;
  }

  private static void waitUntilReady(
      Process process, PythonWorkerClient client, int startTimeoutSeconds, int port) {
    long deadline = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(startTimeoutSeconds);
    RuntimeException last = null;
    while (System.currentTimeMillis() < deadline) {
      if (!process.isAlive()) {
        throw new PythonWorkerException("Python worker exited while starting on port " + port);
      }
      try {
        client.health();
        return;
      } catch (RuntimeException e) {
        last = e;
      }
      try {
        TimeUnit.MILLISECONDS.sleep(200L);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        throw new PythonWorkerException(
            "Interrupted while starting Python worker on port " + port, e);
      }
    }
    throw new PythonWorkerException("Timed out starting Python worker on port " + port, last);
  }

  private static void drainOutput(Process process, int port) {
    Thread thread =
        new Thread(
            () -> {
              try (BufferedReader reader =
                  new BufferedReader(
                      new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                  log.info("python-worker-{} {}", port, line);
                }
              } catch (IOException e) {
                log.debug("Python worker output reader stopped on port {}", port, e);
              }
            },
            "python-worker-" + port + "-stdout");
    thread.setDaemon(true);
    thread.start();
  }
}
