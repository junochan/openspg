package com.antgroup.openspgapp.common.util.utils;

import java.util.UUID;

public class UniqueIdGenerator {
  public static String generateUniqueId() {
    return UUID.randomUUID().toString().replace("-", "");
  }

  public static String generateShortUniqueId() {
    String timestamp = Long.toHexString(System.currentTimeMillis());
    timestamp = timestamp.substring(Math.max(0, timestamp.length() - 8));
    return generateUniqueId().substring(0, 8) + timestamp;
  }
}
