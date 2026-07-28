package com.antgroup.openspgapp.api.http.server.reasoner;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.antgroup.openspg.cloudext.interfaces.objectstorage.ObjectStorageClient;
import com.antgroup.openspg.cloudext.interfaces.objectstorage.ObjectStorageClientDriverManager;
import com.antgroup.openspg.common.util.Md5Utils;
import com.antgroup.openspg.server.api.http.server.HttpBizCallback;
import com.antgroup.openspg.server.api.http.server.HttpBizTemplate;
import com.antgroup.openspg.server.api.http.server.HttpResult;
import com.antgroup.openspg.server.biz.common.UserModelManager;
import com.antgroup.openspg.server.biz.common.util.AssertUtils;
import com.antgroup.openspg.server.common.model.project.Project;
import com.antgroup.openspg.server.common.model.retrieval.Retrieval;
import com.antgroup.openspg.server.common.service.config.DefaultValue;
import com.antgroup.openspg.server.common.service.project.ProjectService;
import com.antgroup.openspg.server.common.service.retrieval.RetrievalRepository;
import com.antgroup.openspgapp.api.http.server.BaseController;
import com.antgroup.openspgapp.biz.reasoner.DialogManager;
import com.antgroup.openspgapp.biz.reasoner.TaskManager;
import com.antgroup.openspgapp.common.service.project.AppProjectManager;
import com.antgroup.openspgapp.core.builder.model.CaPipeline;
import com.antgroup.openspgapp.core.builder.model.CaPipeline.Node;
import com.antgroup.openspgapp.core.reasoner.model.Instruction;
import com.antgroup.openspgapp.core.reasoner.model.task.StatusEnum;
import com.antgroup.openspgapp.core.reasoner.model.task.Task;
import com.antgroup.openspgapp.server.api.facade.dto.reasoner.task.QueryTaskRequest;
import com.antgroup.openspgapp.server.api.facade.dto.reasoner.task.ReportCompletionRequest;
import com.antgroup.openspgapp.server.api.facade.dto.reasoner.task.ReportLogRequest;
import com.antgroup.openspgapp.server.api.facade.dto.reasoner.task.ReportPipelineRequest;
import com.antgroup.openspgapp.server.api.facade.dto.reasoner.task.TaskResponse;
import com.google.common.collect.Lists;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping({"/public/v1/reasoner/dialog"})
public class DialogController extends BaseController {
  private static final Logger log = LoggerFactory.getLogger(DialogController.class);
  @Autowired private TaskManager taskManager;
  @Autowired private ProjectService projectService;
  @Autowired private DialogManager dialogManager;
  @Autowired private DefaultValue value;
  @Autowired private AppProjectManager appProjectManager;
  @Autowired private RetrievalRepository retrievalRepository;
  @Autowired private UserModelManager userModelManager;

  @RequestMapping(
      value = {"/submit"},
      method = {RequestMethod.POST})
  @ResponseBody
  public HttpResult<TaskResponse> submit(@RequestBody Instruction instruction) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<TaskResponse>() {
          public void check() {}

          public TaskResponse action() {
            Map<String, String> params = new HashMap<>();
            JSONArray message = new JSONArray();
            Task task =
                DialogController.this.dialogManager.submit(
                    instruction.getUserNo(),
                    instruction.getSessionId(),
                    instruction.getInstruction(),
                    instruction.getInstruction(),
                    message.toJSONString(),
                    params);
            return Utils.convert(task);
          }
        });
  }

  @RequestMapping(
      value = {"/retrieval"},
      method = {RequestMethod.POST})
  @ResponseBody
  public HttpResult<TaskResponse> retrieval(@RequestBody Instruction instruction) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<TaskResponse>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("result", instruction);
            AssertUtils.assertParamObjectIsNotNull("projectId", instruction.getProjectId());
            AssertUtils.assertParamObjectIsNotNull("retrievals", instruction.getRetrievals());
            AssertUtils.assertParamObjectIsNotNull("instruction", instruction.getInstruction());
            AssertUtils.assertParamObjectIsNotNull("llm", instruction.getLlm());
          }

          public TaskResponse action() {
            HashMap map = new HashMap();
            JSONArray message = new JSONArray();
            map.put("thinking_enabled", false);
            map.put("search_enabled", false);
            map.put("retrievalIds", instruction.getRetrievals());
            map.put("llm", instruction.getLlm());
            map.put("kagHostAddr", instruction.getKagHostAddr());
            map.put("solverHttpAddr", instruction.getSolverHttpAddr());
            Map hashMap = DialogController.this.fillQaParam(instruction.getProjectId(), map);
            Task task =
                DialogController.this.dialogManager.submit(
                    instruction.getUserNo(),
                    instruction.getSessionId(),
                    instruction.getTaskId(),
                    instruction.getProjectId(),
                    instruction.getInstruction(),
                    instruction.getInstruction(),
                    message.toJSONString(),
                    hashMap);
            if (task != null
                && (task.getStatus() == StatusEnum.RUNNING
                    || task.getStatus() == StatusEnum.INIT)) {
              while (true) {
                try {
                  Thread.sleep(5000L);
                } catch (InterruptedException var6) {
                  DialogController.log.error("sleep error", var6);
                }

                task = DialogController.this.taskManager.query(task.getId());
                if (task != null && task.getStatus() == StatusEnum.FINISH
                    || task != null && task.getStatus() == StatusEnum.ERROR) {
                  break;
                }

                if (System.currentTimeMillis() - task.getGmtModified().getTime() > 300000L) {
                  task.setStatus(StatusEnum.TIMEOUT);
                  DialogController.this.taskManager.update(task);
                  return Utils.convert(task);
                }
              }
            }

            return Utils.convert(task);
          }
        });
  }

  private Map fillQaParam(Long projectId, HashMap map) {
    String usePipeline = "index_pipeline";
    Object think = map.get("thinking_enabled");
    Object search = map.get("search_enabled");
    Object kagHostAddr = map.get("kagHostAddr");
    Object solverHttpAddr = map.get("solverHttpAddr");
    Object llm = map.get("llm");
    List<Long> retrievalIds = new ArrayList<>();
    if (map.get("retrievalIds") != null) {
      retrievalIds = (List<Long>) map.get("retrievalIds");
    }

    Map<String, Object> resultMap = new HashMap<>();
    JSONObject config = new JSONObject();
    JSONObject chat = new JSONObject();
    Project project = this.projectService.queryById(projectId);
    if (project == null) {
      throw new IllegalArgumentException("project not found, projectId=" + projectId);
    }
    JSONObject kb =
        StringUtils.isBlank(project.getConfig())
            ? new JSONObject()
            : JSONObject.parseObject(project.getConfig());
    List kblist = new ArrayList();
    kb.put("name", project.getName());
    kb.put("id", projectId);
    kb.put("namespace", project.getNamespace());
    JSONObject projectConfig = kb.getJSONObject("project");
    if (projectConfig == null) {
      projectConfig = new JSONObject();
    }
    projectConfig.put("id", projectId);
    projectConfig.put("namespace", project.getNamespace());
    if (StringUtils.isNotBlank(this.value.getSchemaUrlHost())) {
      projectConfig.put("host_addr", this.value.getSchemaUrlHost());
    }
    kb.put("project", projectConfig);
    kblist.add(kb);
    config.put("kb", kblist);
    JSONObject prompt = kb.getJSONObject("prompt");
    if (prompt == null) {
      config.put("language", "zh");
    } else {
      config.put("language", prompt.getString("language"));
    }

    JSONObject llmObject = JSON.parseObject((String) llm);
    String modelId = llmObject.getString("modelId");
    JSONObject userModelConfig = this.userModelManager.getByModelId(modelId);
    if (userModelConfig != null) {
      llmObject.putAll(userModelConfig);
      this.removeUnusedConfig(
          llmObject,
          Lists.newArrayList(
              new String[] {"provider", "customize", "modelId", "modelType", "logo"}));
    }

    config.put("llm", llmObject);
    if (retrievalIds.size() > 0) {
      List<String> retrievalList = new ArrayList<>();
      if (retrievalIds != null && retrievalIds.size() > 0) {
        for (Long retrievalId : retrievalIds) {
          Retrieval retrieval = this.retrievalRepository.getById(retrievalId);
          retrievalList.add(retrieval.getName());
        }
      }

      chat.put("index_list", retrievalList);
    }

    chat.put("thinking_enabled", think);
    chat.put("search_enabled", search);
    if (solverHttpAddr != null) {
      chat.put("maya_http", solverHttpAddr);
      chat.put("host_addr", kagHostAddr);
      chat.put("search_enabled", true);
    }

    chat.put("ename", usePipeline);
    config.put("chat", chat);
    resultMap.put("config", config);
    return resultMap;
  }

  private void removeUnusedConfig(JSONObject config, List<String> removeKeyList) {
    if (config != null) {
      if (!CollectionUtils.isEmpty(removeKeyList)) {
        for (String key : removeKeyList) {
          config.remove(key);
        }
      }
    }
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
            Task task = DialogController.this.taskManager.query(request.getId());
            return Utils.convert(task);
          }
        });
  }

  @RequestMapping(
      value = {"/report"},
      method = {RequestMethod.GET})
  @ResponseBody
  public HttpResult<Boolean> report(ReportLogRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Boolean>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("request", request);
            AssertUtils.assertParamObjectIsNotNull("taskId", request.getTaskId());
            AssertUtils.assertParamObjectIsNotNull("content", request.getContent());
            AssertUtils.assertParamObjectIsNotNull("executeStatus", request.getExecuteStatus());
          }

          public Boolean action() {
            Task task = DialogController.this.taskManager.query(request.getTaskId());
            if (task == null) {
              throw new RuntimeException("task not found id:" + request.getTaskId());
            } else {
              String resultMessage = task.getResultMessage();
              JSONArray message = JSONArray.parseArray(resultMessage);
              message.add(request);
              Task updateTask = new Task();
              updateTask.setId(task.getId());
              updateTask.setResultMessage(message.toJSONString());
              DialogController.this.taskManager.update(updateTask);
              return Boolean.TRUE;
            }
          }
        });
  }

  @RequestMapping(
      value = {"/report/markdown"},
      method = {RequestMethod.POST})
  @ResponseBody
  public HttpResult<Boolean> reportMarkDown(@RequestBody ReportLogRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Boolean>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("request", request);
            AssertUtils.assertParamObjectIsNotNull("taskId", request.getTaskId());
            AssertUtils.assertParamObjectIsNotNull("content", request.getContent());
          }

          public Boolean action() {
            Task task = DialogController.this.taskManager.query(request.getTaskId());
            if (task == null) {
              throw new RuntimeException("task not found id:" + request.getTaskId());
            } else {
              Task updateTask = new Task();
              updateTask.setId(task.getId());
              JSONObject jsonObject = new JSONObject();
              jsonObject.put("type", "markdown");
              if (CollectionUtils.isNotEmpty(request.getSubgraph())) {
                jsonObject.put("subgraph", request.getSubgraph());
              }

              jsonObject.put("content", request.getContent());
              updateTask.setResultMessage(jsonObject.toJSONString());
              DialogController.this.taskManager.update(updateTask);
              return Boolean.TRUE;
            }
          }
        });
  }

  @RequestMapping(
      value = {"/report/completions"},
      method = {RequestMethod.POST})
  @ResponseBody
  public HttpResult<Boolean> reportCompletion(@RequestBody ReportCompletionRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Boolean>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("request", request);
            AssertUtils.assertParamObjectIsNotNull("taskId", request.getTaskId());
            AssertUtils.assertParamObjectIsNotNull("content", request.getContent());
          }

          public Boolean action() {
            String message = JSONObject.toJSONString(request.getContent());
            DialogController.log.info(
                String.format(
                    "%s-report length:[%s], think length:[%s], answer length:[%s], subgraph length:[%s], status:%s",
                    request.getTaskId(),
                    null != message ? message.length() : 0,
                    request.getContent().getThink() == null
                        ? 0
                        : request.getContent().getThink().length(),
                    request.getContent().getAnswer() == null
                        ? 0
                        : request.getContent().getAnswer().length(),
                    request.getContent().getSubgraph() == null
                        ? 0
                        : request.getContent().getSubgraph().size(),
                    request.getStatusEnum()));
            Task task = DialogController.this.taskManager.query(request.getTaskId());
            if (task == null) {
              throw new RuntimeException("task not found id:" + request.getTaskId());
            } else {
              Task updateTask = new Task();
              updateTask.setId(task.getId());
              updateTask.setStatus(request.getStatusEnum());
              updateTask.setResultMessage(message);
              DialogController.this.taskManager.update(updateTask);
              return Boolean.TRUE;
            }
          }
        });
  }

  @RequestMapping(
      value = {"/report/pipeline"},
      method = {RequestMethod.POST})
  @ResponseBody
  public HttpResult<Boolean> reportPipeline(@RequestBody ReportPipelineRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Boolean>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("request", request);
            AssertUtils.assertParamObjectIsNotNull("pipeline", request.getPipeline());
          }

          public Boolean action() {
            Task task = DialogController.this.taskManager.query(request.getTaskId());
            if (task == null) {
              throw new RuntimeException("task not found id:" + request.getTaskId());
            } else {
              Task updateTask = new Task();
              updateTask.setId(task.getId());
              CaPipeline pipeline = request.getPipeline();
              pipeline.setType("pipeline");
              updateTask.setResultMessage(JSON.toJSONString(pipeline));
              DialogController.this.taskManager.update(updateTask);
              return Boolean.TRUE;
            }
          }
        });
  }

  @RequestMapping(
      value = {"/report/node"},
      method = {RequestMethod.POST})
  @ResponseBody
  public HttpResult<Boolean> reportNode(@RequestBody ReportPipelineRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Boolean>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("request", request);
            AssertUtils.assertParamObjectIsNotNull("node", request.getNode());
          }

          public Boolean action() {
            Task task = DialogController.this.taskManager.query(request.getTaskId());
            if (task == null) {
              throw new RuntimeException("task not found id:" + request.getTaskId());
            } else {
              String resultMessage = task.getResultMessage();
              CaPipeline pipeline =
                  StringUtils.isBlank(resultMessage)
                      ? new CaPipeline()
                      : (CaPipeline) JSON.parseObject(resultMessage, CaPipeline.class);
              Node node = request.getNode();
              Node oldNode = pipeline.getNode(node.getId());
              if (oldNode == null) {
                throw new RuntimeException("pipeline not found node id:" + node.getId());
              } else {
                oldNode.setQuestion(node.getQuestion());
                oldNode.setAnswer(node.getAnswer());
                oldNode.setState(node.getState());
                oldNode.setLogs(node.getLogs());
                oldNode.setTitle(node.getTitle());
                oldNode.setSubgraph(node.getSubgraph());
                boolean finish = true;
                boolean lastFinish = false;

                for (Node node1 : pipeline.getNodes()) {
                  if (!StatusEnum.FINISH.name().equalsIgnoreCase(node1.getState())) {
                    finish = false;
                  }

                  if ("0".equals(node1.getId())
                      && StatusEnum.FINISH.name().equalsIgnoreCase(node1.getState())) {
                    lastFinish = true;
                  }
                }

                Task updateTask = new Task();
                updateTask.setId(task.getId());
                if (finish || lastFinish) {
                  updateTask.setStatus(StatusEnum.FINISH);
                }

                updateTask.setResultMessage(JSON.toJSONString(pipeline));
                DialogController.this.taskManager.update(updateTask);
                return Boolean.TRUE;
              }
            }
          }
        });
  }

  @PostMapping({"/uploadFile"})
  @ResponseBody
  public HttpResult<String> uploadFile(
      @RequestParam("file") MultipartFile file,
      @RequestParam(value = "type", required = false, defaultValue = "upload") String type) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<String>() {
          public void check() {
            AssertUtils.assertParamIsTrue("file", !file.isEmpty());
          }

          public String action() {
            try {
              String fileName =
                  org.springframework.util.StringUtils.cleanPath(file.getOriginalFilename());
              String sceneType = StringUtils.isBlank(type) ? "upload" : type;
              return DialogController.this.upload(file, fileName, sceneType);
            } catch (IOException var4) {
              throw new RuntimeException("uploadFile IOException:" + var4.getMessage(), var4);
            }
          }
        });
  }

  private String upload(MultipartFile file, String fileName, String sceneType) throws IOException {
    StringBuffer path = new StringBuffer();
    String uuid = Md5Utils.md5Of(new String[] {UUID.randomUUID().toString()});
    String bucketName = this.value.getBuilderBucketName();
    if (!"upload".equals(sceneType)) {
      path.append("platform").append(File.separator);
    }

    path.append(sceneType)
        .append(File.separator)
        .append(uuid)
        .append(File.separator)
        .append(fileName);
    ObjectStorageClient objectStorageClient =
        ObjectStorageClientDriverManager.getClient(this.value.getObjectStorageUrl());
    objectStorageClient.saveFile(
        bucketName, file.getInputStream(), file.getSize(), path.toString());
    String url = objectStorageClient.getUrlWithoutExpiration(bucketName, path.toString());
    if (!"upload".equals(sceneType) && url.contains("applogo")) {
      url =
          url.replace(
              "cn-shanghai-ant-internal.oss-alipay.aliyuncs.com",
              this.value.getObjectStorageShowUrl());
    }

    return url;
  }
}
