package com.antgroup.openspgapp.api.http.server.statistics;

import com.antgroup.openspg.common.util.enums.ResourceTagEnum;
import com.antgroup.openspg.reasoner.udf.utils.DateUtils;
import com.antgroup.openspg.server.api.http.server.HttpBizCallback;
import com.antgroup.openspg.server.api.http.server.HttpBizTemplate;
import com.antgroup.openspg.server.api.http.server.HttpResult;
import com.antgroup.openspg.server.biz.common.util.AssertUtils;
import com.antgroup.openspg.server.common.model.exception.IllegalParamsException;
import com.antgroup.openspgapp.api.http.server.BaseController;
import com.antgroup.openspgapp.biz.common.scheduler.service.engine.StatisticsDataService;
import com.antgroup.openspgapp.biz.reasoner.StatisticsManager;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/v1/statistics"})
public class StatisticsController extends BaseController {
  @Autowired private StatisticsManager statisticsManager;
  @Autowired private StatisticsDataService statisticsDataService;

  @GetMapping
  @ResponseBody
  public HttpResult<Map<String, Object>> getStatisticsInfo(
      String resourceTag, String resourceId, String startTime, String endTime) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Map<String, Object>>() {
          public void check() {
            AssertUtils.assertParamStringIsNotBlank("resourceTag", resourceTag);
            ResourceTagEnum.getTagEnumByType(resourceTag);
            AssertUtils.assertParamStringIsNotBlank("resourceId", resourceId);
            AssertUtils.assertParamStringIsNotBlank("startTime", startTime);
            AssertUtils.assertParamStringIsNotBlank("endTime", endTime);
            Date date = DateUtils.parseDateFromStr(endTime);
            if (date.getTime() >= StatisticsController.this.getMidnightTimestamp()) {
              throw new IllegalParamsException(
                  "endTime must be less than the current day", new Object[0]);
            }
          }

          public Map<String, Object> action() {
            return StatisticsController.this.statisticsManager.getStatisticsInfo(
                resourceTag, resourceId, startTime, endTime);
          }
        });
  }

  @PostMapping
  @ResponseBody
  public HttpResult<Boolean> statisticsData(String statisticalDate) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Boolean>() {
          public void check() {
            AssertUtils.assertParamStringIsNotBlank("statisticalDate", statisticalDate);
            DateUtils.parseDateFromStr(statisticalDate);
          }

          public Boolean action() {
            StatisticsController.this.statisticsDataService.statisticsData(statisticalDate);
            return true;
          }
        });
  }

  private long getMidnightTimestamp() {
    LocalDate date = LocalDate.now();
    LocalDateTime dateTime = date.atStartOfDay();
    Instant instant = dateTime.atZone(ZoneId.systemDefault()).toInstant();
    return instant.toEpochMilli();
  }
}
