package com.antgroup.openspgapp.core.reasoner.service.impl;

import com.alibaba.fastjson.JSON;
import com.antgroup.openspg.common.util.StringUtils;
import com.antgroup.openspg.server.common.model.bulider.BuilderJob;
import com.antgroup.openspg.server.common.service.builder.BuilderJobRepository;
import com.antgroup.openspgapp.common.util.enums.BuilderJobStatus;
import com.antgroup.openspgapp.core.reasoner.model.task.StatusEnum;
import com.antgroup.openspgapp.core.reasoner.model.task.Task;
import com.antgroup.openspgapp.core.reasoner.service.repository.ReasonTaskRepository;
import java.util.function.Function;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TaskCallBack implements Function<Task, Integer> {
  private static final Logger log = LoggerFactory.getLogger(TaskCallBack.class);
  private final ReasonTaskRepository reasonTaskRepository;
  private final BuilderJobRepository builderJobRepository;

  public TaskCallBack(
      ReasonTaskRepository reasonTaskRepository, BuilderJobRepository builderJobRepository) {
    this.reasonTaskRepository = reasonTaskRepository;
    this.builderJobRepository = builderJobRepository;
  }

  public Integer apply(Task task) {
    Task taskInDb = this.reasonTaskRepository.query(task.getId());
    if (!StatusEnum.RUNNING.equals(taskInDb.getStatus())) {
      log.info("reasoner_task_id=" + task.getId() + ",status=" + taskInDb.getStatus());
      return 0;
    } else {
      log.info("reasoner_task_id=" + task.getId() + ",update_status=" + task.getStatus());
      this.updateBuilderJob(task);
      if (this.checkNoUpdate(task)) {
        log.info(
            "The task has no update field, reasoner_task_id=" + task.getId() + ",update_status=");
        return 0;
      } else {
        return this.reasonTaskRepository.update(task);
      }
    }
  }

  private boolean checkNoUpdate(Task task) {
    if (task == null) {
      return true;
    } else {
      String jsonString = JSON.toJSONString(task);
      Task t = new Task();
      t.setId(task.getId());
      return jsonString.equals(JSON.toJSONString(t));
    }
  }

  public Integer updateBuilderJob(Task task) {
    if (task.getParams() != null && !StringUtils.isBlank(task.getParams().get("BuilderJobId"))) {
      Long jobId = Long.valueOf(task.getParams().get("BuilderJobId"));
      BuilderJob job = new BuilderJob();
      job.setId(jobId);
      switch (task.getStatus()) {
        case INIT:
          job.setStatus(BuilderJobStatus.WAIT.name());
          break;
        case RUNNING:
          job.setStatus(BuilderJobStatus.RUNNING.name());
          break;
        case ERROR:
        case TIMEOUT:
          job.setStatus(BuilderJobStatus.ERROR.name());
          break;
        case CANCELED:
          job.setStatus(BuilderJobStatus.TERMINATE.name());
          break;
        case FINISH:
          String extension = task.getParams().get("extension");
          Boolean autoWrite =
              JSON.parseObject(extension).getJSONObject("extractConfig").getBoolean("autoWrite");
          String status =
              autoWrite ? BuilderJobStatus.FINISH.name() : BuilderJobStatus.PENDING.name();
          job.setStatus(status);
      }

      log.info("builder_job_id=" + jobId + ",update_status=" + job.getStatus());
      return this.builderJobRepository.update(job).intValue();
    } else {
      return 0;
    }
  }
}
