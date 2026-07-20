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

package com.antgroup.openspg.server.api.http.server.openapi;

import com.antgroup.openspg.server.api.facade.dto.service.request.KBRetrievalRequest;
import com.antgroup.openspg.server.api.facade.dto.service.response.KBRetrievalResponse;
import com.antgroup.openspg.server.api.http.server.BaseController;
import com.antgroup.openspg.server.api.http.server.HttpBizCallback;
import com.antgroup.openspg.server.api.http.server.HttpBizTemplate;
import com.antgroup.openspg.server.biz.common.util.AssertUtils;
import com.antgroup.openspg.server.biz.service.KBRetrievalManager;
import com.antgroup.openspg.server.common.model.exception.IllegalParamsException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

@Controller
@RequestMapping("/api/kb/retrieve")
public class KBRetrievalController extends BaseController {

  private static final List<String> SUPPORTED_MODES =
      Collections.unmodifiableList(Arrays.asList("text", "vector", "graph"));
  private static final List<String> SUPPORTED_REQUEST_MODES =
      Collections.unmodifiableList(
          Arrays.asList("text", "vector", "graph", "hybrid", "structured"));

  @Autowired private KBRetrievalManager kbRetrievalManager;

  @RequestMapping(method = RequestMethod.POST, value = "/text")
  public ResponseEntity<Object> text(@RequestBody KBRetrievalRequest request) {
    return retrieve("text", request);
  }

  @RequestMapping(method = RequestMethod.POST, value = "/vector")
  public ResponseEntity<Object> vector(@RequestBody KBRetrievalRequest request) {
    return retrieve("vector", request);
  }

  @RequestMapping(method = RequestMethod.POST, value = "/graph")
  public ResponseEntity<Object> graph(@RequestBody KBRetrievalRequest request) {
    return retrieve("graph", request);
  }

  @RequestMapping(method = RequestMethod.POST, value = "/hybrid")
  public ResponseEntity<Object> hybrid(@RequestBody KBRetrievalRequest request) {
    return retrieve("hybrid", request);
  }

  @RequestMapping(method = RequestMethod.POST, value = "/structured")
  public ResponseEntity<Object> structured(@RequestBody KBRetrievalRequest request) {
    return retrieve("structured", request);
  }

  @RequestMapping(method = RequestMethod.GET, value = "/result/{resultId}")
  public ResponseEntity<Object> result(@PathVariable("resultId") String resultId) {
    return HttpBizTemplate.execute(
        new HttpBizCallback<KBRetrievalResponse>() {
          @Override
          public void check() {
            AssertUtils.assertParamStringIsNotBlank("resultId", resultId);
          }

          @Override
          public KBRetrievalResponse action() {
            return kbRetrievalManager.getResult(resultId);
          }
        });
  }

  private ResponseEntity<Object> retrieve(String mode, KBRetrievalRequest request) {
    return HttpBizTemplate.execute(
        new HttpBizCallback<KBRetrievalResponse>() {
          @Override
          public void check() {
            validateRequest(mode, request);
          }

          @Override
          public KBRetrievalResponse action() {
            return kbRetrievalManager.retrieve(mode, request);
          }
        });
  }

  private void validateRequest(String mode, KBRetrievalRequest request) {
    AssertUtils.assertParamObjectIsNotNull("request body", request);
    AssertUtils.assertParamIsTrue(
        "projectIds or kbIds",
        hasValidProjectIds(request.getProjectIds())
            || hasValidProjectIds(request.getKbIds())
            || hasValidProjectIds(request.getKnowledgeIds()));
    validateProjectIds("projectIds", request.getProjectIds());
    validateProjectIds("kbIds", request.getKbIds());
    validateProjectIds("knowledgeIds", request.getKnowledgeIds());

    if (request.getTopK() != null) {
      AssertUtils.assertIntegerIsBetween("topK", request.getTopK(), 1, 50);
    }
    int topK = request.getTopK() == null ? 10 : request.getTopK();
    if (request.getEfSearch() != null && request.getEfSearch() < topK) {
      throw new IllegalParamsException("efSearch must be >= topK");
    }
    if (request.getDepth() != null && request.getDepth() < 1) {
      throw new IllegalParamsException("depth must be >= 1");
    }
    if (StringUtils.isNotBlank(request.getDirection())
        && !Arrays.asList("IN", "OUT", "BOTH").contains(request.getDirection().toUpperCase())) {
      throw new IllegalParamsException("direction must be IN, OUT, or BOTH");
    }
    if (CollectionUtils.isNotEmpty(request.getModes())) {
      for (String requestedMode : request.getModes()) {
        if (StringUtils.isBlank(requestedMode)
            || !SUPPORTED_MODES.contains(requestedMode.toLowerCase())) {
          throw new IllegalParamsException("modes contains an unsupported mode");
        }
      }
    }
    if (StringUtils.isNotBlank(request.getMode())
        && !SUPPORTED_REQUEST_MODES.contains(request.getMode().toLowerCase())) {
      throw new IllegalParamsException("mode is unsupported");
    }

    boolean structuredMode = "structured".equalsIgnoreCase(mode);
    boolean hasQuery =
        StringUtils.isNotBlank(request.getQuery())
            || StringUtils.isNotBlank(request.getQueryString())
            || StringUtils.isNotBlank(request.getQuestion());
    boolean hasVector = request.getQueryVector() != null && request.getQueryVector().length > 0;
    boolean hasEntityIds = CollectionUtils.isNotEmpty(request.getEntityIds());
    List<String> selectedModes = selectedModes(mode, request);
    boolean runsText = selectedModes.contains("text");
    boolean runsVector = selectedModes.contains("vector");
    boolean runsGraph = selectedModes.contains("graph");
    if (structuredMode
        && CollectionUtils.isEmpty(request.getLabelConstraints())
        && StringUtils.isBlank(request.getEntityType())
        && StringUtils.isBlank(request.getVectorLabel())) {
      throw new IllegalParamsException(
          "labelConstraints, entityType, or vectorLabel is required for structured retrieval");
    }
    if (!structuredMode && runsText && !hasQuery) {
      throw new IllegalParamsException("query is required for text retrieval");
    }
    if (!structuredMode && runsVector && !hasQuery && !hasVector) {
      throw new IllegalParamsException("query or queryVector is required for vector retrieval");
    }
    if (!structuredMode && runsGraph && !hasQuery && !hasEntityIds && !(runsVector && hasVector)) {
      throw new IllegalParamsException("query or entityIds is required for graph retrieval");
    }
    if (hasEntityIds && StringUtils.isBlank(request.getEntityType())) {
      throw new IllegalParamsException("entityType is required when entityIds is provided");
    }
    if (hasVector) {
      if (request.getQueryVector().length > 8192) {
        throw new IllegalParamsException("queryVector dimension must be <= 8192");
      }
      for (float value : request.getQueryVector()) {
        if (!Float.isFinite(value)) {
          throw new IllegalParamsException("queryVector must contain finite values");
        }
      }
    }
  }

  private List<String> selectedModes(String endpointMode, KBRetrievalRequest request) {
    if (!"hybrid".equals(endpointMode)) {
      return Collections.singletonList(endpointMode);
    }
    if (CollectionUtils.isNotEmpty(request.getModes())) {
      List<String> modes = new ArrayList<>();
      for (String requestedMode : request.getModes()) {
        String normalizedMode = requestedMode.toLowerCase();
        if (!modes.contains(normalizedMode)) {
          modes.add(normalizedMode);
        }
      }
      return modes;
    }
    if (StringUtils.isNotBlank(request.getMode())
        && !"hybrid".equalsIgnoreCase(request.getMode())) {
      return Collections.singletonList(request.getMode().toLowerCase());
    }
    if (Boolean.FALSE.equals(request.getReturnGraph())) {
      return Arrays.asList("text", "vector");
    }
    return SUPPORTED_MODES;
  }

  private boolean hasValidProjectIds(List<Long> ids) {
    return CollectionUtils.isNotEmpty(ids) && ids.stream().anyMatch(id -> id != null && id > 0);
  }

  private void validateProjectIds(String name, List<Long> ids) {
    if (CollectionUtils.isNotEmpty(ids) && ids.stream().anyMatch(id -> id == null || id <= 0)) {
      throw new IllegalParamsException(name + " must contain positive IDs");
    }
  }
}
