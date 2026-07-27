package com.antgroup.openspgapp.core.reasoner.service;

import com.antgroup.openspgapp.core.reasoner.model.task.MarkEnum;
import com.antgroup.openspgapp.core.reasoner.model.task.Task;
import com.antgroup.openspgapp.infra.dao.dataobject.TaskStatistics;
import java.util.Date;
import java.util.List;

public interface TaskService {
  Task query(Long id);

  int update(Task task);

  Task create(Task task);

  Task dialog(Task task);

  Task nlQuery(Task task);

  void stop(Long id);

  void mark(Long id, MarkEnum markEnum);

  List<Task> queryTasks(
      Long projectId,
      String userNo,
      Long sessionId,
      String mark,
      String keyword,
      Long startTaskId,
      Integer limit);

  long queryPageCount(Long sessionId, String userNo, String keyword);

  List<Task> queryPage(Long sessionId, String userNo, String keyword, Long pageNo, Long pageSize);

  List<TaskStatistics> countTaskType(List<Long> appIdList, Date date);
}
