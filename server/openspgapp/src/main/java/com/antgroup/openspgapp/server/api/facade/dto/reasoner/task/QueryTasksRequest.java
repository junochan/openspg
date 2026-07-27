package com.antgroup.openspgapp.server.api.facade.dto.reasoner.task;

import com.antgroup.openspg.server.common.model.base.BaseRequest;

public class QueryTasksRequest extends BaseRequest {
  private static final long serialVersionUID = -3199400676929548621L;
  private String userNo;
  private Long sessionId;
  private Long projectId;
  private String mark;
  private Long start;
  private Integer limit;
  private String keyword;
  private String accessToken;

  public String getUserNo() {
    return this.userNo;
  }

  public Long getSessionId() {
    return this.sessionId;
  }

  public Long getProjectId() {
    return this.projectId;
  }

  public String getMark() {
    return this.mark;
  }

  public Long getStart() {
    return this.start;
  }

  public Integer getLimit() {
    return this.limit;
  }

  public String getKeyword() {
    return this.keyword;
  }

  public String getAccessToken() {
    return this.accessToken;
  }

  public void setUserNo(final String userNo) {
    this.userNo = userNo;
  }

  public void setSessionId(final Long sessionId) {
    this.sessionId = sessionId;
  }

  public void setProjectId(final Long projectId) {
    this.projectId = projectId;
  }

  public void setMark(final String mark) {
    this.mark = mark;
  }

  public void setStart(final Long start) {
    this.start = start;
  }

  public void setLimit(final Integer limit) {
    this.limit = limit;
  }

  public void setKeyword(final String keyword) {
    this.keyword = keyword;
  }

  public void setAccessToken(final String accessToken) {
    this.accessToken = accessToken;
  }

  public boolean equals(final Object o) {
    if (o == this) {
      return true;
    } else if (!(o instanceof QueryTasksRequest)) {
      return false;
    } else {
      QueryTasksRequest other = (QueryTasksRequest) o;
      if (!other.canEqual(this)) {
        return false;
      } else {
        Object this$sessionId = this.getSessionId();
        Object other$sessionId = other.getSessionId();
        if (this$sessionId == null
            ? other$sessionId == null
            : this$sessionId.equals(other$sessionId)) {
          Object this$projectId = this.getProjectId();
          Object other$projectId = other.getProjectId();
          if (this$projectId == null
              ? other$projectId == null
              : this$projectId.equals(other$projectId)) {
            Object this$start = this.getStart();
            Object other$start = other.getStart();
            if (this$start == null ? other$start == null : this$start.equals(other$start)) {
              Object this$limit = this.getLimit();
              Object other$limit = other.getLimit();
              if (this$limit == null ? other$limit == null : this$limit.equals(other$limit)) {
                Object this$userNo = this.getUserNo();
                Object other$userNo = other.getUserNo();
                if (this$userNo == null ? other$userNo == null : this$userNo.equals(other$userNo)) {
                  Object this$mark = this.getMark();
                  Object other$mark = other.getMark();
                  if (this$mark == null ? other$mark == null : this$mark.equals(other$mark)) {
                    Object this$keyword = this.getKeyword();
                    Object other$keyword = other.getKeyword();
                    if (this$keyword == null
                        ? other$keyword == null
                        : this$keyword.equals(other$keyword)) {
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
    return other instanceof QueryTasksRequest;
  }

  public int hashCode() {
    int PRIME = 59;
    int result = 1;
    Object $sessionId = this.getSessionId();
    result = result * 59 + ($sessionId == null ? 43 : $sessionId.hashCode());
    Object $projectId = this.getProjectId();
    result = result * 59 + ($projectId == null ? 43 : $projectId.hashCode());
    Object $start = this.getStart();
    result = result * 59 + ($start == null ? 43 : $start.hashCode());
    Object $limit = this.getLimit();
    result = result * 59 + ($limit == null ? 43 : $limit.hashCode());
    Object $userNo = this.getUserNo();
    result = result * 59 + ($userNo == null ? 43 : $userNo.hashCode());
    Object $mark = this.getMark();
    result = result * 59 + ($mark == null ? 43 : $mark.hashCode());
    Object $keyword = this.getKeyword();
    result = result * 59 + ($keyword == null ? 43 : $keyword.hashCode());
    Object $accessToken = this.getAccessToken();
    return result * 59 + ($accessToken == null ? 43 : $accessToken.hashCode());
  }

  public String toString() {
    return "QueryTasksRequest(userNo="
        + this.getUserNo()
        + ", sessionId="
        + this.getSessionId()
        + ", projectId="
        + this.getProjectId()
        + ", mark="
        + this.getMark()
        + ", start="
        + this.getStart()
        + ", limit="
        + this.getLimit()
        + ", keyword="
        + this.getKeyword()
        + ", accessToken="
        + this.getAccessToken()
        + ")";
  }
}
