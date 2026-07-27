package com.antgroup.openspgapp.biz.common.scheduler.service.handle;

import com.alibaba.fastjson.JSONObject;
import com.antgroup.openspg.server.common.model.scheduler.SchedulerEnum.TaskStatus;
import com.antgroup.openspg.server.core.scheduler.model.service.SchedulerHandlerResult;
import com.antgroup.openspg.server.core.scheduler.service.handler.SchedulerHandler;
import com.antgroup.openspgapp.biz.common.scheduler.service.engine.StatisticsDataService;
import java.util.Date;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component("executeStatisticsScheduleHandler")
public class ExecuteStatisticsScheduleHandler implements SchedulerHandler {
  private static final Logger log = LoggerFactory.getLogger(ExecuteStatisticsScheduleHandler.class);
  @Autowired private StatisticsDataService statisticsDataService;

  public SchedulerHandlerResult process(JSONObject params) {
    log.info("run {} start", this.getClass().getSimpleName());
    long startTime = System.currentTimeMillis();

    try {
      Date currentDate = new Date();
      Date yesterday = DateUtils.addDays(currentDate, -1);
      String statisticalDate =
          com.antgroup.openspg.reasoner.udf.utils.DateUtils.format(yesterday, "yyyy-MM-dd");
      this.statisticsDataService.statisticsData(statisticalDate);
      Long time = System.currentTimeMillis() - startTime;
      log.info("run {} end time:{}", this.getClass().getSimpleName(), time);
      return new SchedulerHandlerResult(TaskStatus.FINISH, TaskStatus.FINISH.name());
    } catch (Exception var8) {
      log.error("run {} Exception", this.getClass().getSimpleName(), var8);
      return new SchedulerHandlerResult(TaskStatus.ERROR, ExceptionUtils.getStackTrace(var8));
    }
  }

  public Long getPeriod() {
    return 86400L;
  }
}
