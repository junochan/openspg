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
import com.antgroup.openspg.common.util.pemja.model.PemjaConfig;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

public class PythonWorkerClient {

  private final String host;
  private final int port;
  private final int timeoutMillis;

  public PythonWorkerClient(String host, int port, int timeoutSeconds) {
    this.host = host;
    this.port = port;
    this.timeoutMillis = Math.max(timeoutSeconds, 1) * 1000;
  }

  public Object invoke(PemjaConfig config, Object... input) {
    JSONObject request = new JSONObject();
    request.put("requestId", UUID.randomUUID().toString());
    request.put("pythonExec", config.getPythonExec());
    request.put("pythonPaths", config.getPythonPaths());
    request.put("pythonEnv", config.getPythonEnv());
    request.put("hostAddr", config.getHostAddr());
    request.put(
        "projectId", config.getProjectId() == null ? null : String.valueOf(config.getProjectId()));
    request.put("modulePath", config.getModulePath());
    request.put("className", config.getClassName());
    request.put("method", config.getMethod());
    request.put("params", config.getParams());
    request.put("paramsPrefix", config.getParamsPrefix());
    request.put("args", input);
    return postInvoke(request);
  }

  public void health() {
    JSONObject response = getJson("/health");
    if (!response.getBooleanValue("success")) {
      throw new PythonWorkerException("Python worker health check failed: " + response);
    }
  }

  public void shutdown() {
    getJson("/shutdown");
  }

  private Object postInvoke(JSONObject request) {
    HttpURLConnection connection = null;
    try {
      URL url = new URL(String.format("http://%s:%s/invoke", host, port));
      connection = (HttpURLConnection) url.openConnection();
      connection.setConnectTimeout(timeoutMillis);
      connection.setReadTimeout(timeoutMillis);
      connection.setRequestMethod("POST");
      connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
      connection.setDoOutput(true);

      byte[] payload = JSON.toJSONString(request).getBytes(StandardCharsets.UTF_8);
      try (OutputStream output = connection.getOutputStream()) {
        output.write(payload);
      }

      int status = connection.getResponseCode();
      String body =
          read(
              status >= 200 && status < 300
                  ? connection.getInputStream()
                  : connection.getErrorStream());
      if (status < 200 || status >= 300) {
        throw new PythonWorkerException("Python worker HTTP " + status + ": " + body);
      }
      return parseResponse(body);
    } catch (IOException e) {
      throw new PythonWorkerException("Python worker invoke failed: " + e.getMessage(), e);
    } finally {
      if (connection != null) {
        connection.disconnect();
      }
    }
  }

  private JSONObject getJson(String path) {
    HttpURLConnection connection = null;
    try {
      URL url = new URL(String.format("http://%s:%s%s", host, port, path));
      connection = (HttpURLConnection) url.openConnection();
      connection.setConnectTimeout(timeoutMillis);
      connection.setReadTimeout(timeoutMillis);
      connection.setRequestMethod("GET");
      int status = connection.getResponseCode();
      String body =
          read(
              status >= 200 && status < 300
                  ? connection.getInputStream()
                  : connection.getErrorStream());
      if (status < 200 || status >= 300) {
        throw new PythonWorkerException("Python worker HTTP " + status + ": " + body);
      }
      return JSON.parseObject(body);
    } catch (IOException e) {
      throw new PythonWorkerException("Python worker request failed: " + e.getMessage(), e);
    } finally {
      if (connection != null) {
        connection.disconnect();
      }
    }
  }

  private Object parseResponse(String body) {
    JSONObject response = JSON.parseObject(body);
    if (!response.getBooleanValue("success")) {
      throw new PythonWorkerException(
          String.format(
              "Python worker error %s: %s%n%s%nstdout:%n%s",
              response.getString("errorType"),
              response.getString("message"),
              response.getString("traceback"),
              response.getString("stdout")));
    }
    return response.get("result");
  }

  private static String read(InputStream input) throws IOException {
    if (input == null) {
      return "";
    }
    ByteArrayOutputStream output = new ByteArrayOutputStream();
    byte[] buffer = new byte[4096];
    int read;
    while ((read = input.read(buffer)) >= 0) {
      output.write(buffer, 0, read);
    }
    return new String(output.toByteArray(), StandardCharsets.UTF_8);
  }
}
