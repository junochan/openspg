package com.antgroup.openspgapp.biz.reasoner;

import com.antgroup.openspgapp.core.reasoner.model.task.Task;
import java.util.List;
import java.util.Map;

public interface TaskManager {
  Task query(Long id);

  int update(Task task);

  Task submit(Long sessionId, String dsl, String nl, Map<String, String> params);

  Task dialog(
      Long sessionId,
      Long projectId,
      String userNo,
      String dsl,
      String nl,
      Map<String, String> params);

  void stop(Long id);

  void mark(Long id);

  void unMark(Long id);

  List<Task> queryTasks(
      Long projectId,
      String userNo,
      Long sessionId,
      String mark,
      String keyword,
      Long startTaskId,
      Integer limit);

  long queryPageCount(Long sessionId, String userNo, String keyword);

  List<Task> queryPage(Long sessionId, String userNo, String keyword, Long pagNo, Long pageSize);
}
