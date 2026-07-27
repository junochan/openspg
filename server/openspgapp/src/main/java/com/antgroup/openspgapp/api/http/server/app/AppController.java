package com.antgroup.openspgapp.api.http.server.app;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.antgroup.openspg.common.util.StringUtils;
import com.antgroup.openspg.common.util.enums.ModelTypeEnum;
import com.antgroup.openspg.common.util.enums.PermissionEnum;
import com.antgroup.openspg.common.util.enums.ProjectTagEnum;
import com.antgroup.openspg.common.util.enums.ResourceTagEnum;
import com.antgroup.openspg.common.util.exception.SpgException;
import com.antgroup.openspg.common.util.exception.message.SpgMessageEnum;
import com.antgroup.openspg.server.api.facade.dto.common.request.AppApiKeyRequest;
import com.antgroup.openspg.server.api.facade.dto.common.request.AppRequest;
import com.antgroup.openspg.server.api.facade.dto.common.request.ProjectQueryRequest;
import com.antgroup.openspg.server.api.http.server.HttpBizCallback;
import com.antgroup.openspg.server.api.http.server.HttpBizTemplate;
import com.antgroup.openspg.server.api.http.server.HttpResult;
import com.antgroup.openspg.server.biz.common.AppManager;
import com.antgroup.openspg.server.biz.common.ConfigManager;
import com.antgroup.openspg.server.biz.common.PermissionManager;
import com.antgroup.openspg.server.biz.common.ProjectManager;
import com.antgroup.openspg.server.biz.common.RefManager;
import com.antgroup.openspg.server.biz.common.UserModelManager;
import com.antgroup.openspg.server.biz.common.util.AssertUtils;
import com.antgroup.openspg.server.common.model.app.App;
import com.antgroup.openspg.server.common.model.config.Config;
import com.antgroup.openspg.server.common.model.exception.IllegalParamsException;
import com.antgroup.openspg.server.common.model.permission.Permission;
import com.antgroup.openspg.server.common.model.project.Project;
import com.antgroup.openspg.server.common.model.ref.RefInfo;
import com.antgroup.openspg.server.common.model.ref.RefTypeEnum;
import com.antgroup.openspg.server.common.model.ref.RefedTypeEnum;
import com.antgroup.openspg.server.common.model.usermodel.UserModel;
import com.antgroup.openspg.server.common.service.config.DefaultValue;
import com.antgroup.openspgapp.api.http.server.BaseController;
import com.antgroup.openspgapp.api.http.server.util.TokenUtils;
import com.antgroup.openspgapp.common.model.apikey.dto.ApiKeyDTO;
import com.antgroup.openspgapp.common.service.project.AppProjectManager;
import com.antgroup.openspgapp.common.util.utils.UniqueIdGenerator;
import com.antgroup.openspgapp.core.reasoner.service.utils.Utils;
import com.antgroup.openspgapp.server.api.facade.dto.Page;
import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;
import org.apache.commons.collections4.CollectionUtils;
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
@RequestMapping({"v1/app"})
public class AppController extends BaseController {
  private static final Logger log = LoggerFactory.getLogger(AppController.class);
  @Autowired private AppManager appManager;
  @Autowired private RefManager refManager;
  @Autowired private PermissionManager permissionManager;
  @Autowired private ProjectManager projectManager;
  @Autowired private UserModelManager userModelManager;
  @Autowired private AppProjectManager appProjectManager;
  @Autowired private DefaultValue defaultValue;
  @Autowired private ConfigManager configManager;

  @GetMapping({"/list"})
  public HttpResult<Page<List<App>>> getAppList(
      boolean isOwner, String keyword, Long pageNo, Long pageSize) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Page<List<App>>>() {
          long pNo;
          long pSize;

          public void check() {
            this.pNo = pageNo != null && pageNo > 0L ? pageNo : 1L;
            this.pSize = pageSize != null && pageSize > 0L ? pageSize : 10L;
          }

          public Page<List<App>> action() {
            String userNo = AppController.this.getLoginAccount().getWorkNo();
            List<Long> idList = Lists.newArrayList();
            if (isOwner) {
              for (Permission permission :
                  AppController.this.permissionManager.getPermissionByUserNoAndResourceTag(
                      userNo, ResourceTagEnum.APP.name())) {
                if (PermissionEnum.OWNER.getId() == permission.getRoleId()) {
                  idList.add(permission.getResourceId());
                }
              }
            } else {
              boolean su = AppController.this.permissionManager.isSuper(userNo);
              if (!su) {
                for (Permission permissionx :
                    AppController.this.permissionManager.getPermissionByUserNoAndResourceTag(
                        userNo, ResourceTagEnum.APP.name())) {
                  idList.add(permissionx.getResourceId());
                }
              } else {
                idList = null;
              }
            }

            if (null != idList) {
              if (CollectionUtils.isEmpty(idList)) {
                return new Page<>();
              }
            } else {
              idList = Lists.newArrayList();
            }

            Page<List<App>> page = new Page<>();
            page.setPageNo(this.pNo);
            page.setPageSize(this.pSize);
            AppRequest request = new AppRequest();
            request.setIdList(idList);
            request.setName(keyword);
            List<App> apps =
                AppController.this.appManager.queryPage(
                    request, page.getPageNo(), page.getPageSize());
            apps.forEach(app -> app.setConfig(null));
            page.setData(apps);
            page.setTotal(AppController.this.appManager.selectCountByCondition(request));
            return page;
          }
        });
  }

  @GetMapping({"/{appid}"})
  public HttpResult<App> getAppInfo(@PathVariable Long appid) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<App>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("appid", appid);
          }

          public App action() {
            App app = AppController.this.appManager.queryById(appid);
            if (null == app) {
              return null;
            } else {
              List<RefInfo> refInfoByRef =
                  AppController.this.refManager.getRefInfoByRef(
                      String.valueOf(appid), RefTypeEnum.APP);
              Optional<RefInfo> first =
                  refInfoByRef.stream()
                      .filter(ref -> ref.getRefedType().equals(RefedTypeEnum.ACCESS_TOKEN.name()))
                      .findFirst();
              if (first.isPresent()) {
                RefInfo refInfo = first.get();
                app.setAccessToken(
                    TokenUtils.combineAliasWithToken(app.getAlias(), refInfo.getRefedId()));
                app.setStatus(refInfo.getStatus());
                String config = refInfo.getConfig();
                if (StringUtils.isNotBlank(config)) {
                  JSONObject configJson = JSON.parseObject(config);
                  app.setAppDeployTime(configJson.getDate("appDeployTime"));
                }
              }

              JSONObject config = app.getConfig();
              if (config == null) {
                return app;
              } else {
                if (config.containsKey("llm")) {
                  JSONObject llm = config.getJSONObject("llm");
                  if (llm != null && llm.containsKey("modelId")) {
                    String llmId = llm.getString("modelId");
                    JSONObject llmInfo = AppController.this.userModelManager.getByModelId(llmId);
                    if (llmInfo != null && llmInfo.containsKey("model")) {
                      llm.put("name", llmInfo.getString("model"));
                      llm.put("provider", llmInfo.getString("provider"));
                      llm.put("logo", llmInfo.getString("logo"));
                    }

                    config.put("llm", llm);
                  }
                }

                AppController.this.fillConfig(config, appid);
                app.setConfig(config);
                return app;
              }
            }
          }
        });
  }

  private void fillConfig(JSONObject config, Long appid) {
    List<Long> kbIds = Lists.newArrayList();
    List<Long> usedIds = Lists.newArrayList();
    Set<String> tags = Collections.emptySet();
    if (config.containsKey("kb")) {
      JSONArray kbArray = config.getJSONArray("kb");

      for (int i = 0; i < kbArray.size(); i++) {
        JSONObject jsonObject = kbArray.getJSONObject(i);
        kbIds.add(jsonObject.getLong("id"));
        if (Boolean.TRUE.equals(jsonObject.getBoolean("enable"))) {
          usedIds.add(jsonObject.getLong("id"));
        }
      }

      if (CollectionUtils.isNotEmpty(kbIds)) {
        ProjectQueryRequest queryRequest = new ProjectQueryRequest();
        queryRequest.setProjectIdList(kbIds);
        List<Project> projectList = this.projectManager.query(queryRequest);
        List<RefInfo> refInfoList =
            this.refManager.getRefInfoByRef(String.valueOf(appid), RefTypeEnum.APP);
        Map<Long, Integer> kbId2Status = new HashMap<>();

        for (RefInfo refInfo : refInfoList) {
          if (refInfo.getRefedType().equals(RefedTypeEnum.KNOWLEDGE_BASE.name())
              && kbIds.contains(Long.parseLong(refInfo.getRefedId()))) {
            kbId2Status.put(Long.valueOf(refInfo.getRefedId()), refInfo.getStatus());
          }
        }

        if (CollectionUtils.isNotEmpty(projectList)) {
          Map<Long, String> projectMap =
              projectList.stream().collect(Collectors.toMap(Project::getId, Project::getName));

          for (int ix = 0; ix < kbArray.size(); ix++) {
            JSONObject jsonObject = kbArray.getJSONObject(ix);
            jsonObject.put("name", projectMap.get(jsonObject.getLong("id")));
            jsonObject.put("enable", Objects.equals(kbId2Status.get(jsonObject.getLong("id")), 1));
          }

          config.put("kb", kbArray);
          tags =
              projectList.stream()
                  .filter(it -> usedIds.contains(it.getId()))
                  .<String>map(Project::getTag)
                  .collect(Collectors.toSet());
        }
      }
    }

    boolean hasPublicNet =
        CollectionUtils.isNotEmpty(tags) && tags.contains(ProjectTagEnum.PUBLIC_NET.name());
    if (config.containsKey("chat")) {
      JSONObject chat = config.getJSONObject("chat");
      String ename = chat.getString("ename");
      JSONObject template = this.getChatTemplateByEname(ename);
      chat.putAll(template);
      if (hasPublicNet) {
        chat.remove("thinking_enabled");
        chat.remove("search_enabled");
      }
    }
  }

  private JSONObject getChatTemplateByEname(String ename) {
    Config appChat = this.configManager.query("APP_CHAT", "1");
    if (appChat != null && appChat.getConfig() != null) {
      for (Object o : (JSONArray) appChat.getConfig()) {
        JSONObject jsonObject = (JSONObject) o;
        if (Objects.equals(ename, jsonObject.getString("ename"))) {
          return (JSONObject) o;
        }
      }

      return new JSONObject();
    } else {
      return new JSONObject();
    }
  }

  @GetMapping({"/access_token/{accessToken}"})
  @ResponseBody
  public HttpResult<App> getAppInfoByAccessToken(@PathVariable String accessToken) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<App>() {
          public void check() {
            AssertUtils.assertParamStringIsNotBlank("accessToken", accessToken);
          }

          public App action() {
            List<RefInfo> refInfos =
                AppController.this.refManager.getRefInfoByRefed(
                    TokenUtils.splitToken(accessToken), RefedTypeEnum.ACCESS_TOKEN);
            if (CollectionUtils.isEmpty(refInfos)) {
              throw new SpgException(SpgMessageEnum.ACCESS_TOKEN_INVALID);
            } else {
              Optional<RefInfo> first =
                  refInfos.stream()
                      .filter(ref -> ref.getRefType().equals(RefTypeEnum.APP.name()))
                      .findFirst();
              RefInfo refInfo = first.get();
              if (refInfo == null) {
                throw new SpgException(SpgMessageEnum.ACCESS_TOKEN_INVALID);
              } else if (refInfo.getStatus() != 1) {
                throw new SpgException(SpgMessageEnum.ACCESS_TOKEN_FORBID);
              } else {
                App app =
                    AppController.this.appManager.queryById(Long.parseLong(first.get().getRefId()));
                JSONObject config = app.getConfig();
                if (config == null) {
                  return app;
                } else {
                  if (config.containsKey("llm")) {
                    JSONObject llm = config.getJSONObject("llm");
                    if (llm != null && llm.containsKey("modelId")) {
                      String llmId = llm.getString("modelId");
                      JSONObject llmInfo = AppController.this.userModelManager.getByModelId(llmId);
                      if (llmInfo != null && llmInfo.containsKey("model")) {
                        llm.put("name", llmInfo.getString("model"));
                        llm.put("provider", llmInfo.getString("provider"));
                        llm.put("logo", llmInfo.getString("logo"));
                      }

                      config.put("llm", llm);
                    }
                  }

                  AppController.this.fillConfig(config, app.getId());
                  app.setConfig(config);
                  return app;
                }
              }
            }
          }
        });
  }

  @PostMapping
  @ResponseBody
  public HttpResult<Long> create(@RequestBody AppRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Long>() {
          String userNo = AppController.this.getLoginAccount().getWorkNo();

          public void check() {
            AssertUtils.assertParamObjectIsNotNull("name", request.getName());
            AssertUtils.assertIntegerIsLessThan("name", request.getName().length(), 64);
            App byName = AppController.this.appManager.queryByName(request.getName());
            if (byName != null) {
              throw new SpgException(SpgMessageEnum.APP_NAME_EXIST);
            } else {
              AssertUtils.assertValidPattern(
                  request.getAlias(), "^[a-zA-Z0-9]{1,32}$", "Invalid alias format");
              List<App> aliasApps = AppController.this.appManager.queryByAlias(request.getAlias());
              if (CollectionUtils.isNotEmpty(aliasApps)) {
                throw new SpgException(SpgMessageEnum.APP_ALIAS_EXIST);
              }
            }
          }

          public Long action() {
            JSONObject config = request.getConfig();
            if (config == null) {
              config = new JSONObject();
            }

            config.put("language", "zh");
            List<UserModel> userModels =
                AppController.this.userModelManager.selectUserPrivateOrPublic(this.userNo);
            if (CollectionUtils.isNotEmpty(userModels)) {
              String modelId = null;

              for (UserModel userModel : userModels) {
                JSONArray modelList = userModel.getModelList();

                for (int i = 0; i < modelList.size(); i++) {
                  JSONObject model = modelList.getJSONObject(i);
                  if (StringUtils.equals(
                      model.getString("modelType"), ModelTypeEnum.LLM.getCode())) {
                    modelId = model.getString("modelId");
                    break;
                  }
                }

                if (StringUtils.isNotBlank(modelId)) {
                  break;
                }
              }

              JSONObject llm = new JSONObject();
              llm.put("modelId", modelId);
              config.put("llm", llm);
            }

            request.setConfig(config);
            request.setUserNo(this.userNo);
            return AppController.this.appManager.create(request);
          }
        });
  }

  @PostMapping({"/deploy"})
  @ResponseBody
  public HttpResult<Boolean> deploy(@RequestBody AppRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Boolean>() {
          App app = null;

          public void check() {
            AssertUtils.assertParamObjectIsNotNull("id", request.getId());
            this.app = AppController.this.appManager.queryById(request.getId());
            AssertUtils.assertParamObjectIsNotNull("app", this.app);
            AppController.this.appProjectManager.checkAppConfig(request.getId());
            AppController.this.checkAppOwner(
                AppController.this.getLoginAccount().getWorkNo(), request.getId());
          }

          public Boolean action() {
            List<RefInfo> refInfoByRef =
                AppController.this.refManager.getRefInfoByRef(
                    String.valueOf(request.getId()), RefTypeEnum.APP);
            Optional<RefInfo> first =
                refInfoByRef.stream()
                    .filter(ref -> ref.getRefedType().equals(RefedTypeEnum.ACCESS_TOKEN.name()))
                    .findFirst();
            if (first.isPresent()) {
              RefInfo refInfo = first.get();
              String config = refInfo.getConfig();
              JSONObject configJson = new JSONObject();
              if (StringUtils.isNotBlank(config)) {
                configJson = JSON.parseObject(config);
                configJson.put("appDeployTime", new Date());
              } else {
                configJson.put("appDeployTime", new Date());
              }

              refInfo.setConfig(configJson.toJSONString());
              return AppController.this.refManager.updateByPrimaryKeySelective(refInfo) > 0;
            } else {
              RefInfo refInfo =
                  new RefInfo(
                      "APP_ACCESS_TOKEN",
                      String.valueOf(request.getId()),
                      RefTypeEnum.APP.name(),
                      UniqueIdGenerator.generateShortUniqueId(),
                      RefedTypeEnum.ACCESS_TOKEN.name(),
                      1);
              JSONObject config = new JSONObject();
              config.put("appDeployTime", new Date());
              refInfo.setConfig(config.toJSONString());
              return AppController.this.refManager.create(refInfo) > 0L;
            }
          }
        });
  }

  @PutMapping({"/{appid}"})
  @ResponseBody
  public HttpResult<Boolean> update(@PathVariable Long appid, @RequestBody AppRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Boolean>() {
          String workNo = AppController.this.getLoginAccount().getWorkNo();

          public void check() {
            AppController.log.info(
                "update app, appid:{}, request:{}", appid, JSON.toJSONString(request));
            AssertUtils.assertParamObjectIsNotNull("appid", appid);
            AssertUtils.assertParamObjectIsNotNull("name", request.getName());
            AssertUtils.assertIntegerIsLessThan("name", request.getName().length(), 64);
            AppController.this.checkAppOwner(this.workNo, appid);
            App app = AppController.this.appManager.queryById(appid);
            AssertUtils.assertParamObjectIsNotNull("app", app);
            App byName = AppController.this.appManager.queryByName(request.getName());
            if (byName != null && !appid.equals(byName.getId())) {
              throw new SpgException(SpgMessageEnum.APP_NAME_EXIST);
            } else {
              if (request.getConfig() == null) {
                AssertUtils.assertValidPattern(
                    request.getAlias(), "^[a-zA-Z0-9]{1,32}$", "Invalid alias format");
                List<App> aliasApps =
                    AppController.this.appManager.queryByAlias(request.getAlias());
                if (CollectionUtils.isNotEmpty(aliasApps)
                    && aliasApps.stream().anyMatch(aliasApp -> !appid.equals(aliasApp.getId()))) {
                  throw new SpgException(SpgMessageEnum.APP_ALIAS_EXIST);
                }
              }

              List<RefInfo> refInfoByRef =
                  AppController.this.refManager.getRefInfoByRef(
                      String.valueOf(request.getId()), RefTypeEnum.APP);
              AtomicBoolean isPublish = new AtomicBoolean(false);
              if (CollectionUtils.isNotEmpty(refInfoByRef)) {
                refInfoByRef.stream()
                    .filter(ref -> ref.getRefedType().equals(RefedTypeEnum.ACCESS_TOKEN.name()))
                    .forEach(
                        refInfo -> {
                          if (refInfo.getStatus() == 1) {
                            isPublish.set(true);
                            if (StringUtils.isNotBlank(request.getAlias())
                                && !app.getAlias().equals(request.getAlias())
                                && request.getConfig() == null) {
                              throw new SpgException(
                                  SpgMessageEnum.APP_USED_ALREADY_CANNOT_UPDATE_ALIAS);
                            }
                          }
                        });
              }

              AppController.this.assertRefId(request.getConfig(), isPublish.get());
            }
          }

          public Boolean action() {
            request.setId(appid);
            request.setUserNo(this.workNo);
            return AppController.this.appManager.update(request) > 0;
          }
        });
  }

  @PutMapping({"/{appid}/access_token"})
  @ResponseBody
  public HttpResult<String> updateAccessToken(
      @PathVariable Long appid, @RequestBody Map<String, Object> params) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<String>() {
          String workNo = AppController.this.getLoginAccount().getWorkNo();

          public void check() {
            AssertUtils.assertParamObjectIsNotNull("appid", appid);
            AppController.this.checkAppOwner(this.workNo, appid);
          }

          public String action() {
            Boolean isActive = (Boolean) params.get("isActive");
            Boolean isReset = (Boolean) params.get("isReset");
            App app = AppController.this.appManager.queryById(appid);
            List<RefInfo> refInfoList =
                AppController.this.refManager.getRefInfoByRef(
                    String.valueOf(appid), RefTypeEnum.APP);
            if (CollectionUtils.isEmpty(refInfoList)) {
              return "";
            } else {
              Optional<RefInfo> first =
                  refInfoList.stream()
                      .filter(ref -> ref.getRefedType().equals(RefedTypeEnum.ACCESS_TOKEN.name()))
                      .findFirst();
              String token = "";
              if (first.isPresent()) {
                RefInfo refInfo = first.get();
                token = refInfo.getRefedId();
                if (isActive != null) {
                  refInfo.setStatus(isActive ? 1 : 0);
                }

                if (isReset != null && isReset) {
                  token = UniqueIdGenerator.generateShortUniqueId();
                  refInfo.setRefedId(token);
                }

                refInfo.setGmtModified(new Date());
                AppController.this.refManager.updateByPrimaryKeySelective(refInfo);
                return TokenUtils.combineAliasWithToken(app.getAlias(), token);
              } else {
                return TokenUtils.combineAliasWithToken(app.getAlias(), token);
              }
            }
          }
        });
  }

  @DeleteMapping({"/{appid}"})
  public HttpResult<Boolean> delete(@PathVariable Long appid) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Boolean>() {
          String workNo = AppController.this.getLoginAccount().getWorkNo();

          public void check() {
            AssertUtils.assertParamObjectIsNotNull("appid", appid);
            AppController.this.checkAppOwner(this.workNo, appid);
          }

          public Boolean action() {
            return AppController.this.appManager.deleteById(appid) > 0;
          }
        });
  }

  private void assertRefId(JSONObject config, boolean isDeploy) {
    if (config != null) {
      JSONArray kbArray = config.getJSONArray("kb");
      boolean hasEnableKb = false;
      if (CollectionUtils.isNotEmpty(kbArray)) {
        List<Long> kbIds = Lists.newArrayList();
        List<Long> usedIds = Lists.newArrayList();

        for (int i = 0; i < kbArray.size(); i++) {
          JSONObject jsonObject = kbArray.getJSONObject(i);
          kbIds.add(jsonObject.getLong("id"));
          if (Boolean.TRUE.equals(jsonObject.getBoolean("enable"))) {
            hasEnableKb = true;
            usedIds.add(jsonObject.getLong("id"));
          }
        }

        if (isDeploy && !hasEnableKb) {
          throw new SpgException(SpgMessageEnum.APP_NOT_SET_KB);
        }

        if (CollectionUtils.isNotEmpty(kbIds)) {
          ProjectQueryRequest queryRequest = new ProjectQueryRequest();
          queryRequest.setProjectIdList(kbIds);
          List<Project> projectList = this.projectManager.query(queryRequest);
          if (CollectionUtils.isEmpty(projectList) || projectList.size() != kbIds.size()) {
            throw new IllegalParamsException("kb id not exist", new Object[0]);
          }

          Set<String> tags =
              projectList.stream()
                  .filter(it -> usedIds.contains(it.getId()))
                  .<String>map(Project::getTag)
                  .collect(Collectors.toSet());
          if (tags.size() > 1) {
            throw new IllegalParamsException(
                "The external knowledge base and the local knowledge base cannot be associated with an application at the same time",
                new Object[0]);
          }
        }
      }

      JSONObject chat = config.getJSONObject("chat");
      if (chat != null && chat.containsKey("ename")) {
        JSONObject dbChat = new JSONObject();
        dbChat.put("ename", chat.getString("ename"));
        if (chat.containsKey("host_addr")) {
          dbChat.put("host_addr", chat.getString("host_addr"));
        }

        if (chat.containsKey("maya_http")) {
          dbChat.put("maya_http", chat.getString("maya_http"));
        }

        config.put("chat", dbChat);
      }

      JSONObject llm = config.getJSONObject("llm");
      if (llm != null) {
        String modelId = llm.getString("modelId");
        if (StringUtils.isNotBlank(modelId)) {
          JSONObject model = this.userModelManager.getByModelId(modelId);
          if (model == null) {
            throw new IllegalParamsException("llm id not exist", new Object[0]);
          }

          Utils.checkModel(this.defaultValue, model, ModelTypeEnum.LLM.getCode());
        }
      }
    }
  }

  @PostMapping({"/{appid}/apikey"})
  @ResponseBody
  public HttpResult<Long> createApiKey(
      @PathVariable Long appid, @RequestBody AppApiKeyRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Long>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("appid", appid);
            App app = AppController.this.appManager.queryById(appid);
            AssertUtils.assertParamObjectIsNotNull("app", app);
            AssertUtils.assertParamObjectIsNotNull("request body", request);
            AssertUtils.assertParamObjectIsNotNull("apikey name", request.getName());
            AppController.this.checkAppOwner(
                AppController.this.getLoginAccount().getWorkNo(), appid);
          }

          public Long action() {
            String apiKey = String.format("app_%s", UniqueIdGenerator.generateUniqueId());
            RefInfo refInfo = new RefInfo();
            refInfo.setName(request.getName());
            refInfo.setRefId(String.valueOf(appid));
            refInfo.setRefType(RefTypeEnum.APP.name());
            refInfo.setRefedId(apiKey);
            refInfo.setRefedType(RefedTypeEnum.API_KEY.name());
            refInfo.setStatus(1);
            return AppController.this.refManager.create(refInfo);
          }
        });
  }

  @GetMapping({"/{appid}/apikey"})
  @ResponseBody
  public HttpResult<List<ApiKeyDTO>> getApiKeyInfo(@PathVariable Long appid) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<List<ApiKeyDTO>>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("appid", appid);
            App app = AppController.this.appManager.queryById(appid);
            if (app == null) {
              throw new SpgException(SpgMessageEnum.APP_NOT_FOUND);
            }
          }

          public List<ApiKeyDTO> action() {
            List<ApiKeyDTO> result = Lists.newArrayList();
            List<RefInfo> refInfoByRef =
                AppController.this.refManager.getRefInfoByRef(
                    String.valueOf(appid), RefTypeEnum.APP);
            if (CollectionUtils.isEmpty(refInfoByRef)) {
              return result;
            } else {
              for (RefInfo info : refInfoByRef) {
                if (info.getRefedType().equals(RefedTypeEnum.API_KEY.name())) {
                  ApiKeyDTO apiKeyDTO = new ApiKeyDTO();
                  apiKeyDTO.setId(info.getId());
                  apiKeyDTO.setName(info.getName());
                  apiKeyDTO.setApiKey(info.getRefedId());
                  apiKeyDTO.setStatus(info.getStatus());
                  apiKeyDTO.setGmtCreate(info.getGmtCreate());
                  if (info.getConfig() != null) {
                    JSONObject config = JSON.parseObject(info.getConfig());
                    apiKeyDTO.setUsage(config.getDate("lastRequestTime"));
                  }

                  result.add(apiKeyDTO);
                }
              }

              return result;
            }
          }
        });
  }

  @PutMapping({"/{appid}/apikey"})
  @ResponseBody
  public HttpResult<Boolean> updateApiKey(
      @PathVariable Long appid, @RequestBody AppApiKeyRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Boolean>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("appid", appid);
            AssertUtils.assertParamObjectIsNotNull("apiKey", request.getApiKey());
            App app = AppController.this.appManager.queryById(appid);
            AssertUtils.assertParamObjectIsNotNull("app", app);
            AppController.this.checkAppOwner(
                AppController.this.getLoginAccount().getWorkNo(), appid);
          }

          public Boolean action() {
            RefInfo refInfo = new RefInfo();
            refInfo.setRefId(String.valueOf(appid));
            refInfo.setRefType(RefTypeEnum.APP.name());
            refInfo.setRefedId(request.getApiKey());
            refInfo.setRefedType(RefedTypeEnum.API_KEY.name());
            refInfo.setName(request.getName());
            refInfo.setStatus(request.getStatus());
            refInfo.setGmtModified(new Date());
            return AppController.this.refManager.updateByUniqueKey(refInfo) > 0;
          }
        });
  }

  @DeleteMapping({"/{appid}/apikey/{apiKey}"})
  @ResponseBody
  public HttpResult<Boolean> deleteApiKey(@PathVariable Long appid, @PathVariable String apiKey) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Boolean>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("appid", appid);
            AssertUtils.assertParamObjectIsNotNull("apiKey", apiKey);
            App app = AppController.this.appManager.queryById(appid);
            AssertUtils.assertParamObjectIsNotNull("app", app);
            AppController.this.checkAppOwner(
                AppController.this.getLoginAccount().getWorkNo(), appid);
          }

          public Boolean action() {
            RefInfo refInfo = new RefInfo();
            refInfo.setRefId(String.valueOf(appid));
            refInfo.setRefType(RefTypeEnum.APP.name());
            refInfo.setRefedId(apiKey);
            refInfo.setRefedType(RefedTypeEnum.API_KEY.name());
            return AppController.this.refManager.deleteByUniqueKey(refInfo) > 0;
          }
        });
  }

  private void checkAppOwner(String userNo, Long appId) {
    boolean hasPermission =
        this.permissionManager.hasPermission(
            userNo, appId, ResourceTagEnum.APP.name(), PermissionEnum.OWNER.name());
    if (!hasPermission) {
      throw new SpgException(SpgMessageEnum.APP_NOT_OWNER);
    }
  }
}
