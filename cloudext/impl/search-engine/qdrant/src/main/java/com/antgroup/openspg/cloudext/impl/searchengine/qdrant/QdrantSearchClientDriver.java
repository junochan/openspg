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
