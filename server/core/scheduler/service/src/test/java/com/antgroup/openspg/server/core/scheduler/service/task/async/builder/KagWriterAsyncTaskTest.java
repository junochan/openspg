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
 * or implied.
 */
package com.antgroup.openspg.server.core.scheduler.service.task.async.builder;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.antgroup.openspg.builder.model.record.RecordAlterOperationEnum;
import com.antgroup.openspg.builder.model.record.SubGraphRecord;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.idx.record.IdxRecord;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.idx.record.IdxRecordAlterItem;
import com.google.common.collect.Lists;
import java.util.HashMap;
import java.util.List;
import org.junit.jupiter.api.Test;

public class KagWriterAsyncTaskTest {

  @Test
  public void buildIdxAlterItemsIndexesOnlyVectorizedNodes() {
    SubGraphRecord.Node chunk = new SubGraphRecord.Node();
    chunk.setId("chunk-1");
    chunk.setName("Chunk One");
    chunk.setLabel("Chunk");
    chunk.setProperties(new HashMap<>());
    chunk.getProperties().put("content", "hello");
    chunk.getProperties().put("_name_vector", Lists.newArrayList(0.1D, 0.2D));

    SubGraphRecord.Node plain = new SubGraphRecord.Node();
    plain.setId("plain-1");
    plain.setName("Plain One");
    plain.setLabel("Others");
    plain.setProperties(new HashMap<>());
    plain.getProperties().put("description", "no vector");

    SubGraphRecord subGraph =
        new SubGraphRecord(Lists.newArrayList(chunk, plain), Lists.newArrayList());

    List<IdxRecordAlterItem> items =
        KagWriterAsyncTask.buildIdxAlterItems(
            subGraph, RecordAlterOperationEnum.UPSERT, "NewTuGraphTest");

    assertEquals(1, items.size());
    assertEquals(RecordAlterOperationEnum.UPSERT, items.get(0).getAlterOp());
    IdxRecord record = items.get(0).getIdxRecord();
    assertEquals("NewTuGraphTest.Chunk", record.getIdxName());
    assertEquals("NewTuGraphTest.Chunk", record.getLabel());
    assertEquals("chunk-1", record.getDocId());
    assertEquals("Chunk One", record.getFields().get("name"));
    assertEquals(Lists.newArrayList(0.1D, 0.2D), record.getFields().get("_name_vector"));
  }
}
