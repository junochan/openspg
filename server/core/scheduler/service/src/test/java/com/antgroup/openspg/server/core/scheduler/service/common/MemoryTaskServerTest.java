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

import com.antgroup.openspg.server.core.scheduler.service.api.SchedulerService;
import java.lang.reflect.Proxy;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class MemoryTaskServerTest {

  @Test
  public void submitUsesConfiguredConcurrencyAsBatchImportQueue() throws Exception {
    MemoryTaskServer server = new MemoryTaskServer(schedulerService(), 2, 2, 10);
    CountDownLatch firstTwoStarted = new CountDownLatch(2);
    CountDownLatch release = new CountDownLatch(1);
    CountDownLatch allFinished = new CountDownLatch(4);
    AtomicInteger running = new AtomicInteger();
    AtomicInteger maxRunning = new AtomicInteger();

    for (int i = 0; i < 4; i++) {
      server.submit(
          new MemoryTaskServer.MemoryTaskCallable<String>() {
            @Override
            public String call() throws Exception {
              int current = running.incrementAndGet();
              maxRunning.accumulateAndGet(current, Math::max);
              firstTwoStarted.countDown();
              try {
                release.await(5, TimeUnit.SECONDS);
              } finally {
                running.decrementAndGet();
                allFinished.countDown();
              }
              return "";
            }
          },
          "task-" + i,
          100L + i);
    }

    Assertions.assertTrue(firstTwoStarted.await(2, TimeUnit.SECONDS));
    Assertions.assertEquals(2, maxRunning.get());
    release.countDown();
    Assertions.assertTrue(allFinished.await(2, TimeUnit.SECONDS));
    server.shutdown();
  }

  private static SchedulerService schedulerService() {
    return (SchedulerService)
        Proxy.newProxyInstance(
            SchedulerService.class.getClassLoader(),
            new Class[] {SchedulerService.class},
            (proxy, method, args) -> null);
  }
}
