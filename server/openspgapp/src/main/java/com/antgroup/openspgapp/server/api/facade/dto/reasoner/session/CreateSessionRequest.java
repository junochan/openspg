package com.antgroup.openspgapp.server.api.facade.dto.reasoner.session;

import com.antgroup.openspg.server.common.model.base.BaseRequest;

public class CreateSessionRequest extends BaseRequest {
  private static final long serialVersionUID = 288748585428580417L;
  private String userNo;
  private String name;
  private String description;
  private String type;
  private Long appId;
  private String accessToken;

  public CreateSessionRequest(Long appId, String userNo, String name, String description) {
    this.appId = appId;
    this.userNo = userNo;
    this.name = name;
    this.description = description;
  }

  public String getUserNo() {
    return this.userNo;
  }

  public String getName() {
    return this.name;
  }

  public String getDescription() {
    return this.description;
  }

  public String getType() {
    return this.type;
  }

  public Long getAppId() {
    return this.appId;
  }

  public String getAccessToken() {
    return this.accessToken;
  }

  public void setUserNo(final String userNo) {
    this.userNo = userNo;
  }

  public void setName(final String name) {
    this.name = name;
  }

  public void setDescription(final String description) {
    this.description = description;
  }

  public void setType(final String type) {
    this.type = type;
  }

  public void setAppId(final Long appId) {
    this.appId = appId;
  }

  public void setAccessToken(final String accessToken) {
    this.accessToken = accessToken;
  }

  public boolean equals(final Object o) {
    if (o == this) {
      return true;
    } else if (!(o instanceof CreateSessionRequest)) {
      return false;
    } else {
      CreateSessionRequest other = (CreateSessionRequest) o;
      if (!other.canEqual(this)) {
        return false;
      } else {
        Object this$appId = this.getAppId();
        Object other$appId = other.getAppId();
        if (this$appId == null ? other$appId == null : this$appId.equals(other$appId)) {
          Object this$userNo = this.getUserNo();
          Object other$userNo = other.getUserNo();
          if (this$userNo == null ? other$userNo == null : this$userNo.equals(other$userNo)) {
            Object this$name = this.getName();
            Object other$name = other.getName();
            if (this$name == null ? other$name == null : this$name.equals(other$name)) {
              Object this$description = this.getDescription();
              Object other$description = other.getDescription();
              if (this$description == null
                  ? other$description == null
                  : this$description.equals(other$description)) {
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
        } else {
          return false;
        }
      }
    }
  }

  protected boolean canEqual(final Object other) {
    return other instanceof CreateSessionRequest;
  }

  public int hashCode() {
    int PRIME = 59;
    int result = 1;
    Object $appId = this.getAppId();
    result = result * 59 + ($appId == null ? 43 : $appId.hashCode());
    Object $userNo = this.getUserNo();
    result = result * 59 + ($userNo == null ? 43 : $userNo.hashCode());
    Object $name = this.getName();
    result = result * 59 + ($name == null ? 43 : $name.hashCode());
    Object $description = this.getDescription();
    result = result * 59 + ($description == null ? 43 : $description.hashCode());
    Object $type = this.getType();
    result = result * 59 + ($type == null ? 43 : $type.hashCode());
    Object $accessToken = this.getAccessToken();
    return result * 59 + ($accessToken == null ? 43 : $accessToken.hashCode());
  }

  public String toString() {
    return "CreateSessionRequest(userNo="
        + this.getUserNo()
        + ", name="
        + this.getName()
        + ", description="
        + this.getDescription()
        + ", type="
        + this.getType()
        + ", appId="
        + this.getAppId()
        + ", accessToken="
        + this.getAccessToken()
        + ")";
  }
}
