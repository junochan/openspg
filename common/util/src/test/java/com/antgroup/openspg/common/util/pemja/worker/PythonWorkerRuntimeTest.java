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

import com.antgroup.openspg.common.util.pemja.PemjaUtils;
import com.antgroup.openspg.common.util.pemja.PythonInvokeMethod;
import com.antgroup.openspg.common.util.pemja.model.PemjaConfig;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.concurrent.TimeUnit;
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
  public void pemjaInvokeAsyncUsesConfiguredWorkerInvoker() {
    PythonWorkerProperties properties = new PythonWorkerProperties();
    properties.setEnabled(true);
    properties.setFallbackToPemja(false);
    RecordingInvoker invoker = new RecordingInvoker(null);

    PythonWorkerRuntime.configure(properties, invoker);
    PemjaUtils.invokeAsync(config(), "doc-1", "{\"task\":\"reasoner\"}");

    Assertions.assertEquals(1, invoker.invocations);
    Assertions.assertEquals("doc-1", invoker.lastInput[0]);
    Assertions.assertEquals("SPGServerBridge", invoker.lastConfig.getClassName());
  }

  @Test
  public void pemjaInvokeAsyncPropagatesWorkerFailureWhenFallbackDisabled() {
    PythonWorkerProperties properties = new PythonWorkerProperties();
    properties.setEnabled(true);
    properties.setFallbackToPemja(false);
    RuntimeException failure = new PythonWorkerException("worker failed");
    RecordingInvoker invoker = new RecordingInvoker(failure);

    PythonWorkerRuntime.configure(properties, invoker);

    RuntimeException thrown =
        Assertions.assertThrows(
            RuntimeException.class,
            () -> PemjaUtils.invokeAsync(config(), "doc-1", "{\"task\":\"reasoner\"}"));
    Assertions.assertSame(failure, thrown);
    Assertions.assertEquals(1, invoker.invocations);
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

  @Test
  public void workerProcessExitsWhenParentProcessEnds() throws Exception {
    int port = freePort();
    Path tempDir = Files.createTempDirectory("python-worker-orphan-test");
    Path workerScript = tempDir.resolve("worker.py");
    copyWorkerScript(workerScript);
    Path parentScript = tempDir.resolve("parent.py");
    Path parentLog = tempDir.resolve("parent.log");
    Files.write(parentScript, orphanParentScript(workerScript, port));

    Process process =
        new ProcessBuilder("python3", parentScript.toString())
            .redirectErrorStream(true)
            .redirectOutput(parentLog.toFile())
            .start();
    Assertions.assertTrue(
        process.waitFor(5, TimeUnit.SECONDS), "parent process did not exit\n" + readAll(parentLog));
    Assertions.assertEquals(0, process.exitValue(), readAll(parentLog));

    waitForPortToClose(port, 10, TimeUnit.SECONDS);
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

  private static int freePort() throws IOException {
    try (ServerSocket socket = new ServerSocket(0)) {
      socket.setReuseAddress(true);
      return socket.getLocalPort();
    }
  }

  private static void copyWorkerScript(Path destination) throws IOException {
    try (InputStream input =
        PythonWorkerRuntimeTest.class.getResourceAsStream("/pemja-worker/worker.py")) {
      Assertions.assertNotNull(input, "worker.py resource missing");
      Files.copy(input, destination);
    }
  }

  private static byte[] orphanParentScript(Path workerScript, int port) {
    String script =
        "import os, subprocess, sys, time, urllib.request\n"
            + "worker = subprocess.Popen([sys.executable, r'"
            + workerScript.toString().replace("\\", "\\\\")
            + "', '--port', str("
            + port
            + "), '--parent-pid', str(os.getpid())], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)\n"
            + "for _ in range(100):\n"
            + "    try:\n"
            + "        with urllib.request.urlopen('http://127.0.0.1:"
            + port
            + "/health', timeout=0.2) as response:\n"
            + "            if response.status == 200:\n"
            + "                break\n"
            + "    except Exception:\n"
            + "        time.sleep(0.1)\n"
            + "else:\n"
            + "    raise SystemExit(2)\n";
    return script.getBytes(StandardCharsets.UTF_8);
  }

  private static String readAll(Path path) throws IOException {
    StringBuilder output = new StringBuilder();
    try (BufferedReader reader =
        new BufferedReader(
            new InputStreamReader(Files.newInputStream(path), StandardCharsets.UTF_8))) {
      String line;
      while ((line = reader.readLine()) != null) {
        output.append(line).append('\n');
      }
    }
    return output.toString();
  }

  private static void waitForPortToClose(int port, long timeout, TimeUnit unit) throws Exception {
    long deadline = System.nanoTime() + unit.toNanos(timeout);
    while (System.nanoTime() < deadline) {
      try (Socket socket = new Socket("127.0.0.1", port)) {
        // Port still open.
      } catch (IOException e) {
        return;
      }
      Thread.sleep(100L);
    }
    Assertions.fail("worker port " + port + " stayed open after parent exit");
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
      if (result instanceof RuntimeException) {
        throw (RuntimeException) result;
      }
      return result;
    }

    @Override
    public void shutdown() {
      closed = true;
    }
  }
}
