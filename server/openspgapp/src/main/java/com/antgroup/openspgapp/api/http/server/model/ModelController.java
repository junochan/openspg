package com.antgroup.openspgapp.api.http.server.model;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.antgroup.openspg.common.util.StringUtils;
import com.antgroup.openspg.common.util.enums.ModelTypeEnum;
import com.antgroup.openspg.common.util.enums.PageModeEnum;
import com.antgroup.openspg.common.util.enums.VisibilityEnum;
import com.antgroup.openspg.common.util.exception.SpgException;
import com.antgroup.openspg.common.util.exception.message.SpgMessageEnum;
import com.antgroup.openspg.server.api.facade.dto.common.request.AppRequest;
import com.antgroup.openspg.server.api.facade.dto.common.request.ProjectQueryRequest;
import com.antgroup.openspg.server.api.http.server.HttpBizCallback;
import com.antgroup.openspg.server.api.http.server.HttpBizTemplate;
import com.antgroup.openspg.server.api.http.server.HttpResult;
import com.antgroup.openspg.server.biz.common.AppManager;
import com.antgroup.openspg.server.biz.common.ModelDetailManager;
import com.antgroup.openspg.server.biz.common.ModelProviderManager;
import com.antgroup.openspg.server.biz.common.ProjectManager;
import com.antgroup.openspg.server.biz.common.ProviderParamManager;
import com.antgroup.openspg.server.biz.common.RefManager;
import com.antgroup.openspg.server.biz.common.UserModelManager;
import com.antgroup.openspg.server.biz.common.util.AssertUtils;
import com.antgroup.openspg.server.common.model.app.App;
import com.antgroup.openspg.server.common.model.exception.IllegalParamsException;
import com.antgroup.openspg.server.common.model.modeldetail.ModelDetail;
import com.antgroup.openspg.server.common.model.modeldetail.ModelDetailQuery;
import com.antgroup.openspg.server.common.model.project.Project;
import com.antgroup.openspg.server.common.model.provider.ModelProvider;
import com.antgroup.openspg.server.common.model.providerparam.ProviderParam;
import com.antgroup.openspg.server.common.model.ref.RefInfo;
import com.antgroup.openspg.server.common.model.ref.RefTypeEnum;
import com.antgroup.openspg.server.common.model.usermodel.UserModel;
import com.antgroup.openspg.server.common.model.usermodel.UserModelDTO;
import com.antgroup.openspg.server.common.service.config.DefaultValue;
import com.antgroup.openspgapp.api.http.server.BaseController;
import com.antgroup.openspgapp.core.reasoner.service.utils.Utils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletRequest;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.HandlerMapping;

@RestController
@RequestMapping({"v1/model"})
public class ModelController extends BaseController {
  @Autowired private ModelProviderManager modelProviderManager;
  @Autowired private ProviderParamManager providerParamManager;
  @Autowired private UserModelManager userModelManager;
  @Autowired private RefManager refManager;
  @Autowired private ProjectManager projectManager;
  @Autowired private AppManager appManager;
  @Autowired private DefaultValue defaultValue;
  @Autowired private ModelDetailManager modelDetailManager;

  @GetMapping({"/provider/{modelType}", "/provider/"})
  @ResponseBody
  public HttpResult<List<ModelProvider>> providerList(
      @PathVariable(required = false) String modelType) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<List<ModelProvider>>() {
          public void check() {
            if (StringUtils.isNotBlank(modelType)) {
              ModelTypeEnum.getByCode(modelType);
            }
          }

          public List<ModelProvider> action() {
            return ModelController.this.modelProviderManager.query(modelType);
          }
        });
  }

  @GetMapping({"/provider/{provider}/{modelType}"})
  @ResponseBody
  public HttpResult<ProviderParam> providerParamList(
      @PathVariable String provider, @PathVariable String modelType) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<ProviderParam>() {
          public void check() {
            AssertUtils.assertParamStringIsNotBlank("provider", provider);
            AssertUtils.assertParamStringIsNotBlank("modelType", modelType);
          }

          public ProviderParam action() {
            return ModelController.this.providerParamManager.getByProviderAndModelType(
                provider, modelType);
          }
        });
  }

  @PostMapping
  @ResponseBody
  public HttpResult<Long> addUserModel(@RequestBody UserModelDTO request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Long>() {
          String userNo = ModelController.this.getLoginAccount().getWorkNo();
          Map<String, Object> modelTypeMap;

          public void check() {
            AssertUtils.assertParamObjectIsNotNull("request", request);
            AssertUtils.assertParamStringIsNotBlank("provider", request.getProvider());
            AssertUtils.assertParamStringIsNotBlank("name", request.getName());
            AssertUtils.assertIntegerIsLessThan("name", request.getName().length(), 64);
            AssertUtils.assertParamStringIsNotBlank("visibility", request.getVisibility());
            AssertUtils.assertParamObjectIsNotNull("config", request.getConfig());
            VisibilityEnum.getVisibilityEnum(request.getVisibility());
            ModelProvider provider =
                ModelController.this.modelProviderManager.getByProvider(request.getProvider());
            AssertUtils.assertParamObjectIsNotNull("query project by provider", provider);
            JSONObject config = request.getConfig();
            if (StringUtils.equals(provider.getProvider(), "Maya")
                && !config.containsKey("model")) {
              config.put("model", "maya/embedding");
            }

            if (StringUtils.equals(provider.getPageMode(), PageModeEnum.SINGLE.name())) {
              if (!config.containsKey("modelType")) {
                throw new IllegalParamsException("config.modelType is blank", new Object[0]);
              }

              if (!config.containsKey("model")) {
                throw new IllegalParamsException("config.model is blank", new Object[0]);
              }
            }

            List<UserModel> models =
                ModelController.this.userModelManager.getByProviderAndName(
                    request.getProvider(), request.getName());
            if (CollectionUtils.isNotEmpty(models)) {
              UserModel userModel = models.get(0);
              if (!StringUtils.equals(this.userNo, userModel.getUserNo())) {
                throw new SpgException(SpgMessageEnum.MODEL_PROVIDER_NAME_EXIST);
              }

              if (!StringUtils.equals(provider.getPageMode(), PageModeEnum.SINGLE.name())) {
                throw new SpgException(SpgMessageEnum.MODEL_PROVIDER_NAME_EXIST);
              }

              if (StringUtils.equals(userModel.getVisibility(), request.getVisibility())) {
                ModelTypeEnum.getByCode(request.getConfig().getString("modelType"));
                String modelName = request.getConfig().getString("model");
                JSONArray modelList = userModel.getModelList();

                for (int i = 0; i < modelList.size(); i++) {
                  String name = modelList.getJSONObject(i).getString("model");
                  if (StringUtils.equals(modelName, name)) {
                    throw new SpgException(SpgMessageEnum.MODEL_NAME_EXIST);
                  }
                }
              }
            }

            this.modelTypeMap = ModelController.this.userModelManager.getModelTypeMap();
            AssertUtils.assertParamObjectIsNotNull("modelTypeMap", this.modelTypeMap);
            ModelController.this.checkModel(provider, request.getConfig(), this.modelTypeMap);
          }

          public Long action() {
            request.setUserNo(this.userNo);
            return ModelController.this.userModelManager.insert(request, this.modelTypeMap);
          }
        });
  }

  @PutMapping({"/apikey"})
  @ResponseBody
  public HttpResult<Boolean> apikey(@RequestBody UserModelDTO request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Boolean>() {
          String workNo = ModelController.this.getLoginAccount().getWorkNo();

          public void check() {
            AssertUtils.assertParamObjectIsNotNull("request", request);
            AssertUtils.assertParamObjectIsNotNull("id", request.getId());
            AssertUtils.assertParamObjectIsNotNull("config", request.getConfig());
            UserModel userModel = ModelController.this.userModelManager.getById(request.getId());
            AssertUtils.assertParamObjectIsNotNull("userModel", userModel);
            ModelProvider provider =
                ModelController.this.modelProviderManager.getByProvider(userModel.getProvider());
            if (!StringUtils.equals(provider.getPageMode(), PageModeEnum.ALL.name())) {
              throw new SpgException(SpgMessageEnum.MODEL_PARAM_TYPE_NOT_SUPPORT);
            } else if (!StringUtils.equals(this.workNo, userModel.getUserNo())) {
              throw new IllegalParamsException("permission denied", new Object[0]);
            } else {
              JSONArray modelList = userModel.getModelList();
              if (CollectionUtils.isNotEmpty(modelList)) {
                JSONObject modelConfig = modelList.getJSONObject(0);
                modelConfig.putAll(request.getConfig());
                if (StringUtils.equals(
                    modelConfig.getString("modelType"), ModelTypeEnum.LLM.getCode())) {
                  Utils.checkLLM(ModelController.this.defaultValue, modelConfig);
                } else if (StringUtils.equals(
                    modelConfig.getString("modelType"), ModelTypeEnum.EMBEDDING.getCode())) {
                  Utils.checkVectorizer(ModelController.this.defaultValue, modelConfig);
                }
              }
            }
          }

          public Boolean action() {
            request.setUserNo(this.workNo);
            return ModelController.this.userModelManager.updateApiKey(request) > 0L;
          }
        });
  }

  @GetMapping({"/list/{modelType}", "/list/"})
  @ResponseBody
  public HttpResult<List<Map<String, Object>>> list(
      @PathVariable(required = false) String modelType, String queryStr, String modelId) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<List<Map<String, Object>>>() {
          public void check() {
            if (StringUtils.isNotBlank(modelType)) {
              ModelTypeEnum.getByCode(modelType);
            }
          }

          public List<Map<String, Object>> action() {
            return ModelController.this.userModelManager.list(
                modelType, queryStr, modelId, ModelController.this.getLoginAccount().getWorkNo());
          }
        });
  }

  @DeleteMapping({"/{provider}/{name}/**"})
  @ResponseBody
  public HttpResult<Boolean> deleteProviderModel(
      @PathVariable String provider,
      @PathVariable String name,
      String modelId,
      HttpServletRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Boolean>() {
          UserModel userModel;
          List<Long> ids = new ArrayList<>();
          String newName = ModelController.this.recoverTruncationParam(name, request);

          public void check() {
            AssertUtils.assertParamObjectIsNotNull("provider", provider);
            AssertUtils.assertParamObjectIsNotNull("name", this.newName);
            List<String> refedIdList = new ArrayList<>();
            if (StringUtils.isBlank(modelId)) {
              List<UserModel> userModels =
                  ModelController.this.userModelManager.getByProviderAndName(
                      provider, this.newName);
              if (CollectionUtils.isNotEmpty(userModels)) {
                this.userModel = userModels.get(0);
                userModels.forEach(
                    userModel -> {
                      this.ids.add(userModel.getId());
                      refedIdList.add(userModel.getInstanceId() + "@");
                    });
                this.ids =
                    userModels.stream().<Long>map(UserModel::getId).collect(Collectors.toList());
              }
            } else {
              refedIdList.add(modelId);
              String[] split = modelId.split("@");
              if (split.length == 2) {
                this.userModel = ModelController.this.userModelManager.getByInstanceId(split[0]);
              }
            }

            AssertUtils.assertParamObjectIsNotNull("userModel", this.userModel);
            if (!StringUtils.equals(
                ModelController.this.getLoginAccount().getWorkNo(), this.userModel.getUserNo())) {
              throw new SpgException(SpgMessageEnum.MODEL_NOT_PERMISSION);
            } else {
              ModelController.this.assertModelNotUsed(refedIdList);
            }
          }

          public Boolean action() {
            return StringUtils.isBlank(modelId)
                ? ModelController.this.userModelManager.deleteByIds(this.ids) > 0
                : ModelController.this.userModelManager.deleteModel(
                    this.userModel.getId(), modelId);
          }
        });
  }

  private void assertModelNotUsed(List<String> refedIdList) {
    Map<String, List<String>> refMap = new HashMap<>();

    for (String refedId : refedIdList) {
      List<RefInfo> refInfos = this.refManager.getRefInfoByRightMatchRefedId(refedId);
      refInfos.forEach(
          refInfo ->
              refMap
                  .computeIfAbsent(refInfo.getRefType(), r -> new ArrayList<>())
                  .add(refInfo.getRefId()));
    }

    if (MapUtils.isNotEmpty(refMap)) {
      StringBuilder sb = new StringBuilder();
      List<String> knowledgeBaseIdList = refMap.get(RefTypeEnum.KNOWLEDGE_BASE.name());
      if (CollectionUtils.isNotEmpty(knowledgeBaseIdList)) {
        ProjectQueryRequest projectQuery = new ProjectQueryRequest();
        projectQuery.setProjectIdList(
            knowledgeBaseIdList.stream().map(Long::parseLong).collect(Collectors.toList()));
        List<Project> projects = this.projectManager.query(projectQuery);
        sb.append(
            ". Reference Knowledge Base:【"
                + projects.stream()
                    .<CharSequence>map(Project::getName)
                    .collect(Collectors.joining("】,【"))
                + "】");
      }

      List<String> appIdList = refMap.get(RefTypeEnum.APP.name());
      if (CollectionUtils.isNotEmpty(appIdList)) {
        AppRequest appRequest = new AppRequest();
        appRequest.setIdList(appIdList.stream().map(Long::parseLong).collect(Collectors.toList()));
        List<App> apps = this.appManager.queryPage(appRequest, 1L, 10000L);
        sb.append(
            ". Reference App:【"
                + apps.stream().<CharSequence>map(App::getName).collect(Collectors.joining("】,【"))
                + "】");
      }

      throw new SpgException(
          SpgMessageEnum.MODEL_USED_ALREADY_CANNOT_DELETE, new String[] {sb.toString()});
    }
  }

  @PutMapping
  @ResponseBody
  public HttpResult<Boolean> updateUserModel(@RequestBody UserModelDTO request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Boolean>() {
          List<Long> ids = new ArrayList<>();
          String userNo = ModelController.this.getLoginAccount().getWorkNo();
          String configStr;

          public void check() {
            AssertUtils.assertParamObjectIsNotNull("request", request);
            AssertUtils.assertParamObjectIsNotNull("provider", request.getProvider());
            AssertUtils.assertParamStringIsNotBlank("name", request.getName());
            AssertUtils.assertIntegerIsLessThan("name", request.getName().length(), 64);
            AssertUtils.assertParamStringIsNotBlank("newName", request.getNewName());
            AssertUtils.assertIntegerIsLessThan("newName", request.getNewName().length(), 64);
            ModelProvider provider =
                ModelController.this.modelProviderManager.getByProvider(request.getProvider());
            AssertUtils.assertParamObjectIsNotNull("query provider by provider", provider);
            if (StringUtils.equals(provider.getPageMode(), PageModeEnum.SINGLE.name())) {
              request.setVisibility(null);
            } else {
              AssertUtils.assertParamStringIsNotBlank("visibility", request.getVisibility());
              VisibilityEnum.getVisibilityEnum(request.getVisibility());
            }

            List<UserModel> userModels =
                ModelController.this.userModelManager.getByProviderAndName(
                    provider.getProvider(), request.getName());
            AssertUtils.assertParamCollectionIsNotEmpty("userModels", userModels);
            UserModel model = userModels.get(0);
            if (!StringUtils.equals(this.userNo, model.getUserNo())) {
              throw new SpgException(SpgMessageEnum.MODEL_NOT_PERMISSION);
            } else {
              if (StringUtils.equals(provider.getPageMode(), PageModeEnum.SINGLE.name())) {
                this.ids =
                    userModels.stream().<Long>map(UserModel::getId).collect(Collectors.toList());
                this.configStr = null;
              } else {
                this.ids = Arrays.asList(model.getId());
                JSONArray modelList = model.getModelList();
                if (CollectionUtils.isNotEmpty(modelList)) {
                  for (int i = 0; i < modelList.size(); i++) {
                    JSONObject modelConfig = modelList.getJSONObject(i);
                    modelConfig.remove("customize");
                    if (request.getCustomize() != null) {
                      modelConfig.put("customize", request.getCustomize());
                    }
                  }
                }

                this.configStr =
                    JSON.toJSONString(
                        modelList,
                        new SerializerFeature[] {SerializerFeature.DisableCircularReferenceDetect});
              }

              List<UserModel> models =
                  ModelController.this.userModelManager.getByProviderAndName(
                      provider.getProvider(), request.getNewName());
              if (CollectionUtils.isNotEmpty(models)) {
                UserModel userModel = models.get(0);
                if (!StringUtils.equals(this.userNo, userModel.getUserNo())) {
                  throw new SpgException(SpgMessageEnum.MODEL_PROVIDER_NAME_EXIST);
                }
              }
            }
          }

          public Boolean action() {
            return CollectionUtils.isEmpty(this.ids)
                ? false
                : ModelController.this.userModelManager.updateBaseInfoByIds(
                        this.ids,
                        request.getNewName(),
                        request.getVisibility(),
                        this.userNo,
                        this.configStr)
                    > 0L;
          }
        });
  }

  @PutMapping({"/{modelId}/**"})
  @ResponseBody
  public HttpResult<Boolean> updateModelVisibility(
      @PathVariable String modelId,
      String visibility,
      @RequestBody JSONObject customize,
      HttpServletRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Boolean>() {
          String userNo = ModelController.this.getLoginAccount().getWorkNo();
          String newModelId = ModelController.this.recoverTruncationParam(modelId, request);

          public void check() {
            AssertUtils.assertParamStringIsNotBlank("visibility", visibility);
            VisibilityEnum.getVisibilityEnum(visibility);
            String[] split = this.newModelId.split("@");
            if (split.length < 2) {
              throw new SpgException(SpgMessageEnum.MODEL_PARAM_TYPE_NOT_SUPPORT);
            } else {
              String instanceId = split[0];
              UserModel userModel =
                  ModelController.this.userModelManager.getByInstanceId(instanceId);
              AssertUtils.assertParamObjectIsNotNull("userModel", userModel);
              if (!StringUtils.equals(this.userNo, userModel.getUserNo())) {
                throw new SpgException(SpgMessageEnum.MODEL_NOT_PERMISSION);
              } else {
                ModelProvider provider =
                    ModelController.this.modelProviderManager.getByProvider(
                        userModel.getProvider());
                AssertUtils.assertParamObjectIsNotNull("query provider by provider", provider);
                if (!StringUtils.equals(provider.getPageMode(), PageModeEnum.SINGLE.name())) {
                  throw new SpgException(SpgMessageEnum.MODEL_PARAM_TYPE_NOT_SUPPORT);
                }
              }
            }
          }

          public Boolean action() {
            return ModelController.this.userModelManager.updateModelVisibility(
                this.newModelId, visibility, customize);
          }
        });
  }

  private void checkModel(
      ModelProvider provider, JSONObject config, Map<String, Object> modelTypeMap) {
    if (StringUtils.equals(provider.getPageMode(), PageModeEnum.SINGLE.name())) {
      if (!config.containsKey("modelType")) {
        throw new IllegalParamsException("config.modelType is blank", new Object[0]);
      }

      String modelType = config.getString("modelType");
      config.put("type", modelTypeMap.get(provider.getProvider() + "_" + modelType));
      Utils.checkModel(this.defaultValue, config, modelType);
    } else {
      ModelDetailQuery modelDetailQuery = new ModelDetailQuery();
      modelDetailQuery.setProvider(provider.getProvider());
      List<ModelDetail> modelDetailList = this.modelDetailManager.query(modelDetailQuery);
      AssertUtils.assertParamCollectionIsNotEmpty("modelDetailList", modelDetailList);
      ModelDetail modelDetail = modelDetailList.get(0);
      JSONObject completeConfig = new JSONObject();
      completeConfig.put(
          "type", modelTypeMap.get(provider.getProvider() + "_" + modelDetail.getType()));
      completeConfig.putAll(config);
      completeConfig.put("model", modelDetail.getName());
      completeConfig.put("modelType", modelDetail.getType());
      Utils.checkModel(this.defaultValue, completeConfig, modelDetail.getType());
    }
  }

  private String recoverTruncationParam(String param, HttpServletRequest request) {
    String path =
        request.getAttribute(HandlerMapping.PATH_WITHIN_HANDLER_MAPPING_ATTRIBUTE).toString();
    String path2 = request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE).toString();
    String args = new AntPathMatcher().extractPathWithinPattern(path2, path);
    return StringUtils.isBlank(args) ? param : param + "/" + args;
  }
}
