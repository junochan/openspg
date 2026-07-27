package com.antgroup.openspgapp.api.http.open.chat;

import com.alibaba.fastjson.JSON;
import com.antgroup.openspg.common.constants.SpgAppConstant;
import com.antgroup.openspg.common.util.enums.SessionTypeEnum;
import com.antgroup.openspg.common.util.exception.SpgException;
import com.antgroup.openspg.common.util.exception.message.SpgMessageEnum;
import com.antgroup.openspg.server.api.http.server.HttpBizCallback;
import com.antgroup.openspg.server.api.http.server.HttpBizTemplate;
import com.antgroup.openspg.server.api.http.server.HttpResult;
import com.antgroup.openspg.server.biz.common.RefManager;
import com.antgroup.openspg.server.biz.common.util.AssertUtils;
import com.antgroup.openspg.server.common.model.exception.IllegalParamsException;
import com.antgroup.openspg.server.common.model.ref.RefInfo;
import com.antgroup.openspg.server.common.model.ref.RefTypeEnum;
import com.antgroup.openspg.server.common.model.ref.RefedTypeEnum;
import com.antgroup.openspgapp.api.http.common.ChatManager;
import com.antgroup.openspgapp.api.http.server.reasoner.Utils;
import com.antgroup.openspgapp.biz.reasoner.SessionManager;
import com.antgroup.openspgapp.biz.reasoner.TaskManager;
import com.antgroup.openspgapp.core.reasoner.model.Session;
import com.antgroup.openspgapp.core.reasoner.model.task.StatusEnum;
import com.antgroup.openspgapp.core.reasoner.model.task.Task;
import com.antgroup.openspgapp.server.api.facade.dto.Page;
import com.antgroup.openspgapp.server.api.facade.dto.reasoner.session.CreateSessionRequest;
import com.antgroup.openspgapp.server.api.facade.dto.reasoner.session.SessionResponse;
import com.antgroup.openspgapp.server.api.facade.dto.reasoner.session.UpdateSessionRequest;
import com.antgroup.openspgapp.server.api.facade.dto.reasoner.task.TaskResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"api/v1/chat"})
public class ApiChatController {
  private static final Logger log = LoggerFactory.getLogger("SERVICE-COMPLETION");
  @Autowired private RefManager refManager;
  @Autowired private SessionManager sessionManager;
  @Autowired private ChatManager chatManager;
  @Autowired private TaskManager taskManager;

  @PostMapping({"/session/create"})
  @ResponseBody
  public HttpResult<SessionResponse> sessionCreate(
      HttpServletRequest httpServletRequest, @RequestBody CreateSessionRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<SessionResponse>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("request", request);
            AssertUtils.assertParamObjectIsNotNull("name", request.getName());
            AssertUtils.assertParamObjectIsNotNull("userNo", request.getUserNo());
            if (!SpgAppConstant.ACCOUNT_PATTERN.matcher(request.getUserNo()).matches()) {
              throw new IllegalParamsException(
                  "account(userNo) length is 6-20, only support letters,numbers and underscores",
                  new Object[0]);
            } else {
              request.setType(SessionTypeEnum.API.name());
              request.setAppId((Long) httpServletRequest.getAttribute("app_id"));
            }
          }

          public SessionResponse action() {
            Session session =
                new Session(
                    null,
                    request.getAppId(),
                    request.getUserNo(),
                    request.getName(),
                    request.getDescription());
            session.setType(request.getType());
            session = ApiChatController.this.sessionManager.createSession(session);
            return Utils.convert(session);
          }
        });
  }

  @DeleteMapping({"/session/{sessionId}"})
  @ResponseBody
  public HttpResult<Integer> sessionDelete(@PathVariable Long sessionId) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Integer>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("sessionId", sessionId);
            ApiChatController.this.checkApiSession(sessionId);
          }

          public Integer action() {
            Session session = new Session(sessionId, null, null, null, null);
            int cnt = ApiChatController.this.sessionManager.deleteSession(session);
            if (cnt <= 0) {
              throw new RuntimeException("delete session failed");
            } else {
              return cnt;
            }
          }
        });
  }

  @PutMapping({"/session/{sessionId}"})
  @ResponseBody
  public HttpResult<Integer> sessionUpdate(
      @PathVariable Long sessionId, @RequestBody UpdateSessionRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Integer>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("request", request);
            AssertUtils.assertParamObjectIsNotNull("id", sessionId);
            AssertUtils.assertParamObjectIsNotNull("name", request.getName());
            ApiChatController.this.checkApiSession(sessionId);
            request.setId(sessionId);
            request.setType(SessionTypeEnum.API.name());
          }

          public Integer action() {
            Session session =
                new Session(
                    request.getId(), null, null, request.getName(), request.getDescription());
            int cnt = ApiChatController.this.sessionManager.updateSession(session);
            if (cnt <= 0) {
              throw new RuntimeException("update session failed");
            } else {
              return cnt;
            }
          }
        });
  }

  private void checkApiSession(Long sessionId) {
    Session query = this.sessionManager.query(sessionId);
    if (query == null) {
      throw new IllegalParamsException(
          "The session corresponding to sessionId does not exist.", new Object[0]);
    } else if (!SessionTypeEnum.API.name().equals(query.getType())) {
      throw new IllegalParamsException(
          "The API interface currently only allows operations on sessions created by the API.",
          new Object[0]);
    }
  }

  @GetMapping({"/session/list"})
  @ResponseBody
  public HttpResult<Page<List<SessionResponse>>> sessionList(
      HttpServletRequest httpServletRequest,
      Long pageNo,
      Long pageSize,
      String userNo,
      String keyword) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Page<List<SessionResponse>>>() {
          long pNo = 1L;
          long pSize = 10L;

          public void check() {
            AssertUtils.assertParamObjectIsNotNull("userNo", userNo);
            if (pageNo != null && pageNo > 0L) {
              this.pNo = pageNo;
            }

            if (pageSize != null && pageSize > 0L) {
              this.pSize = pageSize;
            }
          }

          public Page<List<SessionResponse>> action() {
            Long appId = (Long) httpServletRequest.getAttribute("app_id");
            String sessionType = SessionTypeEnum.API.name();
            Long count =
                ApiChatController.this.sessionManager.queryPageCount(
                    appId, userNo, sessionType, keyword);
            List<Session> sessions =
                ApiChatController.this.sessionManager.queryPage(
                    appId, userNo, sessionType, keyword, this.pNo, this.pSize);
            Page<List<SessionResponse>> page = new Page<>();
            page.setTotal(count);
            page.setPageSize(this.pSize);
            page.setPageNo(this.pNo);
            page.setData(sessions.stream().map(Utils::convert).collect(Collectors.toList()));
            return page;
          }
        });
  }

  @GetMapping({"/session/{sessionId}"})
  @ResponseBody
  public HttpResult<Page<List<TaskResponse>>> list(
      @PathVariable Long sessionId, Long pageNo, Long pageSize, String userNo, String keyword) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Page<List<TaskResponse>>>() {
          long pNo = 1L;
          long pSize = 10L;

          public void check() {
            AssertUtils.assertParamObjectIsNotNull("sessionId", sessionId);
            if (pageNo != null && pageNo > 0L) {
              this.pNo = pageNo;
            }

            if (pageSize != null && pageSize > 0L) {
              this.pSize = pageSize;
            }
          }

          public Page<List<TaskResponse>> action() {
            long count =
                ApiChatController.this.taskManager.queryPageCount(sessionId, userNo, keyword);
            List<Task> taskList =
                ApiChatController.this.taskManager.queryPage(
                    sessionId, userNo, keyword, this.pNo, this.pSize);
            LocalDateTime now = LocalDateTime.now();
            taskList.forEach(
                task -> {
                  LocalDateTime gmtModified =
                      task.getGmtModified()
                          .toInstant()
                          .atZone(ZoneId.systemDefault())
                          .toLocalDateTime();
                  if (StatusEnum.RUNNING.equals(task.getStatus())
                      && ChronoUnit.MINUTES.between(gmtModified, now) > 5L) {
                    task.setStatus(StatusEnum.TIMEOUT);
                  }
                });
            Page<List<TaskResponse>> page = new Page<>();
            page.setTotal(count);
            page.setPageSize(pageSize);
            page.setPageNo(pageNo);
            page.setData(taskList.stream().map(Utils::convert).collect(Collectors.toList()));
            return page;
          }
        });
  }

  @PostMapping({"/completions"})
  public void completions(
      HttpServletRequest httpServletRequest,
      HttpServletResponse response,
      @RequestBody Map<String, Object> params)
      throws IOException {
    try {
      Long appId = this.getAppId(httpServletRequest);
      Long sessionId = (Long) params.get("session_id");
      String userNo = (String) params.get("user_no");
      AssertUtils.assertParamObjectIsNotNull("app_id", appId);
      AssertUtils.assertParamIsTrue(
          "One of session_id or user_no is not null",
          sessionId != null || StringUtils.isNotBlank(userNo));
      if (StringUtils.isNotBlank(userNo)
          && !SpgAppConstant.ACCOUNT_PATTERN.matcher(userNo).matches()) {
        throw new IllegalParamsException(
            "account(userNo) length is 6-20, only support letters,numbers and underscores",
            new Object[0]);
      }

      List<Map<String, Object>> prompts = (List<Map<String, Object>>) params.get("prompt");
      Boolean thinkingEnabled = (Boolean) params.get("thinking_enabled");
      Boolean searchEnabled = (Boolean) params.get("search_enabled");
      String question = this.chatManager.extractQuestionFromPrompts(prompts);
      if (sessionId == null) {
        String summary = question;
        if (StringUtils.isNotBlank(question) && question.length() > 20) {
          summary = question.substring(0, 20);
        }

        Session session = new Session(null, appId, userNo, summary, null);
        session.setType(SessionTypeEnum.API.name());
        Session sessionRet = this.sessionManager.createSession(session);
        sessionId = sessionRet.getId();
      }

      this.chatManager.doChat(response, appId, sessionId, prompts, thinkingEnabled, searchEnabled);
    } catch (SpgException var14) {
      log.error("chat failed", var14);
      HttpResult result = new HttpResult();
      result.setSuccess(false);
      result.setErrorMsg(var14.getMessage());
      result.setErrorCode(var14.getCode());
      String line = "data: " + JSON.toJSONString(result) + "\n\n";
      this.chatManager.streamOutput(response, line);
      this.finishOutput(response);
    } catch (Exception var15) {
      log.error("chat failed", var15);
      HttpResult resultx = new HttpResult();
      resultx.setSuccess(false);
      resultx.setErrorMsg(var15.getMessage());
      String linex = "data: " + JSON.toJSONString(resultx) + "\n\n";
      this.chatManager.streamOutput(response, linex);
      this.finishOutput(response);
    }
  }

  private void finishOutput(HttpServletResponse response) throws IOException {
    try {
      Thread.sleep(100L);
    } catch (InterruptedException var3) {
      Thread.currentThread().interrupt();
    }

    response.getOutputStream().close();
  }

  private Long getAppId(HttpServletRequest httpServletRequest) {
    String authorization = httpServletRequest.getHeader("Authorization");
    List<RefInfo> refInfos =
        this.refManager.getRefInfoByRefed(authorization, RefedTypeEnum.API_KEY);
    Optional<RefInfo> first =
        refInfos.stream()
            .filter(refInfox -> refInfox.getStatus() == 1)
            .filter(refInfox -> refInfox.getRefType().equals(RefTypeEnum.APP.name()))
            .findFirst();
    if (first.isPresent()) {
      RefInfo refInfo = first.get();
      return Long.valueOf(refInfo.getRefId());
    } else {
      throw new SpgException(SpgMessageEnum.KAG_ERROR);
    }
  }
}
