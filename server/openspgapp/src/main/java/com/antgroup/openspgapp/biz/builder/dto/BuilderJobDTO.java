package com.antgroup.openspgapp.biz.builder.dto;

import com.antgroup.openspg.server.common.model.base.BaseDTO;
import java.io.Serializable;
import java.util.Date;

public class BuilderJobDTO extends BaseDTO implements Serializable {
  private static final long serialVersionUID = 5461073901819219434L;
  private Long id;
  private Long projectId;
  private Date gmtCreate;
  private Date gmtModified;
  private String modifyUser;
  private String createUser;
  private Long taskId;
  private String name;
  private Long chunkNum;
  private String fileUrl;
  private String status;
  private String type;
  private String extension;

  public Long getId() {
    return this.id;
  }

  public Long getProjectId() {
    return this.projectId;
  }

  public Date getGmtCreate() {
    return this.gmtCreate;
  }

  public Date getGmtModified() {
    return this.gmtModified;
  }

  public String getModifyUser() {
    return this.modifyUser;
  }

  public String getCreateUser() {
    return this.createUser;
  }

  public Long getTaskId() {
    return this.taskId;
  }

  public String getName() {
    return this.name;
  }

  public Long getChunkNum() {
    return this.chunkNum;
  }

  public String getFileUrl() {
    return this.fileUrl;
  }

  public String getStatus() {
    return this.status;
  }

  public String getType() {
    return this.type;
  }

  public String getExtension() {
    return this.extension;
  }

  public void setId(final Long id) {
    this.id = id;
  }

  public void setProjectId(final Long projectId) {
    this.projectId = projectId;
  }

  public void setGmtCreate(final Date gmtCreate) {
    this.gmtCreate = gmtCreate;
  }

  public void setGmtModified(final Date gmtModified) {
    this.gmtModified = gmtModified;
  }

  public void setModifyUser(final String modifyUser) {
    this.modifyUser = modifyUser;
  }

  public void setCreateUser(final String createUser) {
    this.createUser = createUser;
  }

  public void setTaskId(final Long taskId) {
    this.taskId = taskId;
  }

  public void setName(final String name) {
    this.name = name;
  }

  public void setChunkNum(final Long chunkNum) {
    this.chunkNum = chunkNum;
  }

  public void setFileUrl(final String fileUrl) {
    this.fileUrl = fileUrl;
  }

  public void setStatus(final String status) {
    this.status = status;
  }

  public void setType(final String type) {
    this.type = type;
  }

  public void setExtension(final String extension) {
    this.extension = extension;
  }

  @Override
  public boolean equals(final Object o) {
    if (o == this) {
      return true;
    } else if (!(o instanceof BuilderJobDTO)) {
      return false;
    } else {
      BuilderJobDTO other = (BuilderJobDTO) o;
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
            Object this$taskId = this.getTaskId();
            Object other$taskId = other.getTaskId();
            if (this$taskId == null ? other$taskId == null : this$taskId.equals(other$taskId)) {
              Object this$chunkNum = this.getChunkNum();
              Object other$chunkNum = other.getChunkNum();
              if (this$chunkNum == null
                  ? other$chunkNum == null
                  : this$chunkNum.equals(other$chunkNum)) {
                Object this$gmtCreate = this.getGmtCreate();
                Object other$gmtCreate = other.getGmtCreate();
                if (this$gmtCreate == null
                    ? other$gmtCreate == null
                    : this$gmtCreate.equals(other$gmtCreate)) {
                  Object this$gmtModified = this.getGmtModified();
                  Object other$gmtModified = other.getGmtModified();
                  if (this$gmtModified == null
                      ? other$gmtModified == null
                      : this$gmtModified.equals(other$gmtModified)) {
                    Object this$modifyUser = this.getModifyUser();
                    Object other$modifyUser = other.getModifyUser();
                    if (this$modifyUser == null
                        ? other$modifyUser == null
                        : this$modifyUser.equals(other$modifyUser)) {
                      Object this$createUser = this.getCreateUser();
                      Object other$createUser = other.getCreateUser();
                      if (this$createUser == null
                          ? other$createUser == null
                          : this$createUser.equals(other$createUser)) {
                        Object this$name = this.getName();
                        Object other$name = other.getName();
                        if (this$name == null ? other$name == null : this$name.equals(other$name)) {
                          Object this$fileUrl = this.getFileUrl();
                          Object other$fileUrl = other.getFileUrl();
                          if (this$fileUrl == null
                              ? other$fileUrl == null
                              : this$fileUrl.equals(other$fileUrl)) {
                            Object this$status = this.getStatus();
                            Object other$status = other.getStatus();
                            if (this$status == null
                                ? other$status == null
                                : this$status.equals(other$status)) {
                              Object this$type = this.getType();
                              Object other$type = other.getType();
                              if (this$type == null
                                  ? other$type == null
                                  : this$type.equals(other$type)) {
                                Object this$extension = this.getExtension();
                                Object other$extension = other.getExtension();
                                return this$extension == null
                                    ? other$extension == null
                                    : this$extension.equals(other$extension);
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
    return other instanceof BuilderJobDTO;
  }

  @Override
  public int hashCode() {
    int PRIME = 59;
    int result = 1;
    Object $id = this.getId();
    result = result * 59 + ($id == null ? 43 : $id.hashCode());
    Object $projectId = this.getProjectId();
    result = result * 59 + ($projectId == null ? 43 : $projectId.hashCode());
    Object $taskId = this.getTaskId();
    result = result * 59 + ($taskId == null ? 43 : $taskId.hashCode());
    Object $chunkNum = this.getChunkNum();
    result = result * 59 + ($chunkNum == null ? 43 : $chunkNum.hashCode());
    Object $gmtCreate = this.getGmtCreate();
    result = result * 59 + ($gmtCreate == null ? 43 : $gmtCreate.hashCode());
    Object $gmtModified = this.getGmtModified();
    result = result * 59 + ($gmtModified == null ? 43 : $gmtModified.hashCode());
    Object $modifyUser = this.getModifyUser();
    result = result * 59 + ($modifyUser == null ? 43 : $modifyUser.hashCode());
    Object $createUser = this.getCreateUser();
    result = result * 59 + ($createUser == null ? 43 : $createUser.hashCode());
    Object $name = this.getName();
    result = result * 59 + ($name == null ? 43 : $name.hashCode());
    Object $fileUrl = this.getFileUrl();
    result = result * 59 + ($fileUrl == null ? 43 : $fileUrl.hashCode());
    Object $status = this.getStatus();
    result = result * 59 + ($status == null ? 43 : $status.hashCode());
    Object $type = this.getType();
    result = result * 59 + ($type == null ? 43 : $type.hashCode());
    Object $extension = this.getExtension();
    return result * 59 + ($extension == null ? 43 : $extension.hashCode());
  }

  @Override
  public String toString() {
    return "BuilderJobDTO(id="
        + this.getId()
        + ", projectId="
        + this.getProjectId()
        + ", gmtCreate="
        + this.getGmtCreate()
        + ", gmtModified="
        + this.getGmtModified()
        + ", modifyUser="
        + this.getModifyUser()
        + ", createUser="
        + this.getCreateUser()
        + ", taskId="
        + this.getTaskId()
        + ", name="
        + this.getName()
        + ", chunkNum="
        + this.getChunkNum()
        + ", fileUrl="
        + this.getFileUrl()
        + ", status="
        + this.getStatus()
        + ", type="
        + this.getType()
        + ", extension="
        + this.getExtension()
        + ")";
  }
}
