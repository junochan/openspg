package com.antgroup.openspgapp.common.model.project.dto;

import com.alibaba.fastjson.JSONObject;

public class ProjectDTO {
  private Long id;
  private String name;
  private String description;
  private String namespace;
  private String visibility;
  private Long tenantId;
  private JSONObject config;
  private String tag;

  public Long getId() {
    return this.id;
  }

  public String getName() {
    return this.name;
  }

  public String getDescription() {
    return this.description;
  }

  public String getNamespace() {
    return this.namespace;
  }

  public String getVisibility() {
    return this.visibility;
  }

  public Long getTenantId() {
    return this.tenantId;
  }

  public JSONObject getConfig() {
    return this.config;
  }

  public String getTag() {
    return this.tag;
  }

  public void setId(final Long id) {
    this.id = id;
  }

  public void setName(final String name) {
    this.name = name;
  }

  public void setDescription(final String description) {
    this.description = description;
  }

  public void setNamespace(final String namespace) {
    this.namespace = namespace;
  }

  public void setVisibility(final String visibility) {
    this.visibility = visibility;
  }

  public void setTenantId(final Long tenantId) {
    this.tenantId = tenantId;
  }

  public void setConfig(final JSONObject config) {
    this.config = config;
  }

  public void setTag(final String tag) {
    this.tag = tag;
  }

  @Override
  public boolean equals(final Object o) {
    if (o == this) {
      return true;
    } else if (!(o instanceof ProjectDTO)) {
      return false;
    } else {
      ProjectDTO other = (ProjectDTO) o;
      if (!other.canEqual(this)) {
        return false;
      } else {
        Object this$id = this.getId();
        Object other$id = other.getId();
        if (this$id == null ? other$id == null : this$id.equals(other$id)) {
          Object this$tenantId = this.getTenantId();
          Object other$tenantId = other.getTenantId();
          if (this$tenantId == null
              ? other$tenantId == null
              : this$tenantId.equals(other$tenantId)) {
            Object this$name = this.getName();
            Object other$name = other.getName();
            if (this$name == null ? other$name == null : this$name.equals(other$name)) {
              Object this$description = this.getDescription();
              Object other$description = other.getDescription();
              if (this$description == null
                  ? other$description == null
                  : this$description.equals(other$description)) {
                Object this$namespace = this.getNamespace();
                Object other$namespace = other.getNamespace();
                if (this$namespace == null
                    ? other$namespace == null
                    : this$namespace.equals(other$namespace)) {
                  Object this$visibility = this.getVisibility();
                  Object other$visibility = other.getVisibility();
                  if (this$visibility == null
                      ? other$visibility == null
                      : this$visibility.equals(other$visibility)) {
                    Object this$config = this.getConfig();
                    Object other$config = other.getConfig();
                    if (this$config == null
                        ? other$config == null
                        : this$config.equals(other$config)) {
                      Object this$tag = this.getTag();
                      Object other$tag = other.getTag();
                      return this$tag == null ? other$tag == null : this$tag.equals(other$tag);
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
    return other instanceof ProjectDTO;
  }

  @Override
  public int hashCode() {
    int PRIME = 59;
    int result = 1;
    Object $id = this.getId();
    result = result * 59 + ($id == null ? 43 : $id.hashCode());
    Object $tenantId = this.getTenantId();
    result = result * 59 + ($tenantId == null ? 43 : $tenantId.hashCode());
    Object $name = this.getName();
    result = result * 59 + ($name == null ? 43 : $name.hashCode());
    Object $description = this.getDescription();
    result = result * 59 + ($description == null ? 43 : $description.hashCode());
    Object $namespace = this.getNamespace();
    result = result * 59 + ($namespace == null ? 43 : $namespace.hashCode());
    Object $visibility = this.getVisibility();
    result = result * 59 + ($visibility == null ? 43 : $visibility.hashCode());
    Object $config = this.getConfig();
    result = result * 59 + ($config == null ? 43 : $config.hashCode());
    Object $tag = this.getTag();
    return result * 59 + ($tag == null ? 43 : $tag.hashCode());
  }

  @Override
  public String toString() {
    return "ProjectDTO(id="
        + this.getId()
        + ", name="
        + this.getName()
        + ", description="
        + this.getDescription()
        + ", namespace="
        + this.getNamespace()
        + ", visibility="
        + this.getVisibility()
        + ", tenantId="
        + this.getTenantId()
        + ", config="
        + this.getConfig()
        + ", tag="
        + this.getTag()
        + ")";
  }
}
