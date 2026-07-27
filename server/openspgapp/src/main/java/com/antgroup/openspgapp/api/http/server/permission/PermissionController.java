package com.antgroup.openspgapp.api.http.server.permission;

import com.antgroup.openspg.common.util.StringUtils;
import com.antgroup.openspg.common.util.enums.PermissionEnum;
import com.antgroup.openspg.common.util.enums.ResourceTagEnum;
import com.antgroup.openspg.common.util.exception.SpgException;
import com.antgroup.openspg.common.util.exception.message.SpgMessageEnum;
import com.antgroup.openspg.server.api.facade.dto.common.request.PermissionRequest;
import com.antgroup.openspg.server.api.http.server.HttpBizCallback;
import com.antgroup.openspg.server.api.http.server.HttpBizTemplate;
import com.antgroup.openspg.server.api.http.server.HttpResult;
import com.antgroup.openspg.server.biz.common.PermissionManager;
import com.antgroup.openspg.server.biz.common.util.AssertUtils;
import com.antgroup.openspg.server.common.model.account.Account;
import com.antgroup.openspg.server.common.model.exception.IllegalParamsException;
import com.antgroup.openspg.server.common.model.permission.Permission;
import com.antgroup.openspg.server.common.model.project.AccountRoleInfo;
import com.antgroup.openspgapp.api.http.server.BaseController;
import com.antgroup.openspgapp.server.api.facade.dto.Page;
import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.apache.commons.collections4.CollectionUtils;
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
@RequestMapping({"v1/permissions"})
public class PermissionController extends BaseController {
  @Autowired private PermissionManager permissionManager;

  @GetMapping({"/{resourceTag}/id/{resourceId}"})
  @ResponseBody
  public HttpResult<Page<List<Permission>>> getPermissionList(
      @PathVariable String resourceTag,
      @PathVariable Long resourceId,
      String roleType,
      String queryStr,
      Long pageNo,
      Long pageSize) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Page<List<Permission>>>() {
          public void check() {
            AssertUtils.assertParamStringIsNotBlank("resourceTag", resourceTag);
            AssertUtils.assertParamObjectIsNotNull("resourceId", resourceId);
            if (StringUtils.equals(resourceTag, ResourceTagEnum.KNOWLEDGE_BASE.name())) {
              String userNo = PermissionController.this.getLoginAccount().getWorkNo();
              boolean hasPermission =
                  PermissionController.this.permissionManager.hasPermission(
                      userNo, resourceId, resourceTag, null);
              if (!hasPermission) {
                List<String> userNameList =
                    PermissionController.this.permissionManager.getOwnerUserNameByResourceId(
                        resourceId, resourceTag);
                throw new SpgException(
                    SpgMessageEnum.KB_MEMBER_NOT_EXIST.getCode(),
                    StringUtils.join(new List[] {userNameList}));
              }
            }
          }

          public Page<List<Permission>> action() {
            Page<List<Permission>> page = new Page<>();
            page.setPageNo(pageNo != null ? pageNo : 1L);
            page.setPageSize(pageSize != null ? pageSize : 10L);
            page.setData(
                PermissionController.this.permissionManager.selectLikeByUserNoAndRoleId(
                    queryStr,
                    roleType,
                    resourceId,
                    resourceTag,
                    page.getPageNo(),
                    page.getPageSize()));
            page.setTotal(
                PermissionController.this.permissionManager.selectLikeCountByUserNoAndRoleId(
                    queryStr, roleType, resourceId, resourceTag));
            return page;
          }
        });
  }

  @PostMapping
  @ResponseBody
  public HttpResult<Integer> create(@RequestBody PermissionRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Integer>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("request", request);
            AssertUtils.assertParamStringIsNotBlank("resourceTag", request.getResourceTag());
            AssertUtils.assertParamIsTrue(
                "roleType",
                Arrays.asList(PermissionEnum.values())
                    .contains(PermissionEnum.valueOf(request.getRoleType())));
            PermissionController.this.assertIsSuperOrIsOwner(
                request.getResourceIds(), request.getResourceTag());
            ResourceTagEnum.getTagEnumByType(request.getResourceTag());
          }

          public Integer action() {
            return PermissionController.this.permissionManager.create(request);
          }
        });
  }

  @PutMapping({"/{id}", "/"})
  @ResponseBody
  public HttpResult<Integer> update(
      @PathVariable(value = "id", required = false) Long id,
      @RequestBody PermissionRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Integer>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("request", request);
            AssertUtils.assertParamStringIsNotBlank("resourceTag", request.getResourceTag());
            AssertUtils.assertParamIsTrue(
                "roleType",
                Arrays.asList(PermissionEnum.values())
                    .contains(PermissionEnum.valueOf(request.getRoleType())));
            PermissionController.this.assertIsSuperOrIsOwner(
                request.getResourceIds(), request.getResourceTag());
            ResourceTagEnum.getTagEnumByType(request.getResourceTag());
          }

          public Integer action() {
            if (null != id) {
              request.setId(id);
            }

            return PermissionController.this.permissionManager.update(request);
          }
        });
  }

  @DeleteMapping({"/{id}", "/"})
  @ResponseBody
  public HttpResult<Integer> delete(
      @PathVariable(value = "id", required = false) Long id,
      @RequestBody PermissionRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Integer>() {
          public void check() {
            Permission permission =
                PermissionController.this.permissionManager.selectByPrimaryKey(id);
            AssertUtils.assertParamObjectIsNotNull("permission", permission);
            PermissionController.this.assertIsSuperOrIsOwner(
                request.getResourceIds(), permission.getResourceTag());
            ResourceTagEnum.getTagEnumByType(request.getResourceTag());
            if (null != id
                && !StringUtils.equals(ResourceTagEnum.PLATFORM.name(), permission.getResourceTag())
                && permission.getRoleId().equals(PermissionEnum.OWNER.getId())) {
              List<Permission> ownerLists =
                  PermissionController.this.permissionManager.getPermissionByUserRolesAndId(
                      Lists.newArrayList(new Long[] {permission.getResourceId()}),
                      null,
                      PermissionEnum.OWNER.name(),
                      permission.getResourceTag());
              List<Permission> surplusOwnerList =
                  ownerLists.stream()
                      .filter(owner -> !owner.getId().equals(id))
                      .collect(Collectors.toList());
              if (CollectionUtils.isEmpty(surplusOwnerList)) {
                throw new IllegalParamsException("not delete last owner", new Object[0]);
              }
            }
          }

          public Integer action() {
            if (null != id) {
              request.setId(id);
            }

            return PermissionController.this.permissionManager.removePermission(request);
          }
        });
  }

  @GetMapping({"/getPermissionList"})
  @ResponseBody
  public HttpResult<Map<String, Object>> getPermissionList(
      String resourceTag, Long resourceId, String roleType) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Map<String, Object>>() {
          public void check() {}

          public Map<String, Object> action() {
            Account loginAccount = PermissionController.this.getLoginAccount();
            Map<String, Object> map = new HashMap<>();
            List<Permission> superPermissions =
                PermissionController.this.permissionManager.getPermissionByUserRolesAndId(
                    Lists.newArrayList(new Long[] {0L}),
                    loginAccount.getWorkNo(),
                    PermissionEnum.SUPER.name(),
                    ResourceTagEnum.PLATFORM.name());
            List<Permission> permissionList = Lists.newArrayList();
            if (StringUtils.isNotBlank(resourceTag)
                && resourceId != null
                && !resourceId.equals(0L)) {
              permissionList =
                  PermissionController.this.permissionManager.getPermissionByUserRolesAndId(
                      Lists.newArrayList(new Long[] {resourceId}),
                      loginAccount.getWorkNo(),
                      roleType,
                      resourceTag);
            }

            if (CollectionUtils.isNotEmpty(superPermissions)) {
              permissionList.addAll(superPermissions);
            }

            if (CollectionUtils.isNotEmpty(permissionList)) {
              permissionList.forEach(
                  permission ->
                      permission.setAccountRoleInfo(
                          new AccountRoleInfo(
                              PermissionEnum.getRoleTypeById(permission.getRoleId()).name())));
            }

            map.put("permissionList", permissionList);
            return map;
          }
        });
  }

  public void assertIsSuperOrIsOwner(List<Long> resourceIds, String resourceTag) {
    String userNo = this.getLoginAccount().getWorkNo();
    List<Permission> ownerPermissions =
        this.permissionManager.getPermissionByUserRolesAndId(
            resourceIds, userNo, PermissionEnum.OWNER.name(), resourceTag);
    boolean isSuper = this.permissionManager.isSuper(userNo);
    boolean isOwner =
        CollectionUtils.isNotEmpty(ownerPermissions)
            && ownerPermissions.size() == resourceIds.size();
    if (!isSuper && !isOwner) {
      throw new IllegalParamsException("permission denied", new Object[0]);
    }
  }
}
