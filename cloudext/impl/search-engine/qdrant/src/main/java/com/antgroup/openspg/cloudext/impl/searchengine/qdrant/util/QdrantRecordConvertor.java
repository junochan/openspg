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

import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.QdrantConstants;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model.QdrantPoint;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.idx.record.IdxRecord;
import java.lang.reflect.Array;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class QdrantRecordConvertor {

  private QdrantRecordConvertor() {}

  public static QdrantPoint toPoint(IdxRecord record, String namespace) {
    Map<String, Object> payload = new LinkedHashMap<>();
    payload.put(QdrantConstants.ID, record.getDocId());
    payload.put(QdrantConstants.IDX_NAME, record.getIdxName());
    payload.put(QdrantConstants.LABEL, record.getLabel());
    payload.put(QdrantConstants.NAMESPACE, namespace);

    Map<String, float[]> vectors = new LinkedHashMap<>();
    if (record.getFields() != null) {
      for (Map.Entry<String, Object> entry : record.getFields().entrySet()) {
        String fieldName = entry.getKey();
        Object value = entry.getValue();
        if (QdrantVectorUtils.isVectorField(fieldName)) {
          vectors.put(fieldName, toFloatArray(value));
        } else {
          payload.put(fieldName, value);
        }
      }
    }

    return new QdrantPoint(
        QdrantPointIdUtils.toPointId(record.getIdxName(), record.getDocId()), payload, vectors);
  }

  private static float[] toFloatArray(Object value) {
    if (value instanceof float[]) {
      return ((float[]) value).clone();
    }
    if (value instanceof double[]) {
      double[] vector = (double[]) value;
      float[] result = new float[vector.length];
      for (int i = 0; i < vector.length; i++) {
        result[i] = (float) vector[i];
      }
      return result;
    }
    if (value instanceof List) {
      List<?> vector = (List<?>) value;
      float[] result = new float[vector.size()];
      for (int i = 0; i < vector.size(); i++) {
        result[i] = toFloat(vector.get(i), value);
      }
      return result;
    }
    if (value != null && value.getClass().isArray()) {
      int length = Array.getLength(value);
      float[] result = new float[length];
      for (int i = 0; i < length; i++) {
        result[i] = toFloat(Array.get(value, i), value);
      }
      return result;
    }
    throw new IllegalArgumentException("Unsupported vector value type: " + valueType(value));
  }

  private static float toFloat(Object element, Object vectorValue) {
    if (element instanceof Number) {
      return ((Number) element).floatValue();
    }
    throw new IllegalArgumentException(
        "Unsupported vector element type "
            + valueType(element)
            + " in vector value type "
            + valueType(vectorValue));
  }

  private static String valueType(Object value) {
    return value == null ? "null" : value.getClass().getName();
  }
}
