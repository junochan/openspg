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

package com.antgroup.openspg.cloudext.impl.searchengine.qdrant.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.antgroup.openspg.cloudext.interfaces.searchengine.model.idx.record.IdxRecord;
import java.util.List;
import org.junit.jupiter.api.Test;

class QdrantResponseConvertorTest {

  @Test
  void shouldConvertSearchResultArrayToIdxRecords() {
    String content =
        "{"
            + "\"result\":["
            + "{"
            + "\"score\":0.875,"
            + "\"payload\":{"
            + "\"idxName\":\"PersonIdx\","
            + "\"label\":\"Person\","
            + "\"id\":\"alice\","
            + "\"name\":\"Alice\","
            + "\"age\":30"
            + "}"
            + "}"
            + "]"
            + "}";

    List<IdxRecord> records = QdrantResponseConvertor.toIdxRecords(content);

    assertEquals(1, records.size());
    IdxRecord record = records.get(0);
    assertEquals("PersonIdx", record.getIdxName());
    assertEquals("Person", record.getLabel());
    assertEquals("alice", record.getDocId());
    assertEquals(0.875D, record.getScore());
    assertEquals("Alice", record.getFields().get("name"));
    assertEquals(30, record.getFields().get("age"));
  }

  @Test
  void shouldConvertPointsObjectAndDefaultMissingPayloadScore() {
    String content = "{\"result\":{\"points\":[{\"id\":\"point-1\"}]}}";

    List<IdxRecord> records = QdrantResponseConvertor.toIdxRecords(content);

    assertEquals(1, records.size());
    IdxRecord record = records.get(0);
    assertEquals(1.0D, record.getScore());
    assertEquals(null, record.getIdxName());
    assertEquals(null, record.getLabel());
    assertEquals(null, record.getDocId());
    assertTrue(record.getFields().isEmpty());
  }

  @Test
  void shouldConvertCollectionListToNames() {
    String content =
        "{"
            + "\"result\":{"
            + "\"collections\":["
            + "{\"name\":\"openspg_smartims_person\"},"
            + "{\"name\":\"openspg_smartims_company\"}"
            + "]"
            + "}"
            + "}";

    List<String> collectionNames = QdrantResponseConvertor.toCollectionNames(content);

    assertEquals(2, collectionNames.size());
    assertEquals("openspg_smartims_person", collectionNames.get(0));
    assertEquals("openspg_smartims_company", collectionNames.get(1));
  }
}
