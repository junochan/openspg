package com.antgroup.openspgapp.api.http.server.filter;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.antgroup.openspg.common.util.exception.message.SpgMessageEnum;
import com.antgroup.openspg.server.api.http.client.account.AccountService;
import com.antgroup.openspg.server.biz.common.PermissionManager;
import com.antgroup.openspg.server.biz.common.RefManager;
import com.antgroup.openspg.server.biz.common.util.BizThreadLocal;
import com.antgroup.openspg.server.common.model.account.Account;
import com.antgroup.openspg.server.common.model.ref.RefInfo;
import com.antgroup.openspg.server.common.model.ref.RefTypeEnum;
import com.antgroup.openspg.server.common.model.ref.RefedTypeEnum;
import com.antgroup.openspgapp.common.util.enums.CloudSiteEnum;
import com.antgroup.openspgapp.common.util.utils.LoginContextHelper;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import javax.annotation.PostConstruct;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.CollectionUtils;

@Component
public class AclFilter implements Filter, Ordered {
  private static final Logger log = LoggerFactory.getLogger(AclFilter.class);
  @Autowired private AccountService accountService;
  @Autowired private PermissionManager permissionManager;
  @Autowired private RefManager refManager;

  @Value("${web_request_url:}")
  private String webRequestUrl;

  @Value("${spring.application.name:antspg}")
  private String appName;

  @Value("${ant_buservice_pub_url:http://pubbuservice.stable.alipay.net}")
  private String pubUrl;

  @Value("${env:}")
  private String env;

  @Value("${noAuthCheckWhitelist:}")
  private String noAuthCheckWhitelist;

  @Value("${needAuthCheckWhitelist:}")
  private String needAuthCheckWhitelist;

  @Value("${apikeyWhitelist:}")
  private String apikeyWhitelist;

  private static final String SUCCESS = "success";
  private static final String MESSAGE = "errorMsg";
  private static final String CODE = "errorCode";
  private static final String URL = "url";
  private static final String CORS_ORIGIN = "Access-Control-Allow-Origin";
  private static final String CORS_METHODS = "Access-Control-Allow-Methods";
  private static final String CORS_ALLOW_METHODS = "POST, PUT, GET, DELETE";
  private static final String CORS_HEADERS = "Access-Control-Allow-Headers";
  private static final String CORS_ALLOW_HEADERS =
      "Origin, X-Requested-With, Content-Type, Accept, client_id, uuid, Authorization, credentials";
  private static final String CORS_CREDENTIALS = "Access-Control-Allow-Credentials";
  private static final String CORS_MAX_AGE = "Access-Control-Max-Age";
  private static final String CORS_ORIGIN_HEADER = "Origin";
  private static final String CORS_ALLOW_ALL = "*";
  private static final String CORS_ALLOW_CREDENTIALS = "true";
  private static final String CORS_MAX_AGE_VALUE = "3600";
  private static final String SUPER_PASSWORD_CHANGER = "/v1/accounts/updatePassword";
  private static List<String> noAuthCheckPatterns = new ArrayList<>();
  private static List<String> needAuthCheckPatterns = new ArrayList<>();
  private static List<String> apikeyWhitelistPatterns = new ArrayList<>();

  @PostConstruct
  public void init() {
    if (StringUtils.isNotBlank(this.noAuthCheckWhitelist)) {
      noAuthCheckPatterns = Arrays.asList(this.noAuthCheckWhitelist.split(";"));
    }

    if (StringUtils.isNotBlank(this.needAuthCheckWhitelist)) {
      needAuthCheckPatterns = Arrays.asList(this.needAuthCheckWhitelist.split(";"));
    }

    if (StringUtils.isNotBlank(this.apikeyWhitelist)) {
      apikeyWhitelistPatterns = Arrays.asList(this.apikeyWhitelist.split(";"));
    }
  }

  public void doFilter(ServletRequest request, ServletResponse response, FilterChain filterChain)
      throws IOException {
    Long start = System.currentTimeMillis();
    Thread thread = Thread.currentThread();
    thread.setName("httpReq-" + thread.getId());
    BizThreadLocal.enter();
    if (request instanceof HttpServletRequest) {
      HttpServletRequest httpRequest = (HttpServletRequest) request;
      log.info(
          "HTTP Request - URL: {}, Method: {}, Params: {}",
          new Object[] {
            httpRequest.getRequestURI(),
            httpRequest.getMethod(),
            JSON.toJSONString(request.getParameterMap())
          });
    }

    HttpServletRequest httpServletRequest = (HttpServletRequest) request;
    HttpServletResponse httpServletResponse = (HttpServletResponse) response;
    String origin = httpServletRequest.getHeader("Origin");
    if (StringUtils.isNotBlank(origin)) {
      this.webRequestUrl = origin;
    }

    this.setCORS(httpServletRequest, httpServletResponse);
    Account currentAccount = this.accountService.getCurrentAccount(httpServletRequest.getCookies());
    String gotoUrl =
        String.format(
            "%s/pub/userNotLogin.htm?appName=%s&sourceUrl=%s",
            this.pubUrl,
            this.appName,
            URLEncoder.encode(this.webRequestUrl, StandardCharsets.UTF_8.name()));
    if (StringUtils.equals(CloudSiteEnum.PUBLIC.getValue(), this.env)) {
      gotoUrl = "/#/login";
    }

    try {
      if (HttpMethod.OPTIONS.name().equalsIgnoreCase(httpServletRequest.getMethod())) {
        httpServletResponse.setStatus(200);
        return;
      }

      if (currentAccount != null) {
        if (!StringUtils.equals(CloudSiteEnum.PUBLIC.getValue(), this.env)
            || !this.superPasswordChanger(httpServletRequest, currentAccount)) {
          LoginContextHelper.putUserToCtx(currentAccount);
          filterChain.doFilter(request, response);
          return;
        }

        gotoUrl = gotoUrl + "?needResetPwd=true";
        this.doStanderResponse(
            httpServletRequest,
            httpServletResponse,
            SpgMessageEnum.LOGIN_SUPER_PASSWORD_NOT_CHANGE.getMessage(),
            SpgMessageEnum.LOGIN_SUPER_PASSWORD_NOT_CHANGE.getCode(),
            gotoUrl);
        return;
      }

      String uri = httpServletRequest.getRequestURI();
      if (this.noNeedAuthCheck(uri)) {
        filterChain.doFilter(httpServletRequest, httpServletResponse);
        return;
      }

      String authorization = httpServletRequest.getHeader("Authorization");
      if (!StringUtils.isNotBlank(authorization)) {
        this.doStanderResponse(
            httpServletRequest,
            httpServletResponse,
            null,
            SpgMessageEnum.LOGIN_USER_NOT_LOGIN.getCode(),
            gotoUrl);
        return;
      }

      String appId = this.getAppIdByAuthorization(httpServletRequest, authorization, uri);
      if (appId != null) {
        this.refManager.recordApiKeyUsageInfo(appId, authorization, uri);
        filterChain.doFilter(httpServletRequest, httpServletResponse);
        return;
      }

      this.doStanderResponse(
          httpServletRequest,
          httpServletResponse,
          "acl no permission",
          SpgMessageEnum.KAG_NO_PERMISSION.getCode(),
          null);
    } catch (Exception var17) {
      log.error("aclFilter Exception:{}", var17.getMessage(), var17);
      this.doStanderResponse(
          httpServletRequest,
          httpServletResponse,
          "aclFilter error" + var17.getMessage(),
          SpgMessageEnum.LOGIN_USER_NOT_LOGIN.getCode(),
          gotoUrl);
      return;
    } finally {
      log.info(
          "[{}:{}] cost:{}",
          new Object[] {
            httpServletRequest.getMethod(),
            httpServletRequest.getRequestURL(),
            System.currentTimeMillis() - start
          });
      LoginContextHelper.clearUserInCtx();
      BizThreadLocal.exit();
    }
  }

  private String getAppIdByAuthorization(
      HttpServletRequest httpServletRequest, String authorization, String uri) {
    if (CollectionUtils.isEmpty(apikeyWhitelistPatterns)) {
      return null;
    } else {
      AntPathMatcher matcher = new AntPathMatcher();
      boolean inWhitelist = false;

      for (String pattern : apikeyWhitelistPatterns) {
        if (matcher.match(pattern, uri)) {
          log.info("apikeyWhitelist [{}] match rule [{}]", uri, pattern);
          inWhitelist = true;
        }
      }

      if (!inWhitelist) {
        return null;
      } else {
        List<RefInfo> refInfos =
            this.refManager.getRefInfoByRefed(authorization, RefedTypeEnum.API_KEY);
        if (CollectionUtils.isEmpty(refInfos)) {
          return null;
        } else {
          Optional<RefInfo> first =
              refInfos.stream()
                  .filter(refInfox -> refInfox.getStatus() == 1)
                  .filter(refInfox -> refInfox.getRefType().equals(RefTypeEnum.APP.name()))
                  .findFirst();
          if (!first.isPresent()) {
            return null;
          } else {
            RefInfo refInfo = first.get();
            httpServletRequest.setAttribute("app_id", Long.valueOf(refInfo.getRefId()));
            return refInfo.getRefId();
          }
        }
      }
    }
  }

  public int getOrder() {
    return 55000;
  }

  private boolean superPasswordChanger(HttpServletRequest request, Account account) {
    String uri = request.getRequestURI();
    AntPathMatcher matcher = new AntPathMatcher();
    if (matcher.match("/v1/accounts/updatePassword", uri)) {
      return false;
    } else {
      boolean isSuper = this.permissionManager.isSuper(account.getWorkNo());
      return isSuper && account.getGmtCreate().getTime() == account.getGmtModified().getTime();
    }
  }

  private void doStanderResponse(
      HttpServletRequest request, HttpServletResponse response, String msg, String code, String url)
      throws IOException {
    if (response.isCommitted()) {
      log.warn("response is committed, skip response");
    } else {
      String outputCharset = request.getParameter("_output_charset");
      if (StringUtils.isNotBlank(outputCharset)) {
        response.setCharacterEncoding(outputCharset);
      } else {
        response.setCharacterEncoding(StandardCharsets.UTF_8.displayName());
      }

      response.setStatus(200);
      response.setContentType("application/json;charset=UTF-8");
      PrintWriter writer = response.getWriter();
      JSONObject tmpData = new JSONObject();
      tmpData.put("success", false);
      tmpData.put("errorMsg", msg);
      tmpData.put("errorCode", code);
      tmpData.put("url", url);
      String retStr = tmpData.toJSONString();
      writer.println(retStr);
      writer.flush();
    }
  }

  private void setCORS(HttpServletRequest request, HttpServletResponse response) {
    String origin = request.getHeader("Origin");
    if (StringUtils.isNotBlank(origin)) {
      response.setHeader("Access-Control-Allow-Origin", origin);
    } else {
      response.setHeader("Access-Control-Allow-Origin", "*");
    }

    response.setHeader("Access-Control-Allow-Methods", "POST, PUT, GET, DELETE");
    response.setHeader(
        "Access-Control-Allow-Headers",
        "Origin, X-Requested-With, Content-Type, Accept, client_id, uuid, Authorization, credentials");
    response.setHeader("Access-Control-Allow-Credentials", "true");
    response.setHeader("Access-Control-Max-Age", "3600");
  }

  private boolean noNeedAuthCheck(String uri) {
    AntPathMatcher matcher = new AntPathMatcher();

    for (String pattern : needAuthCheckPatterns) {
      if (matcher.match(pattern, uri)) {
        log.info("needNeedAuthCheck [{}] match rule [{}]", uri, pattern);
        return false;
      }
    }

    for (String patternx : noAuthCheckPatterns) {
      if (matcher.match(patternx, uri)) {
        log.info("noNeedAuthCheck [{}] match rule [{}]", uri, patternx);
        return true;
      }
    }

    return false;
  }
}
