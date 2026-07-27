package com.antgroup.openspgapp.core.reasoner.service.repository.impl;

import com.antgroup.openspg.server.common.model.statistics.Statistics;
import com.antgroup.openspg.server.common.model.statistics.StatisticsQuery;
import com.antgroup.openspg.server.infra.dao.dataobject.StatisticsDO;
import com.antgroup.openspg.server.infra.dao.repository.common.convertor.StatisticsConvertor;
import com.antgroup.openspgapp.core.reasoner.service.repository.StatisticsRepository;
import com.antgroup.openspgapp.infra.dao.mapper.StatisticsDOMapper;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

@Repository
public class StatisticsRepositoryImpl implements StatisticsRepository {
  @Autowired private StatisticsDOMapper statisticsDOMapper;

  @Override
  public Long insert(Statistics record) {
    StatisticsDO statisticsDO = StatisticsConvertor.toDO(record);
    this.statisticsDOMapper.insert(statisticsDO);
    statisticsDO.setId(statisticsDO.getId());
    return statisticsDO.getId();
  }

  @Override
  public int deleteById(Long id) {
    return this.statisticsDOMapper.deleteById(id);
  }

  @Override
  public Long update(Statistics record) {
    return this.statisticsDOMapper.update(StatisticsConvertor.toDO(record));
  }

  @Override
  public Statistics getById(Long id) {
    return StatisticsConvertor.toModel(this.statisticsDOMapper.getById(id));
  }

  @Override
  public List<Statistics> query(StatisticsQuery record) {
    return StatisticsConvertor.toModelList(this.statisticsDOMapper.query(record));
  }

  @Override
  public List<Statistics> queryMonth(StatisticsQuery record) {
    return StatisticsConvertor.toModelList(this.statisticsDOMapper.queryMonth(record));
  }

  @Override
  public int batchInsert(List<Statistics> records) {
    return this.statisticsDOMapper.batchInsert(StatisticsConvertor.toDOList(records));
  }
}
