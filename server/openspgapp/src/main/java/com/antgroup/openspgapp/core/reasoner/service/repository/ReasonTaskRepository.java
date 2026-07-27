package com.antgroup.openspgapp.core.reasoner.service.repository;

import com.antgroup.openspgapp.core.reasoner.model.task.Task;
import com.antgroup.openspgapp.infra.dao.dataobject.TaskStatistics;
import java.util.Date;
import java.util.List;

public interface ReasonTaskRepository {
  long count(Long sessionId, String userNo, String mark);

  Task query(Long id);

  List<Task> queryTasks(
      Long projectId,
      String userNo,
      Long sessionId,
      String mark,
      String keyword,
      Long startTaskId,
      Integer limit);

  Task create(Task task);

  int update(Task task);

  int deleteTaskInSession(Long sessionId);

  int updateStatusToRunning(Long id);

  int updateStatusToExtracting(Long id);

  int updateReactionTypeByPrimaryKey(String reactionType, Long id);

  long queryPageCount(Long sessionId, String userNo, String keyword);

  List<Task> queryPage(Long sessionId, String userNo, String keyword, Long pageNo, Long pageSize);

  List<TaskStatistics> countTaskType(List<Long> appIdList, Date date);
}
