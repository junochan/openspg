package com.antgroup.openspgapp.api.http.common;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.antgroup.openspg.common.util.DateTimeUtils;
import com.antgroup.openspg.common.util.enums.ProjectTagEnum;
import com.antgroup.openspg.common.util.exception.ChatException;
import com.antgroup.openspg.common.util.exception.SpgException;
import com.antgroup.openspg.common.util.exception.message.SpgMessageEnum;
import com.antgroup.openspg.server.api.http.server.HttpResult;
import com.antgroup.openspg.server.biz.common.util.AssertUtils;
import com.antgroup.openspg.server.common.model.project.Project;
import com.antgroup.openspg.server.common.model.retrieval.Retrieval;
import com.antgroup.openspg.server.common.service.retrieval.RetrievalService;
import com.antgroup.openspgapp.biz.reasoner.DialogManager;
import com.antgroup.openspgapp.biz.reasoner.SessionManager;
import com.antgroup.openspgapp.biz.reasoner.TaskManager;
import com.antgroup.openspgapp.common.model.data.dto.ChatStreamData;
import com.antgroup.openspgapp.common.service.project.AppProjectManager;
import com.antgroup.openspgapp.core.reasoner.model.Session;
import com.antgroup.openspgapp.core.reasoner.model.task.StatusEnum;
import com.antgroup.openspgapp.core.reasoner.model.task.Task;
import com.google.common.collect.Lists;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletResponse;
import org.apache.catalina.connector.ClientAbortException;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ChatManager {
  private static final Logger log = LoggerFactory.getLogger("SERVICE-COMPLETION");
  @Autowired private DialogManager dialogManager;
  @Autowired private TaskManager taskManager;
  @Autowired private AppProjectManager appProjectManager;
  @Autowired private SessionManager sessionManager;
  @Autowired private RetrievalService retrievalService;
  private static final List<StatusEnum> TASK_NOT_FINISH_STATUS =
      Lists.newArrayList(
          new StatusEnum[] {StatusEnum.INIT, StatusEnum.RUNNING, StatusEnum.EXTRACTING});

  @Value("${chat_output_interval_ms:500}")
  private Long chatOutputInterval;

  @Value("${chat_timeout_seconds:600}")
  private Long chatTimeoutSeconds;

  @Value("${update_timeout_seconds:300}")
  private Long updateTimeoutSeconds;

  public void doChat(
      HttpServletResponse response,
      Long appId,
      Long sessionId,
      List<Map<String, Object>> prompts,
      Boolean thinkEnabled,
      Boolean searchEnabled)
      throws IOException {
    Task task = null;
    long start = System.currentTimeMillis();

    try {
      Session query = this.sessionManager.query(sessionId);
      if (query == null || !Objects.equals(query.getProjectId(), appId)) {
        log.warn("The session id or app id is incorrect");
        throw new IllegalArgumentException("The session id or app id is incorrect");
      }

      String question = this.extractQuestionFromPrompts(prompts);
      JSONObject message = new JSONObject();
      HashMap map = new HashMap();
      if (thinkEnabled == null) {
        thinkEnabled = true;
      }

      map.put("thinking_enabled", thinkEnabled);
      map.put("search_enabled", searchEnabled);
      Map hashMap = this.fillQaParam(appId, map);
      log.info("map:" + JSON.toJSONString(hashMap));
      task =
          this.dialogManager.submit(
              null, sessionId, question, question, message.toJSONString(), hashMap);
      task = this.streamToPage(task, response, thinkEnabled);
    } catch (ClientAbortException var22) {
      log.warn(
          task == null
              ? null
              : task.getId()
                  + "-chat client abort chat,status:"
                  + (null != task ? task.getStatus() : null),
          var22);
      this.updateTaskStatus(task, StatusEnum.CANCELED);
    } catch (TimeoutException var23) {
      log.error(
          task == null
              ? null
              : task.getId() + "-chat timeout,status:" + (null != task ? task.getStatus() : null),
          var23);
      this.updateTaskStatus(task, StatusEnum.TIMEOUT);
      response
          .getOutputStream()
          .write("data: [TIMEOUT]\n\n".getBytes(StandardCharsets.UTF_8.name()));
      response.getOutputStream().flush();
    } catch (ChatException var24) {
      log.warn(
          task == null
              ? null
              : task.getId() + "-chat kag error,status:" + (null != task ? task.getStatus() : null),
          var24);
      response.getOutputStream().write("data: [ERROR]\n\n".getBytes(StandardCharsets.UTF_8.name()));
      response.getOutputStream().flush();
    } catch (SpgException var25) {
      log.error(
          task == null
              ? null
              : task.getId()
                  + "-chat spg failed,status:"
                  + (null != task ? task.getStatus() : null),
          var25);
      HttpResult result = new HttpResult();
      result.setSuccess(false);
      result.setErrorMsg(var25.getMessage());
      result.setErrorCode(var25.getCode());
      String line = "data: " + JSON.toJSONString(result) + "\n\n";
      this.streamOutput(response, line);
      this.sleepBeforeNextStep(1000L);
    } catch (Exception var26) {
      log.error(
          task == null
              ? null
              : task.getId() + "-chat failed,status:" + (null != task ? task.getStatus() : null),
          var26);
      HttpResult resultx = new HttpResult();
      resultx.setSuccess(false);
      resultx.setErrorMsg(var26.getMessage());
      String linex = "data: " + JSON.toJSONString(resultx) + "\n\n";
      this.streamOutput(response, linex);
      this.sleepBeforeNextStep(1000L);
    } finally {
      log.info(
          "{}-monitor-doChat-appId[{}]-status[{}]-cost[{}]",
          new Object[] {
            task == null ? null : task.getId(),
            appId,
            task == null ? null : task.getStatus(),
            System.currentTimeMillis() - start
          });
      response.getOutputStream().close();
    }
  }

  public String extractQuestionFromPrompts(List<Map<String, Object>> prompts)
      throws IllegalArgumentException {
    for (Map<String, Object> prompt : prompts) {
      String type = (String) prompt.get("type");
      String content = (String) prompt.get("content");
      if (type.equalsIgnoreCase("text") && StringUtils.isNotBlank(content)) {
        return content;
      }
    }

    log.warn("extractQuestionFromPrompts failed, prompts: {}", JSON.toJSONString(prompts));
    throw new IllegalArgumentException("Missing question text content");
  }

  private Map fillQaParam(Long appId, HashMap map) {
    String usePipeline = "default_pipeline";
    Object think = map.get("thinking_enabled");
    Object search = map.get("search_enabled");
    if (null != think && (Boolean) think) {
      usePipeline = "think_pipeline";
    }

    map = new HashMap();
    JSONObject config = this.appProjectManager.getAppChatConfigAndCheck(appId);
    JSONArray kb = config.getJSONArray("kb");

    for (int i = 0; i < kb.size(); i++) {
      JSONObject pro = kb.getJSONObject(i);
      Long projectId = pro.getLong("id");
      Project project = this.appProjectManager.queryById(projectId);
      pro.put("namespace", project.getNamespace());
      List<Retrieval> retrievalList = this.retrievalService.getRetrievalByProjectId(projectId);
      if (CollectionUtils.isNotEmpty(retrievalList)) {
        pro.put(
            "index_list",
            retrievalList.stream().map(Retrieval::getName).collect(Collectors.toSet()));
      }

      if (ProjectTagEnum.PUBLIC_NET.name().equalsIgnoreCase(project.getTag())) {
        usePipeline = "mcp_pipeline";
        JSONObject mcpServers = pro.getJSONObject("mcp_servers");
        if (null != mcpServers) {
          for (Entry<String, Object> entry : mcpServers.entrySet()) {
            Object value = entry.getValue();
            JSONObject json = JSONObject.parseObject(value.toString());
            json.put("description", project.getDescription());
            mcpServers.put(entry.getKey(), json);
          }

          pro.put("mcp_servers", mcpServers);
        }
      }
    }

    JSONObject chat = config.getJSONObject("chat");
    if (chat != null && !"kag_thinker_pipeline".equals(chat.getString("ename"))) {
      chat.put("thinking_enabled", think);
      chat.put("search_enabled", search);
      chat.put("ename", usePipeline);
    }

    config.put("chat", chat);
    map.put("config", config);
    return map;
  }

  private Task streamToPage(Task task, HttpServletResponse response, Boolean thinkEnabled)
      throws Exception {
    Long id = task.getId();
    AssertUtils.assertParamObjectIsNotNull("id", id);
    ChatStreamData output = new ChatStreamData(id);
    output.setStartTime(DateTimeUtils.getDate2Str("yyyy-MM-dd HH:mm:ss", task.getGmtCreate()));
    boolean running = true;
    boolean thinkFinish = !thinkEnabled;
    int pointer = 1;
    int add = 3;
    Long sleepCount = 0L;
    int loop = 0;
    boolean isTaskFinish = false;
    Instant startTime = Instant.now();
    Date lastUpdateTime = new Date();
    Long lastOutputTime = null;
    String think = "";
    String answer = "";
    Task latestTask = null;
    ChatStreamData latestData = new ChatStreamData();
    long start = 0L;

    do {
      start = System.currentTimeMillis();
      loop++;
      if (latestTask != null) {
        task = latestTask;
        lastUpdateTime = latestTask.getGmtModified();
        if (think != null
            && latestData.getThink() != null
            && think.length() != latestData.getThink().length()) {
          log.info(
              latestTask.getId()
                  + "-chat-status-"
                  + latestTask.getStatus().name()
                  + "-think["
                  + think.length()
                  + "]-answer["
                  + answer.length()
                  + "]-add-["
                  + add
                  + "]-loop:"
                  + loop);
          loop = 1;
        }

        think = latestData.getThink();
        answer = latestData.getAnswer();
      }

      if (lastOutputTime != null && System.currentTimeMillis() - lastOutputTime > 10000L) {
        this.streamOutput(response, "data: \n\n");
        lastOutputTime = System.currentTimeMillis();
      }

      if (task.getStatus().equals(StatusEnum.INIT)) {
        String line = streamDataToLine(output);
        this.streamOutput(response, line);
        lastOutputTime = System.currentTimeMillis();
        this.sleepBeforeNextStep(null);
        latestTask = this.fetchTaskData(id, latestData);
      } else {
        if (task.getStatus().equals(StatusEnum.FINISH)) {
          add = 10;
          isTaskFinish = true;
          if (StringUtils.isBlank(think)) {
            thinkFinish = true;
          }
        }

        output.setThinkCost(latestData.getThinkCost() == null ? "" : latestData.getThinkCost());
        output.setReasoner(latestData.getReasoner());
        output.setSubgraph(latestData.getSubgraph());
        output.setReference(latestData.getReference());
        if (!thinkFinish) {
          if (StringUtils.isBlank(think)) {
            this.sleepBeforeNextStep(null);
            latestTask = this.fetchTaskData(id, latestData);
            continue;
          }

          if (pointer > think.length()) {
            if (!think.trim().endsWith("</think>")) {
              this.sleepBeforeNextStep(null);
              latestTask = this.fetchTaskData(id, latestData);
              continue;
            }

            thinkFinish = true;
            pointer = think.length();
          }

          if (!isTaskFinish) {
            if (pointer < think.length() - 120) {
              add = 10;
            } else {
              add = 3;
            }
          }

          String subStr = think.substring(0, pointer);
          output.setThink(subStr);
          if (pointer < think.length() && pointer + add > think.length()) {
            pointer = think.length();
          } else {
            pointer += add;
          }

          if (thinkFinish) {
            pointer = 1;
          }
        } else {
          if (StringUtils.isBlank(answer) && !task.getStatus().equals(StatusEnum.FINISH)) {
            this.sleepBeforeNextStep(null);
            latestTask = this.fetchTaskData(id, latestData);
            continue;
          }

          if (answer == null) {
            answer = "";
          }

          if (pointer > answer.length()) {
            running = TASK_NOT_FINISH_STATUS.contains(task.getStatus());
            if (running) {
              this.sleepBeforeNextStep(null);
              latestTask = this.fetchTaskData(id, latestData);
              continue;
            }

            pointer = answer.length();
          }

          if (!isTaskFinish) {
            if (pointer < answer.length() - 120) {
              add = 10;
            } else {
              add = 3;
            }
          }

          String subStrx = answer.substring(0, pointer);
          output.setThink(think);
          output.setAnswer(subStrx);
          if (pointer < answer.length() && pointer + add > answer.length()) {
            pointer = answer.length();
          } else {
            pointer += add;
          }
        }

        String line = streamDataToLine(output);
        this.streamOutput(response, line);
        lastOutputTime = System.currentTimeMillis();
        if (task.getStatus().equals(StatusEnum.FINISH)) {
          sleepCount = sleepCount + 50L;
          this.sleepBeforeNextStep(50L);
        } else {
          sleepCount = sleepCount + 100L;
          this.sleepBeforeNextStep(100L);
        }

        log.info(
            "{}-chat-status-{}-cost[{}]-line[{}]-think[{}]-answer[{}]-subgraph[{}]-refer[{}]-add-[{}]-pointer:{}",
            new Object[] {
              task.getId(),
              task.getStatus().name(),
              System.currentTimeMillis() - start,
              line.length(),
              think.length(),
              answer == null ? 0 : answer.length(),
              this.getListSize(output.getSubgraph()),
              this.getListSize(output.getReference()),
              add,
              pointer
            });
      }
    } while (running && this.checkTimeout(latestTask, startTime, lastUpdateTime));

    this.streamOutput(response, "data: [DONE]\n\n");
    return task;
  }

  public void streamOutput(HttpServletResponse response, String message) throws IOException {
    response.setContentType("text/event-stream;charset=UTF-8");
    response.getOutputStream().write(message.getBytes(StandardCharsets.UTF_8.name()));
    response.getOutputStream().flush();
  }

  public static String streamDataToLine(ChatStreamData streamData) {
    return "data: " + JSON.toJSONString(streamData) + "\n\n";
  }

  private void updateTaskStatus(Task task, StatusEnum statusEnum) {
    if (task != null) {
      task.setStatus(statusEnum);
      int update = this.taskManager.update(task);
      log.warn(
          "{}-chat abort or timeout, task status update status={}|result={}",
          new Object[] {task.getId(), statusEnum, update});
    }
  }

  private boolean checkTimeout(Task latestTask, Instant startTime, Date lastUpdateTime)
      throws TimeoutException {
    if (null != latestTask && StatusEnum.FINISH.equals(latestTask.getStatus())) {
      return true;
    } else {
      Instant instant = lastUpdateTime.toInstant();
      boolean updateTimeout =
          Duration.between(instant, Instant.now()).getSeconds() > this.updateTimeoutSeconds;
      boolean chatTimeout =
          Duration.between(startTime, Instant.now()).getSeconds() > this.chatTimeoutSeconds;
      if (!updateTimeout && !chatTimeout) {
        return true;
      } else {
        log.warn(
            "{}-chat think timeout, updateTimeout={},chatTimeout={}",
            new Object[] {latestTask.getId(), updateTimeout, chatTimeout});
        throw new TimeoutException("chat timeout");
      }
    }
  }

  private Task fetchTaskData(Long id, ChatStreamData chatStreamData) {
    Task result = this.taskManager.query(id);
    if (null != result && !StatusEnum.ERROR.equals(result.getStatus())) {
      try {
        JSONObject jsonObject = JSON.parseObject(result.getResultMessage());
        chatStreamData.setAnswer(jsonObject.getString("answer"));
        chatStreamData.setThink(jsonObject.getString("think"));
        JSONObject metrics = jsonObject.getJSONObject("metrics");
        if (metrics != null) {
          chatStreamData.setThinkCost(metrics.getString("thinkCost"));
        }

        chatStreamData.setReasoner(jsonObject.getString("reasoner"));
        JSONArray subgraph = jsonObject.getJSONArray("subgraph");
        if (subgraph != null) {
          chatStreamData.setSubgraph(subgraph.toJavaList(JSONObject.class));
        }

        JSONArray reference = jsonObject.getJSONArray("reference");
        if (reference != null) {
          chatStreamData.setReference(reference.toJavaList(JSONObject.class));
        }

        log.info(
            "{}-chat fetchTaskData success[{}|{}]:think length:[{}],answer length:[{}],subgraph size:[{}], reference length:[{}]",
            new Object[] {
              id,
              result.getStatus(),
              DateTimeUtils.getDate2Str("yyyy-MM-dd HH:mm:ss", result.getGmtModified()),
              StringUtils.length(chatStreamData.getThink()),
              StringUtils.length(chatStreamData.getAnswer()),
              CollectionUtils.isEmpty(chatStreamData.getSubgraph())
                  ? 0
                  : chatStreamData.getSubgraph().size(),
              CollectionUtils.isEmpty(chatStreamData.getReference())
                  ? 0
                  : chatStreamData.getReference().size()
            });
      } catch (Exception var8) {
        log.warn(
            "{}-chat fetchTaskData failed,{},{} ",
            new Object[] {id, result.getResultMessage(), var8.getMessage()});
      }

      return result;
    } else {
      log.info(
          "{}-chat kag status error fetch result[{}]",
          id,
          result == null ? "null" : result.getStatus());
      throw new ChatException(SpgMessageEnum.KAG_ERROR);
    }
  }

  public void sleepBeforeNextStep(Long sleepTime) {
    try {
      sleepTime = sleepTime == null ? this.chatOutputInterval : sleepTime;
      Thread.sleep(sleepTime);
    } catch (InterruptedException var3) {
      log.warn("doInputSleep failed, {}", var3.getMessage());
      Thread.currentThread().interrupt();
    }
  }

  private long getListSize(List<JSONObject> list) {
    if (list != null && !list.isEmpty()) {
      long size = 0L;

      for (JSONObject jsonObject : list) {
        size += jsonObject.toJSONString().length();
      }

      return size;
    } else {
      return 0L;
    }
  }
}
