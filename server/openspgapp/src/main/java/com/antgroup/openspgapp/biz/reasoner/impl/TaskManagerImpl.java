package com.antgroup.openspgapp.biz.reasoner.impl;

import com.alibaba.fastjson.JSON;
import com.antgroup.openspg.builder.model.pipeline.Pipeline;
import com.antgroup.openspgapp.biz.reasoner.TaskManager;
import com.antgroup.openspgapp.core.reasoner.model.Session;
import com.antgroup.openspgapp.core.reasoner.model.task.MarkEnum;
import com.antgroup.openspgapp.core.reasoner.model.task.StatusEnum;
import com.antgroup.openspgapp.core.reasoner.model.task.Task;
import com.antgroup.openspgapp.core.reasoner.service.SessionService;
import com.antgroup.openspgapp.core.reasoner.service.TaskService;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TaskManagerImpl implements TaskManager {
  @Autowired private TaskService taskService;
  @Autowired private SessionService sessionService;

  @Override
  public Task query(Long id) {
    return this.taskService.query(id);
  }

  @Override
  public int update(Task task) {
    return this.taskService.update(task);
  }

  @Override
  public Task submit(Long sessionId, String dsl, String nl, Map<String, String> params) {
    Session session = this.sessionService.query(sessionId);
    Task task = new Task();
    task.setProjectId(session.getProjectId());
    task.setUserNo(session.getUserNo());
    task.setSessionId(session.getId());
    task.setDsl(dsl);
    task.setNl(nl);
    task.setParams(params);
    task.setStatus(StatusEnum.INIT);
    return this.taskService.create(task);
  }

  @Override
  public Task dialog(
      Long sessionId,
      Long projectId,
      String userNo,
      String dsl,
      String nl,
      Map<String, String> params) {
    Task task = new Task();
    task.setProjectId(projectId);
    task.setUserNo(userNo);
    task.setSessionId(sessionId);
    task.setDsl(dsl);
    task.setNl(nl);
    task.setParams(params);
    String pipelineStr = task.getParams().get("pipeline");
    task.setExtend(JSON.parseObject(pipelineStr, Pipeline.class));
    task.setStatus(StatusEnum.INIT);
    return this.taskService.dialog(task);
  }

  @Override
  public void stop(Long id) {
    this.taskService.stop(id);
  }

  @Override
  public void mark(Long id) {
    this.taskService.mark(id, MarkEnum.MARKED);
  }

  @Override
  public void unMark(Long id) {
    this.taskService.mark(id, MarkEnum.NULL);
  }

  @Override
  public List<Task> queryTasks(
      Long projectId,
      String userNo,
      Long sessionId,
      String mark,
      String keyword,
      Long startTaskId,
      Integer limit) {
    return this.taskService.queryTasks(
        projectId, userNo, sessionId, mark, keyword, startTaskId, limit);
  }

  @Override
  public long queryPageCount(Long sessionId, String userNo, String keyword) {
    return this.taskService.queryPageCount(sessionId, userNo, keyword);
  }

  @Override
  public List<Task> queryPage(
      Long sessionId, String userNo, String keyword, Long pageNo, Long pageSize) {
    return this.taskService.queryPage(sessionId, userNo, keyword, pageNo, pageSize);
  }
}
