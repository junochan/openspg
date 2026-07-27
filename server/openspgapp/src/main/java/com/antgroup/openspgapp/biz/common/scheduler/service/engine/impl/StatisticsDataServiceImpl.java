package com.antgroup.openspgapp.biz.common.scheduler.service.engine.impl;

import com.antgroup.openspg.common.util.StringUtils;
import com.antgroup.openspg.common.util.enums.ResourceTagEnum;
import com.antgroup.openspg.common.util.enums.StatisticsTypeEnum;
import com.antgroup.openspg.reasoner.udf.utils.DateUtils;
import com.antgroup.openspg.server.api.facade.dto.common.request.AppRequest;
import com.antgroup.openspg.server.biz.common.AppManager;
import com.antgroup.openspg.server.common.model.app.App;
import com.antgroup.openspg.server.common.model.feedback.FeedbackStatistics;
import com.antgroup.openspg.server.common.model.statistics.Statistics;
import com.antgroup.openspg.server.common.model.statistics.StatisticsInfo;
import com.antgroup.openspgapp.biz.common.scheduler.service.engine.StatisticsDataService;
import com.antgroup.openspgapp.core.reasoner.service.FeedbackService;
import com.antgroup.openspgapp.core.reasoner.service.SessionService;
import com.antgroup.openspgapp.core.reasoner.service.StatisticsService;
import com.antgroup.openspgapp.core.reasoner.service.TaskService;
import com.antgroup.openspgapp.infra.dao.dataobject.SessionStatistics;
import com.antgroup.openspgapp.infra.dao.dataobject.TaskStatistics;
import com.google.common.collect.Lists;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

@Service
public class StatisticsDataServiceImpl implements StatisticsDataService {
  private static final Logger log = LoggerFactory.getLogger(StatisticsDataServiceImpl.class);
  @Autowired private StatisticsService statisticsService;
  @Autowired private AppManager appManager;
  @Autowired private SessionService sessionService;
  @Autowired private TaskService taskService;
  @Autowired private FeedbackService feedbackService;

  @Override
  public void statisticsData(String statisticalDate) {
    Date currentDate = new Date();
    Date yesterday = DateUtils.parseDateFromStr(statisticalDate);
    String statisticsDate = DateUtils.format(yesterday, "yyyy-MM-dd");
    String userNo = "system";
    List<App> apps = this.appManager.queryPage(new AppRequest(), 0L, 10000L);
    if (CollectionUtils.isEmpty(apps)) {
      log.info("app is null，scheduler end");
    } else {
      StatisticsInfo statisticsTotalInfo = new StatisticsInfo();
      List<Long> appIds = apps.stream().<Long>map(App::getId).collect(Collectors.toList());

      for (List<Long> appIdList : Lists.partition(appIds, 20)) {
        List<SessionStatistics> sessionStatisticsList =
            this.sessionService.countUserUses(appIdList, yesterday);
        Map<Long, SessionStatistics> sessionMap =
            sessionStatisticsList.stream()
                .collect(
                    Collectors.toMap(
                        SessionStatistics::getAppId, statistics -> (SessionStatistics) statistics));
        List<TaskStatistics> taskStatisticsList =
            this.taskService.countTaskType(appIdList, yesterday);
        Map<Long, TaskStatistics> taskMap =
            taskStatisticsList.stream()
                .collect(
                    Collectors.toMap(
                        TaskStatistics::getAppId, statistics -> (TaskStatistics) statistics));
        List<FeedbackStatistics> feedbackStatisticsList =
            this.feedbackService.countQAReactionType(appIdList, yesterday);
        Map<String, FeedbackStatistics> feedbackMap =
            feedbackStatisticsList.stream()
                .collect(
                    Collectors.toMap(
                        FeedbackStatistics::getOneCategory,
                        statistics -> (FeedbackStatistics) statistics));
        List<Statistics> addList = Lists.newArrayList();

        for (Long appId : appIdList) {
          Long userNum = sessionMap.containsKey(appId) ? sessionMap.get(appId).getUserNum() : 0L;
          TaskStatistics taskStatistics =
              taskMap.containsKey(appId) ? taskMap.get(appId) : new TaskStatistics();
          Long chatNum =
              taskStatistics.getApiChatNum()
                  + taskStatistics.getDebugChatNum()
                  + taskStatistics.getNormalChatNum();
          Long tokens = 0L;
          String appIdStr = String.valueOf(appId);
          FeedbackStatistics feedbackStatistics =
              feedbackMap.containsKey(appIdStr)
                  ? feedbackMap.get(appIdStr)
                  : new FeedbackStatistics();
          StatisticsInfo statisticsInfo =
              new StatisticsInfo(
                  userNum,
                  taskStatistics.getNormalChatNum(),
                  taskStatistics.getDebugChatNum(),
                  taskStatistics.getApiChatNum(),
                  chatNum,
                  tokens,
                  feedbackStatistics.getUpNum(),
                  feedbackStatistics.getDownNum());
          this.accumulationStatisticsInfo(
              statisticsTotalInfo, taskStatistics, chatNum, tokens, feedbackStatistics);
          this.addStatisticsList(
              ResourceTagEnum.APP,
              statisticsInfo,
              appIdStr,
              currentDate,
              statisticsDate,
              userNo,
              addList);
        }

        try {
          int addNum = this.statisticsService.batchInsert(addList);
          if (addNum != addList.size()) {
            log.error(
                "statisticsData error, appId: {}, addNum: {}, addListSize: {}",
                new Object[] {StringUtils.join(new List[] {appIdList}), addNum, addList.size()});
          }
        } catch (DuplicateKeyException var28) {
          log.error(
              "statisticsData error, appId: {}, DuplicateKeyException",
              StringUtils.join(new List[] {appIdList}),
              var28);
        }
      }

      List<Statistics> addList = Lists.newArrayList();
      Long userNum = this.sessionService.countAllUserUses(yesterday);
      statisticsTotalInfo.setUserNum(userNum);
      this.addStatisticsList(
          ResourceTagEnum.PLATFORM,
          statisticsTotalInfo,
          "0",
          currentDate,
          statisticsDate,
          userNo,
          addList);
      int addNum = this.statisticsService.batchInsert(addList);
      if (addNum != addList.size()) {
        log.error(
            "statisticsData error, platform, addNum: {}, addListSize: {}", addNum, addList.size());
      }
    }
  }

  private void addStatisticsList(
      ResourceTagEnum resourceTagEnum,
      StatisticsInfo statisticsInfo,
      String appIdStr,
      Date date,
      String statisticsDate,
      String userNo,
      List<Statistics> addList) {
    Map<String, Long> statisticsMap = new HashMap<>(8);
    statisticsMap.put(StatisticsTypeEnum.USER_STATISTICS.name(), statisticsInfo.getUserNum());
    statisticsMap.put(
        StatisticsTypeEnum.NORMAL_CHAT_STATISTICS.name(), statisticsInfo.getNormalChatNum());
    statisticsMap.put(
        StatisticsTypeEnum.DEBUG_CHAT_STATISTICS.name(), statisticsInfo.getDebugChatNum());
    statisticsMap.put(
        StatisticsTypeEnum.API_CHAT_STATISTICS.name(), statisticsInfo.getApiChatNum());
    statisticsMap.put(StatisticsTypeEnum.CHAT_STATISTICS.name(), statisticsInfo.getChatNum());
    statisticsMap.put(StatisticsTypeEnum.TOKENS_STATISTICS.name(), statisticsInfo.getTokens());
    statisticsMap.put(StatisticsTypeEnum.FEEDBACK_UP_STATISTICS.name(), statisticsInfo.getUpNum());
    statisticsMap.put(
        StatisticsTypeEnum.FEEDBACK_DOWN_STATISTICS.name(), statisticsInfo.getDownNum());

    for (String statisticsType : statisticsMap.keySet()) {
      Long value = statisticsMap.get(statisticsType);
      Statistics statistics =
          new Statistics(
              date,
              userNo,
              resourceTagEnum.name(),
              appIdStr,
              statisticsType,
              statisticsDate,
              value);
      addList.add(statistics);
    }
  }

  private void accumulationStatisticsInfo(
      StatisticsInfo statisticsInfo,
      TaskStatistics taskStatistics,
      Long chatNum,
      Long tokens,
      FeedbackStatistics feedbackStatistics) {
    statisticsInfo.setNormalChatNum(
        statisticsInfo.getNormalChatNum() + taskStatistics.getNormalChatNum());
    statisticsInfo.setDebugChatNum(
        statisticsInfo.getDebugChatNum() + taskStatistics.getDebugChatNum());
    statisticsInfo.setApiChatNum(statisticsInfo.getApiChatNum() + taskStatistics.getApiChatNum());
    statisticsInfo.setChatNum(statisticsInfo.getChatNum() + chatNum);
    statisticsInfo.setTokens(statisticsInfo.getTokens() + tokens);
    statisticsInfo.setUpNum(statisticsInfo.getUpNum() + feedbackStatistics.getUpNum());
    statisticsInfo.setDownNum(statisticsInfo.getDownNum() + feedbackStatistics.getDownNum());
  }
}
