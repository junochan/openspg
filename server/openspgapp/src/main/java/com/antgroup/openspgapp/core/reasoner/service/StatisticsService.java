package com.antgroup.openspgapp.core.reasoner.service;

import com.antgroup.openspg.server.common.model.statistics.Statistics;
import com.antgroup.openspg.server.common.model.statistics.StatisticsQuery;
import java.util.List;

public interface StatisticsService {
  List<Statistics> query(StatisticsQuery record);

  List<Statistics> queryMonth(StatisticsQuery record);

  int batchInsert(List<Statistics> records);
}
