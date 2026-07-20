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

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PythonWorkerProperties {

  private boolean enabled = false;

  private String host = "127.0.0.1";

  private int basePort = 19080;

  private int size = 4;

  private int invokeTimeoutSeconds = 540;

  private int startTimeoutSeconds = 30;

  private boolean fallbackToPemja = true;

  public int normalizedSize() {
    return Math.max(size, 1);
  }

  public int normalizedInvokeTimeoutSeconds() {
    return Math.max(invokeTimeoutSeconds, 1);
  }

  public int normalizedStartTimeoutSeconds() {
    return Math.max(startTimeoutSeconds, 1);
  }
}
