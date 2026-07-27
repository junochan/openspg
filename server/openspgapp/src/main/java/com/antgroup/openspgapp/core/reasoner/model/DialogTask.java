package com.antgroup.openspgapp.core.reasoner.model;

public class DialogTask {
  private Long sessionId;
  private Long projectId;
  private String document;
  private String instruction;

  public Long getSessionId() {
    return this.sessionId;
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

  public void setSessionId(final Long sessionId) {
    this.sessionId = sessionId;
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

  @Override
  public boolean equals(final Object o) {
    if (o == this) {
      return true;
    } else if (!(o instanceof DialogTask)) {
      return false;
    } else {
      DialogTask other = (DialogTask) o;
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
            Object this$document = this.getDocument();
            Object other$document = other.getDocument();
            if (this$document == null
                ? other$document == null
                : this$document.equals(other$document)) {
              Object this$instruction = this.getInstruction();
              Object other$instruction = other.getInstruction();
              return this$instruction == null
                  ? other$instruction == null
                  : this$instruction.equals(other$instruction);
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
    return other instanceof DialogTask;
  }

  @Override
  public int hashCode() {
    int PRIME = 59;
    int result = 1;
    Object $sessionId = this.getSessionId();
    result = result * 59 + ($sessionId == null ? 43 : $sessionId.hashCode());
    Object $projectId = this.getProjectId();
    result = result * 59 + ($projectId == null ? 43 : $projectId.hashCode());
    Object $document = this.getDocument();
    result = result * 59 + ($document == null ? 43 : $document.hashCode());
    Object $instruction = this.getInstruction();
    return result * 59 + ($instruction == null ? 43 : $instruction.hashCode());
  }

  @Override
  public String toString() {
    return "DialogTask(sessionId="
        + this.getSessionId()
        + ", projectId="
        + this.getProjectId()
        + ", document="
        + this.getDocument()
        + ", instruction="
        + this.getInstruction()
        + ")";
  }
}
