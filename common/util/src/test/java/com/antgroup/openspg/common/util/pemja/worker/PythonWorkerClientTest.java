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

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.antgroup.openspg.common.util.pemja.PythonInvokeMethod;
import com.antgroup.openspg.common.util.pemja.model.PemjaConfig;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class PythonWorkerClientTest {

  private HttpServer server;
  private JSONObject lastRequest;

  @BeforeEach
  public void startServer() throws Exception {
    server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/invoke", this::handleInvoke);
    server.start();
  }

  @AfterEach
  public void stopServer() {
    if (server != null) {
      server.stop(0);
    }
  }

  @Test
  public void invokePostsPemjaConfigAndReturnsWorkerResult() {
    PythonWorkerClient client =
        new PythonWorkerClient("127.0.0.1", server.getAddress().getPort(), 3);
    PemjaConfig config =
        new PemjaConfig(
            "/usr/bin/python3",
            "/tmp/site-packages",
            "kag.",
            "http://127.0.0.1:8887",
            2L,
            PythonInvokeMethod.BRIDGE_COMPONENT,
            Collections.singletonMap("alpha", "beta"));

    Object result = client.invoke(config, "EXTRACTOR_ABC", "{\"type\":\"schema_free\"}");

    Assertions.assertEquals("ok", result);
    Assertions.assertEquals("2", lastRequest.getString("projectId"));
    Assertions.assertEquals("http://127.0.0.1:8887", lastRequest.getString("hostAddr"));
    Assertions.assertEquals("kag.", lastRequest.getString("pythonEnv"));
    Assertions.assertEquals("kag.bridge.spg_server_bridge", lastRequest.getString("modulePath"));
    Assertions.assertEquals("SPGServerBridge", lastRequest.getString("className"));
    Assertions.assertEquals("run_component", lastRequest.getString("method"));
    Assertions.assertEquals("beta", lastRequest.getJSONObject("params").getString("alpha"));
    Assertions.assertEquals("EXTRACTOR_ABC", lastRequest.getJSONArray("args").getString(0));
  }

  @Test
  public void invokeTurnsWorkerErrorsIntoJavaExceptions() {
    PythonWorkerClient client =
        new PythonWorkerClient("127.0.0.1", server.getAddress().getPort(), 3);
    PemjaConfig config =
        new PemjaConfig(
            "/usr/bin/python3",
            "",
            "kag.",
            "http://127.0.0.1:8887",
            2L,
            PythonInvokeMethod.BRIDGE_COMPONENT,
            Collections.emptyMap());

    try {
      client.invoke(config, "RAISE");
      Assertions.fail("expected PythonWorkerException");
    } catch (PythonWorkerException e) {
      Assertions.assertTrue(e.getMessage().contains("ValueError"));
      Assertions.assertTrue(e.getMessage().contains("bad input"));
      Assertions.assertTrue(e.getMessage().contains("traceback text"));
    }
  }

  private void handleInvoke(HttpExchange exchange) throws IOException {
    String request = read(exchange.getRequestBody());
    lastRequest = JSON.parseObject(request);
    String response;
    int status = 200;
    if ("RAISE".equals(lastRequest.getJSONArray("args").getString(0))) {
      response =
          "{\"success\":false,\"errorType\":\"ValueError\",\"message\":\"bad input\","
              + "\"traceback\":\"traceback text\"}";
    } else {
      response = "{\"success\":true,\"result\":\"ok\"}";
    }
    byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
    exchange.getResponseHeaders().add("Content-Type", "application/json");
    exchange.sendResponseHeaders(status, bytes.length);
    try (OutputStream output = exchange.getResponseBody()) {
      output.write(bytes);
    }
  }

  private static String read(InputStream input) throws IOException {
    ByteArrayOutputStream output = new ByteArrayOutputStream();
    byte[] buffer = new byte[1024];
    int read;
    while ((read = input.read(buffer)) >= 0) {
      output.write(buffer, 0, read);
    }
    return new String(output.toByteArray(), StandardCharsets.UTF_8);
  }
}
