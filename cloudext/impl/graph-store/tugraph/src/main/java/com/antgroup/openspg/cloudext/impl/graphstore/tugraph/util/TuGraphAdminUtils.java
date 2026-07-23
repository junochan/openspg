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

package com.antgroup.openspg.cloudext.impl.graphstore.tugraph.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.antgroup.openspg.cloudext.impl.graphstore.tugraph.TuGraphConstants;
import com.antgroup.openspg.common.util.StringUtils;
import com.antgroup.tugraph.TuGraphDbRpcClient;
import java.util.regex.Pattern;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

public final class TuGraphAdminUtils {

  private static final String DEFAULT_GRAPH = "default";
  private static final String LIST_GRAPHS_CYPHER = "CALL dbms.graph.listGraphs();";
  private static final String ACCESS_ID = "accessId";
  private static final String ACCESS_KEY = "accessKey";
  private static final String TIMEOUT = "timeout";
  private static final double DEFAULT_TIMEOUT = 30D;
  private static final int DEFAULT_MAX_SIZE_GB = 4096;
  private static final Pattern GRAPH_NAME_PATTERN = Pattern.compile("[A-Za-z][A-Za-z0-9_]*");

  private TuGraphAdminUtils() {}

  public static void createGraphIfAbsent(String connUrl) {
    UriComponents uriComponents = UriComponentsBuilder.fromUriString(connUrl).build();
    String graphName = uriComponents.getQueryParams().getFirst(TuGraphConstants.GRAPH_NAME);
    if (StringUtils.isBlank(graphName)) {
      return;
    }
    validateGraphName(graphName);

    TuGraphDbRpcClient client = null;
    try {
      client =
          new TuGraphDbRpcClient(
              getHost(uriComponents), getAccessId(uriComponents), getAccessKey(uriComponents));
      double timeout = getTimeout(uriComponents);
      String listGraphsResult = client.callCypher(LIST_GRAPHS_CYPHER, DEFAULT_GRAPH, timeout);
      if (!hasGraph(listGraphsResult, graphName)) {
        client.callCypherToLeader(buildCreateGraphCypher(graphName), DEFAULT_GRAPH, timeout);
      }
    } catch (Exception e) {
      throw new RuntimeException("create TuGraph graph failed, graphName=" + graphName, e);
    } finally {
      closeQuietly(client);
    }
  }

  public static void dropGraphIfPresent(String connUrl) {
    UriComponents uriComponents = UriComponentsBuilder.fromUriString(connUrl).build();
    String graphName = uriComponents.getQueryParams().getFirst(TuGraphConstants.GRAPH_NAME);
    if (StringUtils.isBlank(graphName) || DEFAULT_GRAPH.equalsIgnoreCase(graphName)) {
      return;
    }
    validateGraphName(graphName);

    TuGraphDbRpcClient client = null;
    try {
      client =
          new TuGraphDbRpcClient(
              getHost(uriComponents), getAccessId(uriComponents), getAccessKey(uriComponents));
      double timeout = getTimeout(uriComponents);
      String listGraphsResult = client.callCypher(LIST_GRAPHS_CYPHER, DEFAULT_GRAPH, timeout);
      if (hasGraph(listGraphsResult, graphName)) {
        client.callCypherToLeader(buildDropGraphCypher(graphName), DEFAULT_GRAPH, timeout);
      }
    } catch (Exception e) {
      throw new RuntimeException("drop TuGraph graph failed, graphName=" + graphName, e);
    } finally {
      closeQuietly(client);
    }
  }

  static String buildCreateGraphCypher(String graphName) {
    validateGraphName(graphName);
    return String.format(
        "CALL dbms.graph.createGraph('%s', '', %s);", graphName, DEFAULT_MAX_SIZE_GB);
  }

  static String buildDropGraphCypher(String graphName) {
    validateGraphName(graphName);
    return String.format("CALL dbms.graph.deleteGraph('%s');", graphName);
  }

  static boolean hasGraph(String listGraphsResult, String graphName) {
    if (StringUtils.isBlank(listGraphsResult) || StringUtils.isBlank(graphName)) {
      return false;
    }
    JSONArray rows = JSON.parseArray(listGraphsResult);
    for (Object row : rows) {
      if (row instanceof JSONObject
          && graphName.equals(((JSONObject) row).getString("graph_name"))) {
        return true;
      }
      if (row instanceof JSONArray
          && !((JSONArray) row).isEmpty()
          && graphName.equals(String.valueOf(((JSONArray) row).get(0)))) {
        return true;
      }
    }
    return false;
  }

  private static String getHost(UriComponents uriComponents) {
    return String.format("%s:%s", uriComponents.getHost(), uriComponents.getPort());
  }

  private static String getAccessId(UriComponents uriComponents) {
    return uriComponents.getQueryParams().getFirst(ACCESS_ID);
  }

  private static String getAccessKey(UriComponents uriComponents) {
    return uriComponents.getQueryParams().getFirst(ACCESS_KEY);
  }

  private static double getTimeout(UriComponents uriComponents) {
    String timeout = uriComponents.getQueryParams().getFirst(TIMEOUT);
    return StringUtils.isBlank(timeout) ? DEFAULT_TIMEOUT : Double.parseDouble(timeout);
  }

  private static void validateGraphName(String graphName) {
    if (!GRAPH_NAME_PATTERN.matcher(graphName).matches()) {
      throw new IllegalArgumentException("illegal TuGraph graphName=" + graphName);
    }
  }

  private static void closeQuietly(TuGraphDbRpcClient client) {
    if (client == null) {
      return;
    }
    try {
      client.logout();
    } catch (Exception ignored) {
      // ignore logout failure
    }
  }
}
