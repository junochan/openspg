package com.antgroup.openspgapp.core.reasoner.service.impl;

import com.antgroup.openspg.server.common.model.statistics.Statistics;
import com.antgroup.openspg.server.common.model.statistics.StatisticsQuery;
import com.antgroup.openspgapp.core.reasoner.service.StatisticsService;
import com.antgroup.openspgapp.core.reasoner.service.repository.StatisticsRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class StatisticsServiceImpl implements StatisticsService {
  @Autowired private StatisticsRepository statisticsRepository;

  @Override
  public List<Statistics> query(StatisticsQuery record) {
    return this.statisticsRepository.query(record);
  }

  @Override
  public List<Statistics> queryMonth(StatisticsQuery record) {
    return this.statisticsRepository.queryMonth(record);
  }

  @Override
  public int batchInsert(List<Statistics> records) {
    return this.statisticsRepository.batchInsert(records);
  }
}
