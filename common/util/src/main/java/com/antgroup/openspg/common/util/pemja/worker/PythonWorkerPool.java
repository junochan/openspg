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

package com.antgroup.openspg.common.util.pemja.worker;

import com.antgroup.openspg.common.util.pemja.model.PemjaConfig;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class PythonWorkerPool implements WorkerInvoker {

  private final PythonWorkerProperties properties;
  private final List<PythonWorkerProcess> processes = new ArrayList<>();
  private final BlockingQueue<PythonWorkerClient> clients;
  private int nextWorkerIndex;
  private volatile boolean started;

  PythonWorkerPool(PythonWorkerProperties properties) {
    this.properties = properties;
    this.clients = new ArrayBlockingQueue<>(properties.normalizedSize());
  }

  @Override
  public Object invoke(PemjaConfig config, Object... input) {
    ensureStarted(config);
    PythonWorkerClient client = null;
    try {
      client = clients.poll();
      if (client == null) {
        startAdditionalWorkerIfPossible(config);
        client = clients.take();
      }
      return client.invoke(config, input);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new PythonWorkerException("Interrupted while waiting for a Python worker", e);
    } finally {
      if (client != null) {
        clients.offer(client);
      }
    }
  }

  private void ensureStarted(PemjaConfig config) {
    if (started) {
      return;
    }
    synchronized (this) {
      if (started) {
        return;
      }
      try {
        startWorker(config);
        started = true;
        log.info("Started {} Python workers", processes.size());
      } catch (RuntimeException e) {
        shutdown();
        throw e;
      }
    }
  }

  private void startAdditionalWorkerIfPossible(PemjaConfig config) {
    synchronized (this) {
      if (clients.isEmpty() && processes.size() < properties.normalizedSize()) {
        startWorker(config);
        log.info("Started {} Python workers", processes.size());
      }
    }
  }

  private void startWorker(PemjaConfig config) {
    int port = properties.getBasePort() + nextWorkerIndex++;
    PythonWorkerProcess process = PythonWorkerProcess.start(properties, config, port);
    processes.add(process);
    clients.offer(process.getClient());
  }

  @Override
  public synchronized void shutdown() {
    clients.clear();
    for (PythonWorkerProcess process : processes) {
      process.shutdown();
    }
    processes.clear();
    nextWorkerIndex = 0;
    started = false;
  }
}
