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

package com.antgroup.openspg.cloudext.impl.searchengine.qdrant.client;

import static com.antgroup.openspg.cloudext.impl.searchengine.qdrant.QdrantConstants.FOREST_API_KEY_VAR;
import static com.antgroup.openspg.cloudext.impl.searchengine.qdrant.QdrantConstants.FOREST_HOST_VAR;
import static com.antgroup.openspg.cloudext.impl.searchengine.qdrant.QdrantConstants.FOREST_PORT_VAR;
import static com.antgroup.openspg.cloudext.impl.searchengine.qdrant.QdrantConstants.FOREST_SCHEME_VAR;

import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model.QdrantSearchRequest;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model.QdrantUpsertRequest;
import com.dtflys.forest.annotation.Address;
import com.dtflys.forest.annotation.Headers;
import com.dtflys.forest.annotation.JSONBody;
import com.dtflys.forest.annotation.Post;
import com.dtflys.forest.annotation.Put;
import com.dtflys.forest.annotation.Var;
import com.dtflys.forest.http.ForestResponse;
import java.util.List;
import java.util.Map;

@Address(scheme = FOREST_SCHEME_VAR, host = FOREST_HOST_VAR, port = FOREST_PORT_VAR)
@Headers("api-key: " + FOREST_API_KEY_VAR)
public interface QdrantPointClient {

  @Put("/collections/{collectionName}/points?wait=true")
  ForestResponse<String> upsert(
      @Var("collectionName") String collectionName, @JSONBody QdrantUpsertRequest request);

  @Post("/collections/{collectionName}/points/delete?wait=true")
  ForestResponse<String> delete(
      @Var("collectionName") String collectionName,
      @JSONBody(name = "points") List<String> pointIds);

  @Post("/collections/{collectionName}/points")
  ForestResponse<String> get(
      @Var("collectionName") String collectionName,
      @JSONBody(name = "ids") List<String> pointIds,
      @JSONBody(name = "with_payload") boolean withPayload);

  @Post("/collections/{collectionName}/points/search")
  ForestResponse<String> search(
      @Var("collectionName") String collectionName, @JSONBody QdrantSearchRequest request);

  @Post("/collections/{collectionName}/points/scroll")
  ForestResponse<String> scroll(
      @Var("collectionName") String collectionName, @JSONBody Map<String, Object> request);
}
