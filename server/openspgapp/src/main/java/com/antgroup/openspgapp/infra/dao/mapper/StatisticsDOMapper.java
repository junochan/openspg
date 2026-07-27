package com.antgroup.openspgapp.infra.dao.mapper;

import com.antgroup.openspg.server.common.model.statistics.StatisticsQuery;
import com.antgroup.openspg.server.infra.dao.dataobject.StatisticsDO;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface StatisticsDOMapper {
  Long insert(StatisticsDO record);

  int deleteById(Long id);

  Long update(StatisticsDO record);

  StatisticsDO getById(Long id);

  List<StatisticsDO> query(StatisticsQuery record);

  List<StatisticsDO> queryMonth(StatisticsQuery record);

  int batchInsert(@Param("records") List<StatisticsDO> records);
}
