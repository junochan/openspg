package com.antgroup.openspgapp.api.http.server.account;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.antgroup.openspg.common.constants.SpgAppConstant;
import com.antgroup.openspg.common.util.StringUtils;
import com.antgroup.openspg.common.util.enums.LanguageEnum;
import com.antgroup.openspg.common.util.exception.SpgException;
import com.antgroup.openspg.common.util.exception.message.SpgMessageEnum;
import com.antgroup.openspg.server.api.facade.Paged;
import com.antgroup.openspg.server.api.http.server.HttpBizCallback;
import com.antgroup.openspg.server.api.http.server.HttpBizTemplate;
import com.antgroup.openspg.server.api.http.server.HttpResult;
import com.antgroup.openspg.server.biz.common.PermissionManager;
import com.antgroup.openspg.server.biz.common.util.AssertUtils;
import com.antgroup.openspg.server.common.model.account.Account;
import com.antgroup.openspg.server.common.model.exception.IllegalParamsException;
import com.antgroup.openspgapp.api.http.server.BaseController;
import com.antgroup.openspgapp.common.util.utils.LoginCacheHelper;
import com.antgroup.openspgapp.common.util.utils.LoginContextHelper;
import java.io.IOException;
import java.util.List;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"v1/accounts"})
public class AccountController extends BaseController {
  @Autowired private PermissionManager permissionManager;

  @GetMapping({"/"})
  @ResponseBody
  public HttpResult<Account> getAccount() {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Account>() {
          public void check() {}

          public Account action() {
            Account account = AccountController.this.getLoginAccount();
            if (null == account || StringUtils.isBlank(account.getWorkNo())) {
              AssertUtils.assertParamStringIsNotBlank("account", null);
            }

            return account;
          }
        });
  }

  @GetMapping({"/{queryStr}"})
  @ResponseBody
  public HttpResult<List<Account>> fuzzySearchAccounts(@PathVariable String queryStr) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<List<Account>>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("queryStr", queryStr);
          }

          public List<Account> action() {
            return AccountController.this.accountService.getAccountByKeyword(queryStr);
          }
        });
  }

  @GetMapping({"/list"})
  public HttpResult<Paged<Account>> getAccountList(String account, Integer page, Integer size) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Paged<Account>>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("page", page);
            AssertUtils.assertParamObjectIsNotNull("size", size);
            AssertUtils.assertParamIsTrue("page > 0", page > 0);
            AssertUtils.assertParamIsTrue("size > 0", size > 0);
          }

          public Paged<Account> action() {
            return AccountController.this.accountService.getAccountList(account, page, size);
          }
        });
  }

  @PostMapping
  @ResponseBody
  public HttpResult<Integer> create(@RequestBody Account request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Integer>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("account", request);
            AssertUtils.assertParamStringIsNotBlank("account", request.getAccount());
            AssertUtils.assertParamStringIsNotBlank("password", request.getPassword());
            if (!SpgAppConstant.ACCOUNT_PATTERN.matcher(request.getAccount()).matches()) {
              throw new IllegalParamsException(
                  "account length is 6-20, only support letters,numbers and underscores",
                  new Object[0]);
            } else {
              AccountController.this.assertCurrentUserIsSuper();
              Account account =
                  AccountController.this.accountService.getByUserNo(request.getAccount());
              if (account != null) {
                throw new IllegalParamsException("workNo already exists", new Object[0]);
              }
            }
          }

          public Integer action() {
            return AccountController.this.accountService.create(request);
          }
        });
  }

  @PostMapping({"/updatePassword"})
  @ResponseBody
  public HttpResult<Integer> updatePassword(@RequestBody Account request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Integer>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("account", request);
            if (StringUtils.isBlank(request.getWorkNo())) {
              request.setWorkNo(AccountController.this.getLoginAccount().getWorkNo());
            }

            AssertUtils.assertParamStringIsNotBlank("password", request.getPassword());
            AssertUtils.assertParamStringIsNotBlank(
                "confirmPassword", request.getConfirmPassword());
            if (!StringUtils.equals(request.getPassword(), request.getConfirmPassword())) {
              throw new IllegalParamsException("Inconsistent password input", new Object[0]);
            } else {
              Account account =
                  AccountController.this.accountService.getWithPrivateByUserNo(request.getWorkNo());
              if (account == null) {
                throw new IllegalParamsException("account not exist", new Object[0]);
              } else {
                String password =
                    AccountController.this.accountService.getSha256HexPassword(
                        request.getPassword(), account.getSalt());
                if (StringUtils.equals(password, account.getPassword())) {
                  throw new IllegalParamsException(
                      "The new password cannot be the same as the old password", new Object[0]);
                } else {
                  AccountController.this.assertCurrentUserIsSuper();
                }
              }
            }
          }

          public Integer action() {
            return AccountController.this.accountService.updatePassword(request);
          }
        });
  }

  @DeleteMapping({"/{workNo}"})
  @ResponseBody
  public HttpResult<Integer> delete(@PathVariable String workNo) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Integer>() {
          public void check() {
            AssertUtils.assertParamStringIsNotBlank("workNo", workNo);
            AccountController.this.assertCurrentUserIsSuper();
            if (AccountController.this.permissionManager.isSuper(workNo)) {
              throw new IllegalParamsException(
                  "super administrator cannot be deleted", new Object[0]);
            }
          }

          public Integer action() {
            return AccountController.this.accountService.deleteAccount(workNo);
          }
        });
  }

  @GetMapping({"/getAccountByWorkNo"})
  public HttpResult<Account> getAccountByWorkNo(String workNo) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Account>() {
          public void check() {
            AssertUtils.assertParamStringIsNotBlank("workNo", workNo);
          }

          public Account action() {
            return AccountController.this.accountService.getByUserNo(workNo);
          }
        });
  }

  private void assertCurrentUserIsSuper() {
    String userNo = this.getLoginAccount().getWorkNo();
    if (!this.permissionManager.isSuper(userNo)) {
      throw new IllegalParamsException("only super administrator operation", new Object[0]);
    }
  }

  @PostMapping({"/login"})
  public HttpResult<Boolean> login(
      HttpServletRequest request, HttpServletResponse response, @RequestBody Account account) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Boolean>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("account", account);
            AssertUtils.assertParamStringIsNotBlank("account", account.getAccount());
            AssertUtils.assertParamStringIsNotBlank("password", account.getPassword());
          }

          public Boolean action() {
            AccountController.this.cleanLoginInfo(request, response, account.getAccount());
            return AccountController.this.accountService.login(account, response);
          }
        });
  }

  @GetMapping({"/logout"})
  public HttpResult<String> logout(
      HttpServletRequest request, HttpServletResponse response, String redirectUrl) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<String>() {
          public void check() {}

          public String action() {
            String workNo = AccountController.this.getLoginAccount().getWorkNo();
            AccountController.this.cleanLoginInfo(request, response, workNo);
            return AccountController.this.accountService.logout(workNo, redirectUrl);
          }
        });
  }

  @PostMapping({"/updateUserConfig"})
  @ResponseBody
  public HttpResult<Integer> updateUserConfig(
      @RequestBody Account account, HttpServletRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Integer>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("account", account);
            AssertUtils.assertParamStringIsNotBlank("config", account.getConfig());
            JSONObject configJSON = JSON.parseObject(account.getConfig());
            String useCurrentLanguage = configJSON.getString("useCurrentLanguage");
            if (StringUtils.isNotBlank(useCurrentLanguage)
                && LanguageEnum.getByCode(useCurrentLanguage) == null) {
              throw new IllegalParamsException("language is not supported", new Object[0]);
            }
          }

          public Integer action() {
            try {
              Account accountCache =
                  AccountController.this.accountService.getCurrentAccount(request.getCookies());
              AssertUtils.assertParamObjectIsNotNull("account", accountCache);
              accountCache.setConfig(account.getConfig());
              return AccountController.this.accountService.updateUserConfig(
                  accountCache, request.getCookies());
            } catch (IOException var2) {
              throw new SpgException(var2, SpgMessageEnum.LOGIN_USER_NOT_LOGIN);
            }
          }
        });
  }

  private void cleanLoginInfo(
      HttpServletRequest request, HttpServletResponse response, String workNo) {
    LoginContextHelper.clearUserInCtx();
    LoginCacheHelper.removeLocalLoginAccount(workNo);
    Cookie[] cookies = request.getCookies();
    if (cookies != null && cookies.length > 0) {
      for (Cookie cookie : cookies) {
        cookie.setMaxAge(0);
        cookie.setPath("/");
        response.addCookie(cookie);
      }
    }
  }
}
