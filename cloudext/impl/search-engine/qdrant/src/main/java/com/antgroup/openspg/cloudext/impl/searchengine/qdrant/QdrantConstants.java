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
 * or implied. See the License for the specific language governing permissions and limitations under
 * the License.
 */

package com.antgroup.openspg.cloudext.impl.searchengine.qdrant;

public final class QdrantConstants {

  public static final String SCHEME = "qdrant";
  public static final String HTTP_SCHEME = "scheme";
  public static final String API_KEY = "apiKey";
  public static final String COLLECTION_PREFIX = "collectionPrefix";
  public static final String NAMESPACE = "namespace";
  public static final String VECTOR_DIMENSION = "vectorDimension";
  public static final String DISTANCE = "distance";

  public static final String FOREST_SCHEME = "qdrant_scheme";
  public static final String FOREST_HOST = "qdrant_host";
  public static final String FOREST_PORT = "qdrant_port";
  public static final String FOREST_API_KEY = "qdrant_api_key";
  public static final String FOREST_SCHEME_VAR = "{" + FOREST_SCHEME + "}";
  public static final String FOREST_HOST_VAR = "{" + FOREST_HOST + "}";
  public static final String FOREST_PORT_VAR = "{" + FOREST_PORT + "}";
  public static final String FOREST_API_KEY_VAR = "{" + FOREST_API_KEY + "}";

  public static final String DEFAULT_HTTP_SCHEME = "http";
  public static final String DEFAULT_DISTANCE = "Cosine";
  public static final String DEFAULT_COLLECTION_PREFIX = "openspg";

  public static final String ID = "id";
  public static final String IDX_NAME = "idxName";
  public static final String LABEL = "label";
  public static final String SCORE = "score";
  public static final String VECTOR_SUFFIX = "_vector";

  private QdrantConstants() {}
}
