package com.antgroup.openspgapp.core.reasoner.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson.parser.Feature;
import com.antgroup.openspg.builder.core.runtime.BuilderContext;
import com.antgroup.openspg.builder.model.pipeline.ExecuteNode;
import com.antgroup.openspg.builder.model.pipeline.Pipeline;
import com.antgroup.openspg.builder.model.pipeline.enums.StatusEnum;
import com.antgroup.openspg.builder.model.record.RecordAlterOperationEnum;
import com.antgroup.openspg.builder.model.record.SubGraphRecord;
import com.antgroup.openspg.builder.runner.local.LocalBuilderRunner;
import com.antgroup.openspg.common.util.SimpleThreadFactory;
import com.antgroup.openspg.common.util.TraceCallableWrapper;
import com.antgroup.openspg.common.util.pemja.PemjaUtils;
import com.antgroup.openspg.common.util.pemja.PythonInvokeMethod;
import com.antgroup.openspg.common.util.pemja.model.PemjaConfig;
import com.antgroup.openspg.reasoner.catalog.impl.KgSchemaConnectionInfo;
import com.antgroup.openspg.reasoner.common.graph.edge.IEdge;
import com.antgroup.openspg.reasoner.common.graph.property.IProperty;
import com.antgroup.openspg.reasoner.common.graph.vertex.IVertex;
import com.antgroup.openspg.reasoner.common.graph.vertex.IVertexId;
import com.antgroup.openspg.reasoner.lube.catalog.Catalog;
import com.antgroup.openspg.reasoner.runner.local.LocalReasonerRunner;
import com.antgroup.openspg.reasoner.runner.local.model.LocalReasonerResult;
import com.antgroup.openspg.reasoner.runner.local.model.LocalReasonerTask;
import com.antgroup.openspg.server.biz.common.AppManager;
import com.antgroup.openspg.server.biz.common.ProjectManager;
import com.antgroup.openspg.server.common.model.app.App;
import com.antgroup.openspg.server.common.service.retrieval.RetrievalRepository;
import com.antgroup.openspg.server.core.reasoner.service.CatalogService;
import com.antgroup.openspgapp.core.reasoner.model.task.Task;
import com.antgroup.openspgapp.core.reasoner.model.task.result.Edge;
import com.antgroup.openspgapp.core.reasoner.model.task.result.GraphResult;
import com.antgroup.openspgapp.core.reasoner.model.task.result.Node;
import com.antgroup.openspgapp.core.reasoner.model.task.result.TableResult;
import com.antgroup.openspgapp.core.reasoner.service.utils.ReasonerValue;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.ThreadPoolExecutor.CallerRunsPolicy;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import scala.Tuple2;

public class TaskRunner {
  private static final Logger log = LoggerFactory.getLogger(TaskRunner.class);
  private final ThreadPoolExecutor threadPoolExecutor;
  private final Map<Long, TaskRuntime> runningTask;
  private final Thread waitThread;
  private static ReasonerValue reasonerValue;
  private static ProjectManager projectManager;
  private static AppManager appManager;
  private static CatalogService catalogService;
  private static String schemaUrl;
  private static RetrievalRepository retrievalRepository;

  public TaskRunner(
      ReasonerValue reasonerValue,
      ProjectManager projectManager,
      AppManager appManager,
      CatalogService catalogService,
      RetrievalRepository retrievalRepository) {
    TaskRunner.reasonerValue = reasonerValue;
    TaskRunner.projectManager = projectManager;
    TaskRunner.appManager = appManager;
    schemaUrl = reasonerValue.getSchemaUrlHost();
    TaskRunner.catalogService = catalogService;
    TaskRunner.retrievalRepository = retrievalRepository;
    this.threadPoolExecutor =
        new ThreadPoolExecutor(
            3,
            10,
            3600L,
            TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(10),
            new SimpleThreadFactory("runner"),
            new CallerRunsPolicy());
    this.runningTask = new ConcurrentHashMap<>();
    this.waitThread = new Thread(new TaskRunner.WaitThread(this.runningTask));
    this.waitThread.start();
  }

  public void run(Task task, Function<Task, Integer> callback) {
    String graphStoreUrl = projectManager.getGraphStoreUrl(task.getProjectId());
    Future<Task> future =
        this.threadPoolExecutor.submit(
            new TaskRunner.ReasonerLocalTask(task, graphStoreUrl, schemaUrl));
    this.runningTask.put(task.getId(), new TaskRuntime(task.getId(), null, future, callback));
  }

  public void dialog(Task task, Function<Task, Integer> callback) {
    Pipeline pipeline = (Pipeline) task.getExtend();
    Map<String, ExecuteNode> nodes = Maps.newHashMap();

    for (int i = 0; i < pipeline.getNodes().size(); i++) {
      ExecuteNode executeNode =
          new ExecuteNode(
              (com.antgroup.openspg.builder.model.pipeline.Node) pipeline.getNodes().get(i));
      executeNode.setIndex(i);
      if (i == 0) {
        executeNode.setStatus(StatusEnum.RUNNING);
      }

      nodes.put(executeNode.getId(), executeNode);
    }

    Future<Task> future =
        this.threadPoolExecutor.submit(new TaskRunner.AutoSchemaTask(task, nodes));
    this.runningTask.put(task.getId(), new TaskRuntime(task.getId(), nodes, future, callback));
  }

  public void nlQuery(Task task, Function<Task, Integer> callback) {
    Future<Task> future = this.threadPoolExecutor.submit(new TaskRunner.NlQueryTask(task));
    this.runningTask.put(task.getId(), new TaskRuntime(task.getId(), null, future, callback));
  }

  public Boolean cancel(Long id) {
    TaskRuntime runtime = this.runningTask.get(id);
    if (null == runtime) {
      return null;
    } else {
      runtime.getFuture().cancel(true);
      return runtime.getFuture().isCancelled();
    }
  }

  private static class AutoSchemaTask implements Callable<Task> {
    protected final Task task;
    protected final Map<String, ExecuteNode> nodes;

    public AutoSchemaTask(Task task, Map<String, ExecuteNode> nodes) {
      this.task = task;
      this.nodes = nodes;
    }

    public Task call() throws Exception {
      Pipeline pipeline = (Pipeline) this.task.getExtend();
      BuilderContext builderContext =
          new BuilderContext()
              .setProjectId(this.task.getProjectId())
              .setJobName("nl_extract_job")
              .setPythonExec(TaskRunner.reasonerValue.getPythonExec())
              .setPythonPaths(TaskRunner.reasonerValue.getPythonPaths())
              .setPythonEnv(TaskRunner.reasonerValue.getPythonEnv())
              .setOperation(RecordAlterOperationEnum.UPSERT)
              .setEnableLeadTo(false)
              .setProject(
                  JSON.toJSONString(TaskRunner.projectManager.queryById(this.task.getProjectId())))
              .setGraphStoreUrl(
                  TaskRunner.projectManager.getGraphStoreUrl(this.task.getProjectId()))
              .setSearchEngineUrl(TaskRunner.reasonerValue.getSearchEngineUrl())
              .setModelExecuteNum(TaskRunner.reasonerValue.getModelExecuteNum())
              .setExecuteNodes(this.nodes)
              .setSchemaUrl(TaskRunner.schemaUrl);
      LocalBuilderRunner runner = new LocalBuilderRunner(1);

      try {
        runner.init(pipeline, builderContext);
        runner.execute();
        this.task.setStatus(com.antgroup.openspgapp.core.reasoner.model.task.StatusEnum.FINISH);
      } catch (Exception var12) {
        TaskRunner.log.error(
            "runner execute error," + (this.task == null ? null : "taskId:" + this.task.getId()),
            var12);
        this.task.setStatus(com.antgroup.openspgapp.core.reasoner.model.task.StatusEnum.ERROR);

        for (String id : this.nodes.keySet()) {
          ExecuteNode node = this.nodes.get(id);
          if (StatusEnum.RUNNING.equals(node.getStatus())) {
            node.setStatus(StatusEnum.ERROR);
            node.addTraceLog(
                "execute error:%s", new Object[] {ExceptionUtils.getStackTrace(var12)});
            break;
          }
        }
      } finally {
        runner.close();
      }

      for (String idx : this.nodes.keySet()) {
        ExecuteNode node = this.nodes.get(idx);
        if (node.getOutputs() != null && node.getOutputs() instanceof SubGraphRecord) {
          SubGraphRecord record = (SubGraphRecord) node.getOutputs();
          List<Node> resultNodes =
              (List<Node>)
                  JSON.parseObject(
                      JSON.toJSONString(record.getResultNodes()),
                      new TypeReference<List<Node>>() {},
                      new Feature[0]);
          List<Edge> resultEdge =
              (List<Edge>)
                  JSON.parseObject(
                      JSON.toJSONString(record.getResultEdges()),
                      new TypeReference<List<Edge>>() {},
                      new Feature[0]);
          this.task.setResultNodes(resultNodes);
          this.task.setResultEdges(resultEdge);
          break;
        }
      }

      this.task.setResultMessage(JSON.toJSONString(this.nodes.values()));
      return this.task;
    }
  }

  private static class NlQueryTask extends TraceCallableWrapper<Task> {
    protected final Task task;

    public NlQueryTask(Task task) {
      this.task = task;
    }

    public Task doCall() throws Exception {
      this.task.setResultMessage(null);
      App app = TaskRunner.appManager.queryById(this.task.getAppId());
      JSONObject chat = new JSONObject();
      JSONObject prompt = new JSONObject();
      if (null != app) {
        JSONObject config = app.getConfig();
        if (null != config) {
          chat = config.getJSONObject("chat");
          prompt = config.getJSONObject("prompt");
          Long kbId = this.getAppFirstKbId(config);
          this.task.setProjectId(kbId);
        }
      }

      JSONObject chatObject =
          JSONObject.parseObject(JSON.toJSONString(this.task.getParams()))
              .getJSONObject("config")
              .getJSONObject("chat");
      if (chatObject != null && chatObject.containsKey("index_list")) {
        chat = chatObject;
      }

      if (chat != null && chat.containsKey("maya_http")) {
        try {
          TaskRunner.log.info("mayaSolver execute maya_http,taskId=" + this.task.getId());
          mayaSolver(chat.getString("maya_http"), chat.getString("host_addr"), this.task);
        } catch (Exception var10) {
          TaskRunner.log.error("mayaSolver execute error,taskId=" + this.task.getId(), var10);
          this.task.setResultMessage(ExceptionUtils.getStackTrace(var10));
          this.task.setStatus(com.antgroup.openspgapp.core.reasoner.model.task.StatusEnum.ERROR);
        }
      } else if (prompt != null
          && prompt.containsKey("maya_server")
          && StringUtils.isNotBlank(prompt.getString("maya_server"))) {
        try {
          TaskRunner.log.info("mayaSolver execute maya_server,taskId=" + this.task.getId());
          JSONObject mayaServer = JSONObject.parseObject(prompt.getString("maya_server"));
          mayaSolver(
              mayaServer.getString("maya_http"), mayaServer.getString("host_addr"), this.task);
        } catch (Exception var9) {
          TaskRunner.log.error("mayaSolver execute error,taskId=" + this.task.getId(), var9);
          this.task.setResultMessage(ExceptionUtils.getStackTrace(var9));
          this.task.setStatus(com.antgroup.openspgapp.core.reasoner.model.task.StatusEnum.ERROR);
        }
      } else {
        try {
          PemjaConfig pemjaConfig =
              new PemjaConfig(
                  TaskRunner.reasonerValue.getPythonExec(),
                  TaskRunner.reasonerValue.getPythonPaths(),
                  TaskRunner.reasonerValue.getPythonEnv(),
                  TaskRunner.reasonerValue.getSchemaUrlHost(),
                  this.task.getAppId(),
                  PythonInvokeMethod.BRIDGE_SOLVER_MAIN,
                  Maps.newHashMap());
          JSONObject args = new JSONObject();
          JSONObject json = (JSONObject) JSON.toJSON(this.task.getParams());
          args.put("args", json);
          PemjaUtils.invokeAsync(
              pemjaConfig,
              new Object[] {
                this.task.getAppId().toString(),
                this.task.getSessionId().toString(),
                this.task.getId(),
                this.task.getNl(),
                args.toJSONString(),
                "invoke",
                true,
                TaskRunner.reasonerValue.getSchemaUrlHost(),
                this.task.getAppId().toString()
              });
          this.task.setStatus(com.antgroup.openspgapp.core.reasoner.model.task.StatusEnum.RUNNING);
        } catch (Throwable var8) {
          TaskRunner.log.error(
              "nlQueryTask execute error:taskId:"
                  + this.task.getId()
                  + ",prompt:"
                  + this.task.getNl(),
              var8);
          this.task.setResultMessage(ExceptionUtils.getStackTrace(var8));
          this.task.setStatus(com.antgroup.openspgapp.core.reasoner.model.task.StatusEnum.ERROR);
        }
      }

      return this.task;
    }

    private Long getAppFirstKbId(JSONObject config) {
      if (config != null && config.containsKey("kb")) {
        List<Long> kbIds = new ArrayList<>();
        JSONArray kbArray = config.getJSONArray("kb");

        for (int i = 0; i < kbArray.size(); i++) {
          JSONObject jsonObject = kbArray.getJSONObject(i);
          Boolean enable = jsonObject.getBoolean("enable");
          if (enable != null && enable) {
            kbIds.add(jsonObject.getLong("id"));
          }
        }

        if (CollectionUtils.isEmpty(kbIds)) {
          return null;
        } else {
          return kbIds.contains(4200050L) ? 4200050L : kbIds.get(0);
        }
      } else {
        return null;
      }
    }

    public static void mayaSolver(String http, String hostAddr, Task task) throws Exception {
      String cmd = "submit";
      String mode = "async";
      JSONObject reqObj = new JSONObject();
      reqObj.put("query", task.getNl());
      reqObj.put("report", true);
      if (StringUtils.isNotBlank(hostAddr)) {
        reqObj.put("host_addr", hostAddr);
      }

      JSONObject mayaParamFeature = new JSONObject();
      if (Objects.equals(4200050L, task.getProjectId())) {
        mayaParamFeature.put("project_id", task.getProjectId());
      } else {
        mayaParamFeature.put("app_id", task.getAppId());
      }

      mayaParamFeature.put("req_id", task.getId().toString());
      mayaParamFeature.put("cmd", cmd);
      mayaParamFeature.put("mode", mode);
      mayaParamFeature.put("req", reqObj.toString());
      if (task.getParams() != null && !task.getParams().isEmpty()) {
        mayaParamFeature.put("config", task.getParams().get("config"));
      }

      JSONObject features = new JSONObject();
      features.put("in_string", mayaParamFeature.toString());
      JSONObject mayaParam = new JSONObject();
      mayaParam.put("features", features);
      URL url = new URL(http);
      HttpURLConnection conn = (HttpURLConnection) url.openConnection();
      conn.setRequestMethod("POST");
      conn.setRequestProperty("Content-Type", "application/json;charset=utf-8");
      conn.setRequestProperty("MPS-app-name", "test");
      conn.setRequestProperty("MPS-http-version", "1.0");
      conn.setRequestProperty("MPS-debug", "true");
      conn.setDoOutput(true);

      try (OutputStream os = conn.getOutputStream()) {
        byte[] input = mayaParam.toString().getBytes("utf-8");
        os.write(input, 0, input.length);
      }

      int status = conn.getResponseCode();
      BufferedReader br =
          new BufferedReader(
              new InputStreamReader(
                  status >= 200 && status < 300 ? conn.getInputStream() : conn.getErrorStream(),
                  "utf-8"));
      StringBuilder response = new StringBuilder();

      String responseLine;
      while ((responseLine = br.readLine()) != null) {
        response.append(responseLine.trim());
      }

      br.close();
      if (status == 200) {
        JSONObject responseJson = JSON.parseObject(response.toString());
        task.setStatus(com.antgroup.openspgapp.core.reasoner.model.task.StatusEnum.RUNNING);
        if (responseJson.getBoolean("success")) {
          TaskRunner.log.info("Invoke-service success,taskId=" + task.getId() + "," + response);
        } else {
          TaskRunner.log.error("Invoke-service failed,taskId=" + task.getId() + "," + response);
        }
      } else {
        TaskRunner.log.error(
            "Invoke-service status failed,taskId=" + task.getId() + "," + response);
        task.setResultMessage(response.toString());
        task.setStatus(com.antgroup.openspgapp.core.reasoner.model.task.StatusEnum.ERROR);
      }
    }
  }

  private static class ReasonerLocalTask implements Callable<Task> {
    protected final Task request;
    private final String graphStoreUrl;
    private final String schemaUrl;
    private final String graphStateClass =
        "com.antgroup.openspg.reasoner.warehouse.cloudext.CloudExtGraphState";

    public ReasonerLocalTask(Task request, String graphStoreUrl, String schemaUrl) {
      this.request = request;
      this.graphStoreUrl = graphStoreUrl;
      this.schemaUrl = schemaUrl;
    }

    public Task call() throws Exception {
      LocalReasonerTask task = new LocalReasonerTask();
      task.setId(String.valueOf(this.request.getId()));
      Catalog catalog =
          TaskRunner.catalogService.getCatalog(this.request.getProjectId(), this.graphStoreUrl);
      task.setDsl(this.request.getDsl());
      task.setConnInfo(new KgSchemaConnectionInfo(this.schemaUrl, ""));
      task.setCatalog(catalog);
      task.setGraphStateClassName(
          "com.antgroup.openspg.reasoner.warehouse.cloudext.CloudExtGraphState");
      task.setGraphStateInitString(this.graphStoreUrl);
      task.setStartIdList(this.getStartIdListFromParams());
      task.setParams(this.getTaskParams());
      task.setExecutorTimeoutMs(180000L);
      LocalReasonerRunner runner = new LocalReasonerRunner();
      LocalReasonerResult result = runner.run(task);
      String errorMsg = null;
      if (null == result) {
        errorMsg = "";
      } else if (StringUtils.isNotEmpty(result.getErrMsg())) {
        errorMsg = result.getErrMsg();
      }

      if (null != errorMsg) {
        TaskRunner.log.error(
            "runner execute error, taskId:" + this.request.getId() + ",errorMsg:" + errorMsg);
        Task updateErrorTask = new Task();
        updateErrorTask.setId(this.request.getId());
        updateErrorTask.setStatus(
            com.antgroup.openspgapp.core.reasoner.model.task.StatusEnum.ERROR);
        updateErrorTask.setResultMessage(errorMsg);
        return updateErrorTask;
      } else {
        Task taskResult = new Task();
        taskResult.setStatus(com.antgroup.openspgapp.core.reasoner.model.task.StatusEnum.FINISH);
        TableResult resultTableResult = this.getTableResult(result);
        taskResult.setResultTable(resultTableResult);
        GraphResult graphResult = this.getGraphResult(result);
        taskResult.setResultNodes(graphResult.getNodeList());
        taskResult.setResultEdges(graphResult.getEdgeList());
        taskResult.setResultPaths(graphResult.getPathList());
        return taskResult;
      }
    }

    protected TableResult getTableResult(LocalReasonerResult result) {
      TableResult tableResult = new TableResult();
      if (null != result.getColumns()) {
        tableResult.setHeader(result.getColumns().toArray(new String[0]));
      }

      if (null != result.getRows()) {
        tableResult.setRows(result.getRows());
        tableResult.setTotal(tableResult.getRows().size());
      }

      return tableResult;
    }

    protected GraphResult getGraphResult(LocalReasonerResult result) {
      Map<String, String> vertexIdMap = new HashMap<>();
      GraphResult graphResult = new GraphResult();
      List<IVertex<IVertexId, IProperty>> vertexList = result.getVertexList();
      if (CollectionUtils.isNotEmpty(vertexList)) {
        List<Node> nodeList = new ArrayList<>(vertexList.size());

        for (IVertex<IVertexId, IProperty> vertex : vertexList) {
          nodeList.add(new Node(vertex));
        }

        graphResult.setNodeList(nodeList);
      }

      List<IEdge<IVertexId, IProperty>> edgeList = result.getEdgeList();
      if (CollectionUtils.isNotEmpty(edgeList)) {
        List<Edge> resultEdgeList = new ArrayList<>(edgeList.size());

        for (IEdge<IVertexId, IProperty> edge : edgeList) {
          Edge newEdge = new Edge(edge);
          resultEdgeList.add(newEdge);
          vertexIdMap.put(newEdge.getFrom(), newEdge.getFromId());
          vertexIdMap.put(newEdge.getTo(), newEdge.getToId());
        }

        graphResult.setEdgeList(resultEdgeList);
      }

      for (Node node : graphResult.getNodeList()) {
        String bizId = vertexIdMap.get(node.getId());
        if (StringUtils.isNotEmpty(bizId)) {
          node.setName(bizId);
        }
      }

      return graphResult;
    }

    protected List<Tuple2<String, String>> getStartIdListFromParams() {
      String id = this.request.getParams().get("id");
      String type = this.request.getParams().get("type");
      return !StringUtils.isEmpty(id) && !StringUtils.isEmpty(type)
          ? Lists.newArrayList(new Tuple2[] {new Tuple2(id, type)})
          : null;
    }

    protected Map<String, Object> getTaskParams() {
      Map<String, Object> params = new HashMap<>();
      params.put("projId", String.valueOf(this.request.getProjectId()));
      params.put("kg.reasoner.output.graph", "true");
      params.putAll(this.request.getParams());
      return params;
    }
  }

  private static class WaitThread implements Runnable {
    private final Map<Long, TaskRuntime> runningTask;

    public WaitThread(Map<Long, TaskRuntime> runningTask) {
      this.runningTask = runningTask;
    }

    @Override
    public void run() {
      while (true) {
        try {
          this.waitAll();
          Thread.sleep(1000L);
        } catch (Throwable var2) {
          TaskRunner.log.error("TaskRunner_WaitThread_Error", var2);
        }
      }
    }

    private void waitAll() {
      Iterator<Entry<Long, TaskRuntime>> it = this.runningTask.entrySet().iterator();

      while (it.hasNext()) {
        Task resultTask = new Task();
        Entry<Long, TaskRuntime> entry = it.next();
        long id = entry.getKey();

        try {
          Future<Task> future = entry.getValue().getFuture();
          if (MapUtils.isNotEmpty(entry.getValue().getNodes())) {
            resultTask.setId(id);
            resultTask.setResultMessage(JSON.toJSONString(entry.getValue().getNodes().values()));
            Function<Task, Integer> callback = entry.getValue().getCallback();
            callback.apply(resultTask);
          }

          if (future.isDone()) {
            it.remove();
            TaskRunner.log.info("reasoner_task_done,id=" + id);

            try {
              resultTask = future.get();
            } finally {
              resultTask.setId(id);
              Function<Task, Integer> callback = entry.getValue().getCallback();
              callback.apply(resultTask);
            }
          }
        } catch (InterruptedException var14) {
          TaskRunner.log.error("get task result InterruptedException, taskId:" + id, var14);
          resultTask.setStatus(
              com.antgroup.openspgapp.core.reasoner.model.task.StatusEnum.CANCELED);
        } catch (Throwable var15) {
          TaskRunner.log.error("get task result error, taskId:" + id, var15);
          resultTask.setStatus(com.antgroup.openspgapp.core.reasoner.model.task.StatusEnum.ERROR);
          resultTask.setResultMessage("get task result error, " + var15.getMessage());
        }
      }
    }
  }
}
