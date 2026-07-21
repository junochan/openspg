package com.antgroup.openspg.cloudext.impl.searchengine.qdrant;

import com.antgroup.openspg.cloudext.interfaces.searchengine.BaseIdxSearchEngineClient;
import com.antgroup.openspg.cloudext.interfaces.searchengine.IdxNameConvertor;
import com.antgroup.openspg.cloudext.interfaces.searchengine.cmd.IdxGetQuery;
import com.antgroup.openspg.cloudext.interfaces.searchengine.cmd.IdxRecordManipulateCmd;
import com.antgroup.openspg.cloudext.interfaces.searchengine.cmd.IdxSchemaAlterCmd;
import com.antgroup.openspg.cloudext.interfaces.searchengine.impl.DefaultIdxNameConvertor;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.idx.record.IdxRecord;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.idx.schema.IdxSchema;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.request.SearchRequest;
import java.util.List;

public class QdrantSearchClient extends BaseIdxSearchEngineClient {

  private final String connUrl;
  private final IdxNameConvertor idxNameConvertor = new DefaultIdxNameConvertor();

  public QdrantSearchClient(String connUrl) {
    this.connUrl = connUrl;
  }

  @Override
  public String getConnUrl() {
    return connUrl;
  }

  @Override
  public List<IdxSchema> querySchema() {
    throw new UnsupportedOperationException("querySchema is not implemented yet for " + connUrl);
  }

  @Override
  public int alterSchema(IdxSchemaAlterCmd cmd) {
    throw new UnsupportedOperationException("alterSchema is not implemented yet for " + connUrl);
  }

  @Override
  public int manipulateRecord(IdxRecordManipulateCmd cmd) {
    throw new UnsupportedOperationException(
        "manipulateRecord is not implemented yet for " + connUrl);
  }

  @Override
  public void close() {}

  @Override
  public IdxNameConvertor getIdxNameConvertor() {
    return idxNameConvertor;
  }

  @Override
  public List<IdxRecord> mGet(IdxGetQuery query) {
    throw new UnsupportedOperationException("mGet is not implemented yet for " + connUrl);
  }

  @Override
  public List<IdxRecord> search(SearchRequest request) {
    throw new UnsupportedOperationException("search is not implemented yet for " + connUrl);
  }
}
