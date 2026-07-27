package com.antgroup.openspgapp.biz.schema.dto;

import com.antgroup.openspg.server.common.model.base.BaseDTO;
import java.io.Serializable;
import java.util.List;

public class ProjectSchemaDTO extends BaseDTO implements Serializable {
  List<EntityTypeDTO> entityTypeDTOList;
  List<RelationTypeDTO> relationTypeDTOList;

  public List<EntityTypeDTO> getEntityTypeDTOList() {
    return this.entityTypeDTOList;
  }

  public List<RelationTypeDTO> getRelationTypeDTOList() {
    return this.relationTypeDTOList;
  }

  public void setEntityTypeDTOList(final List<EntityTypeDTO> entityTypeDTOList) {
    this.entityTypeDTOList = entityTypeDTOList;
  }

  public void setRelationTypeDTOList(final List<RelationTypeDTO> relationTypeDTOList) {
    this.relationTypeDTOList = relationTypeDTOList;
  }

  @Override
  public boolean equals(final Object o) {
    if (o == this) {
      return true;
    } else if (!(o instanceof ProjectSchemaDTO)) {
      return false;
    } else {
      ProjectSchemaDTO other = (ProjectSchemaDTO) o;
      if (!other.canEqual(this)) {
        return false;
      } else {
        Object this$entityTypeDTOList = this.getEntityTypeDTOList();
        Object other$entityTypeDTOList = other.getEntityTypeDTOList();
        if (this$entityTypeDTOList == null
            ? other$entityTypeDTOList == null
            : this$entityTypeDTOList.equals(other$entityTypeDTOList)) {
          Object this$relationTypeDTOList = this.getRelationTypeDTOList();
          Object other$relationTypeDTOList = other.getRelationTypeDTOList();
          return this$relationTypeDTOList == null
              ? other$relationTypeDTOList == null
              : this$relationTypeDTOList.equals(other$relationTypeDTOList);
        } else {
          return false;
        }
      }
    }
  }

  protected boolean canEqual(final Object other) {
    return other instanceof ProjectSchemaDTO;
  }

  @Override
  public int hashCode() {
    int PRIME = 59;
    int result = 1;
    Object $entityTypeDTOList = this.getEntityTypeDTOList();
    result = result * 59 + ($entityTypeDTOList == null ? 43 : $entityTypeDTOList.hashCode());
    Object $relationTypeDTOList = this.getRelationTypeDTOList();
    return result * 59 + ($relationTypeDTOList == null ? 43 : $relationTypeDTOList.hashCode());
  }

  @Override
  public String toString() {
    return "ProjectSchemaDTO(entityTypeDTOList="
        + this.getEntityTypeDTOList()
        + ", relationTypeDTOList="
        + this.getRelationTypeDTOList()
        + ")";
  }
}
