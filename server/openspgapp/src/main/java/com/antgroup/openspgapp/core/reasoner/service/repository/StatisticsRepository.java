package com.antgroup.openspgapp.core.reasoner.service.repository;

import com.antgroup.openspg.server.common.model.statistics.Statistics;
import com.antgroup.openspg.server.common.model.statistics.StatisticsQuery;
import java.util.List;

public interface StatisticsRepository {
  Long insert(Statistics record);

  int deleteById(Long id);

  Long update(Statistics record);

  Statistics getById(Long id);

  List<Statistics> query(StatisticsQuery record);

  List<Statistics> queryMonth(StatisticsQuery record);

  int batchInsert(List<Statistics> records);
}
