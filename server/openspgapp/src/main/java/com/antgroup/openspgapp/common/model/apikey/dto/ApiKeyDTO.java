package com.antgroup.openspgapp.common.model.apikey.dto;

import java.util.Date;

public class ApiKeyDTO {
  private Long id;
  private String name;
  private String apiKey;
  private Integer status;
  private Date usage;
  private Date gmtCreate;

  public Long getId() {
    return this.id;
  }

  public String getName() {
    return this.name;
  }

  public String getApiKey() {
    return this.apiKey;
  }

  public Integer getStatus() {
    return this.status;
  }

  public Date getUsage() {
    return this.usage;
  }

  public Date getGmtCreate() {
    return this.gmtCreate;
  }

  public void setId(final Long id) {
    this.id = id;
  }

  public void setName(final String name) {
    this.name = name;
  }

  public void setApiKey(final String apiKey) {
    this.apiKey = apiKey;
  }

  public void setStatus(final Integer status) {
    this.status = status;
  }

  public void setUsage(final Date usage) {
    this.usage = usage;
  }

  public void setGmtCreate(final Date gmtCreate) {
    this.gmtCreate = gmtCreate;
  }

  @Override
  public boolean equals(final Object o) {
    if (o == this) {
      return true;
    } else if (!(o instanceof ApiKeyDTO)) {
      return false;
    } else {
      ApiKeyDTO other = (ApiKeyDTO) o;
      if (!other.canEqual(this)) {
        return false;
      } else {
        Object this$id = this.getId();
        Object other$id = other.getId();
        if (this$id == null ? other$id == null : this$id.equals(other$id)) {
          Object this$status = this.getStatus();
          Object other$status = other.getStatus();
          if (this$status == null ? other$status == null : this$status.equals(other$status)) {
            Object this$name = this.getName();
            Object other$name = other.getName();
            if (this$name == null ? other$name == null : this$name.equals(other$name)) {
              Object this$apiKey = this.getApiKey();
              Object other$apiKey = other.getApiKey();
              if (this$apiKey == null ? other$apiKey == null : this$apiKey.equals(other$apiKey)) {
                Object this$usage = this.getUsage();
                Object other$usage = other.getUsage();
                if (this$usage == null ? other$usage == null : this$usage.equals(other$usage)) {
                  Object this$gmtCreate = this.getGmtCreate();
                  Object other$gmtCreate = other.getGmtCreate();
                  return this$gmtCreate == null
                      ? other$gmtCreate == null
                      : this$gmtCreate.equals(other$gmtCreate);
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
    return other instanceof ApiKeyDTO;
  }

  @Override
  public int hashCode() {
    int PRIME = 59;
    int result = 1;
    Object $id = this.getId();
    result = result * 59 + ($id == null ? 43 : $id.hashCode());
    Object $status = this.getStatus();
    result = result * 59 + ($status == null ? 43 : $status.hashCode());
    Object $name = this.getName();
    result = result * 59 + ($name == null ? 43 : $name.hashCode());
    Object $apiKey = this.getApiKey();
    result = result * 59 + ($apiKey == null ? 43 : $apiKey.hashCode());
    Object $usage = this.getUsage();
    result = result * 59 + ($usage == null ? 43 : $usage.hashCode());
    Object $gmtCreate = this.getGmtCreate();
    return result * 59 + ($gmtCreate == null ? 43 : $gmtCreate.hashCode());
  }

  @Override
  public String toString() {
    return "ApiKeyDTO(id="
        + this.getId()
        + ", name="
        + this.getName()
        + ", apiKey="
        + this.getApiKey()
        + ", status="
        + this.getStatus()
        + ", usage="
        + this.getUsage()
        + ", gmtCreate="
        + this.getGmtCreate()
        + ")";
  }
}
