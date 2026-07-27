package com.antgroup.openspgapp.infra.dao.dataobject;

public class SessionStatistics {
  private Long appId;
  private Long userNum;

  public Long getAppId() {
    return this.appId;
  }

  public Long getUserNum() {
    return this.userNum;
  }

  public void setAppId(final Long appId) {
    this.appId = appId;
  }

  public void setUserNum(final Long userNum) {
    this.userNum = userNum;
  }

  @Override
  public boolean equals(final Object o) {
    if (o == this) {
      return true;
    } else if (!(o instanceof SessionStatistics)) {
      return false;
    } else {
      SessionStatistics other = (SessionStatistics) o;
      if (!other.canEqual(this)) {
        return false;
      } else {
        Object this$appId = this.getAppId();
        Object other$appId = other.getAppId();
        if (this$appId == null ? other$appId == null : this$appId.equals(other$appId)) {
          Object this$userNum = this.getUserNum();
          Object other$userNum = other.getUserNum();
          return this$userNum == null ? other$userNum == null : this$userNum.equals(other$userNum);
        } else {
          return false;
        }
      }
    }
  }

  protected boolean canEqual(final Object other) {
    return other instanceof SessionStatistics;
  }

  @Override
  public int hashCode() {
    int PRIME = 59;
    int result = 1;
    Object $appId = this.getAppId();
    result = result * 59 + ($appId == null ? 43 : $appId.hashCode());
    Object $userNum = this.getUserNum();
    return result * 59 + ($userNum == null ? 43 : $userNum.hashCode());
  }

  @Override
  public String toString() {
    return "SessionStatistics(appId=" + this.getAppId() + ", userNum=" + this.getUserNum() + ")";
  }
}
