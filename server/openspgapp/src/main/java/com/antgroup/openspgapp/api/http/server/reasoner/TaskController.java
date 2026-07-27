package com.antgroup.openspgapp.api.http.server.reasoner;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson.parser.Feature;
import com.antgroup.openspg.builder.core.physical.utils.CommonUtils;
import com.antgroup.openspg.builder.model.pipeline.ExecuteNode;
import com.antgroup.openspg.builder.model.record.SubGraphRecord;
import com.antgroup.openspg.cloudext.interfaces.objectstorage.ObjectStorageClient;
import com.antgroup.openspg.cloudext.interfaces.objectstorage.ObjectStorageClientDriverManager;
import com.antgroup.openspg.common.util.enums.ReactionTypeEnum;
import com.antgroup.openspg.reasoner.udf.utils.DateUtils;
import com.antgroup.openspg.server.api.http.server.HttpBizCallback;
import com.antgroup.openspg.server.api.http.server.HttpBizTemplate;
import com.antgroup.openspg.server.api.http.server.HttpResult;
import com.antgroup.openspg.server.biz.common.ProjectManager;
import com.antgroup.openspg.server.biz.common.util.AssertUtils;
import com.antgroup.openspg.server.common.model.bulider.BuilderJob;
import com.antgroup.openspg.server.common.model.bulider.BuilderJobQuery;
import com.antgroup.openspg.server.common.model.exception.IllegalParamsException;
import com.antgroup.openspg.server.common.model.feedback.Feedback;
import com.antgroup.openspg.server.common.model.project.Project;
import com.antgroup.openspg.server.common.service.builder.BuilderJobService;
import com.antgroup.openspg.server.common.service.config.DefaultValue;
import com.antgroup.openspg.server.core.scheduler.model.query.SchedulerInstanceQuery;
import com.antgroup.openspg.server.core.scheduler.model.query.SchedulerTaskQuery;
import com.antgroup.openspg.server.core.scheduler.model.service.SchedulerInstance;
import com.antgroup.openspg.server.core.scheduler.model.service.SchedulerTask;
import com.antgroup.openspg.server.core.scheduler.service.metadata.SchedulerInstanceService;
import com.antgroup.openspg.server.core.scheduler.service.metadata.SchedulerTaskService;
import com.antgroup.openspgapp.api.http.server.BaseController;
import com.antgroup.openspgapp.biz.reasoner.TaskManager;
import com.antgroup.openspgapp.core.reasoner.model.SubGraph;
import com.antgroup.openspgapp.core.reasoner.model.task.StatusEnum;
import com.antgroup.openspgapp.core.reasoner.model.task.Task;
import com.antgroup.openspgapp.core.reasoner.model.task.result.Edge;
import com.antgroup.openspgapp.core.reasoner.model.task.result.Node;
import com.antgroup.openspgapp.core.reasoner.service.FeedbackService;
import com.antgroup.openspgapp.server.api.facade.dto.reasoner.task.MarkTaskRequest;
import com.antgroup.openspgapp.server.api.facade.dto.reasoner.task.QueryTaskRequest;
import com.antgroup.openspgapp.server.api.facade.dto.reasoner.task.QueryTasksRequest;
import com.antgroup.openspgapp.server.api.facade.dto.reasoner.task.StopTaskRequest;
import com.antgroup.openspgapp.server.api.facade.dto.reasoner.task.SubmitTaskRequest;
import com.antgroup.openspgapp.server.api.facade.dto.reasoner.task.TaskResponse;
import com.google.common.collect.Lists;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping({"/public/v1/reasoner/task"})
public class TaskController extends BaseController {
  private static final Logger log = LoggerFactory.getLogger(TaskController.class);
  @Autowired private TaskManager taskManager;
  @Autowired private ProjectManager projectManager;
  @Autowired private BuilderJobService builderJobService;
  @Autowired private SchedulerInstanceService schedulerInstanceService;
  @Autowired private SchedulerTaskService schedulerTaskService;
  @Autowired private DefaultValue value;
  @Autowired private FeedbackService feedbackService;

  @Value("${builder.subgraph.batch.max:20}")
  private int builderSubgraphBatchMax;

  @RequestMapping(
      value = {"/list"},
      method = {RequestMethod.GET})
  @ResponseBody
  public HttpResult<List<TaskResponse>> list(QueryTasksRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<List<TaskResponse>>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("request", request);
            AssertUtils.assertParamObjectIsNotNull("start", request.getStart());
            AssertUtils.assertParamObjectIsNotNull("limit", request.getLimit());
            if (StringUtils.isNotBlank(request.getAccessToken())) {
              request.setUserNo(request.getAccessToken());
            }

            if (StringUtils.isBlank(request.getUserNo()) && null == request.getSessionId()) {
              throw new IllegalParamsException(
                  "projectId and userNo and sessionId are all null", new Object[0]);
            }
          }

          public List<TaskResponse> action() {
            List<Task> taskList =
                TaskController.this.taskManager.queryTasks(
                    request.getProjectId(),
                    request.getUserNo(),
                    request.getSessionId(),
                    request.getMark(),
                    request.getKeyword(),
                    request.getStart(),
                    request.getLimit());
            LocalDateTime now = LocalDateTime.now();
            Date nowDate = Date.from(now.atZone(ZoneId.systemDefault()).toInstant());
            List<Long> taskIds = taskList.stream().map(Task::getId).collect(Collectors.toList());
            List<Feedback> feedbacks =
                TaskController.this.feedbackService.queryQAMaxGmtCreateByThreeCategory(taskIds);
            Map<String, Date> feedbackMap =
                feedbacks.stream()
                    .collect(Collectors.toMap(Feedback::getThreeCategory, Feedback::getGmtCreate));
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

                  if (task.getReactionType() != null
                      && !StringUtils.equals(
                          task.getReactionType(), ReactionTypeEnum.DEFAULT.name())) {
                    Date feedbackDate = feedbackMap.get(task.getId());
                    if (feedbackDate == null) {
                      task.setAllowFeedback(true);
                    } else {
                      String taskDate = DateUtils.format(feedbackDate, "yyyyMMdd");
                      String currDate = DateUtils.format(nowDate, "yyyyMMdd");
                      if (StringUtils.equals(taskDate, currDate)) {
                        task.setAllowFeedback(true);
                      } else {
                        task.setAllowFeedback(false);
                      }
                    }
                  } else {
                    task.setAllowFeedback(true);
                  }
                });
            return taskList.stream().map(Utils::convert).collect(Collectors.toList());
          }
        });
  }

  @RequestMapping(
      value = {"/submit"},
      method = {RequestMethod.POST})
  @ResponseBody
  public HttpResult<TaskResponse> submit(@RequestBody SubmitTaskRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<TaskResponse>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("request", request);
            AssertUtils.assertParamObjectIsNotNull("sessionId", request.getSessionId());
            if (StringUtils.isBlank(request.getDsl()) && StringUtils.isBlank(request.getNl())) {
              throw new IllegalParamsException("dsl and nl are blank", new Object[0]);
            }
          }

          public TaskResponse action() {
            Task task =
                TaskController.this.taskManager.submit(
                    request.getSessionId(), request.getDsl(), request.getNl(), request.getParams());
            return Utils.convert(task);
          }
        });
  }

  @RequestMapping(
      value = {"/builder/query"},
      method = {RequestMethod.GET})
  @ResponseBody
  public HttpResult<TaskResponse> builderQuery(QueryTaskRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<TaskResponse>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("request", request);
            AssertUtils.assertParamObjectIsNotNull("id", request.getId());
          }

          public TaskResponse action() {
            BuilderJob job = new BuilderJob();
            boolean jobTask = false;
            if (request.getJobId() != null) {
              job = TaskController.this.builderJobService.getById(request.getJobId());
              if ("V3".equals(job.getVersion())) {
                jobTask = true;
              }
            } else {
              BuilderJobQuery record = new BuilderJobQuery();
              record.setVersion("V3");
              record.setTaskId(request.getId());
              List<BuilderJob> jobs =
                  TaskController.this.builderJobService.query(record).getResults();
              if (CollectionUtils.isNotEmpty(jobs)) {
                job = jobs.get(0);
                jobTask = true;
              }
            }

            Task task = new Task();
            if (jobTask) {
              task.setId(request.getId());
              task.setProjectId(job.getProjectId());
              SchedulerInstanceQuery recordx = new SchedulerInstanceQuery();
              recordx.setPageNo(1);
              recordx.setPageSize(1);
              recordx.setJobId(job.getTaskId());
              List<SchedulerInstance> instances =
                  TaskController.this.schedulerInstanceService.query(recordx).getResults();
              SchedulerTaskQuery query = new SchedulerTaskQuery();
              query.setInstanceId(instances.get(0).getId());
              List<SchedulerTask> tasks =
                  TaskController.this.schedulerTaskService.query(query).getResults();
              List<ExecuteNode> nodes = Lists.newArrayList();
              List<Node> resultNodes = Lists.newArrayList();
              List<Edge> resultEdges = Lists.newArrayList();
              ObjectStorageClient objectStorageClient =
                  ObjectStorageClientDriverManager.getClient(
                      TaskController.this.value.getObjectStorageUrl());
              tasks.forEach(
                  schedulerTask -> {
                    ExecuteNode node = new ExecuteNode();
                    node.setTraceLog(new StringBuffer());
                    node.setId(schedulerTask.getNodeId());
                    node.setIndex(schedulerTask.getId().intValue());
                    node.setName(schedulerTask.getTitle());
                    switch (schedulerTask.getStatus()) {
                      case WAIT:
                        node.setStatus(
                            com.antgroup.openspg.builder.model.pipeline.enums.StatusEnum.WAITING);
                        break;
                      case RUNNING:
                        node.setStatus(
                            com.antgroup.openspg.builder.model.pipeline.enums.StatusEnum.RUNNING);
                        break;
                      case ERROR:
                        node.setStatus(
                            com.antgroup.openspg.builder.model.pipeline.enums.StatusEnum.ERROR);
                        break;
                      default:
                        node.setStatus(
                            com.antgroup.openspg.builder.model.pipeline.enums.StatusEnum.FINISH);
                    }

                    node.getTraceLog().append(schedulerTask.getTraceLog());
                    node.setType(schedulerTask.getType());
                    nodes.add(node);
                    if ("kagWriterAsyncTask".equalsIgnoreCase(schedulerTask.getType())
                        && StringUtils.isNotBlank(schedulerTask.getOutput())) {
                      try {
                        List<SubGraphRecord> subGraphs = Lists.newArrayList();
                        if (objectStorageClient.isDirectory(
                            TaskController.this.value.getBuilderBucketName(),
                            schedulerTask.getOutput())) {
                          List<String> files =
                              objectStorageClient.getAllFilesRecursively(
                                  TaskController.this.value.getBuilderBucketName(),
                                  schedulerTask.getOutput());

                          int fileLimit =
                              Math.min(
                                  files.size(),
                                  Math.max(TaskController.this.builderSubgraphBatchMax, 0));
                          if (fileLimit < files.size()) {
                            TaskController.log.info(
                                "builder task query subgraph files capped, taskId:{}, total:{}, limit:{}",
                                schedulerTask.getId(),
                                files.size(),
                                fileLimit);
                          }

                          for (Integer f = 0; f < fileLimit; f = f + 1) {
                            String data =
                                objectStorageClient.getString(
                                    TaskController.this.value.getBuilderBucketName(), files.get(f));
                            SubGraphRecord subGraph =
                                (SubGraphRecord) JSON.parseObject(data, SubGraphRecord.class);
                            subGraphs.add(subGraph);
                          }
                        } else {
                          String data =
                              objectStorageClient.getString(
                                  TaskController.this.value.getBuilderBucketName(),
                                  schedulerTask.getOutput());
                          subGraphs.addAll(
                              (Collection<? extends SubGraphRecord>)
                                  JSON.parseObject(
                                      data,
                                      new TypeReference<List<SubGraphRecord>>() {},
                                      new Feature[0]));
                        }

                        subGraphs.forEach(
                            subGraphRecord -> {
                              resultNodes.addAll(
                                  (Collection<? extends Node>)
                                      JSON.parseObject(
                                          JSON.toJSONString(subGraphRecord.getResultNodes()),
                                          new TypeReference<List<Node>>() {},
                                          new Feature[0]));
                              resultEdges.addAll(
                                  (Collection<? extends Edge>)
                                      JSON.parseObject(
                                          JSON.toJSONString(subGraphRecord.getResultEdges()),
                                          new TypeReference<List<Edge>>() {},
                                          new Feature[0]));
                            });
                      } catch (Exception var12x) {
                        TaskController.log.error(
                            "get subGraphs Exception schedulerTask:" + schedulerTask.getId(),
                            var12x);
                      }
                    }
                  });
              task.setResultMessage(JSON.toJSONString(nodes));
              task.setResultNodes(resultNodes);
              task.setResultEdges(resultEdges);
            } else {
              task = TaskController.this.taskManager.query(request.getId());
            }

            Project project = TaskController.this.projectManager.queryById(task.getProjectId());
            String namespace = project != null ? project.getNamespace() : "";
            TaskController.this.sampleSubGraph(namespace, task, namespace + ".Chunk", 1);
            return Utils.convert(task);
          }
        });
  }

  @RequestMapping(
      value = {"/query"},
      method = {RequestMethod.GET})
  @ResponseBody
  public HttpResult<TaskResponse> query(QueryTaskRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<TaskResponse>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("request", request);
            AssertUtils.assertParamObjectIsNotNull("id", request.getId());
          }

          public TaskResponse action() {
            Task task = TaskController.this.taskManager.query(request.getId());
            Project project = TaskController.this.projectManager.queryById(task.getProjectId());
            String namespace = project != null ? project.getNamespace() : "";
            TaskController.this.sampleSubGraph(namespace, task, namespace + ".Chunk", 1);
            return Utils.convert(task);
          }
        });
  }

  public void sampleSubGraph(String namespace, Task task, String nodeLabel, int sampleSize) {
    if (sampleSize <= 0) {
      throw new IllegalArgumentException("Sample size must be positive");
    } else if (!CollectionUtils.isEmpty(task.getResultNodes())
        && !CollectionUtils.isEmpty(task.getResultEdges())) {
      List<Node> nodesOfLabel = Lists.newArrayList();
      List<Node> sampleNodes = Lists.newArrayList();
      task.getResultNodes()
          .forEach(
              node -> {
                String label = CommonUtils.labelPrefix(namespace, node.getLabel());
                node.setLabel(label);
                node.getProperties().put("id", node.getId());
                node.getProperties().put("name", node.getName());
                if (label.equals(nodeLabel)) {
                  nodesOfLabel.add(node);
                }

                if (sampleNodes.size() < 3) {
                  sampleNodes.add(node);
                }
              });
      SubGraph subGraph = new SubGraph();
      subGraph.setResultNodes(nodesOfLabel);
      if (nodesOfLabel.size() == 0) {
        subGraph.setResultNodes(sampleNodes);
      }

      if (nodesOfLabel.size() <= sampleSize) {
        this.createSubGraphFromNodes(namespace, subGraph, task);
        this.createSubGraphFromNodes(namespace, subGraph, task);
        task.setResultNodes(subGraph.getResultNodes());
        task.setResultEdges(subGraph.getResultEdges());
      } else {
        Random random = new Random();
        Set<Node> sampledNodes = new HashSet<>();
        int index = 0;

        while (sampledNodes.size() < sampleSize && index < 5 * sampleSize) {
          index++;
          Node sampledNode = nodesOfLabel.get(random.nextInt(nodesOfLabel.size()));
          if (this.hasConnectedEdges(task, sampledNode)) {
            sampledNodes.add(sampledNode);
          }
        }

        subGraph.setResultNodes(new ArrayList<>(sampledNodes));
        this.createSubGraphFromNodes(namespace, subGraph, task);
        this.createSubGraphFromNodes(namespace, subGraph, task);
        task.setResultNodes(subGraph.getResultNodes());
        task.setResultEdges(subGraph.getResultEdges());
      }
    }
  }

  private boolean hasConnectedEdges(Task task, Node node) {
    return task.getResultEdges().stream()
        .anyMatch(edge -> edge.getFrom().equals(node.getId()) || edge.getTo().equals(node.getId()));
  }

  private void createSubGraphFromNodes(String namespace, SubGraph subGraph, Task task) {
    List<Node> nodes = subGraph.getResultNodes();
    Set<String> nodeIds = nodes.stream().map(Node::getId).collect(Collectors.toSet());
    List<Edge> resultEdges = Lists.newArrayList();
    task.getResultEdges()
        .forEach(
            edge -> {
              String fromType = CommonUtils.labelPrefix(namespace, edge.getFromType());
              String toType = CommonUtils.labelPrefix(namespace, edge.getToType());
              edge.setFromType(fromType);
              edge.setToType(toType);
              edge.setId(UUID.randomUUID().toString());
              if (nodeIds.contains(edge.getFrom()) || nodeIds.contains(edge.getTo())) {
                resultEdges.add(edge);
              }
            });
    Set<String> ids = resultEdges.stream().map(Edge::getFrom).collect(Collectors.toSet());
    Set<String> toIds = resultEdges.stream().map(Edge::getTo).collect(Collectors.toSet());
    ids.addAll(toIds);

    for (Node node : task.getResultNodes()) {
      if (!nodeIds.contains(node.getId())) {
        nodeIds.add(node.getId());
        String label = CommonUtils.labelPrefix(namespace, node.getLabel());
        node.setLabel(label);
        if (ids.contains(node.getId())) {
          node.getProperties().put("id", node.getId());
          node.getProperties().put("name", node.getName());
          nodes.add(node);
        }
      }
    }

    subGraph.getResultEdges().addAll(resultEdges);
  }

  @RequestMapping(
      value = {"/stop"},
      method = {RequestMethod.POST})
  @ResponseBody
  public HttpResult<Object> stop(@RequestBody StopTaskRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Object>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("request", request);
            AssertUtils.assertParamObjectIsNotNull("id", request.getId());
          }

          public Object action() {
            TaskController.this.taskManager.stop(request.getId());
            return null;
          }
        });
  }

  @RequestMapping(
      value = {"/mark"},
      method = {RequestMethod.POST})
  @ResponseBody
  public HttpResult<Object> mark(@RequestBody MarkTaskRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Object>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("request", request);
            AssertUtils.assertParamObjectIsNotNull("id", request.getId());
          }

          public Object action() {
            TaskController.this.taskManager.mark(request.getId());
            return null;
          }
        });
  }

  @RequestMapping(
      value = {"/unmark"},
      method = {RequestMethod.POST})
  @ResponseBody
  public HttpResult<Object> unMark(@RequestBody MarkTaskRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Object>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("request", request);
            AssertUtils.assertParamObjectIsNotNull("id", request.getId());
          }

          public Object action() {
            TaskController.this.taskManager.unMark(request.getId());
            return null;
          }
        });
  }
}
