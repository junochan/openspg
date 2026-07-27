package com.antgroup.openspgapp.infra.dao.dataobject;

public class TaskStatistics {
  private Long appId;
  private Long normalChatNum = 0L;
  private Long debugChatNum = 0L;
  private Long apiChatNum = 0L;

  public Long getAppId() {
    return this.appId;
  }

  public Long getNormalChatNum() {
    return this.normalChatNum;
  }

  public Long getDebugChatNum() {
    return this.debugChatNum;
  }

  public Long getApiChatNum() {
    return this.apiChatNum;
  }

  public void setAppId(final Long appId) {
    this.appId = appId;
  }

  public void setNormalChatNum(final Long normalChatNum) {
    this.normalChatNum = normalChatNum;
  }

  public void setDebugChatNum(final Long debugChatNum) {
    this.debugChatNum = debugChatNum;
  }

  public void setApiChatNum(final Long apiChatNum) {
    this.apiChatNum = apiChatNum;
  }

  @Override
  public boolean equals(final Object o) {
    if (o == this) {
      return true;
    } else if (!(o instanceof TaskStatistics)) {
      return false;
    } else {
      TaskStatistics other = (TaskStatistics) o;
      if (!other.canEqual(this)) {
        return false;
      } else {
        Object this$appId = this.getAppId();
        Object other$appId = other.getAppId();
        if (this$appId == null ? other$appId == null : this$appId.equals(other$appId)) {
          Object this$normalChatNum = this.getNormalChatNum();
          Object other$normalChatNum = other.getNormalChatNum();
          if (this$normalChatNum == null
              ? other$normalChatNum == null
              : this$normalChatNum.equals(other$normalChatNum)) {
            Object this$debugChatNum = this.getDebugChatNum();
            Object other$debugChatNum = other.getDebugChatNum();
            if (this$debugChatNum == null
                ? other$debugChatNum == null
                : this$debugChatNum.equals(other$debugChatNum)) {
              Object this$apiChatNum = this.getApiChatNum();
              Object other$apiChatNum = other.getApiChatNum();
              return this$apiChatNum == null
                  ? other$apiChatNum == null
                  : this$apiChatNum.equals(other$apiChatNum);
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
    return other instanceof TaskStatistics;
  }

  @Override
  public int hashCode() {
    int PRIME = 59;
    int result = 1;
    Object $appId = this.getAppId();
    result = result * 59 + ($appId == null ? 43 : $appId.hashCode());
    Object $normalChatNum = this.getNormalChatNum();
    result = result * 59 + ($normalChatNum == null ? 43 : $normalChatNum.hashCode());
    Object $debugChatNum = this.getDebugChatNum();
    result = result * 59 + ($debugChatNum == null ? 43 : $debugChatNum.hashCode());
    Object $apiChatNum = this.getApiChatNum();
    return result * 59 + ($apiChatNum == null ? 43 : $apiChatNum.hashCode());
  }

  @Override
  public String toString() {
    return "TaskStatistics(appId="
        + this.getAppId()
        + ", normalChatNum="
        + this.getNormalChatNum()
        + ", debugChatNum="
        + this.getDebugChatNum()
        + ", apiChatNum="
        + this.getApiChatNum()
        + ")";
  }
}
