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

package com.antgroup.openspg.server.api.facade.dto.service.response;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.Data;

@Data
public class KBRetrievalResponse {

  private String mode;
  private String resultId;
  private String message;

  private List<Chunk> chunks = new ArrayList<>();
  private List<Reference> references = new ArrayList<>();
  private Graph graph = new Graph();
  private List<Entity> entities = new ArrayList<>();
  private List<Relationship> relationships = new ArrayList<>();
  private List<Record> records = new ArrayList<>();
  private RankTrace rankTrace = new RankTrace();

  @Data
  public static class Chunk {
    private String id;
    private Long projectId;
    private String recordId;
    private String label;
    private String content;
    private Double score;
    private String mode;
    private String documentId;
    private String documentName;
    private Map<String, Object> metadata = new HashMap<>();
  }

  @Data
  public static class Reference {
    private String id;
    private Long projectId;
    private String chunkId;
    private String documentId;
    private String title;
    private String uri;
    private String content;
    private Map<String, Object> metadata = new HashMap<>();
  }

  @Data
  public static class Graph {
    private List<Entity> entities = new ArrayList<>();
    private List<Relationship> relationships = new ArrayList<>();
    private List<Map<String, Object>> paths = new ArrayList<>();
  }

  @Data
  public static class Entity {
    private String id;
    private Long projectId;
    private String type;
    private String name;
    private Map<String, Object> properties = new HashMap<>();
  }

  @Data
  public static class Relationship {
    private String id;
    private Long projectId;
    private String sourceId;
    private String sourceType;
    private String targetId;
    private String targetType;
    private String type;
    private Long version;
    private Map<String, Object> properties = new HashMap<>();
  }

  @Data
  public static class Record {
    private Long projectId;
    private Double score;
    private Segment segment = new Segment();
  }

  @Data
  public static class Segment {
    private String id;
    private String content;
    private String document;
    private String documentId;
    private Map<String, Object> metadata = new HashMap<>();
  }

  @Data
  public static class RankTrace {
    private List<Long> projectIds = new ArrayList<>();
    private Map<String, Object> filters = new HashMap<>();
    private Map<String, Integer> perModeCounts = new HashMap<>();
    private List<String> warnings = new ArrayList<>();
    private Long elapsedMs;
  }
}
