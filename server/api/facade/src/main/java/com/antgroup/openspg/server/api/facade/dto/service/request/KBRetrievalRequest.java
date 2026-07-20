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

package com.antgroup.openspg.server.api.facade.dto.service.request;

import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.Data;

@Data
public class KBRetrievalRequest {

  private String query;
  private String queryString;
  private String question;

  private List<Long> projectIds;
  private List<Long> kbIds;
  private List<Long> knowledgeIds;

  private Integer topK;
  private Map<String, Object> filters;
  private Set<String> labelConstraints;

  private String vectorLabel;
  private String vectorPropertyKey;
  private float[] queryVector;
  private Integer efSearch;

  private List<String> entityIds;
  private String entityType;
  private Integer depth;
  private String direction;

  private String mode;
  private List<String> modes;
  private Boolean returnGraph;
  private Boolean includeReferences;
  private Boolean includeChunkContent;
  private Boolean onlyNeedContext;
}
