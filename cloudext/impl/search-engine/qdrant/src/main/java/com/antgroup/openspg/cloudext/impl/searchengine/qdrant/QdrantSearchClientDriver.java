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

import com.antgroup.openspg.cloudext.interfaces.searchengine.SearchEngineClient;
import com.antgroup.openspg.cloudext.interfaces.searchengine.SearchEngineClientDriver;
import com.antgroup.openspg.cloudext.interfaces.searchengine.SearchEngineClientDriverManager;
import com.antgroup.openspg.common.util.cloudext.CachedCloudExtClientDriver;

public class QdrantSearchClientDriver extends CachedCloudExtClientDriver<SearchEngineClient>
    implements SearchEngineClientDriver {

  static {
    SearchEngineClientDriverManager.registerDriver(new QdrantSearchClientDriver());
  }

  @Override
  public String driverScheme() {
    return QdrantConstants.SCHEME;
  }

  @Override
  protected SearchEngineClient innerConnect(String connInfo) {
    return new QdrantSearchClient(connInfo);
  }
}
