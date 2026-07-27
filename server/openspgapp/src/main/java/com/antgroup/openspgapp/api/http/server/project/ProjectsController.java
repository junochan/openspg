package com.antgroup.openspgapp.api.http.server.project;

import com.alibaba.fastjson.JSONObject;
import com.antgroup.openspg.common.util.enums.PermissionEnum;
import com.antgroup.openspg.common.util.enums.ProjectTagEnum;
import com.antgroup.openspg.common.util.enums.ResourceTagEnum;
import com.antgroup.openspg.common.util.enums.VisibilityEnum;
import com.antgroup.openspg.common.util.exception.SpgException;
import com.antgroup.openspg.common.util.exception.message.SpgMessageEnum;
import com.antgroup.openspg.server.api.facade.dto.common.request.AppRequest;
import com.antgroup.openspg.server.api.facade.dto.common.request.ProjectCreateRequest;
import com.antgroup.openspg.server.api.facade.dto.common.request.ProjectQueryRequest;
import com.antgroup.openspg.server.api.facade.dto.schema.request.SchemaAlterRequest;
import com.antgroup.openspg.server.api.http.server.HttpBizCallback;
import com.antgroup.openspg.server.api.http.server.HttpBizTemplate;
import com.antgroup.openspg.server.api.http.server.HttpResult;
import com.antgroup.openspg.server.api.http.server.openapi.SchemaController;
import com.antgroup.openspg.server.biz.common.AppManager;
import com.antgroup.openspg.server.biz.common.PermissionManager;
import com.antgroup.openspg.server.biz.common.ProjectManager;
import com.antgroup.openspg.server.biz.common.RefManager;
import com.antgroup.openspg.server.biz.common.UserModelManager;
import com.antgroup.openspg.server.biz.common.util.AssertUtils;
import com.antgroup.openspg.server.common.model.app.App;
import com.antgroup.openspg.server.common.model.exception.IllegalParamsException;
import com.antgroup.openspg.server.common.model.permission.Permission;
import com.antgroup.openspg.server.common.model.project.Project;
import com.antgroup.openspg.server.common.model.ref.RefInfo;
import com.antgroup.openspg.server.common.model.ref.RefTypeEnum;
import com.antgroup.openspg.server.common.model.ref.RefedTypeEnum;
import com.antgroup.openspg.server.common.service.config.DefaultValue;
import com.antgroup.openspgapp.api.http.server.BaseController;
import com.antgroup.openspgapp.common.model.project.dto.ProjectDTO;
import com.antgroup.openspgapp.common.service.project.AppProjectManager;
import com.antgroup.openspgapp.common.service.project.covertor.ProjectConvertor;
import com.antgroup.openspgapp.server.api.facade.dto.Page;
import com.google.common.collect.Lists;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"v1/projects"})
public class ProjectsController extends BaseController {
  private static final Logger log = LoggerFactory.getLogger(ProjectsController.class);
  @Autowired private SchemaController schemaController;
  @Autowired private AppProjectManager appProjectManager;
  @Autowired private ProjectManager projectManager;
  @Autowired private DefaultValue defaultValue;
  @Autowired private PermissionManager permissionManager;
  @Autowired private RefManager refManager;
  @Autowired private UserModelManager userModelManager;
  @Autowired private AppManager appManager;

  @GetMapping({"/list"})
  public HttpResult<Page<List<ProjectDTO>>> getProjectList(
      boolean isOwner, String keyword, Long pageNo, Long pageSize, Long appId) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Page<List<ProjectDTO>>>() {
          long pNo;
          long pSize;

          public void check() {
            this.pNo = pageNo != null && pageNo > 0L ? pageNo : 1L;
            this.pSize = pageSize != null && pageSize > 0L ? pageSize : 10L;
          }

          public Page<List<ProjectDTO>> action() {
            String userNo = ProjectsController.this.getLoginAccount().getWorkNo();
            List<Long> projectIdList = Lists.newArrayList();
            if (isOwner) {
              for (Permission permission :
                  ProjectsController.this.permissionManager.getPermissionByUserNoAndResourceTag(
                      userNo, ResourceTagEnum.KNOWLEDGE_BASE.name())) {
                if (PermissionEnum.OWNER.getId() == permission.getRoleId()) {
                  projectIdList.add(permission.getResourceId());
                }
              }
            } else {
              boolean su = ProjectsController.this.permissionManager.isSuper(userNo);
              if (!su) {
                for (Permission permissionx :
                    ProjectsController.this.permissionManager.getPermissionByUserNoAndResourceTag(
                        userNo, ResourceTagEnum.KNOWLEDGE_BASE.name())) {
                  projectIdList.add(permissionx.getResourceId());
                }
              } else {
                projectIdList = null;
              }
            }

            String visibility = null;
            if (null != projectIdList) {
              App app = ProjectsController.this.appManager.queryById(appId);
              if (app != null) {
                JSONObject config = app.getConfig();
                Map<String, Object> appConfigMap =
                    ProjectsController.this.appManager.getKbIdsAndLLMIdByConfig(config);
                if (appConfigMap.containsKey("kbIds")) {
                  List<Long> kbIds = (List<Long>) appConfigMap.get("kbIds");
                  projectIdList.addAll(kbIds);
                }
              }

              if (CollectionUtils.isEmpty(projectIdList)) {
                if (isOwner) {
                  return new Page<>();
                }

                visibility = VisibilityEnum.PUBLIC_READ.name();
              }
            } else {
              projectIdList = Lists.newArrayList();
            }

            return ProjectsController.this.appProjectManager.getProjectList(
                keyword, projectIdList, isOwner, visibility, this.pNo, this.pSize);
          }
        });
  }

  @GetMapping({"/{projectId}"})
  public HttpResult<ProjectDTO> getProjectInfo(@PathVariable Long projectId) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<ProjectDTO>() {
          Project project;
          String userNo = ProjectsController.this.getLoginAccount().getWorkNo();

          public void check() {
            AssertUtils.assertParamObjectIsNotNull("projectId", projectId);
            this.project = ProjectsController.this.projectManager.queryById(projectId);
            if (this.project == null) {
              throw new SpgException(SpgMessageEnum.KB_NOT_EXIST);
            } else {
              boolean hasPermission =
                  ProjectsController.this.permissionManager.hasPermission(
                      this.userNo,
                      projectId,
                      ResourceTagEnum.KNOWLEDGE_BASE.name(),
                      PermissionEnum.MEMBER.name());
              if (!hasPermission) {
                List<String> userNameList =
                    ProjectsController.this.permissionManager.getOwnerUserNameByResourceId(
                        projectId, ResourceTagEnum.KNOWLEDGE_BASE.name());
                throw new SpgException(
                    SpgMessageEnum.KB_MEMBER_NOT_EXIST.getCode(),
                    StringUtils.join(new List[] {userNameList}));
              }
            }
          }

          public ProjectDTO action() {
            ProjectDTO projectDTO = ProjectConvertor.toProjectDTO(this.project);
            if (null == projectDTO) {
              return null;
            } else {
              JSONObject config = projectDTO.getConfig();
              if (config == null) {
                return projectDTO;
              } else {
                JSONObject vector = (JSONObject) config.get("vectorizer");
                if (vector != null) {
                  JSONObject projectVectorConfig =
                      ProjectsController.this.appProjectManager.getProjectEmbedding(projectId);
                  vector.put("name", projectVectorConfig.getString("model"));
                  vector.put("logo", projectVectorConfig.getString("logo"));
                  ProjectsController.apiKeySerialization(vector);
                  projectDTO.getConfig().put("vectorizer", vector);
                }

                ProjectsController.graphStoreSerialization(projectDTO.getConfig());
                return projectDTO;
              }
            }
          }
        });
  }

  private static void apiKeySerialization(JSONObject config) {
    if (config != null) {
      config.computeIfPresent("api_key", (k, v) -> "******");
    }
  }

  @PostMapping
  @ResponseBody
  public HttpResult<Long> create(@RequestBody ProjectCreateRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Long>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("request body", request);
            AssertUtils.assertParamObjectIsNotNull("name", request.getName());
            AssertUtils.assertParamObjectIsNotNull("namespace", request.getNamespace());
            AssertUtils.assertParamStringIsNotBlank("tag", request.getTag());
            AssertUtils.assertParamStringIsNotBlank("visibility", request.getVisibility());
            AssertUtils.assertParamObjectIsNotNull("config", request.getConfig());
            AssertUtils.assertParamIsTrue(
                "namespace length >= 3", request.getNamespace().length() >= 3);
            if (StringUtils.equals(request.getTag(), ProjectTagEnum.LOCAL.name())
                && !request.getConfig().containsKey("vectorizer")) {
              throw new IllegalParamsException(
                  "tag = LOCAL, vectorizer cannot be empty", new Object[0]);
            }
          }

          public Long action() {
            request.setUserNo(ProjectsController.this.getLoginAccount().getWorkNo());
            request.setIsKnext(Boolean.FALSE);
            Project project = ProjectsController.this.projectManager.create(request);
            if (null != project && null != project.getId()) {
              if (ProjectTagEnum.PUBLIC_NET.name().equalsIgnoreCase(request.getTag())) {
                return project.getId();
              } else {
                if (request.getAutoSchema() == null
                    || Boolean.TRUE.equals(request.getAutoSchema())) {
                  SchemaAlterRequest requestx = new SchemaAlterRequest();
                  requestx.setProjectId(project.getId());
                  requestx.setSchemaDraft(
                      SchemaController.getDefaultSchemaDraft(project.getNamespace()));
                  ProjectsController.this.schemaController.alterSchema(requestx);
                }

                return project.getId();
              }
            } else {
              return null;
            }
          }
        });
  }

  private void deleteProjectRefInfo(Long projectId) {
    List<RefInfo> refInfos =
        this.refManager.getRefInfoByRef(String.valueOf(projectId), RefTypeEnum.KNOWLEDGE_BASE);
    if (!CollectionUtils.isEmpty(refInfos)) {
      List<Long> ids = refInfos.stream().<Long>map(RefInfo::getId).collect(Collectors.toList());
      int i = this.refManager.deleteByIds(ids);
      log.info("delete project {} ref info [{}] result:{}", new Object[] {projectId, ids, i > 0});
    }
  }

  @PutMapping({"/{id}"})
  @ResponseBody
  public HttpResult<Boolean> update(
      @PathVariable Long id, @RequestBody ProjectCreateRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Boolean>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("request body", request);
            AssertUtils.assertParamObjectIsNotNull("id", id);
            AssertUtils.assertParamObjectIsNotNull("config", request.getConfig());
            String userNo = ProjectsController.this.getLoginAccount().getWorkNo();
            boolean hasPermission =
                ProjectsController.this.permissionManager.hasPermission(
                    userNo, id, ResourceTagEnum.KNOWLEDGE_BASE.name(), PermissionEnum.OWNER.name());
            if (!hasPermission) {
              throw new SpgException(SpgMessageEnum.KB_NOT_OWNER);
            } else {
              request.setId(id);
              Project project = ProjectsController.this.projectManager.queryById(id);
              AssertUtils.assertParamObjectIsNotNull("query project by id", project);
              ProjectQueryRequest projectQueryRequest = new ProjectQueryRequest();
              projectQueryRequest.setName(request.getName());
              List<Project> query =
                  ProjectsController.this.projectManager.query(projectQueryRequest);
              if (CollectionUtils.isNotEmpty(query)
                  && query.stream().anyMatch(it -> !it.getId().equals(id))) {
                throw new SpgException(SpgMessageEnum.KB_NAME_EXIST);
              }
            }
          }

          public Boolean action() {
            request.setIsKnext(Boolean.FALSE);
            Project update = ProjectsController.this.projectManager.update(request);
            return update != null && update.getId() != null;
          }
        });
  }

  private static void graphStoreSerialization(JSONObject config) {
    JSONObject graphStore = config.getJSONObject("graph_store");
    if (graphStore != null) {
      graphStore.put("password", "******");
      config.put("graph_store", graphStore);
    }
  }

  @DeleteMapping({"/{projectId}"})
  public HttpResult<Boolean> delete(@PathVariable Long projectId) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Boolean>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("projectId", projectId);
            String userNo = ProjectsController.this.getLoginAccount().getWorkNo();
            boolean hasPermission =
                ProjectsController.this.permissionManager.hasPermission(
                    userNo,
                    projectId,
                    ResourceTagEnum.KNOWLEDGE_BASE.name(),
                    PermissionEnum.OWNER.name());
            if (!hasPermission) {
              throw new SpgException(SpgMessageEnum.KB_NOT_OWNER);
            } else {
              List<RefInfo> refedList =
                  ProjectsController.this.refManager.getRefInfoByRefed(
                      String.valueOf(projectId), RefedTypeEnum.KNOWLEDGE_BASE);
              if (CollectionUtils.isNotEmpty(refedList)) {
                List<String> appIdList =
                    refedList.stream().<String>map(RefInfo::getRefId).collect(Collectors.toList());
                AppRequest appRequest = new AppRequest();
                appRequest.setIdList(
                    appIdList.stream().map(Long::parseLong).collect(Collectors.toList()));
                List<App> apps =
                    ProjectsController.this.appManager.queryPage(appRequest, 1L, 10000L);
                String errorMsg =
                    apps.stream()
                        .<CharSequence>map(App::getName)
                        .collect(Collectors.joining("】,【"));
                throw new SpgException(
                    SpgMessageEnum.KB_USED_ALREADY_CANNOT_DELETE, new String[] {errorMsg});
              }
            }
          }

          public Boolean action() {
            ProjectsController.this.deleteProjectRefInfo(projectId);
            return ProjectsController.this.appProjectManager.deleteProject(projectId);
          }
        });
  }
}
