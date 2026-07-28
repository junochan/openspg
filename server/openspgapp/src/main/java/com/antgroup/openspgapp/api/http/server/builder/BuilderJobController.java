package com.antgroup.openspgapp.api.http.server.builder;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson.parser.Feature;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.antgroup.openspg.builder.core.runtime.BuilderContext;
import com.antgroup.openspg.builder.model.pipeline.Pipeline;
import com.antgroup.openspg.builder.model.pipeline.PipelineUtils;
import com.antgroup.openspg.builder.model.pipeline.config.Neo4jSinkNodeConfig;
import com.antgroup.openspg.builder.model.record.ChunkRecord.Chunk;
import com.antgroup.openspg.builder.model.record.RecordAlterOperationEnum;
import com.antgroup.openspg.builder.model.record.SubGraphRecord;
import com.antgroup.openspg.builder.runner.local.physical.sink.impl.Neo4jSinkWriter;
import com.antgroup.openspg.cloudext.interfaces.objectstorage.ObjectStorageClient;
import com.antgroup.openspg.cloudext.interfaces.objectstorage.ObjectStorageClientDriverManager;
import com.antgroup.openspg.cloudext.interfaces.searchengine.SearchEngineClient;
import com.antgroup.openspg.cloudext.interfaces.searchengine.SearchEngineClientDriverManager;
import com.antgroup.openspg.cloudext.interfaces.searchengine.cmd.IdxRecordManipulateCmd;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.idx.record.IdxRecord;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.idx.record.IdxRecordAlterItem;
import com.antgroup.openspg.common.util.CommonUtils;
import com.antgroup.openspg.core.schema.model.type.BasicTypeEnum;
import com.antgroup.openspg.core.schema.model.type.SPGTypeEnum;
import com.antgroup.openspg.server.api.facade.Paged;
import com.antgroup.openspg.server.api.http.server.HttpBizCallback;
import com.antgroup.openspg.server.api.http.server.HttpBizTemplate;
import com.antgroup.openspg.server.api.http.server.HttpResult;
import com.antgroup.openspg.server.biz.common.ProjectManager;
import com.antgroup.openspg.server.biz.common.UserModelManager;
import com.antgroup.openspg.server.biz.common.util.AssertUtils;
import com.antgroup.openspg.server.common.model.CommonEnum.DataSourceCategory;
import com.antgroup.openspg.server.common.model.account.Account;
import com.antgroup.openspg.server.common.model.bulider.BuilderJob;
import com.antgroup.openspg.server.common.model.datasource.DataSource;
import com.antgroup.openspg.server.common.model.exception.IllegalParamsException;
import com.antgroup.openspg.server.common.model.project.Project;
import com.antgroup.openspg.server.common.model.scheduler.SchedulerEnum.Dependence;
import com.antgroup.openspg.server.common.model.scheduler.SchedulerEnum.LifeCycle;
import com.antgroup.openspg.server.common.model.scheduler.SchedulerEnum.Status;
import com.antgroup.openspg.server.common.model.scheduler.SchedulerEnum.TranslateType;
import com.antgroup.openspg.server.common.service.config.DefaultValue;
import com.antgroup.openspg.server.common.service.datasource.meta.DataSourceMeta;
import com.antgroup.openspg.server.common.service.datasource.meta.client.CloudDataSource;
import com.antgroup.openspg.server.core.scheduler.model.query.SchedulerInstanceQuery;
import com.antgroup.openspg.server.core.scheduler.model.query.SchedulerTaskQuery;
import com.antgroup.openspg.server.core.scheduler.model.service.SchedulerInstance;
import com.antgroup.openspg.server.core.scheduler.model.service.SchedulerJob;
import com.antgroup.openspg.server.core.scheduler.model.service.SchedulerTask;
import com.antgroup.openspg.server.core.scheduler.service.api.SchedulerService;
import com.antgroup.openspg.server.core.scheduler.service.metadata.SchedulerTaskService;
import com.antgroup.openspgapp.api.http.server.BaseController;
import com.antgroup.openspgapp.biz.builder.BuilderJobManager;
import com.antgroup.openspgapp.biz.reasoner.TaskManager;
import com.antgroup.openspgapp.biz.schema.AppSchemaManager;
import com.antgroup.openspgapp.biz.schema.dto.EntityTypeDTO;
import com.antgroup.openspgapp.biz.schema.dto.ProjectSchemaDTO;
import com.antgroup.openspgapp.biz.schema.dto.PropertyDTO;
import com.antgroup.openspgapp.biz.schema.dto.RelationTypeDTO;
import com.antgroup.openspgapp.common.util.enums.BuilderJobStatus;
import com.antgroup.openspgapp.common.util.enums.BuilderJobType;
import com.antgroup.openspgapp.core.reasoner.model.SubGraph;
import com.antgroup.openspgapp.core.reasoner.model.task.Task;
import com.antgroup.openspgapp.core.reasoner.model.task.result.Edge;
import com.antgroup.openspgapp.core.reasoner.model.task.result.Node;
import com.antgroup.openspgapp.core.reasoner.service.utils.Utils;
import com.antgroup.openspgapp.server.api.facade.dto.Page;
import com.antgroup.openspgapp.server.api.facade.dto.builder.BuilderJobSubGraphRequest;
import com.antgroup.openspgapp.server.api.facade.dto.builder.WriterGraphRequest;
import com.google.common.collect.Lists;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamReader;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.ResponseEntity.BodyBuilder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

@Controller
@RequestMapping({"/public/v1/builder/job"})
public class BuilderJobController extends BaseController {
  private static final Logger log = LoggerFactory.getLogger(BuilderJobController.class);
  private static final String YU_QUE_REPOS = "/api/v2/repos/%s/%s/docs/%s";
  @Autowired private BuilderJobManager builderJobManager;
  @Autowired private TaskManager taskManager;
  @Autowired private AppSchemaManager appSchemaManager;
  @Autowired private DefaultValue value;
  @Autowired private ProjectManager projectManager;
  @Autowired private SchedulerService schedulerService;
  @Autowired private SchedulerTaskService schedulerTaskService;
  @Autowired private DataSourceMeta dataSourceMeta;
  @Autowired private UserModelManager userModelManager;

  @Value("${builder.subgraph.batch.max:20}")
  private int builderSubgraphBatchMax;

  @Value("${builder.split.preview.worker.enabled:true}")
  private boolean builderSplitPreviewWorkerEnabled;

  @Value("${builder.split.preview.worker.timeout.seconds:30}")
  private int builderSplitPreviewWorkerTimeoutSeconds;

  @RequestMapping(
      value = {"/get"},
      method = {RequestMethod.GET})
  @ResponseBody
  public HttpResult<BuilderJob> getById(Long id) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<BuilderJob>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("id", id);
          }

          public BuilderJob action() {
            return BuilderJobController.this.builderJobManager.queryById(id);
          }
        });
  }

  @RequestMapping(
      value = {"/list"},
      method = {RequestMethod.GET})
  @ResponseBody
  public HttpResult<Page<List<BuilderJob>>> list(
      Long projectId, String createUser, String keyword, Long start, Long limit) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Page<List<BuilderJob>>>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("start", start);
            AssertUtils.assertParamObjectIsNotNull("limit", limit);
            if (null == projectId
                && StringUtils.isBlank(createUser)
                && StringUtils.isBlank(keyword)) {
              throw new IllegalParamsException(
                  "projectId and createUser and sessionId are all null", new Object[0]);
            }
          }

          public Page<List<BuilderJob>> action() {
            Page page = new Page(limit, start);
            Paged<BuilderJob> data =
                BuilderJobController.this.builderJobManager.query(
                    projectId, createUser, keyword, start.intValue(), limit.intValue());
            page.setData(data.getResults());
            page.setTotal(data.getTotal());
            return page;
          }
        });
  }

  @RequestMapping(
      value = {"/submit"},
      method = {RequestMethod.POST})
  @ResponseBody
  public HttpResult<BuilderJob> submit(@RequestBody BuilderJob job) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<BuilderJob>() {
          public void check() {
            Project project =
                BuilderJobController.this.projectManager.queryById(job.getProjectId());
            JSONObject projectConfig = JSONObject.parseObject(project.getConfig());
            BuilderJobController.this.projectManager.completionVectorizer(projectConfig);
            Utils.checkVectorizer(BuilderJobController.this.value, projectConfig);
            AssertUtils.assertParamObjectIsNotNull("BuilderJob", job);
            AssertUtils.assertParamObjectIsNotNull("jobName", job.getJobName());
            if (StringUtils.isNotBlank(job.getPipeline())) {
              JSON.parseObject(job.getPipeline(), Pipeline.class);
            }

            BuilderJobController.this.completionLLM(job);
            String extension = job.getExtension();
            JSONObject extractConfig = JSON.parseObject(extension).getJSONObject("extractConfig");
            Utils.checkLLM(BuilderJobController.this.value, extractConfig);
            if (LifeCycle.PERIOD.name().equals(job.getLifeCycle())) {
              String cron = StringUtils.isBlank(job.getCron()) ? "0 0 0 * * ?" : job.getCron();
              job.setCron(cron);
              AssertUtils.assertParamIsTrue("cron is Day Level", CommonUtils.isDayLevelCron(cron));
            }

            if ("odps".equalsIgnoreCase(job.getDataSourceType())) {
              BuilderJobController.this.checkOdps(job);
            }

            if (BuilderJobType.YUQUE_EXTRACT.name().equalsIgnoreCase(job.getType())) {
              JSONObject config = JSON.parseObject(extension).getJSONObject("yuqueConfig");
              String yuQueUrl = config.getString("yuQueUrl");
              AssertUtils.assertParamObjectIsNotNull("yuQueUrl", yuQueUrl);
              String yuQueToken = config.getString("yuQueToken");
              AssertUtils.assertParamObjectIsNotNull("yuQueToken", yuQueToken);
              String[] paths = BuilderJobController.parseURL(yuQueUrl);
              String url =
                  String.format(
                      BuilderJobController.this.value.getYuQueApiUrl()
                          + "/api/v2/repos/%s/%s/docs/%s",
                      paths[0],
                      paths[1],
                      paths[2]);
              BuilderJobController.getYuqueApiData(yuQueToken, url);
              job.setFileUrl(url);
            } else if (StringUtils.isNotBlank(job.getFileUrl())) {
              UriComponents uri = UriComponentsBuilder.fromUriString(job.getFileUrl()).build();
              String fileExtension = FilenameUtils.getExtension(uri.getPath()).toLowerCase();
              AssertUtils.assertParamIsTrue(
                  "file extension need .csv、.md、.txt、.json、.pdf、.doc、.docx  ",
                  "csv".equals(fileExtension)
                      || "md".equals(fileExtension)
                      || "txt".equals(fileExtension)
                      || "json".equals(fileExtension)
                      || "pdf".equals(fileExtension)
                      || "doc".equals(fileExtension)
                      || "docx".equals(fileExtension));
            }

            if (job.getId() != null) {
              BuilderJob old = BuilderJobController.this.builderJobManager.queryById(job.getId());
              AssertUtils.assertParamObjectIsNotNull("query by id", old);
              BuilderJobStatus status = BuilderJobStatus.valueOf(old.getStatus());
              AssertUtils.assertParamIsTrue(
                  "Status is FINISH and cannot be edited", !BuilderJobStatus.FINISH.equals(status));
            }

            if (StringUtils.isBlank(job.getFileUrl())) {
              job.setFileUrl(job.getJobName());
            }
          }

          public BuilderJob action() {
            job.setGmtModified(new Date());
            job.setStatus(BuilderJobStatus.RUNNING.name());
            job.setVersion("V3");
            if (StringUtils.isBlank(job.getPipeline())) {
              Pipeline pipeline = PipelineUtils.getKagDefaultPipeline(job);
              job.setPipeline(
                  JSON.toJSONString(
                      pipeline, new SerializerFeature[] {SerializerFeature.WriteClassName}));
            }

            BuilderJob updateJob;
            if (job.getId() == null) {
              job.setGmtCreate(new Date());
              if (StringUtils.isBlank(job.getCreateUser())) {
                Account account = BuilderJobController.this.getLoginAccount();
                String user = account != null ? account.getWorkNo() : "system";
                job.setCreateUser(user);
              }

              job.setModifyUser(job.getCreateUser());
              if (StringUtils.isBlank(job.getType())) {
                job.setType(BuilderJobType.FILE_EXTRACT.name());
              }

              if (StringUtils.isBlank(job.getComputingConf())) {
                job.setComputingConf("{}");
              }

              if (StringUtils.isBlank(job.getDependence())) {
                job.setDependence(Dependence.INDEPENDENT.name());
              }

              updateJob = BuilderJobController.this.builderJobManager.submit(job);
            } else {
              BuilderJob old = BuilderJobController.this.builderJobManager.queryById(job.getId());
              if (old.getTaskId() != null) {
                BuilderJobController.this.schedulerService.deleteJob(old.getTaskId());
              }

              Account account = BuilderJobController.this.getLoginAccount();
              String user = account != null ? account.getWorkNo() : "system";
              job.setModifyUser(user);
              BuilderJobController.this.builderJobManager.update(job);
              updateJob = job;
            }

            SchedulerJob jobx = BuilderJobController.this.createSchedulerJob(updateJob);
            BuilderJob taskJob = new BuilderJob();
            taskJob.setId(updateJob.getId());
            taskJob.setTaskId(jobx.getId());
            BuilderJobController.this.builderJobManager.update(taskJob);
            return updateJob;
          }
        });
  }

  private void completionLLM(BuilderJob job) {
    if (!StringUtils.isBlank(job.getExtension())) {
      JSONObject extension = JSON.parseObject(job.getExtension());
      if (extension != null) {
        JSONObject extractConfig = extension.getJSONObject("extractConfig");
        if (extractConfig != null) {
          JSONObject llm = extractConfig.getJSONObject("llm");
          if (llm != null) {
            String modelId = llm.getString("modelId");
            JSONObject llmInfo = this.userModelManager.getByModelId(modelId);
            if (llmInfo != null) {
              for (Entry<String, Object> entry : llmInfo.entrySet()) {
                String key = entry.getKey();
                Object value = entry.getValue();
                llm.put(key, value);
              }

              extractConfig.put("llm", llm);
            }

            extension.put("extractConfig", extractConfig);
            job.setExtension(JSON.toJSONString(extension));
            log.info("completionLLM extension:{}", JSON.toJSONString(extension));
          }
        }
      }
    }
  }

  private void checkOdps(BuilderJob job) {
    JSONObject extension = JSON.parseObject(job.getExtension());
    JSONObject dataSourceConfig = extension.getJSONObject("dataSourceConfig");
    DataSource dataSource =
        (DataSource) JSON.parseObject(dataSourceConfig.getString("dataSource"), DataSource.class);
    AssertUtils.assertParamObjectIsNotNull("odps dataSource", dataSource);
    String project = dataSourceConfig.getString("database");
    AssertUtils.assertParamObjectIsNotNull("odps project", project);
    String table = dataSourceConfig.getString("table");
    AssertUtils.assertParamObjectIsNotNull("odps table", table);
    String partition = dataSourceConfig.getString("partition");
    AssertUtils.assertParamObjectIsNotNull("odps partition", partition);
    AssertUtils.assertParamIsTrue("partition contain *", !partition.contains("*"));
    CloudDataSource source = CloudDataSource.toCloud(dataSource);
    String dataSourceId = project + "." + table;

    try {
      boolean isPartitionTable = this.dataSourceMeta.isPartitionTable(source, project, table);
      if (!isPartitionTable) {
        long recordCount =
            this.dataSourceMeta.getRecordCount(source, dataSourceId, partition, null);
        AssertUtils.assertParamIsTrue("odps table data size is not 0", recordCount > 0L);
        return;
      }

      if (LifeCycle.ONCE.name().equals(job.getLifeCycle())) {
        boolean hasPartition =
            this.dataSourceMeta.hasPartition(source, dataSourceId, partition, null);
        AssertUtils.assertParamIsTrue("odps partition exists", hasPartition);
        long recordCount =
            this.dataSourceMeta.getRecordCount(source, dataSourceId, partition, null);
        AssertUtils.assertParamIsTrue("odps partition table data size is not 0", recordCount > 0L);
      }

      if (LifeCycle.PERIOD.name().equals(job.getLifeCycle())) {
        AssertUtils.assertParamIsTrue(
            "period job partition must contain $", partition.contains("$"));
        Date preDate =
            CommonUtils.getPreviousValidTime(job.getCron(), DateUtils.addDays(new Date(), -1));
        String bizDate = CommonUtils.replacePartition(partition, preDate);
        boolean hasPartition =
            this.dataSourceMeta.hasPartition(source, dataSourceId, partition, bizDate);
        if (!hasPartition) {
          preDate = CommonUtils.getPreviousValidTime(job.getCron(), preDate);
          bizDate = CommonUtils.replacePartition(partition, preDate);
          hasPartition = this.dataSourceMeta.hasPartition(source, dataSourceId, partition, bizDate);
          AssertUtils.assertParamIsTrue("period job odps previous partition exists", hasPartition);
        }

        if (hasPartition) {
          this.dataSourceMeta.getRecordCount(source, dataSourceId, partition, bizDate);
        }
      }
    } catch (Exception var14) {
      String message = ExceptionUtils.getStackTrace(var14);
      if (message.indexOf("Authorization Failed [4021]") > 0) {
        new RuntimeException(
            String.format(
                "No %s table download permissions. stack trace:%s", project, var14.getMessage()));
      } else if (message.indexOf("Authorization Failed [4002]") > 0) {
        new RuntimeException(
            String.format(
                "No %s project read permission. Please add the ODPS account as a project member. stack trace:%s",
                project, var14.getMessage()));
      } else if (message.indexOf("Authorization Failed [4019]") > 0) {
        new RuntimeException(
            String.format(
                "No %s table read permission. stack trace:%s", dataSourceId, var14.getMessage()));
      } else if (message.indexOf("Table not found") > 0) {
        new RuntimeException(
            String.format(
                "%s table does not exist. stack trace:%s", dataSourceId, var14.getMessage()));
      } else {
        new RuntimeException(
            String.format("odps permission check exception. stack trace:%s", var14.getMessage()));
      }
    }
  }

  public static String[] parseURL(String url) {
    UriComponents uri = UriComponentsBuilder.fromUriString(url).build();
    String path = uri.getPath();
    String[] pathSegments = path.split("/");
    String segment = pathSegments.length > 1 ? pathSegments[1] : "";
    String segment1 = pathSegments.length > 2 ? pathSegments[2] : "";
    String segment2 = pathSegments.length > 3 ? pathSegments[3] : "";
    return new String[] {segment, segment1, segment2};
  }

  private SchedulerJob createSchedulerJob(BuilderJob taskJob) {
    SchedulerJob job = new SchedulerJob();
    job.setProjectId(taskJob.getProjectId());
    job.setName(taskJob.getJobName());
    job.setCreateUser(taskJob.getCreateUser());
    job.setModifyUser(taskJob.getModifyUser());
    job.setLifeCycle(LifeCycle.valueOf(taskJob.getLifeCycle()));
    job.setSchedulerCron(taskJob.getCron());
    String extension = taskJob.getExtension();
    JSONObject datasourceConfig = JSON.parseObject(extension).getJSONObject("dataSourceConfig");
    datasourceConfig = datasourceConfig == null ? new JSONObject() : datasourceConfig;
    Boolean structure = (Boolean) datasourceConfig.getOrDefault("structure", Boolean.FALSE);
    JSONObject conf = JSON.parseObject(taskJob.getComputingConf());
    String type = (String) conf.getOrDefault("computingType", "");
    String builderType = conf.getString("builderType");
    TranslateType translateType = TranslateType.KAG_BUILDER;
    if ("local".equals(type)) {
      if (structure) {
        translateType = TranslateType.KAG_STRUCTURE_BUILDER;
      } else {
        translateType = TranslateType.KAG_BUILDER;
      }
    } else if ("aistudio".equals(type)
        || DataSourceCategory.STREAM.name().equalsIgnoreCase(taskJob.getType())
        || DataSourceCategory.BATCH.name().equalsIgnoreCase(taskJob.getType())) {
      translateType = TranslateType.KAG_COMMAND_BUILDER;
    } else if ("kag".equals(builderType)) {
      translateType = TranslateType.KAG_ENTIRETY_BUILDER;
    } else if (structure) {
      translateType = TranslateType.KAG_STRUCTURE_BUILDER;
    }

    job.setTranslateType(translateType);
    job.setStatus(Status.ENABLE);
    job.setDependence(Dependence.valueOf(taskJob.getDependence()));
    job.setInvokerId(taskJob.getId().toString());
    return this.schedulerService.submitJob(job);
  }

  @RequestMapping(
      value = {"/delete"},
      method = {RequestMethod.GET})
  @ResponseBody
  public HttpResult<Boolean> delete(Long id) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Boolean>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("id", id);
          }

          public Boolean action() {
            BuilderJob job = BuilderJobController.this.builderJobManager.queryById(id);
            if (job == null) {
              return true;
            } else {
              BuilderJobStatus status = BuilderJobStatus.valueOf(job.getStatus());
              if (BuilderJobStatus.FINISH.equals(status)) {
                SubGraph graph = BuilderJobController.this.getFullSubGraph(job);
                BuilderJobController.this.deleteGraphAndSearchIndex(graph, job.getProjectId());
              }

              if ("V3".equals(job.getVersion()) && job.getTaskId() != null) {
                ObjectStorageClient objectStorageClient =
                    ObjectStorageClientDriverManager.getClient(
                        BuilderJobController.this.value.getObjectStorageUrl());
                SchedulerInstanceQuery query = new SchedulerInstanceQuery();
                query.setJobId(job.getTaskId());

                for (SchedulerInstance instance :
                    BuilderJobController.this
                        .schedulerService
                        .searchInstances(query)
                        .getResults()) {
                  String key =
                      CommonUtils.getInstanceStorageFileKey(
                          instance.getProjectId(), instance.getId());
                  objectStorageClient.removeDirectory(
                      BuilderJobController.this.value.getBuilderBucketName(), key);
                }

                BuilderJobController.this.schedulerService.deleteJob(job.getTaskId());
              }

              BuilderJobController.this.builderJobManager.delete(id);
              return true;
            }
          }
        });
  }

  private SubGraph getSubGraph(BuilderJob job) {
    return getSubGraph(job, Math.max(this.builderSubgraphBatchMax, 0));
  }

  private SubGraph getFullSubGraph(BuilderJob job) {
    return getSubGraph(job, -1);
  }

  private SubGraph getSubGraph(BuilderJob job, int maxFiles) {
    SubGraph graph = new SubGraph();
    if ("V3".equals(job.getVersion())) {
      SchedulerTaskQuery query = new SchedulerTaskQuery();
      query.setJobId(job.getTaskId());
      List<SchedulerTask> tasks = this.schedulerTaskService.query(query).getResults();
      List<Node> resultNodes = Lists.newArrayList();
      List<Edge> resultEdges = Lists.newArrayList();
      ObjectStorageClient objectStorageClient =
          ObjectStorageClientDriverManager.getClient(this.value.getObjectStorageUrl());
      tasks.forEach(
          schedulerTask -> {
            if ("kagWriterAsyncTask".equalsIgnoreCase(schedulerTask.getType())
                && StringUtils.isNotBlank(schedulerTask.getOutput())) {
              try {
                List<SubGraphRecord> subGraphs = Lists.newArrayList();
                if (objectStorageClient.isDirectory(
                    this.value.getBuilderBucketName(), schedulerTask.getOutput())) {
                  List<String> files =
                      objectStorageClient.getAllFilesRecursively(
                          this.value.getBuilderBucketName(), schedulerTask.getOutput());

                  int fileLimit = maxFiles < 0 ? files.size() : Math.min(files.size(), maxFiles);
                  if (fileLimit < files.size()) {
                    log.info(
                        "builder job subgraph files capped, taskId:{}, total:{}, limit:{}",
                        schedulerTask.getId(),
                        files.size(),
                        fileLimit);
                  }

                  for (Integer f = 0; f < fileLimit; f = f + 1) {
                    String data =
                        objectStorageClient.getString(
                            this.value.getBuilderBucketName(), files.get(f));
                    SubGraphRecord subGraph =
                        (SubGraphRecord) JSON.parseObject(data, SubGraphRecord.class);
                    subGraphs.add(subGraph);
                  }
                } else {
                  String data =
                      objectStorageClient.getString(
                          this.value.getBuilderBucketName(), schedulerTask.getOutput());
                  subGraphs.addAll(
                      (Collection<? extends SubGraphRecord>)
                          JSON.parseObject(
                              data, new TypeReference<List<SubGraphRecord>>() {}, new Feature[0]));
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
              } catch (Exception var11) {
                log.error("get subGraphs Exception id:" + job.getId(), var11);
              }
            }
          });
      graph.setResultNodes(resultNodes);
      graph.setResultEdges(resultEdges);
    } else {
      Task task = this.taskManager.query(job.getTaskId());
      graph.setResultNodes(task.getResultNodes());
      graph.setResultEdges(task.getResultEdges());
    }

    return graph;
  }

  @RequestMapping(
      value = {"/delete/subgraph"},
      method = {RequestMethod.GET})
  @ResponseBody
  public HttpResult<Boolean> deleteSubgraph(Long id) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Boolean>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("id", id);
          }

          public Boolean action() {
            BuilderJob job = BuilderJobController.this.builderJobManager.queryById(id);
            if (job == null) {
              return true;
            } else {
              SubGraph graph = BuilderJobController.this.getFullSubGraph(job);
              BuilderJobController.this.deleteGraphAndSearchIndex(graph, job.getProjectId());
              BuilderJob taskJob = new BuilderJob();
              taskJob.setId(id);
              taskJob.setStatus(BuilderJobStatus.PENDING.name());
              BuilderJobController.this.builderJobManager.update(taskJob);
              return true;
            }
          }
        });
  }

  @RequestMapping(
      value = {"/download"},
      method = {RequestMethod.GET})
  public ResponseEntity<Resource> download(String fileUrl) {
    AssertUtils.assertParamObjectIsNotNull("fileUrl", fileUrl);
    File file = new File(fileUrl);
    HttpHeaders headers = new HttpHeaders();
    headers.add("Content-Disposition", "attachment; filename=" + file.getName());
    headers.add("Cache-Control", "no-cache, no-store, must-revalidate");
    headers.add("Pragma", "no-cache");
    headers.add("Expires", "0");
    Resource resource = new FileSystemResource(fileUrl);
    return ((BodyBuilder) ResponseEntity.ok().headers(headers))
        .contentLength(file.length())
        .contentType(MediaType.APPLICATION_OCTET_STREAM)
        .body(resource);
  }

  @RequestMapping(
      value = {"/writer/subgraph"},
      method = {RequestMethod.POST})
  @ResponseBody
  public HttpResult<Object> writerSubgraph(@RequestBody BuilderJobSubGraphRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Object>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("request", request);
          }

          public Object action() {
            BuilderJobController.this.getSchemaDiff(request);
            BuilderJobController.this.writerGraph(
                new WriterGraphRequest(
                    request.getSubGraph(),
                    RecordAlterOperationEnum.UPSERT.name(),
                    request.getJob().getProjectId()));
            BuilderJob taskJob = new BuilderJob();
            taskJob.setId(request.getJob().getId());
            taskJob.setStatus(BuilderJobStatus.FINISH.name());
            return BuilderJobController.this.builderJobManager.update(taskJob);
          }
        });
  }

  public static String getYuqueApiData(String token, String url) {
    try {
      CloseableHttpClient httpClient = HttpClients.createDefault();
      HttpGet httpGet = new HttpGet(url);
      httpGet.setHeader("X-Auth-Token", token);
      CloseableHttpResponse response = httpClient.execute(httpGet);
      Throwable var5 = null;

      try {
        AssertUtils.assertParamIsTrue(
            "Yuque API access failed: " + response.getStatusLine().toString(),
            response.getStatusLine().getStatusCode() == 200);
        HttpEntity entity = response.getEntity();
        if (entity != null) {
          return EntityUtils.toString(entity, "UTF-8");
        }
      } catch (Throwable var18) {
        var5 = var18;
        throw var18;
      } finally {
        if (response != null) {
          if (var5 != null) {
            try {
              response.close();
            } catch (Throwable var17) {
              var5.addSuppressed(var17);
            }
          } else {
            response.close();
          }
        }
      }

      return null;
    } catch (Exception var20) {
      throw new RuntimeException("Yuque API access Exception:" + var20.getMessage(), var20);
    }
  }

  @RequestMapping(
      value = {"/writerGraph"},
      method = {RequestMethod.POST})
  @ResponseBody
  public HttpResult<Boolean> writerGraph(@RequestBody WriterGraphRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Boolean>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("request", request);
            AssertUtils.assertParamObjectIsNotNull("projectId", request.getProjectId());
            AssertUtils.assertParamObjectIsNotNull("operation", request.getOperation());
            AssertUtils.assertParamObjectIsNotNull("subGraph", request.getSubGraph());
          }

          public Boolean action() {
            Neo4jSinkWriter writer =
                new Neo4jSinkWriter(
                    UUID.randomUUID().toString(), "图存储", new Neo4jSinkNodeConfig(true));
            BuilderContext context =
                new BuilderContext()
                    .setProjectId(request.getProjectId())
                    .setJobName("writer")
                    .setPythonExec(BuilderJobController.this.value.getPythonExec())
                    .setPythonPaths(BuilderJobController.this.value.getPythonPaths())
                    .setPythonEnv(BuilderJobController.this.value.getPythonEnv())
                    .setOperation(RecordAlterOperationEnum.valueOf(request.getOperation()))
                    .setEnableLeadTo(false)
                    .setProject(
                        JSON.toJSONString(
                            BuilderJobController.this.projectManager.queryById(
                                request.getProjectId())))
                    .setModelExecuteNum(BuilderJobController.this.value.getModelExecuteNum())
                    .setGraphStoreUrl(
                        BuilderJobController.this.projectManager.getGraphStoreUrl(
                            request.getProjectId()))
                    .setSearchEngineUrl(BuilderJobController.this.value.getSearchEngineUrl());
            writer.init(context);
            SubGraphRecord subGraph =
                (SubGraphRecord)
                    JSON.parseObject(
                        JSON.toJSONString(request.getSubGraph()), SubGraphRecord.class);
            writer.writeToNeo4j(subGraph);
            return true;
          }
        });
  }

  private void deleteGraphAndSearchIndex(SubGraph graph, Long projectId) {
    HttpResult<Boolean> result =
        writerGraph(
            new WriterGraphRequest(graph, RecordAlterOperationEnum.DELETE.name(), projectId));
    if (!result.isSuccess()) {
      throw new RuntimeException("delete graph failed: " + result.getErrorMsg());
    }
    deleteSearchIndex(graph, projectId);
  }

  private void deleteSearchIndex(SubGraph graph, Long projectId) {
    if (graph == null || graph.getResultNodes() == null || graph.getResultNodes().isEmpty()) {
      return;
    }
    String searchEngineUrl = this.projectManager.getSearchEngineUrl(projectId);
    if (StringUtils.isBlank(searchEngineUrl)) {
      return;
    }
    SearchEngineClient searchEngineClient =
        SearchEngineClientDriverManager.getClient(searchEngineUrl);
    if (searchEngineClient == null) {
      return;
    }
    Project project = this.projectManager.queryById(projectId);
    String namespace = project == null ? null : project.getNamespace();
    List<IdxRecordAlterItem> alterItems = Lists.newArrayList();
    for (Node node : graph.getResultNodes()) {
      if (node == null
          || StringUtils.isBlank(node.getId())
          || StringUtils.isBlank(node.getLabel())) {
        continue;
      }
      String label = labelPrefix(namespace, node.getLabel());
      alterItems.add(
          new IdxRecordAlterItem(
              RecordAlterOperationEnum.DELETE,
              new IdxRecord(label, label, node.getId(), 0.0D, Collections.emptyMap())));
    }
    if (alterItems.isEmpty()) {
      return;
    }
    searchEngineClient.manipulateRecord(new IdxRecordManipulateCmd(alterItems));
    log.info("delete search index projectId:{}, records:{}", projectId, alterItems.size());
  }

  private static String labelPrefix(String namespace, String label) {
    if (label == null || label.contains(".")) {
      return label;
    }
    return StringUtils.isBlank(namespace) ? label : namespace + "." + label;
  }

  @RequestMapping(
      value = {"/schema/diff"},
      method = {RequestMethod.POST})
  @ResponseBody
  public HttpResult<ProjectSchemaDTO> schemaDiff(@RequestBody BuilderJobSubGraphRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<ProjectSchemaDTO>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("request", request);
          }

          public ProjectSchemaDTO action() {
            return BuilderJobController.this.getSchemaDiff(request);
          }
        });
  }

  public ProjectSchemaDTO getSchemaDiff(BuilderJobSubGraphRequest request) {
    ProjectSchemaDTO schemaDiff = new ProjectSchemaDTO();
    List<EntityTypeDTO> entityList = Lists.newArrayList();
    List<RelationTypeDTO> relationList = Lists.newArrayList();
    schemaDiff.setEntityTypeDTOList(entityList);
    schemaDiff.setRelationTypeDTOList(relationList);
    List<String> labels = Lists.newArrayList();
    Long projectId = request.getJob().getProjectId();
    Project project = this.projectManager.queryById(projectId);
    Map<String, String> schemaMap = this.appSchemaManager.getSchemaPropertyNameMap(projectId);
    ProjectSchemaDTO schema = this.appSchemaManager.getProjectSchemaDetail(projectId);
    Map<String, EntityTypeDTO> entityMap =
        schema.getEntityTypeDTOList().stream()
            .collect(Collectors.toMap(EntityTypeDTO::getName, e -> (EntityTypeDTO) e));
    SubGraph graph = this.getSubGraph(request.getJob());

    List<Node> graphNodes =
        graph.getResultNodes() == null ? Lists.newArrayList() : graph.getResultNodes();
    for (Node node : graphNodes) {
      String label =
          com.antgroup.openspg.builder.core.physical.utils.CommonUtils.labelPrefix(
              project.getNamespace(), node.getLabel());
      if (!labels.contains(label)) {
        labels.add(label);
        if (!schemaMap.containsKey(label)) {
          EntityTypeDTO entity = new EntityTypeDTO();
          entity.setName(label);
          entity.setNameZh(label);
          entity.setParentName("Thing");
          entity.setEntityCategory(SPGTypeEnum.ENTITY_TYPE.name());
          Map<String, Object> properties = node.getProperties();

          for (String key : properties.keySet()) {
            PropertyDTO propertyDTO = new PropertyDTO();
            propertyDTO.setRangeName(BasicTypeEnum.TEXT.getFlag());
            propertyDTO.setRangeNameZh("文本");
            propertyDTO.setPropertyCategoryEnum(SPGTypeEnum.BASIC_TYPE.name());
            propertyDTO.setName(key);
            propertyDTO.setNameZh(key);
            entity.getPropertyList().add(propertyDTO);
          }

          entityList.add(entity);
        } else {
          EntityTypeDTO entityTypeDTO = this.appSchemaManager.getEntityTypeByName(label);
          Map<String, Object> properties = node.getProperties();
          entityTypeDTO.getPropertyList().addAll(entityTypeDTO.getInheritedPropertyList());

          for (PropertyDTO property : entityTypeDTO.getPropertyList()) {
            if (properties.containsKey(property.getName())) {
              properties.remove(property.getName());
            }
          }

          if (MapUtils.isNotEmpty(properties)) {
            entityTypeDTO.setPropertyList(Lists.newArrayList());

            for (String key : properties.keySet()) {
              PropertyDTO propertyDTO = new PropertyDTO();
              propertyDTO.setRangeName(BasicTypeEnum.TEXT.getFlag());
              propertyDTO.setRangeNameZh("文本");
              propertyDTO.setPropertyCategoryEnum(SPGTypeEnum.BASIC_TYPE.name());
              propertyDTO.setName(key);
              propertyDTO.setNameZh(key);
              entityTypeDTO.getPropertyList().add(propertyDTO);
            }

            entityList.add(entityTypeDTO);
          }
        }
      }
    }

    List<Edge> graphEdges =
        graph.getResultEdges() == null ? Lists.newArrayList() : graph.getResultEdges();
    for (Edge edge : graphEdges) {
      String fromType =
          com.antgroup.openspg.builder.core.physical.utils.CommonUtils.labelPrefix(
              project.getNamespace(), edge.getFromType());
      String toType =
          com.antgroup.openspg.builder.core.physical.utils.CommonUtils.labelPrefix(
              project.getNamespace(), edge.getToType());
      String spo = String.format("%s_%s_%s", fromType, edge.getLabel(), toType);
      if (!labels.contains(spo)) {
        labels.add(spo);
        if (!schemaMap.containsKey(spo)) {
          RelationTypeDTO relation = new RelationTypeDTO();
          relation.setName(edge.getLabel());
          relation.setNameZh(edge.getLabel());
          relation.setRelationCategory(SPGTypeEnum.ENTITY_TYPE.name());
          Map<String, Object> properties = edge.getProperties();

          for (String key : properties.keySet()) {
            PropertyDTO propertyDTO = new PropertyDTO();
            propertyDTO.setRangeName(BasicTypeEnum.TEXT.getFlag());
            propertyDTO.setPropertyCategoryEnum(SPGTypeEnum.BASIC_TYPE.name());
            propertyDTO.setName(key);
            propertyDTO.setNameZh(key);
            relation.getPropertyList().add(propertyDTO);
          }

          EntityTypeDTO entity;
          if (entityMap.containsKey(fromType)) {
            entity = entityMap.get(fromType);
          } else {
            entity = new EntityTypeDTO();
            entity.setName(fromType);
            entity.setNameZh(fromType);
          }

          relation.setStartEntity(entity);
          EntityTypeDTO endEntity;
          if (entityMap.containsKey(toType)) {
            endEntity = entityMap.get(toType);
          } else {
            endEntity = new EntityTypeDTO();
            endEntity.setName(toType);
            endEntity.setNameZh(toType);
          }

          relation.setEndEntity(endEntity);
          relationList.add(relation);
        } else {
          RelationTypeDTO relationTypeDTO =
              this.appSchemaManager.getRelationTypeBySpo(fromType, edge.getLabel(), toType);
          Map<String, Object> properties = edge.getProperties();

          for (PropertyDTO propertyx : relationTypeDTO.getPropertyList()) {
            if (properties.containsKey(propertyx.getName())) {
              properties.remove(propertyx.getName());
            }
          }

          if (MapUtils.isNotEmpty(properties)) {
            relationTypeDTO.setPropertyList(Lists.newArrayList());

            for (String key : properties.keySet()) {
              PropertyDTO propertyDTO = new PropertyDTO();
              propertyDTO.setRangeName(BasicTypeEnum.TEXT.getFlag());
              propertyDTO.setPropertyCategoryEnum(SPGTypeEnum.BASIC_TYPE.name());
              propertyDTO.setName(key);
              propertyDTO.setNameZh(key);
              relationTypeDTO.getPropertyList().add(propertyDTO);
            }

            relationList.add(relationTypeDTO);
          }
        }
      }
    }

    return schemaDiff;
  }

  @RequestMapping(
      value = {"/split/preview"},
      method = {RequestMethod.POST})
  @ResponseBody
  public HttpResult<List<String>> splitPreview(@RequestBody BuilderJob job) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<List<String>>() {
          public void check() {
            if (BuilderJobType.FILE_EXTRACT.name().equalsIgnoreCase(job.getType())) {
              AssertUtils.assertParamObjectIsNotNull("FileUrl", job.getFileUrl());
            }
          }

          public List<String> action() {
            if (StringUtils.isBlank(job.getExtension()) && job.getId() != null) {
              BuilderJob dbJob = BuilderJobController.this.builderJobManager.queryById(job.getId());
              job.setExtension(dbJob.getExtension());
            }

            String url = job.getFileUrl();
            if (BuilderJobType.YUQUE_EXTRACT.name().equalsIgnoreCase(job.getType())) {
              JSONObject config = JSON.parseObject(job.getExtension()).getJSONObject("yuqueConfig");
              if (config.containsKey("yuQueUrl")) {
                String yuQueUrl = config.getString("yuQueUrl");
                String[] paths = BuilderJobController.parseURL(yuQueUrl);
                url =
                    String.format(
                        BuilderJobController.this.value.getYuQueApiUrl()
                            + "/api/v2/repos/%s/%s/docs/%s",
                        paths[0],
                        paths[1],
                        paths[2]);
              } else {
                String groupLogin = config.getString("groupLogin");
                String bookSlug = config.getString("bookSlug");
                String docSlug = config.getString("docSlug");
                url =
                    String.format(
                        BuilderJobController.this.value.getYuQueApiUrl()
                            + "/api/v2/repos/%s/%s/docs/%s",
                        groupLogin,
                        bookSlug,
                        docSlug);
                config.put("yuQueToken", config.getString("token"));
              }

              if (StringUtils.isBlank(job.getDataSourceType())) {
                job.setDataSourceType("yuque");
              }
            }

            if (StringUtils.isBlank(job.getDataSourceType())
                && BuilderJobType.FILE_EXTRACT.name().equals(job.getType())) {
              UriComponents uri = UriComponentsBuilder.fromUriString(job.getFileUrl()).build();
              String extension = FilenameUtils.getExtension(uri.getPath()).toLowerCase();
              job.setDataSourceType(extension);
            }

            job.setFileUrl(url);
            List<String> localPreview = BuilderJobController.this.localSplitPreview(job);
            if (!localPreview.isEmpty()
                || BuilderJobController.this.isPlainTextPreviewSupported(
                    BuilderJobController.this.getFileExtension(job.getFileUrl()))) {
              return localPreview;
            }

            Project project =
                BuilderJobController.this.projectManager.queryById(job.getProjectId());
            List<String> workerPreview = BuilderJobController.this.workerSplitPreview(project, job);
            if (!workerPreview.isEmpty()) {
              return workerPreview;
            }
            return localPreview;
          }
        });
  }

  public List<String> paragraphSplit(List<Chunk> chunkReader, Project project, BuilderJob job) {
    List<String> chunks = Lists.newArrayList();
    if (chunkReader == null) {
      return chunks;
    }

    for (Chunk chunk : chunkReader) {
      if (chunks.size() >= this.builderSubgraphBatchMax) {
        return chunks;
      }
      String content = chunk == null ? null : chunk.getContent();
      if (StringUtils.isBlank(content)) {
        continue;
      }
      chunks.add(StringUtils.abbreviate(content, 2000));
    }

    return chunks;
  }

  private List<String> workerSplitPreview(Project project, BuilderJob job) {
    List<String> chunks = Lists.newArrayList();
    if (!this.builderSplitPreviewWorkerEnabled || project == null) {
      return chunks;
    }

    log.info(
        "split preview python worker start, jobId:{}, projectId:{}, fileUrl:{}",
        job.getId(),
        job.getProjectId(),
        job.getFileUrl());
    ExecutorService executor = Executors.newSingleThreadExecutor();
    Future<List<Chunk>> future =
        executor.submit(
            () ->
                com.antgroup.openspg.builder.core.physical.utils.CommonUtils.readSource(
                    BuilderJobController.this.value.getPythonExec(),
                    BuilderJobController.this.value.getPythonPaths(),
                    BuilderJobController.this.value.getPythonEnv(),
                    BuilderJobController.this.value.getSchemaUrlHost(),
                    project,
                    job,
                    null));
    try {
      int timeoutSeconds = Math.max(this.builderSplitPreviewWorkerTimeoutSeconds, 1);
      List<Chunk> chunkReader = future.get(timeoutSeconds, TimeUnit.SECONDS);
      List<String> result = this.paragraphSplit(chunkReader, project, job);
      log.info(
          "split preview python worker succeed, jobId:{}, sourceChunks:{}, previewChunks:{}",
          job.getId(),
          chunkReader == null ? 0 : chunkReader.size(),
          result.size());
      return result;
    } catch (TimeoutException e) {
      future.cancel(true);
      log.warn(
          "split preview python worker timeout, jobId:{}, timeoutSeconds:{}",
          job.getId(),
          this.builderSplitPreviewWorkerTimeoutSeconds,
          e);
    } catch (Exception e) {
      log.warn(
          "split preview python worker failed, jobId:{}, fileUrl:{}",
          job.getId(),
          job.getFileUrl(),
          e);
    } finally {
      executor.shutdownNow();
    }
    return chunks;
  }

  private List<String> localSplitPreview(BuilderJob job) {
    List<String> chunks = Lists.newArrayList();
    String fileUrl = job.getFileUrl();
    if (StringUtils.isBlank(fileUrl)) {
      return chunks;
    }

    String extension = getFileExtension(fileUrl);
    if (!isPlainTextPreviewSupported(extension)) {
      log.info(
          "split preview skip python reader, unsupported extension:{}, fileUrl:{}",
          extension,
          fileUrl);
      return chunks;
    }

    String content = "docx".equals(extension) ? readDocxPreview(fileUrl) : readTextPreview(fileUrl);
    if (StringUtils.isBlank(content)) {
      return chunks;
    }

    for (String paragraph : content.split("\\R+")) {
      if (chunks.size() >= this.builderSubgraphBatchMax) {
        return chunks;
      }
      if (StringUtils.isBlank(paragraph)) {
        continue;
      }
      chunks.add(StringUtils.abbreviate(paragraph.trim(), 2000));
    }
    if (chunks.isEmpty()) {
      chunks.add(StringUtils.abbreviate(content.trim(), 2000));
    }
    return chunks;
  }

  private String readTextPreview(String fileUrl) {
    InputStream inputStream = null;
    CloseableHttpResponse response = null;
    CloseableHttpClient httpClient = null;
    try {
      File file = new File(fileUrl);
      if (file.exists() && file.isFile()) {
        inputStream = new java.io.FileInputStream(file);
        return readPreviewChars(inputStream);
      }

      String bucketName = this.value.getBuilderBucketName();
      String fileKey = getObjectStorageFileKey(fileUrl, bucketName);
      if (StringUtils.isNotBlank(fileKey)) {
        ObjectStorageClient objectStorageClient =
            ObjectStorageClientDriverManager.getClient(this.value.getObjectStorageUrl());
        inputStream = objectStorageClient.downloadFile(bucketName, fileKey);
        return readPreviewChars(inputStream);
      }

      if (StringUtils.startsWithIgnoreCase(fileUrl, "http://")
          || StringUtils.startsWithIgnoreCase(fileUrl, "https://")) {
        httpClient = HttpClients.createDefault();
        HttpGet httpGet = new HttpGet(fileUrl);
        httpGet.setHeader("Range", "bytes=0-65535");
        response = httpClient.execute(httpGet);
        HttpEntity entity = response.getEntity();
        return entity == null ? "" : EntityUtils.toString(entity, "UTF-8");
      }
    } catch (Exception e) {
      log.warn("split preview read text failed, fileUrl:{}", fileUrl, e);
    } finally {
      IOUtils.closeQuietly(inputStream);
      IOUtils.closeQuietly(response);
      IOUtils.closeQuietly(httpClient);
    }
    return "";
  }

  private String readDocxPreview(String fileUrl) {
    InputStream inputStream = null;
    try {
      inputStream = openPreviewInputStream(fileUrl);
      if (inputStream == null) {
        return "";
      }
      return readDocxText(inputStream);
    } catch (Exception e) {
      log.warn("split preview read docx failed, fileUrl:{}", fileUrl, e);
    } finally {
      IOUtils.closeQuietly(inputStream);
    }
    return "";
  }

  private InputStream openPreviewInputStream(String fileUrl) throws IOException {
    File file = new File(fileUrl);
    if (file.exists() && file.isFile()) {
      return new java.io.FileInputStream(file);
    }

    String bucketName = this.value.getBuilderBucketName();
    String fileKey = getObjectStorageFileKey(fileUrl, bucketName);
    if (StringUtils.isNotBlank(fileKey)) {
      ObjectStorageClient objectStorageClient =
          ObjectStorageClientDriverManager.getClient(this.value.getObjectStorageUrl());
      return objectStorageClient.downloadFile(bucketName, fileKey);
    }

    if (StringUtils.startsWithIgnoreCase(fileUrl, "http://")
        || StringUtils.startsWithIgnoreCase(fileUrl, "https://")) {
      return new java.net.URL(fileUrl).openStream();
    }
    return null;
  }

  private String readDocxText(InputStream inputStream) throws Exception {
    XMLInputFactory xmlInputFactory = XMLInputFactory.newInstance();
    xmlInputFactory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, Boolean.FALSE);
    xmlInputFactory.setProperty(XMLInputFactory.SUPPORT_DTD, Boolean.FALSE);
    StringBuilder text = new StringBuilder();
    try (ZipInputStream zipInputStream = new ZipInputStream(inputStream)) {
      ZipEntry entry;
      while ((entry = zipInputStream.getNextEntry()) != null) {
        if (!"word/document.xml".equals(entry.getName())) {
          continue;
        }
        XMLStreamReader reader = xmlInputFactory.createXMLStreamReader(zipInputStream, "UTF-8");
        while (reader.hasNext() && text.length() < 65536) {
          int event = reader.next();
          if (event != XMLStreamConstants.START_ELEMENT) {
            continue;
          }
          String localName = reader.getLocalName();
          if ("t".equals(localName)) {
            text.append(reader.getElementText());
          } else if ("tab".equals(localName)) {
            text.append('\t');
          } else if ("br".equals(localName) || "p".equals(localName)) {
            text.append('\n');
          }
        }
        reader.close();
        break;
      }
    }
    return text.toString();
  }

  private String readPreviewChars(InputStream inputStream) throws IOException {
    byte[] buffer = new byte[65536];
    int length = inputStream.read(buffer);
    if (length <= 0) {
      return "";
    }
    return new String(buffer, 0, length, java.nio.charset.StandardCharsets.UTF_8);
  }

  private String getObjectStorageFileKey(String fileUrl, String bucketName) {
    if (StringUtils.isBlank(bucketName)) {
      return null;
    }
    try {
      UriComponents uri = UriComponentsBuilder.fromUriString(fileUrl).build();
      String path = uri.getPath();
      if (StringUtils.isBlank(path)) {
        return null;
      }
      String decodedPath = java.net.URLDecoder.decode(path, "UTF-8");
      String bucketPrefix = "/" + bucketName + "/";
      if (decodedPath.startsWith(bucketPrefix)) {
        return decodedPath.substring(bucketPrefix.length());
      }
    } catch (Exception e) {
      log.warn("split preview parse object storage file key failed, fileUrl:{}", fileUrl, e);
    }
    return null;
  }

  private String getFileExtension(String fileUrl) {
    try {
      UriComponents uri = UriComponentsBuilder.fromUriString(fileUrl).build();
      return StringUtils.lowerCase(FilenameUtils.getExtension(uri.getPath()));
    } catch (Exception e) {
      return StringUtils.lowerCase(FilenameUtils.getExtension(fileUrl));
    }
  }

  private boolean isPlainTextPreviewSupported(String extension) {
    return "txt".equals(extension)
        || "md".equals(extension)
        || "csv".equals(extension)
        || "json".equals(extension)
        || "docx".equals(extension);
  }
}
