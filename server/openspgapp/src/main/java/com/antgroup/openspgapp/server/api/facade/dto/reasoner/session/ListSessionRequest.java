package com.antgroup.openspgapp.server.api.facade.dto.reasoner.session;

import com.antgroup.openspg.server.common.model.base.BaseRequest;

public class ListSessionRequest extends BaseRequest {
  private static final long serialVersionUID = 2793740486506426124L;
  private Long appId;
  private String userNo;
  private Integer limit;
  private String type;
  private String accessToken;

  public ListSessionRequest() {}

  public ListSessionRequest(Long appId, String userNo, Integer limit) {
    this.appId = appId;
    this.userNo = userNo;
    this.limit = limit;
  }

  public Long getAppId() {
    return this.appId;
  }

  public String getUserNo() {
    return this.userNo;
  }

  public Integer getLimit() {
    return this.limit;
  }

  public String getType() {
    return this.type;
  }

  public String getAccessToken() {
    return this.accessToken;
  }

  public void setAppId(final Long appId) {
    this.appId = appId;
  }

  public void setUserNo(final String userNo) {
    this.userNo = userNo;
  }

  public void setLimit(final Integer limit) {
    this.limit = limit;
  }

  public void setType(final String type) {
    this.type = type;
  }

  public void setAccessToken(final String accessToken) {
    this.accessToken = accessToken;
  }

  public boolean equals(final Object o) {
    if (o == this) {
      return true;
    } else if (!(o instanceof ListSessionRequest)) {
      return false;
    } else {
      ListSessionRequest other = (ListSessionRequest) o;
      if (!other.canEqual(this)) {
        return false;
      } else {
        Object this$appId = this.getAppId();
        Object other$appId = other.getAppId();
        if (this$appId == null ? other$appId == null : this$appId.equals(other$appId)) {
          Object this$limit = this.getLimit();
          Object other$limit = other.getLimit();
          if (this$limit == null ? other$limit == null : this$limit.equals(other$limit)) {
            Object this$userNo = this.getUserNo();
            Object other$userNo = other.getUserNo();
            if (this$userNo == null ? other$userNo == null : this$userNo.equals(other$userNo)) {
              Object this$type = this.getType();
              Object other$type = other.getType();
              if (this$type == null ? other$type == null : this$type.equals(other$type)) {
                Object this$accessToken = this.getAccessToken();
                Object other$accessToken = other.getAccessToken();
                return this$accessToken == null
                    ? other$accessToken == null
                    : this$accessToken.equals(other$accessToken);
              } else {
                return false;
              }
            } else {
              return false;
            }
          } else {
            return false;
          }
        } else {
          return false;
        }
      }
    }
  }

  protected boolean canEqual(final Object other) {
    return other instanceof ListSessionRequest;
  }

  public int hashCode() {
    int PRIME = 59;
    int result = 1;
    Object $appId = this.getAppId();
    result = result * 59 + ($appId == null ? 43 : $appId.hashCode());
    Object $limit = this.getLimit();
    result = result * 59 + ($limit == null ? 43 : $limit.hashCode());
    Object $userNo = this.getUserNo();
    result = result * 59 + ($userNo == null ? 43 : $userNo.hashCode());
    Object $type = this.getType();
    result = result * 59 + ($type == null ? 43 : $type.hashCode());
    Object $accessToken = this.getAccessToken();
    return result * 59 + ($accessToken == null ? 43 : $accessToken.hashCode());
  }

  public String toString() {
    return "ListSessionRequest(appId="
        + this.getAppId()
        + ", userNo="
        + this.getUserNo()
        + ", limit="
        + this.getLimit()
        + ", type="
        + this.getType()
        + ", accessToken="
        + this.getAccessToken()
        + ")";
  }
}
