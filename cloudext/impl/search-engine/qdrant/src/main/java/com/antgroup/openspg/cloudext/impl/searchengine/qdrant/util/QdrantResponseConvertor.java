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

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.QdrantConstants;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.idx.record.IdxRecord;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class QdrantResponseConvertor {

  private QdrantResponseConvertor() {}

  public static List<IdxRecord> toIdxRecords(String content) {
    JSONObject root = JSONObject.parseObject(content);
    Object result = root.get("result");
    JSONArray array;
    if (result instanceof JSONArray) {
      array = (JSONArray) result;
    } else {
      array = ((JSONObject) result).getJSONArray("points");
    }

    List<IdxRecord> records = new ArrayList<>();
    if (array == null) {
      return records;
    }
    for (int i = 0; i < array.size(); i++) {
      JSONObject item = array.getJSONObject(i);
      JSONObject payload = item.getJSONObject("payload");
      if (payload == null) {
        payload = new JSONObject();
      }
      Map<String, Object> fields = new HashMap<>(payload);
      String idxName = payload.getString(QdrantConstants.IDX_NAME);
      String label = payload.getString(QdrantConstants.LABEL);
      String docId = payload.getString(QdrantConstants.ID);
      double score =
          item.containsKey(QdrantConstants.SCORE)
              ? item.getDoubleValue(QdrantConstants.SCORE)
              : 1.0D;
      records.add(new IdxRecord(idxName, label, docId, score, fields));
    }
    return records;
  }

  public static List<String> toCollectionNames(String content) {
    JSONObject root = JSONObject.parseObject(content);
    JSONObject result = root.getJSONObject("result");
    JSONArray collections = result == null ? null : result.getJSONArray("collections");
    List<String> collectionNames = new ArrayList<>();
    if (collections == null) {
      return collectionNames;
    }
    for (int i = 0; i < collections.size(); i++) {
      JSONObject collection = collections.getJSONObject(i);
      String name = collection.getString("name");
      if (name != null) {
        collectionNames.add(name);
      }
    }
    return collectionNames;
  }
}
