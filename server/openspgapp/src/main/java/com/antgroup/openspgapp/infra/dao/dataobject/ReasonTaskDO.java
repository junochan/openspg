package com.antgroup.openspgapp.infra.dao.dataobject;

import java.util.Date;

public class ReasonTaskDO {
  private Long id;
  private Long projectId;
  private String userNo;
  private Long sessionId;
  private Date gmtCreate;
  private Date gmtModified;
  private String mark;
  private String status;
  private String reactionType;

  public Long getId() {
    return this.id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Long getProjectId() {
    return this.projectId;
  }

  public void setProjectId(Long projectId) {
    this.projectId = projectId;
  }

  public String getUserNo() {
    return this.userNo;
  }

  public void setUserNo(String userNo) {
    this.userNo = userNo;
  }

  public Long getSessionId() {
    return this.sessionId;
  }

  public void setSessionId(Long sessionId) {
    this.sessionId = sessionId;
  }

  public Date getGmtCreate() {
    return this.gmtCreate;
  }

  public void setGmtCreate(Date gmtCreate) {
    this.gmtCreate = gmtCreate;
  }

  public Date getGmtModified() {
    return this.gmtModified;
  }

  public void setGmtModified(Date gmtModified) {
    this.gmtModified = gmtModified;
  }

  public String getMark() {
    return this.mark;
  }

  public void setMark(String mark) {
    this.mark = mark == null ? null : mark.trim();
  }

  public String getStatus() {
    return this.status;
  }

  public void setStatus(String status) {
    this.status = status == null ? null : status.trim();
  }

  public String getReactionType() {
    return this.reactionType;
  }

  public void setReactionType(String reactionType) {
    this.reactionType = reactionType == null ? null : reactionType.trim();
  }
}
