package com.antgroup.openspgapp.biz.schema.dto;

import com.antgroup.openspg.server.common.model.base.BaseDTO;
import com.google.common.collect.Lists;
import java.io.Serializable;
import java.util.List;

public class SchemaTreeDTO extends BaseDTO implements Serializable {
  private EntityTypeDTO entityTypeDTO;
  private List<SchemaTreeDTO> children = Lists.newArrayList();

  public EntityTypeDTO getEntityTypeDTO() {
    return this.entityTypeDTO;
  }

  public List<SchemaTreeDTO> getChildren() {
    return this.children;
  }

  public void setEntityTypeDTO(final EntityTypeDTO entityTypeDTO) {
    this.entityTypeDTO = entityTypeDTO;
  }

  public void setChildren(final List<SchemaTreeDTO> children) {
    this.children = children;
  }

  @Override
  public boolean equals(final Object o) {
    if (o == this) {
      return true;
    } else if (!(o instanceof SchemaTreeDTO)) {
      return false;
    } else {
      SchemaTreeDTO other = (SchemaTreeDTO) o;
      if (!other.canEqual(this)) {
        return false;
      } else {
        Object this$entityTypeDTO = this.getEntityTypeDTO();
        Object other$entityTypeDTO = other.getEntityTypeDTO();
        if (this$entityTypeDTO == null
            ? other$entityTypeDTO == null
            : this$entityTypeDTO.equals(other$entityTypeDTO)) {
          Object this$children = this.getChildren();
          Object other$children = other.getChildren();
          return this$children == null
              ? other$children == null
              : this$children.equals(other$children);
        } else {
          return false;
        }
      }
    }
  }

  protected boolean canEqual(final Object other) {
    return other instanceof SchemaTreeDTO;
  }

  @Override
  public int hashCode() {
    int PRIME = 59;
    int result = 1;
    Object $entityTypeDTO = this.getEntityTypeDTO();
    result = result * 59 + ($entityTypeDTO == null ? 43 : $entityTypeDTO.hashCode());
    Object $children = this.getChildren();
    return result * 59 + ($children == null ? 43 : $children.hashCode());
  }

  @Override
  public String toString() {
    return "SchemaTreeDTO(entityTypeDTO="
        + this.getEntityTypeDTO()
        + ", children="
        + this.getChildren()
        + ")";
  }
}
