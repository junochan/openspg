package com.antgroup.openspgapp.core.reasoner.service.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.antgroup.openspg.common.util.StringUtils;
import com.antgroup.openspg.common.util.enums.ModelTypeEnum;
import com.antgroup.openspg.common.util.pemja.PemjaUtils;
import com.antgroup.openspg.common.util.pemja.PythonInvokeMethod;
import com.antgroup.openspg.common.util.pemja.model.PemjaConfig;
import com.antgroup.openspg.common.util.pemja.worker.PythonWorkerException;
import com.antgroup.openspg.server.common.model.exception.IllegalParamsException;
import com.antgroup.openspg.server.common.service.config.DefaultValue;
import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.Map;

public class Utils {
  public static Map<String, String> parseParams(String params) {
    Map<String, String> rst = new HashMap<>();
    JSONObject jsonObject = JSON.parseObject(params);

    for (String key : jsonObject.keySet()) {
      rst.put(key, jsonObject.getString(key));
    }

    return rst;
  }

  public static String checkVectorizer(DefaultValue reasonerValue, JSONObject config) {
    if (config != null && config.containsKey("vectorizer")) {
      try {
        JSONObject vectorizerConfig = config.getJSONObject("vectorizer");
        PemjaConfig pemjaConfig =
            new PemjaConfig(
                reasonerValue.getPythonExec(),
                reasonerValue.getPythonPaths(),
                reasonerValue.getPythonEnv(),
                reasonerValue.getSchemaUrlHost(),
                null,
                PythonInvokeMethod.BRIDGE_VECTORIZER_CHECKER,
                Maps.newHashMap());
        Object result =
            PemjaUtils.invoke(pemjaConfig, new Object[] {JSON.toJSONString(vectorizerConfig)});
        return result.toString();
      } catch (PythonWorkerException e) {
        throw new IllegalParamsException(
            e, "vectorizer config check failed: {}", extractPythonError(e));
      }
    } else {
      return "";
    }
  }

  public static String checkLLM(DefaultValue reasonerValue, JSONObject config) {
    if (config != null && config.containsKey("llm")) {
      try {
        JSONObject llm = config.getJSONObject("llm");
        PemjaConfig pemjaConfig =
            new PemjaConfig(
                reasonerValue.getPythonExec(),
                reasonerValue.getPythonPaths(),
                reasonerValue.getPythonEnv(),
                reasonerValue.getSchemaUrlHost(),
                null,
                PythonInvokeMethod.BRIDGE_LLM_CHECKER,
                Maps.newHashMap());
        Object result = PemjaUtils.invoke(pemjaConfig, new Object[] {llm.toJSONString()});
        return result.toString();
      } catch (PythonWorkerException e) {
        throw new IllegalParamsException(e, "llm config check failed: {}", extractPythonError(e));
      }
    } else {
      return "";
    }
  }

  public static String checkModel(DefaultValue reasonerValue, JSONObject config, String modelType) {
    if (config != null && !StringUtils.isBlank(modelType)) {
      try {
        PythonInvokeMethod pythonInvoke;
        if (StringUtils.equals(ModelTypeEnum.LLM.getCode(), modelType)) {
          pythonInvoke = PythonInvokeMethod.BRIDGE_LLM_CHECKER;
        } else {
          if (!StringUtils.equals(ModelTypeEnum.EMBEDDING.getCode(), modelType)) {
            return "";
          }

          pythonInvoke = PythonInvokeMethod.BRIDGE_VECTORIZER_CHECKER;
        }

        PemjaConfig pemjaConfig =
            new PemjaConfig(
                reasonerValue.getPythonExec(),
                reasonerValue.getPythonPaths(),
                reasonerValue.getPythonEnv(),
                reasonerValue.getSchemaUrlHost(),
                null,
                pythonInvoke,
                Maps.newHashMap());
        Object result = PemjaUtils.invoke(pemjaConfig, new Object[] {JSON.toJSONString(config)});
        return result.toString();
      } catch (PythonWorkerException e) {
        String configName =
            StringUtils.equals(ModelTypeEnum.EMBEDDING.getCode(), modelType) ? "vectorizer" : "llm";
        throw new IllegalParamsException(
            e, "{} config check failed: {}", configName, extractPythonError(e));
      }
    } else {
      return "";
    }
  }

  private static String extractPythonError(PythonWorkerException e) {
    String message = e.getMessage();
    if (StringUtils.isBlank(message)) {
      return "python worker error";
    }
    int stdoutIndex = message.indexOf("\nstdout:");
    if (stdoutIndex > 0) {
      message = message.substring(0, stdoutIndex);
    }
    String marker = "RuntimeError: ";
    int markerIndex = message.lastIndexOf(marker);
    if (markerIndex >= 0) {
      message = message.substring(markerIndex + marker.length());
    }
    return message.trim();
  }
}
