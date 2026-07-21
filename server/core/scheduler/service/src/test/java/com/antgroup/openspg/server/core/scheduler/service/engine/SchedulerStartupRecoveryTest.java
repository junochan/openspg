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
package com.antgroup.openspg.server.core.scheduler.service.engine;

import com.antgroup.openspg.server.api.facade.Paged;
import com.antgroup.openspg.server.common.model.scheduler.SchedulerEnum.TaskStatus;
import com.antgroup.openspg.server.core.scheduler.model.query.SchedulerInstanceQuery;
import com.antgroup.openspg.server.core.scheduler.model.query.SchedulerTaskQuery;
import com.antgroup.openspg.server.core.scheduler.model.service.SchedulerInstance;
import com.antgroup.openspg.server.core.scheduler.model.service.SchedulerTask;
import com.antgroup.openspg.server.core.scheduler.service.config.SchedulerConfig;
import com.antgroup.openspg.server.core.scheduler.service.metadata.SchedulerInstanceService;
import com.antgroup.openspg.server.core.scheduler.service.metadata.SchedulerTaskService;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class SchedulerStartupRecoveryTest {

  @Test
  public void applicationReadyTriggersUnfinishedInstanceRecoveryWhenEnabled() {
    CountingSchedulerExecuteService executeService = new CountingSchedulerExecuteService();
    SchedulerStartupRecovery recovery = new SchedulerStartupRecovery(executeService, true);

    recovery.onApplicationEvent(null);

    Assertions.assertEquals(1, executeService.executeInstancesCount.get());
  }

  @Test
  public void applicationReadySkipsRecoveryWhenDisabled() {
    CountingSchedulerExecuteService executeService = new CountingSchedulerExecuteService();
    SchedulerStartupRecovery recovery = new SchedulerStartupRecovery(executeService, false);

    recovery.onApplicationEvent(null);

    Assertions.assertEquals(0, executeService.executeInstancesCount.get());
  }

  @Test
  public void applicationReadyUnlocksRunningTaskLocksBeforeRecovery() {
    CountingSchedulerExecuteService executeService = new CountingSchedulerExecuteService();
    SchedulerInstance instance = new SchedulerInstance();
    instance.setId(10L);
    SchedulerTask task = new SchedulerTask();
    task.setId(20L);
    task.setInstanceId(instance.getId());
    task.setStatus(TaskStatus.RUNNING);
    task.setLockTime(new Date());
    CountingSchedulerTaskService taskService = new CountingSchedulerTaskService(task);
    SchedulerStartupRecovery recovery =
        new SchedulerStartupRecovery(
            executeService,
            new SingleSchedulerInstanceService(instance),
            taskService,
            new SchedulerConfig(),
            true,
            true);

    recovery.onApplicationEvent(null);

    Assertions.assertEquals(1, taskService.updateUnlockCount.get());
    Assertions.assertEquals(1, executeService.executeInstancesCount.get());
  }

  private static class CountingSchedulerExecuteService implements SchedulerExecuteService {

    private final AtomicInteger executeInstancesCount = new AtomicInteger();

    @Override
    public void generateInstances() {}

    @Override
    public void executeInstances() {
      executeInstancesCount.incrementAndGet();
    }

    @Override
    public void executeInstance(Long id) {}
  }

  private static class SingleSchedulerInstanceService implements SchedulerInstanceService {

    private final SchedulerInstance instance;

    private SingleSchedulerInstanceService(SchedulerInstance instance) {
      this.instance = instance;
    }

    @Override
    public Long insert(SchedulerInstance record) {
      return null;
    }

    @Override
    public int deleteByJobId(Long jobId) {
      return 0;
    }

    @Override
    public Long update(SchedulerInstance record) {
      return null;
    }

    @Override
    public SchedulerInstance getById(Long id) {
      return null;
    }

    @Override
    public SchedulerInstance getByUniqueId(String uniqueId) {
      return null;
    }

    @Override
    public Paged<SchedulerInstance> query(SchedulerInstanceQuery record) {
      return null;
    }

    @Override
    public List<SchedulerInstance> getNotFinishInstance(SchedulerInstanceQuery record) {
      return Collections.singletonList(instance);
    }
  }

  private static class CountingSchedulerTaskService implements SchedulerTaskService {

    private final SchedulerTask task;
    private final AtomicInteger updateUnlockCount = new AtomicInteger();

    private CountingSchedulerTaskService(SchedulerTask task) {
      this.task = task;
    }

    @Override
    public Long insert(SchedulerTask record) {
      return null;
    }

    @Override
    public int deleteByJobId(Long jobId) {
      return 0;
    }

    @Override
    public Long update(SchedulerTask record) {
      return null;
    }

    @Override
    public Long replace(SchedulerTask record) {
      return null;
    }

    @Override
    public SchedulerTask getById(Long id) {
      return null;
    }

    @Override
    public Paged<SchedulerTask> query(SchedulerTaskQuery record) {
      return null;
    }

    @Override
    public SchedulerTask queryByInstanceIdAndNodeId(Long instanceId, String nodeId) {
      return null;
    }

    @Override
    public List<SchedulerTask> queryByInstanceId(Long instanceId) {
      return Collections.singletonList(task);
    }

    @Override
    public int setStatusByInstanceId(Long instanceId, TaskStatus status) {
      return 0;
    }

    @Override
    public int updateLock(Long id) {
      return 0;
    }

    @Override
    public int updateUnlock(Long id) {
      return updateUnlockCount.incrementAndGet();
    }
  }
}
