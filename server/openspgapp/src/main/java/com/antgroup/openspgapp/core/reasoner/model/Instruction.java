package com.antgroup.openspgapp.core.reasoner.model;

import java.util.List;

public class Instruction {
  private Long sessionId;
  private String userNo;
  private Long projectId;
  private String document;
  private String instruction;
  private String llm;
  private String solverHttpAddr;
  private String kagHostAddr;
  private List<Long> retrievals;
  private Long taskId;

  public Long getSessionId() {
    return this.sessionId;
  }

  public String getUserNo() {
    return this.userNo;
  }

  public Long getProjectId() {
    return this.projectId;
  }

  public String getDocument() {
    return this.document;
  }

  public String getInstruction() {
    return this.instruction;
  }

  public String getLlm() {
    return this.llm;
  }

  public String getSolverHttpAddr() {
    return this.solverHttpAddr;
  }

  public String getKagHostAddr() {
    return this.kagHostAddr;
  }

  public List<Long> getRetrievals() {
    return this.retrievals;
  }

  public Long getTaskId() {
    return this.taskId;
  }

  public void setSessionId(final Long sessionId) {
    this.sessionId = sessionId;
  }

  public void setUserNo(final String userNo) {
    this.userNo = userNo;
  }

  public void setProjectId(final Long projectId) {
    this.projectId = projectId;
  }

  public void setDocument(final String document) {
    this.document = document;
  }

  public void setInstruction(final String instruction) {
    this.instruction = instruction;
  }

  public void setLlm(final String llm) {
    this.llm = llm;
  }

  public void setSolverHttpAddr(final String solverHttpAddr) {
    this.solverHttpAddr = solverHttpAddr;
  }

  public void setKagHostAddr(final String kagHostAddr) {
    this.kagHostAddr = kagHostAddr;
  }

  public void setRetrievals(final List<Long> retrievals) {
    this.retrievals = retrievals;
  }

  public void setTaskId(final Long taskId) {
    this.taskId = taskId;
  }

  @Override
  public boolean equals(final Object o) {
    if (o == this) {
      return true;
    } else if (!(o instanceof Instruction)) {
      return false;
    } else {
      Instruction other = (Instruction) o;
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
            Object this$taskId = this.getTaskId();
            Object other$taskId = other.getTaskId();
            if (this$taskId == null ? other$taskId == null : this$taskId.equals(other$taskId)) {
              Object this$userNo = this.getUserNo();
              Object other$userNo = other.getUserNo();
              if (this$userNo == null ? other$userNo == null : this$userNo.equals(other$userNo)) {
                Object this$document = this.getDocument();
                Object other$document = other.getDocument();
                if (this$document == null
                    ? other$document == null
                    : this$document.equals(other$document)) {
                  Object this$instruction = this.getInstruction();
                  Object other$instruction = other.getInstruction();
                  if (this$instruction == null
                      ? other$instruction == null
                      : this$instruction.equals(other$instruction)) {
                    Object this$llm = this.getLlm();
                    Object other$llm = other.getLlm();
                    if (this$llm == null ? other$llm == null : this$llm.equals(other$llm)) {
                      Object this$solverHttpAddr = this.getSolverHttpAddr();
                      Object other$solverHttpAddr = other.getSolverHttpAddr();
                      if (this$solverHttpAddr == null
                          ? other$solverHttpAddr == null
                          : this$solverHttpAddr.equals(other$solverHttpAddr)) {
                        Object this$kagHostAddr = this.getKagHostAddr();
                        Object other$kagHostAddr = other.getKagHostAddr();
                        if (this$kagHostAddr == null
                            ? other$kagHostAddr == null
                            : this$kagHostAddr.equals(other$kagHostAddr)) {
                          Object this$retrievals = this.getRetrievals();
                          Object other$retrievals = other.getRetrievals();
                          return this$retrievals == null
                              ? other$retrievals == null
                              : this$retrievals.equals(other$retrievals);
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
    return other instanceof Instruction;
  }

  @Override
  public int hashCode() {
    int PRIME = 59;
    int result = 1;
    Object $sessionId = this.getSessionId();
    result = result * 59 + ($sessionId == null ? 43 : $sessionId.hashCode());
    Object $projectId = this.getProjectId();
    result = result * 59 + ($projectId == null ? 43 : $projectId.hashCode());
    Object $taskId = this.getTaskId();
    result = result * 59 + ($taskId == null ? 43 : $taskId.hashCode());
    Object $userNo = this.getUserNo();
    result = result * 59 + ($userNo == null ? 43 : $userNo.hashCode());
    Object $document = this.getDocument();
    result = result * 59 + ($document == null ? 43 : $document.hashCode());
    Object $instruction = this.getInstruction();
    result = result * 59 + ($instruction == null ? 43 : $instruction.hashCode());
    Object $llm = this.getLlm();
    result = result * 59 + ($llm == null ? 43 : $llm.hashCode());
    Object $solverHttpAddr = this.getSolverHttpAddr();
    result = result * 59 + ($solverHttpAddr == null ? 43 : $solverHttpAddr.hashCode());
    Object $kagHostAddr = this.getKagHostAddr();
    result = result * 59 + ($kagHostAddr == null ? 43 : $kagHostAddr.hashCode());
    Object $retrievals = this.getRetrievals();
    return result * 59 + ($retrievals == null ? 43 : $retrievals.hashCode());
  }

  @Override
  public String toString() {
    return "Instruction(sessionId="
        + this.getSessionId()
        + ", userNo="
        + this.getUserNo()
        + ", projectId="
        + this.getProjectId()
        + ", document="
        + this.getDocument()
        + ", instruction="
        + this.getInstruction()
        + ", llm="
        + this.getLlm()
        + ", solverHttpAddr="
        + this.getSolverHttpAddr()
        + ", kagHostAddr="
        + this.getKagHostAddr()
        + ", retrievals="
        + this.getRetrievals()
        + ", taskId="
        + this.getTaskId()
        + ")";
  }
}
