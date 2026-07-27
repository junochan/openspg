package com.antgroup.openspgapp.api.http.server.chat;

import com.alibaba.fastjson.JSON;
import com.antgroup.openspg.common.util.exception.SpgException;
import com.antgroup.openspg.common.util.exception.message.SpgMessageEnum;
import com.antgroup.openspg.server.api.http.server.HttpResult;
import com.antgroup.openspg.server.biz.common.RefManager;
import com.antgroup.openspg.server.biz.common.util.AssertUtils;
import com.antgroup.openspg.server.common.model.ref.RefInfo;
import com.antgroup.openspg.server.common.model.ref.RefTypeEnum;
import com.antgroup.openspg.server.common.model.ref.RefedTypeEnum;
import com.antgroup.openspgapp.api.http.common.ChatManager;
import com.antgroup.openspgapp.api.http.server.BaseController;
import com.antgroup.openspgapp.api.http.server.util.TokenUtils;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"v1/chat"})
public class ChatController extends BaseController {
  private static final Logger log = LoggerFactory.getLogger("SERVICE-COMPLETION");
  @Autowired private RefManager refManager;
  @Autowired private ChatManager chatManager;

  @PostMapping({"/completions"})
  public void completions(HttpServletResponse response, @RequestBody Map<String, Object> params)
      throws IOException {
    Long appId = (Long) params.get("app_id");
    Long sessionId = (Long) params.get("session_id");
    AssertUtils.assertParamObjectIsNotNull("app_id", appId);
    AssertUtils.assertParamObjectIsNotNull("session_id", sessionId);
    List<Map<String, Object>> prompts = (List<Map<String, Object>>) params.get("prompt");
    Boolean thinkingEnabled = (Boolean) params.get("thinking_enabled");
    Boolean searchEnabled = (Boolean) params.get("search_enabled");
    this.chatManager.doChat(response, appId, sessionId, prompts, thinkingEnabled, searchEnabled);
  }

  @PostMapping({"/completions/{accessToken}"})
  public void completionsWithAccessToken(
      HttpServletResponse response,
      @PathVariable String accessToken,
      @RequestBody Map<String, Object> params)
      throws IOException {
    try {
      Long appId = (Long) params.get("app_id");
      AssertUtils.assertParamObjectIsNotNull("app_id", appId);
      RefInfo key =
          this.refManager.getByUniqueKey(
              String.valueOf(appId),
              RefTypeEnum.APP,
              TokenUtils.splitToken(accessToken),
              RefedTypeEnum.ACCESS_TOKEN);
      if (key == null) {
        throw new SpgException(SpgMessageEnum.CHAT_ACCESS_TOKEN_INVALID);
      }

      if (key.getStatus() != 1) {
        throw new SpgException(SpgMessageEnum.CHAT_ACCESS_TOKEN_FORBID);
      }

      Long sessionId = (Long) params.get("session_id");
      AssertUtils.assertParamObjectIsNotNull("session_id", sessionId);
      List<Map<String, Object>> prompts = (List<Map<String, Object>>) params.get("prompt");
      Boolean thinkingEnabled = (Boolean) params.get("thinking_enabled");
      Boolean searchEnabled = (Boolean) params.get("search_enabled");
      this.chatManager.doChat(response, appId, sessionId, prompts, thinkingEnabled, searchEnabled);
    } catch (SpgException var10) {
      log.error("chat spg failed", var10);
      HttpResult result = new HttpResult();
      result.setSuccess(false);
      result.setErrorMsg(var10.getMessage());
      result.setErrorCode(var10.getCode());
      this.finishOutput(response, result);
    } catch (Exception var11) {
      log.error("chat failed", var11);
      HttpResult resultx = new HttpResult();
      resultx.setSuccess(false);
      resultx.setErrorMsg(var11.getMessage());
      this.finishOutput(response, resultx);
    }
  }

  private void finishOutput(HttpServletResponse response, HttpResult result) throws IOException {
    String line = "data: " + JSON.toJSONString(result) + "\n\n";
    this.streamOutput(response, line);
    this.chatManager.sleepBeforeNextStep(100L);
    response.getOutputStream().close();
  }

  private void streamOutput(HttpServletResponse response, String message) throws IOException {
    response.setContentType("text/event-stream;charset=UTF-8");
    response.getOutputStream().write(message.getBytes(StandardCharsets.UTF_8.name()));
    response.getOutputStream().flush();
  }
}
