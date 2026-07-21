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

import com.antgroup.openspg.server.common.model.scheduler.SchedulerEnum.TaskStatus;
import com.antgroup.openspg.server.core.scheduler.model.query.SchedulerInstanceQuery;
import com.antgroup.openspg.server.core.scheduler.model.service.SchedulerInstance;
import com.antgroup.openspg.server.core.scheduler.model.service.SchedulerTask;
import com.antgroup.openspg.server.core.scheduler.service.config.SchedulerConfig;
import com.antgroup.openspg.server.core.scheduler.service.metadata.SchedulerInstanceService;
import com.antgroup.openspg.server.core.scheduler.service.metadata.SchedulerTaskService;
import java.util.Date;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class SchedulerStartupRecovery implements ApplicationListener<ApplicationReadyEvent> {

  private final SchedulerExecuteService schedulerExecuteService;
  private final SchedulerInstanceService schedulerInstanceService;
  private final SchedulerTaskService schedulerTaskService;
  private final SchedulerConfig schedulerConfig;
  private final boolean enabled;
  private final boolean unlockRunningTasksEnabled;

  @Autowired
  public SchedulerStartupRecovery(
      SchedulerExecuteService schedulerExecuteService,
      SchedulerInstanceService schedulerInstanceService,
      SchedulerTaskService schedulerTaskService,
      SchedulerConfig schedulerConfig,
      @Value("${scheduler.startup.recover.enabled:true}") boolean enabled,
      @Value("${scheduler.startup.recover.unlockRunningTasks.enabled:true}")
          boolean unlockRunningTasksEnabled) {
    this.schedulerExecuteService = schedulerExecuteService;
    this.schedulerInstanceService = schedulerInstanceService;
    this.schedulerTaskService = schedulerTaskService;
    this.schedulerConfig = schedulerConfig;
    this.enabled = enabled;
    this.unlockRunningTasksEnabled = unlockRunningTasksEnabled;
  }

  SchedulerStartupRecovery(SchedulerExecuteService schedulerExecuteService, boolean enabled) {
    this.schedulerExecuteService = schedulerExecuteService;
    this.schedulerInstanceService = null;
    this.schedulerTaskService = null;
    this.schedulerConfig = null;
    this.enabled = enabled;
    this.unlockRunningTasksEnabled = false;
  }

  @Override
  public void onApplicationEvent(ApplicationReadyEvent event) {
    if (!enabled) {
      log.info("Scheduler startup recovery is disabled");
      return;
    }
    log.info("Scheduler startup recovery starts to execute unfinished instances");
    unlockRunningTaskLocks();
    schedulerExecuteService.executeInstances();
  }

  private void unlockRunningTaskLocks() {
    if (!unlockRunningTasksEnabled
        || schedulerInstanceService == null
        || schedulerTaskService == null
        || schedulerConfig == null) {
      return;
    }
    try {
      SchedulerInstanceQuery record = new SchedulerInstanceQuery();
      Integer maxDays = schedulerConfig.getExecuteMaxDay() + 1;
      record.setStartCreateTime(DateUtils.addDays(new Date(), -maxDays));
      List<SchedulerInstance> instances = schedulerInstanceService.getNotFinishInstance(record);
      if (CollectionUtils.isEmpty(instances)) {
        return;
      }

      int unlockCount = 0;
      for (SchedulerInstance instance : instances) {
        List<SchedulerTask> tasks = schedulerTaskService.queryByInstanceId(instance.getId());
        if (CollectionUtils.isEmpty(tasks)) {
          continue;
        }
        for (SchedulerTask task : tasks) {
          if (TaskStatus.isRunning(task.getStatus()) && task.getLockTime() != null) {
            unlockCount += schedulerTaskService.updateUnlock(task.getId());
          }
        }
      }
      log.info("Scheduler startup recovery unlocked running task locks count:{}", unlockCount);
    } catch (Exception e) {
      log.warn("Scheduler startup recovery failed to unlock running task locks", e);
    }
  }
}
