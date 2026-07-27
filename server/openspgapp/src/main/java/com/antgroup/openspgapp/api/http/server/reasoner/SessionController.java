package com.antgroup.openspgapp.api.http.server.reasoner;

import com.antgroup.openspg.common.util.StringUtils;
import com.antgroup.openspg.common.util.enums.SessionTypeEnum;
import com.antgroup.openspg.common.util.exception.SpgException;
import com.antgroup.openspg.common.util.exception.message.SpgMessageEnum;
import com.antgroup.openspg.server.api.http.server.HttpBizCallback;
import com.antgroup.openspg.server.api.http.server.HttpBizTemplate;
import com.antgroup.openspg.server.api.http.server.HttpResult;
import com.antgroup.openspg.server.biz.common.PermissionManager;
import com.antgroup.openspg.server.biz.common.ProjectManager;
import com.antgroup.openspg.server.biz.common.RefManager;
import com.antgroup.openspg.server.biz.common.util.AssertUtils;
import com.antgroup.openspg.server.common.model.account.Account;
import com.antgroup.openspg.server.common.model.ref.RefInfo;
import com.antgroup.openspg.server.common.model.ref.RefTypeEnum;
import com.antgroup.openspg.server.common.model.ref.RefedTypeEnum;
import com.antgroup.openspgapp.api.http.server.BaseController;
import com.antgroup.openspgapp.api.http.server.util.TokenUtils;
import com.antgroup.openspgapp.biz.reasoner.SessionManager;
import com.antgroup.openspgapp.core.reasoner.model.Session;
import com.antgroup.openspgapp.server.api.facade.dto.reasoner.session.CreateSessionRequest;
import com.antgroup.openspgapp.server.api.facade.dto.reasoner.session.ListSessionRequest;
import com.antgroup.openspgapp.server.api.facade.dto.reasoner.session.SessionResponse;
import com.antgroup.openspgapp.server.api.facade.dto.reasoner.session.UpdateSessionRequest;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping({"/public/v1/reasoner/session"})
public class SessionController extends BaseController {
  @Autowired private SessionManager sessionManager;
  @Autowired private PermissionManager permissionManager;
  @Autowired private ProjectManager projectManager;
  @Autowired private RefManager refManager;

  @RequestMapping(
      value = {"/create"},
      method = {RequestMethod.POST})
  @ResponseBody
  public HttpResult<SessionResponse> sessionCreate(@RequestBody CreateSessionRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<SessionResponse>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("request", request);
            AssertUtils.assertParamObjectIsNotNull("appId", request.getAppId());
            AssertUtils.assertParamObjectIsNotNull("name", request.getName());
            if (StringUtils.isBlank(request.getType())) {
              request.setType(SessionTypeEnum.NORMAL.name());
            }

            if (StringUtils.isNotBlank(request.getAccessToken())) {
              SessionController.this.checkAccessToken(request.getAccessToken());
              request.setUserNo(request.getAccessToken());
            }
          }

          public SessionResponse action() {
            if (StringUtils.isBlank(request.getUserNo())) {
              Account account = SessionController.this.getLoginAccount();
              request.setUserNo(account != null ? account.getWorkNo() : "system");
            }

            Session session =
                new Session(
                    null,
                    request.getAppId(),
                    request.getUserNo(),
                    request.getName(),
                    request.getDescription());
            session.setType(request.getType());
            session = SessionController.this.sessionManager.createSession(session);
            return Utils.convert(session);
          }
        });
  }

  @RequestMapping(
      value = {"/update"},
      method = {RequestMethod.POST})
  @ResponseBody
  public HttpResult<Integer> sessionUpdate(@RequestBody UpdateSessionRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Integer>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("request", request);
            AssertUtils.assertParamObjectIsNotNull("id", request.getId());
            if (StringUtils.isNotBlank(request.getAccessToken())) {
              SessionController.this.checkTokenAndPermission(
                  request.getAccessToken(), request.getId());
            }
          }

          public Integer action() {
            Session session =
                new Session(
                    request.getId(), null, null, request.getName(), request.getDescription());
            int cnt = SessionController.this.sessionManager.updateSession(session);
            if (cnt <= 0) {
              throw new RuntimeException("update session failed");
            } else {
              return cnt;
            }
          }
        });
  }

  @RequestMapping(
      value = {"/delete"},
      method = {RequestMethod.POST})
  @ResponseBody
  public HttpResult<Integer> sessionDelete(@RequestBody UpdateSessionRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Integer>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("request", request);
            AssertUtils.assertParamObjectIsNotNull("id", request.getId());
            if (StringUtils.isNotBlank(request.getAccessToken())) {
              SessionController.this.checkTokenAndPermission(
                  request.getAccessToken(), request.getId());
            }
          }

          public Integer action() {
            Session session = new Session(request.getId(), null, null, null, null);
            int cnt = SessionController.this.sessionManager.deleteSession(session);
            if (cnt <= 0) {
              throw new RuntimeException("delete session failed");
            } else {
              return cnt;
            }
          }
        });
  }

  @RequestMapping(
      value = {"/list"},
      method = {RequestMethod.GET})
  @ResponseBody
  public HttpResult<List<SessionResponse>> sessionList(ListSessionRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<List<SessionResponse>>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("request", request);
            AssertUtils.assertParamObjectIsNotNull("appId", request.getAppId());
            if (StringUtils.isNotBlank(request.getAccessToken())) {
              request.setUserNo(request.getAccessToken());
            }
          }

          public List<SessionResponse> action() {
            if (StringUtils.isBlank(request.getUserNo())) {
              Account account = SessionController.this.getLoginAccount();
              if (account != null) {
                request.setUserNo(account.getWorkNo());
              }
            }

            int limit = null == request.getLimit() ? 10 : request.getLimit();
            if (StringUtils.isBlank(request.getType())) {
              request.setType(SessionTypeEnum.NORMAL.name());
            }

            return SessionController.this.sessionManager
                .queryRecentSession(
                    request.getAppId(), request.getUserNo(), request.getType(), limit)
                .stream()
                .map(Utils::convert)
                .collect(Collectors.toList());
          }
        });
  }

  private void checkAccessToken(String accessToken) {
    List<RefInfo> refInfos =
        this.refManager.getRefInfoByRefed(
            TokenUtils.splitToken(accessToken), RefedTypeEnum.ACCESS_TOKEN);
    if (CollectionUtils.isEmpty(refInfos)) {
      throw new SpgException(SpgMessageEnum.ACCESS_TOKEN_INVALID);
    } else {
      Optional<RefInfo> first =
          refInfos.stream()
              .filter(ref -> ref.getRefType().equals(RefTypeEnum.APP.name()))
              .filter(ref -> ref.getStatus() == 1)
              .findFirst();
      if (!first.isPresent()) {
        throw new SpgException(SpgMessageEnum.ACCESS_TOKEN_FORBID);
      }
    }
  }

  private void checkTokenAndPermission(String accessToken, Long sessionId) {
    this.checkAccessToken(accessToken);
    Session session = this.sessionManager.query(sessionId);
    if (session != null) {
      if (!session.getUserNo().equals(accessToken)) {
        throw new SpgException(SpgMessageEnum.ACCESS_TOKEN_FORBID);
      }
    }
  }
}
