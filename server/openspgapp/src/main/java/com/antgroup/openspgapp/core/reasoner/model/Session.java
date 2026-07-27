package com.antgroup.openspgapp.core.reasoner.model;

import com.antgroup.openspg.server.common.model.base.BaseModel;

public class Session extends BaseModel {
  private static final long serialVersionUID = -2811168497796448605L;
  private Long id;
  private Long projectId;
  private String userNo;
  private String name;
  private String description;
  private String type;

  public Session() {}

  public Session(Long id, Long projectId, String userNo, String name, String description) {
    this.id = id;
    this.projectId = projectId;
    this.userNo = userNo;
    this.name = name;
    this.description = description;
  }

  public Long getId() {
    return this.id;
  }

  public Long getProjectId() {
    return this.projectId;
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

  public void setId(final Long id) {
    this.id = id;
  }

  public void setProjectId(final Long projectId) {
    this.projectId = projectId;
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

  public boolean equals(final Object o) {
    if (o == this) {
      return true;
    } else if (!(o instanceof Session)) {
      return false;
    } else {
      Session other = (Session) o;
      if (!other.canEqual(this)) {
        return false;
      } else {
        Object this$id = this.getId();
        Object other$id = other.getId();
        if (this$id == null ? other$id == null : this$id.equals(other$id)) {
          Object this$projectId = this.getProjectId();
          Object other$projectId = other.getProjectId();
          if (this$projectId == null
              ? other$projectId == null
              : this$projectId.equals(other$projectId)) {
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
                  return this$type == null ? other$type == null : this$type.equals(other$type);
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
    return other instanceof Session;
  }

  public int hashCode() {
    int PRIME = 59;
    int result = 1;
    Object $id = this.getId();
    result = result * 59 + ($id == null ? 43 : $id.hashCode());
    Object $projectId = this.getProjectId();
    result = result * 59 + ($projectId == null ? 43 : $projectId.hashCode());
    Object $userNo = this.getUserNo();
    result = result * 59 + ($userNo == null ? 43 : $userNo.hashCode());
    Object $name = this.getName();
    result = result * 59 + ($name == null ? 43 : $name.hashCode());
    Object $description = this.getDescription();
    result = result * 59 + ($description == null ? 43 : $description.hashCode());
    Object $type = this.getType();
    return result * 59 + ($type == null ? 43 : $type.hashCode());
  }

  public String toString() {
    return "Session(id="
        + this.getId()
        + ", projectId="
        + this.getProjectId()
        + ", userNo="
        + this.getUserNo()
        + ", name="
        + this.getName()
        + ", description="
        + this.getDescription()
        + ", type="
        + this.getType()
        + ")";
  }
}
