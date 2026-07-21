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
package com.antgroup.openspg.server.core.scheduler.service.common;

import com.antgroup.openspg.common.util.DateTimeUtils;
import com.antgroup.openspg.server.common.model.scheduler.SchedulerEnum;
import com.antgroup.openspg.server.core.scheduler.model.service.SchedulerTask;
import com.antgroup.openspg.server.core.scheduler.service.api.SchedulerService;
import java.util.Date;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class MemoryTaskServer {

  @Autowired private SchedulerService schedulerService;

  private final ConcurrentMap<String, SchedulerTask> taskMap = new ConcurrentHashMap<>();
  private final ConcurrentMap<String, Future<?>> futureMap = new ConcurrentHashMap<>();

  @Value("${scheduler.memory.task.corePoolSize:4}")
  private Integer corePoolSize;

  @Value("${scheduler.memory.task.maxPoolSize:4}")
  private Integer maxPoolSize;

  @Value("${scheduler.memory.task.queueCapacity:1000}")
  private Integer queueCapacity;

  private ExecutorService executorService;

  public MemoryTaskServer() {}

  MemoryTaskServer(
      SchedulerService schedulerService, int corePoolSize, int maxPoolSize, int queueCapacity) {
    this.schedulerService = schedulerService;
    this.corePoolSize = corePoolSize;
    this.maxPoolSize = maxPoolSize;
    this.queueCapacity = queueCapacity;
    this.executorService = createExecutor(corePoolSize, maxPoolSize, queueCapacity);
  }

  @PostConstruct
  public void init() {
    if (executorService == null) {
      executorService = createExecutor(corePoolSize, maxPoolSize, queueCapacity);
    }
  }

  @PreDestroy
  public void shutdown() {
    if (executorService != null) {
      executorService.shutdownNow();
    }
  }

  private static ExecutorService createExecutor(
      Integer corePoolSize, Integer maxPoolSize, Integer queueCapacity) {
    int normalizedCorePoolSize = positiveValue(corePoolSize, 4);
    int normalizedMaxPoolSize = positiveValue(maxPoolSize, normalizedCorePoolSize);
    if (normalizedMaxPoolSize < normalizedCorePoolSize) {
      normalizedMaxPoolSize = normalizedCorePoolSize;
    }
    int normalizedQueueCapacity = positiveValue(queueCapacity, 1000);
    RejectedExecutionHandler handler =
        (r, executor) -> {
          if (executor.isShutdown()) {
            throw new RejectedExecutionException("Memory task executor has been shut down");
          }
          try {
            executor.getQueue().put(r);
          } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RejectedExecutionException("Interrupted while enqueueing memory task", e);
          }
        };
    return new ThreadPoolExecutor(
        normalizedCorePoolSize,
        normalizedMaxPoolSize,
        60 * 60,
        TimeUnit.SECONDS,
        new LinkedBlockingQueue<>(normalizedQueueCapacity),
        handler);
  }

  private static int positiveValue(Integer value, int defaultValue) {
    return value == null || value <= 0 ? defaultValue : value;
  }

  public String submit(MemoryTaskCallable<String> taskCallable, String taskId, Long instanceId) {
    SchedulerTask taskInfo = new SchedulerTask();
    taskInfo.setNodeId(taskId);
    taskInfo.setStatus(SchedulerEnum.TaskStatus.WAIT);
    taskInfo.setInstanceId(instanceId);
    taskMap.put(taskId, taskInfo);
    taskCallable.setTask(taskInfo);
    init();

    Future<?> future =
        CompletableFuture.supplyAsync(
            () -> executeTask(taskId, instanceId, taskCallable), executorService);
    futureMap.put(taskId, future);

    return taskId;
  }

  private String executeTask(
      String taskId, Long instanceId, MemoryTaskCallable<String> taskCallable) {
    SchedulerTask taskInfo = taskMap.get(taskId);
    taskInfo.setStatus(SchedulerEnum.TaskStatus.RUNNING);
    taskInfo.setBeginTime(new Date());
    try {
      String result = taskCallable.call();
      taskInfo.setStatus(SchedulerEnum.TaskStatus.FINISH);
      taskInfo.setOutput(result);
    } catch (Exception e) {
      taskInfo.setStatus(SchedulerEnum.TaskStatus.ERROR);
      taskInfo.setTraceLog(ExceptionUtils.getStackTrace(e));
      log.error("executeTask Exception instanceId:" + instanceId, e);
    } finally {
      taskInfo.setFinishTime(new Date());
      schedulerService.triggerInstance(instanceId);
    }
    return taskId;
  }

  public SchedulerTask getTask(String taskId) {
    return taskMap.get(taskId);
  }

  public boolean stopTask(String taskId) {
    try {
      Future<?> future = futureMap.get(taskId);
      if (future != null && !future.isDone()) {
        boolean cancelled = future.cancel(true);
        if (cancelled) {
          futureMap.remove(taskId);
          return true;
        }
      }
      return false;
    } catch (Exception e) {
      log.error("stopTask Exception", e);
      return false;
    } finally {
      taskMap.remove(taskId);
      futureMap.remove(taskId);
    }
  }

  public ConcurrentMap<String, SchedulerTask> getAllTasks() {
    return taskMap;
  }

  public abstract static class MemoryTaskCallable<T> implements Callable<T> {

    private SchedulerTask task;

    public SchedulerTask getTask() {
      return task;
    }

    public void setTask(SchedulerTask task) {
      this.task = task;
    }

    public void addTraceLog(String message, Object... args) {
      StringBuffer log = new StringBuffer("    >> ");
      log.append(DateTimeUtils.getDate2Str("HH:mm:ss", new Date()))
          .append(": ")
          .append(String.format(message, args))
          .append(System.getProperty("line.separator"));
      String traceLog = (task.getTraceLog() == null) ? "" : task.getTraceLog();
      task.setTraceLog(log + traceLog);
    }

    @Override
    public abstract T call() throws Exception;
  }
}
