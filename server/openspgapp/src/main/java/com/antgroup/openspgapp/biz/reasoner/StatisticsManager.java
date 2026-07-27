package com.antgroup.openspgapp.biz.reasoner;

import java.util.Map;

public interface StatisticsManager {
  Map<String, Object> getStatisticsInfo(
      String resourceTag, String resourceId, String startTime, String endTime);
}
