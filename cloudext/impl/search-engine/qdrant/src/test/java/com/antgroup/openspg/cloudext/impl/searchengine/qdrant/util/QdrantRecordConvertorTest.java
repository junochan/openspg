/*
 * Copyright 2023 OpenSPG Authors
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the
 * License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either
 * express or implied. See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.antgroup.openspg.cloudext.impl.searchengine.qdrant.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.QdrantConstants;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model.QdrantPoint;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.idx.record.IdxRecord;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class QdrantRecordConvertorTest {

  @Test
  void shouldConvertIdxRecordToQdrantPoint() {
    Map<String, Object> fields = new LinkedHashMap<>();
    fields.put("name", "Alice");
    fields.put("_name_vector", Arrays.asList(0.1D, 0.2D));

    IdxRecord record = new IdxRecord("Person", "alice-1", 0.0D, fields);

    QdrantPoint point = QdrantRecordConvertor.toPoint(record, "SmartIMS");

    assertEquals(QdrantPointIdUtils.toPointId("Person", "alice-1"), point.getId());
    assertEquals("alice-1", point.getPayload().get(QdrantConstants.ID));
    assertEquals("Person", point.getPayload().get(QdrantConstants.IDX_NAME));
    assertEquals("SmartIMS", point.getPayload().get(QdrantConstants.NAMESPACE));
    assertEquals("Alice", point.getPayload().get("name"));
    assertFalse(point.getPayload().containsKey("_name_vector"));
    assertArrayEquals(new float[] {0.1F, 0.2F}, point.getVectors().get("_name_vector"));
  }

  @Test
  void shouldNormalizeVectorFieldNames() {
    assertEquals("_name_vector", QdrantVectorUtils.toVectorName("name"));
    assertEquals("_name_vector", QdrantVectorUtils.toVectorName("_name_vector"));
    assertTrue(QdrantVectorUtils.isVectorField("_name_vector"));
    assertFalse(QdrantVectorUtils.isVectorField("name"));
  }

  @Test
  void shouldDefensivelyCopyFloatArrayVectors() {
    float[] sourceVector = new float[] {0.1F, 0.2F};
    Map<String, Object> fields = new LinkedHashMap<>();
    fields.put("_name_vector", sourceVector);

    IdxRecord record = new IdxRecord("Person", "alice-1", 0.0D, fields);

    QdrantPoint point = QdrantRecordConvertor.toPoint(record, "SmartIMS");
    sourceVector[0] = 9.9F;

    assertArrayEquals(new float[] {0.1F, 0.2F}, point.getVectors().get("_name_vector"));
  }
}
