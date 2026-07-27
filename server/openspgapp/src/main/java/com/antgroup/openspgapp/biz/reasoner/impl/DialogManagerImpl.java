package com.antgroup.openspgapp.biz.reasoner.impl;

import com.antgroup.openspg.common.util.StringUtils;
import com.antgroup.openspg.server.api.http.client.account.AccountService;
import com.antgroup.openspg.server.common.model.account.Account;
import com.antgroup.openspgapp.biz.reasoner.DialogManager;
import com.antgroup.openspgapp.core.reasoner.model.Session;
import com.antgroup.openspgapp.core.reasoner.model.task.StatusEnum;
import com.antgroup.openspgapp.core.reasoner.model.task.Task;
import com.antgroup.openspgapp.core.reasoner.service.SessionService;
import com.antgroup.openspgapp.core.reasoner.service.TaskService;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DialogManagerImpl implements DialogManager {
  @Autowired private TaskService taskService;
  @Autowired private SessionService sessionService;
  @Autowired public AccountService accountService;

  @Override
  public Task submit(
      String userNo,
      Long sessionId,
      String dsl,
      String nl,
      String resultMessage,
      Map<String, String> params) {
    return this.submit(userNo, sessionId, null, null, dsl, nl, resultMessage, params);
  }

  @Override
  public Task submit(
      String userNo,
      Long sessionId,
      Long taskId,
      Long projectId,
      String dsl,
      String nl,
      String resultMessage,
      Map<String, String> params) {
    Task task = new Task();
    Session session = this.sessionService.query(sessionId);
    if (session != null) {
      task.setProjectId(session.getProjectId());
      task.setAppId(session.getProjectId());
      task.setUserNo(session.getUserNo());
      task.setSessionId(session.getId());
    } else {
      task.setSessionId(sessionId);
      task.setProjectId(projectId);
      task.setId(taskId);
      task.setAppId(projectId);
      if (StringUtils.isBlank(userNo)) {
        Account account = this.accountService.getLoginUser();
        if (account != null) {
          userNo = account.getWorkNo();
        }
      }

      task.setUserNo(userNo);
    }

    task.setDsl(dsl);
    task.setNl(nl);
    task.setParams(params);
    task.setStatus(StatusEnum.INIT);
    task.setResultMessage(resultMessage);
    return this.taskService.nlQuery(task);
  }
}
