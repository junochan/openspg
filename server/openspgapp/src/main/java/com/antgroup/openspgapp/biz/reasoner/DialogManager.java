package com.antgroup.openspgapp.biz.reasoner;

import com.antgroup.openspgapp.core.reasoner.model.task.Task;
import java.util.Map;

public interface DialogManager {
  Task submit(
      String userNo,
      Long sessionId,
      String dsl,
      String nl,
      String resultMessage,
      Map<String, String> params);

  Task submit(
      String userNo,
      Long sessionId,
      Long taskId,
      Long projectId,
      String dsl,
      String nl,
      String resultMessage,
      Map<String, String> params);
}
