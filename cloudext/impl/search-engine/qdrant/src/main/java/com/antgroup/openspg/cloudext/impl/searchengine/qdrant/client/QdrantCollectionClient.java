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

import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model.QdrantCreateCollectionRequest;
import com.dtflys.forest.annotation.Address;
import com.dtflys.forest.annotation.Delete;
import com.dtflys.forest.annotation.Get;
import com.dtflys.forest.annotation.Headers;
import com.dtflys.forest.annotation.JSONBody;
import com.dtflys.forest.annotation.Put;
import com.dtflys.forest.annotation.Var;
import com.dtflys.forest.http.ForestResponse;

@Address(scheme = FOREST_SCHEME_VAR, host = FOREST_HOST_VAR, port = FOREST_PORT_VAR)
@Headers("api-key: " + FOREST_API_KEY_VAR)
public interface QdrantCollectionClient {

  @Get("/collections")
  ForestResponse<String> listCollections();

  @Get("/collections/{collectionName}")
  ForestResponse<String> getCollection(@Var("collectionName") String collectionName);

  @Put("/collections/{collectionName}")
  ForestResponse<String> createCollection(
      @Var("collectionName") String collectionName,
      @JSONBody QdrantCreateCollectionRequest request);

  @Delete("/collections/{collectionName}")
  ForestResponse<String> deleteCollection(@Var("collectionName") String collectionName);
}
