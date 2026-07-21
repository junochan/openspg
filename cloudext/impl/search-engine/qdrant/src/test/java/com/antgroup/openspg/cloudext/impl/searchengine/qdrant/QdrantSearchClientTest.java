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

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.dtflys.forest.http.ForestResponse;
import java.io.InputStream;
import java.util.Date;
import org.junit.jupiter.api.Test;

class QdrantSearchClientTest {

  @Test
  void shouldTreatCreateCollectionConflictAsSuccess() throws Exception {
    FakeForestResponse conflict = new FakeForestResponse();
    conflict.setStatusCode(409);
    conflict.setContent("{\"status\":{\"error\":\"Collection already exists\"}}");

    assertTrue(QdrantSearchClient.isCreateCollectionSuccess(conflict));
  }

  @Test
  void shouldNotTreatOtherCreateCollectionErrorsAsSuccess() throws Exception {
    FakeForestResponse error = new FakeForestResponse();
    error.setStatusCode(500);
    error.setContent("{\"status\":{\"error\":\"boom\"}}");

    assertFalse(QdrantSearchClient.isCreateCollectionSuccess(error));
  }

  private static class FakeForestResponse extends ForestResponse<String> {

    FakeForestResponse() {
      super(null, new Date(), new Date());
    }

    @Override
    public boolean isReceivedResponseData() {
      return true;
    }

    @Override
    public byte[] getByteArray() {
      return new byte[0];
    }

    @Override
    public InputStream getInputStream() {
      return null;
    }

    @Override
    public void close() {}
  }
}
