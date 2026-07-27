package com.antgroup.openspgapp.biz.reasoner.impl;

import com.antgroup.openspg.common.util.DateTimeUtils;
import com.antgroup.openspg.common.util.enums.StatisticsTypeEnum;
import com.antgroup.openspg.server.common.model.statistics.Statistics;
import com.antgroup.openspg.server.common.model.statistics.StatisticsInfo;
import com.antgroup.openspg.server.common.model.statistics.StatisticsQuery;
import com.antgroup.openspg.server.common.model.statistics.StatisticsTotal;
import com.antgroup.openspgapp.biz.reasoner.StatisticsManager;
import com.antgroup.openspgapp.core.reasoner.service.StatisticsService;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class StatisticsManagerImpl implements StatisticsManager {
  @Autowired private StatisticsService statisticsService;

  @Override
  public Map<String, Object> getStatisticsInfo(
      String resourceTag, String resourceId, String startTime, String endTime) {
    StatisticsQuery query = new StatisticsQuery();
    query.setResourceTag(resourceTag);
    query.setResourceId(resourceId);
    query.setStartTime(startTime);
    query.setEndTime(endTime);
    long months = DateTimeUtils.getMonthDifferenceFromDates(startTime, endTime);
    List<Statistics> statisticsList;
    List<String> dateList;
    if (months > 6L) {
      statisticsList = this.statisticsService.queryMonth(query);
      dateList = DateTimeUtils.getMonthsBetweenRange(startTime, endTime);
    } else {
      statisticsList = this.statisticsService.query(query);
      dateList = DateTimeUtils.getDatesBetweenRange(startTime, endTime);
    }

    Map<String, StatisticsInfo> statisticsMap = new HashMap<>(dateList.size());
    dateList.forEach(
        date -> {
          StatisticsInfo var10000 = statisticsMap.put(date, new StatisticsInfo(date));
        });
    Map<String, List<Statistics>> statisticsListMap =
        statisticsList.stream().collect(Collectors.groupingBy(Statistics::getStatisticsDate));
    StatisticsTotal statisticsTotal = new StatisticsTotal();

    for (Entry<String, List<Statistics>> entry : statisticsListMap.entrySet()) {
      StatisticsInfo statisticsInfo = this.toStatisticsInfo(entry.getValue());
      statisticsInfo.setStatisticsDate(entry.getKey());
      statisticsMap.put(entry.getKey(), statisticsInfo);
      statisticsTotal.setUserTotal(statisticsTotal.getUserTotal() + statisticsInfo.getUserNum());
      statisticsTotal.setChatTotal(statisticsTotal.getChatTotal() + statisticsInfo.getChatNum());
      statisticsTotal.setTokensTotal(statisticsTotal.getTokensTotal() + statisticsInfo.getTokens());
      statisticsTotal.setUpTotal(statisticsTotal.getUpTotal() + statisticsInfo.getUpNum());
      statisticsTotal.setDownTotal(statisticsTotal.getDownTotal() + statisticsInfo.getDownNum());
    }

    List<StatisticsInfo> statisticsInfos =
        statisticsMap.values().stream().collect(Collectors.toList());
    statisticsInfos.sort(Comparator.comparing(StatisticsInfo::getStatisticsDate));
    Map<String, Object> result = new HashMap<>(2);
    result.put("details", statisticsInfos);
    result.put("total", statisticsTotal);
    return result;
  }

  private StatisticsInfo toStatisticsInfo(List<Statistics> statisticsList) {
    StatisticsInfo statisticsInfo = new StatisticsInfo();

    for (Statistics statistics : statisticsList) {
      switch (StatisticsTypeEnum.getStatisticsType(statistics.getStatisticsType())) {
        case USER_STATISTICS:
          statisticsInfo.setUserNum(statistics.getNum());
          break;
        case NORMAL_CHAT_STATISTICS:
          statisticsInfo.setNormalChatNum(statistics.getNum());
          break;
        case DEBUG_CHAT_STATISTICS:
          statisticsInfo.setDebugChatNum(statistics.getNum());
          break;
        case API_CHAT_STATISTICS:
          statisticsInfo.setApiChatNum(statistics.getNum());
          break;
        case CHAT_STATISTICS:
          statisticsInfo.setChatNum(statistics.getNum());
          break;
        case TOKENS_STATISTICS:
          statisticsInfo.setTokens(statistics.getNum());
          break;
        case FEEDBACK_UP_STATISTICS:
          statisticsInfo.setUpNum(statistics.getNum());
          break;
        case FEEDBACK_DOWN_STATISTICS:
          statisticsInfo.setDownNum(statistics.getNum());
      }
    }

    return statisticsInfo;
  }
}
