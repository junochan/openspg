package com.antgroup.openspgapp.server.api.facade.dto.reasoner.session;

import com.antgroup.openspg.server.common.model.base.BaseResponse;

public class SessionResponse extends BaseResponse {
  private static final long serialVersionUID = 7549125593003891395L;
  private Long id;
  private Long appId;
  private String userNo;
  private String name;
  private String description;

  public Long getId() {
    return this.id;
  }

  public Long getAppId() {
    return this.appId;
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

  public void setId(final Long id) {
    this.id = id;
  }

  public void setAppId(final Long appId) {
    this.appId = appId;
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

  public boolean equals(final Object o) {
    if (o == this) {
      return true;
    } else if (!(o instanceof SessionResponse)) {
      return false;
    } else {
      SessionResponse other = (SessionResponse) o;
      if (!other.canEqual(this)) {
        return false;
      } else {
        Object this$id = this.getId();
        Object other$id = other.getId();
        if (this$id == null ? other$id == null : this$id.equals(other$id)) {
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
                return this$description == null
                    ? other$description == null
                    : this$description.equals(other$description);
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
    return other instanceof SessionResponse;
  }

  public int hashCode() {
    int PRIME = 59;
    int result = 1;
    Object $id = this.getId();
    result = result * 59 + ($id == null ? 43 : $id.hashCode());
    Object $appId = this.getAppId();
    result = result * 59 + ($appId == null ? 43 : $appId.hashCode());
    Object $userNo = this.getUserNo();
    result = result * 59 + ($userNo == null ? 43 : $userNo.hashCode());
    Object $name = this.getName();
    result = result * 59 + ($name == null ? 43 : $name.hashCode());
    Object $description = this.getDescription();
    return result * 59 + ($description == null ? 43 : $description.hashCode());
  }

  public String toString() {
    return "SessionResponse(id="
        + this.getId()
        + ", appId="
        + this.getAppId()
        + ", userNo="
        + this.getUserNo()
        + ", name="
        + this.getName()
        + ", description="
        + this.getDescription()
        + ")";
  }
}
