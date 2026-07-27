package com.antgroup.openspgapp.common.service.project.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.antgroup.openspg.common.util.enums.ProjectTagEnum;
import com.antgroup.openspg.common.util.exception.SpgException;
import com.antgroup.openspg.common.util.exception.message.SpgMessageEnum;
import com.antgroup.openspg.server.api.facade.dto.common.request.ProjectQueryRequest;
import com.antgroup.openspg.server.biz.common.AppManager;
import com.antgroup.openspg.server.biz.common.PermissionManager;
import com.antgroup.openspg.server.biz.common.ProjectManager;
import com.antgroup.openspg.server.biz.common.RefManager;
import com.antgroup.openspg.server.biz.common.UserModelManager;
import com.antgroup.openspg.server.common.model.app.App;
import com.antgroup.openspg.server.common.model.project.Project;
import com.antgroup.openspg.server.common.model.ref.RefInfo;
import com.antgroup.openspg.server.common.model.ref.RefTypeEnum;
import com.antgroup.openspg.server.common.model.ref.RefedTypeEnum;
import com.antgroup.openspgapp.common.model.project.dto.ProjectDTO;
import com.antgroup.openspgapp.common.service.project.AppProjectManager;
import com.antgroup.openspgapp.common.service.project.covertor.ProjectConvertor;
import com.antgroup.openspgapp.server.api.facade.dto.Page;
import com.google.common.collect.Lists;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class AppProjectManagerImpl implements AppProjectManager {
  @Autowired private ProjectManager projectManager;
  @Autowired private PermissionManager permissionManager;
  @Autowired private RefManager refManager;
  @Autowired private UserModelManager userModelManager;
  @Autowired private AppManager appManager;

  @Override
  public Page<List<ProjectDTO>> getProjectList(
      String keyword,
      List<Long> projectIdList,
      boolean isOwner,
      String visibility,
      Long pageNo,
      Long pageSize) {
    ProjectQueryRequest request = new ProjectQueryRequest();
    request.setName(keyword);
    request.setProjectIdList(projectIdList);
    request.setOrderByGmtCreateDesc(true);
    request.setOwner(isOwner);
    request.setVisibility(visibility);
    Page<List<ProjectDTO>> pageResult = new Page<>(pageSize, pageNo);
    Long total = this.projectManager.queryPageCount(request);
    pageResult.setTotal(total);
    List<Project> projects =
        this.projectManager.queryPageData(request, pageNo.intValue(), pageSize.intValue());
    if (CollectionUtils.isNotEmpty(projects)) {
      List<ProjectDTO> list =
          projects.stream().map(ProjectConvertor::toProjectDTO).collect(Collectors.toList());
      pageResult.setData(list);
    }

    return pageResult;
  }

  @Override
  public boolean deleteProject(Long projectId) {
    Integer data = this.projectManager.deleteById(projectId);
    return data != null && data > 0;
  }

  @Override
  public JSONObject getProjectEmbedding(Long projectId) {
    JSONObject result = new JSONObject();
    Project project = this.projectManager.queryById(projectId);
    String config = project.getConfig();
    JSONObject configJson = JSON.parseObject(config);
    JSONObject vectorConf = configJson.getJSONObject("vectorizer");
    if (vectorConf == null) {
      return result;
    } else {
      String embeddingModelId = vectorConf.getString("modelId");
      JSONObject userModelConfig = this.userModelManager.getByModelId(embeddingModelId);
      if (userModelConfig != null) {
        result.putAll(userModelConfig);
      }

      RefInfo refInfo =
          this.refManager.getByUniqueKey(
              String.valueOf(projectId),
              RefTypeEnum.KNOWLEDGE_BASE,
              embeddingModelId,
              RefedTypeEnum.EMBEDDING);
      if (refInfo == null) {
        result.putAll(vectorConf);
        return result;
      } else {
        String refConfig = refInfo.getConfig();
        if (StringUtils.isNotBlank(refConfig)) {
          JSONObject jsonObject1 = JSON.parseObject(refConfig);
          result.putAll(jsonObject1);
        }

        result.putAll(vectorConf);
        return result;
      }
    }
  }

  private JSONObject getProjectCompleteConfig(Project project) {
    String config = project.getConfig();
    if (StringUtils.isBlank(config)) {
      return new JSONObject();
    } else {
      JSONObject configJson = JSON.parseObject(config);
      if (ProjectTagEnum.PUBLIC_NET.name().equalsIgnoreCase(project.getTag())) {
        return configJson;
      } else {
        JSONObject vectorConf = configJson.getJSONObject("vectorizer");
        if (vectorConf == null) {
          return new JSONObject();
        } else {
          String embeddingModelId = vectorConf.getString("modelId");
          JSONObject userModelConfig = this.userModelManager.getByModelId(embeddingModelId);
          if (userModelConfig != null) {
            vectorConf.putAll(userModelConfig);
          }

          RefInfo refInfo =
              this.refManager.getByUniqueKey(
                  String.valueOf(project.getId()),
                  RefTypeEnum.KNOWLEDGE_BASE,
                  embeddingModelId,
                  RefedTypeEnum.EMBEDDING);
          if (refInfo != null && StringUtils.isNotBlank(refInfo.getConfig())) {
            JSONObject jsonObject1 = JSON.parseObject(refInfo.getConfig());
            vectorConf.putAll(jsonObject1);
          }

          return configJson;
        }
      }
    }
  }

  @Override
  public JSONObject getAppChatConfigAndCheck(Long appId) {
    App app = this.appManager.queryById(appId);
    if (app == null) {
      throw new SpgException(SpgMessageEnum.APP_NOT_FOUND);
    } else {
      JSONObject config = app.getConfig();
      if (config.get("chat") == null) {
        throw new SpgException(SpgMessageEnum.APP_NOT_SET_TEMPLATE);
      } else if (config.get("kb") == null) {
        throw new SpgException(SpgMessageEnum.APP_NOT_SET_KB);
      } else {
        JSONObject chat = config.getJSONObject("chat");
        this.removeUnusedConfig(
            chat,
            Lists.newArrayList(new String[] {"id", "cname", "cdesc", "edesc", "logo", "params"}));
        boolean hasEnableKb = false;
        Map<Long, Project> projectMap = new HashMap<>();
        if (config != null && config.containsKey("kb")) {
          List<Long> kbIds = Lists.newArrayList();
          JSONArray kbArray = config.getJSONArray("kb");
          Iterator<Object> iterator = kbArray.iterator();

          while (iterator.hasNext()) {
            JSONObject jsonObject = (JSONObject) iterator.next();
            kbIds.add(jsonObject.getLong("id"));
            Boolean enable = jsonObject.getBoolean("enable");
            if (enable != null && enable) {
              hasEnableKb = true;
              this.removeUnusedConfig(
                  jsonObject, Lists.newArrayList(new String[] {"isOwner", "enable"}));
            } else {
              iterator.remove();
            }
          }

          if (!hasEnableKb) {
            throw new SpgException(SpgMessageEnum.APP_NOT_SET_KB);
          } else {
            if (CollectionUtils.isNotEmpty(kbIds)) {
              ProjectQueryRequest queryRequest = new ProjectQueryRequest();
              queryRequest.setProjectIdList(kbIds);
              List<Project> projectList = this.projectManager.query(queryRequest);
              projectMap =
                  projectList.stream()
                      .collect(Collectors.toMap(Project::getId, Function.identity()));
            }

            for (int i = 0; i < kbArray.size(); i++) {
              JSONObject jsonObject = kbArray.getJSONObject(i);
              Project project = projectMap.get(jsonObject.getLong("id"));
              JSONObject embeddingModelConfig = this.getProjectCompleteConfig(project);
              jsonObject.putAll(embeddingModelConfig);
            }

            if (config != null && config.containsKey("llm")) {
              JSONObject jsonObject = config.getJSONObject("llm");
              String modelId = jsonObject.getString("modelId");
              JSONObject userModelConfig = this.userModelManager.getByModelId(modelId);
              if (userModelConfig != null) {
                jsonObject.putAll(userModelConfig);
              }

              if (jsonObject.containsKey("senior")) {
                JSONObject senior = jsonObject.getJSONObject("senior");

                for (Entry<String, Object> entry : senior.entrySet()) {
                  String key = entry.getKey();
                  JSONObject value = (JSONObject) entry.getValue();
                  boolean enable = value.getBooleanValue("enable");
                  if (enable) {
                    jsonObject.put(key, value.get("val"));
                  }
                }
              }

              this.removeUnusedConfig(
                  jsonObject,
                  Lists.newArrayList(
                      new String[] {
                        "provider", "customize", "modelId", "modelType", "logo", "senior"
                      }));
            }

            return config;
          }
        } else {
          throw new SpgException(SpgMessageEnum.APP_NOT_SET_KB);
        }
      }
    }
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

  @Override
  public void checkAppConfig(Long appId) {
    App app = this.appManager.queryById(appId);
    if (app == null) {
      throw new SpgException(SpgMessageEnum.APP_NOT_FOUND);
    } else {
      JSONObject appConfig = app.getConfig();
      if (appConfig.get("chat") == null) {
        throw new SpgException(SpgMessageEnum.APP_NOT_SET_TEMPLATE);
      } else if (appConfig.get("kb") == null) {
        throw new SpgException(SpgMessageEnum.APP_NOT_SET_KB);
      } else {
        JSONArray kbArray = appConfig.getJSONArray("kb");

        for (int i = 0; i < kbArray.size(); i++) {
          JSONObject jsonObject = kbArray.getJSONObject(i);
          Boolean enable = jsonObject.getBoolean("enable");
          if (enable != null && enable) {
            return;
          }
        }

        throw new SpgException(SpgMessageEnum.APP_NOT_SET_KB);
      }
    }
  }

  @Override
  public Project queryById(Long projectId) {
    return this.projectManager.queryById(projectId);
  }
}
