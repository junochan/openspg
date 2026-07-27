package com.antgroup.openspgapp.api.http.server;

import com.antgroup.openspg.server.api.http.client.account.AccountService;
import com.antgroup.openspg.server.common.model.account.Account;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BaseController {
  @Autowired public AccountService accountService;

  public Account getLoginAccount() {
    return this.accountService.getLoginUser();
  }
}
