package com.antgroup.openspgapp.api.http.server.config;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.antgroup.openspg.common.util.StringUtils;
import com.antgroup.openspg.common.util.neo4j.Neo4jDriverManager;
import com.antgroup.openspg.server.api.facade.dto.common.request.ConfigRequest;
import com.antgroup.openspg.server.api.http.server.HttpBizCallback;
import com.antgroup.openspg.server.api.http.server.HttpBizTemplate;
import com.antgroup.openspg.server.api.http.server.HttpResult;
import com.antgroup.openspg.server.biz.common.ConfigManager;
import com.antgroup.openspg.server.biz.common.PermissionManager;
import com.antgroup.openspg.server.biz.common.util.AssertUtils;
import com.antgroup.openspg.server.common.model.config.Config;
import com.antgroup.openspg.server.common.model.exception.IllegalParamsException;
import com.antgroup.openspg.server.common.service.config.DefaultValue;
import com.antgroup.openspgapp.api.http.server.BaseController;
import com.antgroup.openspgapp.core.reasoner.service.utils.Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"v1/configs"})
public class ConfigController extends BaseController {
  @Autowired private ConfigManager configManager;
  @Autowired private PermissionManager permissionManager;
  @Autowired private DefaultValue defaultValue;

  @Value("${env:ant}")
  private String env;

  private static final String SYSTEM_CONFIG = "SYSTEM_CONFIG";

  @GetMapping({"/{configId}/version/{version}"})
  @ResponseBody
  public HttpResult<Config> getConfigListByCondition(
      @PathVariable String configId, @PathVariable String version) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Config>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("configId", configId);
            AssertUtils.assertParamObjectIsNotNull("version", version);
          }

          public Config action() {
            return ConfigController.this.configManager.query(configId, version);
          }
        });
  }

  @PostMapping
  @ResponseBody
  public HttpResult<Integer> create(@RequestBody ConfigRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Integer>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("Config", request);
            AssertUtils.assertParamObjectIsNotNull("configId", request.getConfig());
            AssertUtils.assertParamObjectIsNotNull("version", request.getVersion());
            ConfigController.this.assertCurrentUserIsSuper();
            JSONObject configJson = JSON.parseObject(request.getConfig());
            ConfigController.this.configManager.backwardCompatible(configJson);
            ConfigController.this.configManager.generateLLMIdCompletionLLM(configJson);
            request.setConfig(JSON.toJSONString(configJson));
            ConfigController.this.checkGraphStore(configJson);
            Utils.checkVectorizer(ConfigController.this.defaultValue, configJson);
            if (configJson.containsKey("llm")) {
              Utils.checkLLM(ConfigController.this.defaultValue, configJson);
            }
          }

          public Integer action() {
            return ConfigController.this.configManager.create(request);
          }
        });
  }

  @PutMapping({"/{id}"})
  @ResponseBody
  public HttpResult<Integer> update(@PathVariable Long id, @RequestBody ConfigRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Integer>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("Config", request);
            AssertUtils.assertParamObjectIsNotNull("id", request.getId());
            Config config = ConfigController.this.configManager.getById(id);
            AssertUtils.assertParamObjectIsNotNull("config", config);
            if (StringUtils.equals(config.getResourceType(), "SYSTEM_CONFIG")) {
              throw new IllegalParamsException("system config can not be updated", new Object[0]);
            } else {
              ConfigController.this.assertCurrentUserIsSuper();
              JSONObject oldConfig = (JSONObject) config.getConfig();
              boolean unifiedLLMId = false;
              if (oldConfig != null) {
                JSONObject oldLLM = oldConfig.getJSONObject("llm");
                if (oldLLM != null && StringUtils.isBlank(oldLLM.getString("llm_id"))) {
                  unifiedLLMId = true;
                }
              }

              ConfigController.this.configManager.backwardCompatible(oldConfig);
              ConfigController.this.configManager.generateLLMIdCompletionLLM(oldConfig);
              String oldLlmId = ConfigController.this.configManager.getLLMIdByConfig(oldConfig);
              JSONObject configJson = JSON.parseObject(request.getConfig());
              ConfigController.this.configManager.handleApiKey(
                  configJson, JSON.toJSONString(config.getConfig()));
              ConfigController.this.configManager.backwardCompatible(configJson);
              ConfigController.this.configManager.generateLLMIdCompletionLLM(configJson);
              request.setConfig(JSON.toJSONString(configJson));
              ConfigController.this.checkGraphStore(configJson);
              Utils.checkVectorizer(ConfigController.this.defaultValue, configJson);
              String llmId = ConfigController.this.configManager.getLLMIdByConfig(configJson);
              if (unifiedLLMId) {
                oldLlmId = llmId;
              }

              if (configJson.containsKey("llm")
                  && (!StringUtils.equals(oldLlmId, llmId)
                      || ConfigController.this.configManager.isLLMChange(oldConfig, configJson))) {
                Utils.checkLLM(ConfigController.this.defaultValue, configJson);
              }
            }
          }

          public Integer action() {
            return ConfigController.this.configManager.update(request);
          }
        });
  }

  private void checkGraphStore(JSONObject config) {
    JSONObject graphStore = config.getJSONObject("graph_store");
    AssertUtils.assertParamObjectIsNotNull("graphStore", graphStore);
    String uri = graphStore.getString("uri");
    AssertUtils.assertParamObjectIsNotNull("uri", uri);
    String user = graphStore.getString("user");
    AssertUtils.assertParamObjectIsNotNull("user", user);
    String password = graphStore.getString("password");
    AssertUtils.assertParamObjectIsNotNull("password", password);
    Neo4jDriverManager.getNeo4jDriver(uri, user, password);
  }

  public String getEnv() {
    return this.env;
  }

  public void setEnv(String env) {
    this.env = env;
  }

  private void assertCurrentUserIsSuper() {
    String userNo = this.getLoginAccount().getWorkNo();
    if (!this.permissionManager.isSuper(userNo)) {
      throw new IllegalParamsException("only super administrator operation", new Object[0]);
    }
  }
}
