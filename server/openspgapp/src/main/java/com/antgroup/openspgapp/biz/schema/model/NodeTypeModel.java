package com.antgroup.openspgapp.biz.schema.model;

import com.antgroup.openspg.core.schema.model.OntologyId;
import java.util.List;

public class NodeTypeModel {
  private OntologyId ontologyId;
  private String name;
  private String nameZh;
  private String desc;
  private String type;
  private String parentName;
  private String hypernymPredicate;
  private List<PropertyModel> properties;
  private List<EdgeTypeModel> relations;

  public OntologyId getOntologyId() {
    return this.ontologyId;
  }

  public String getName() {
    return this.name;
  }

  public String getNameZh() {
    return this.nameZh;
  }

  public String getDesc() {
    return this.desc;
  }

  public String getType() {
    return this.type;
  }

  public String getParentName() {
    return this.parentName;
  }

  public String getHypernymPredicate() {
    return this.hypernymPredicate;
  }

  public List<PropertyModel> getProperties() {
    return this.properties;
  }

  public List<EdgeTypeModel> getRelations() {
    return this.relations;
  }

  public void setOntologyId(final OntologyId ontologyId) {
    this.ontologyId = ontologyId;
  }

  public void setName(final String name) {
    this.name = name;
  }

  public void setNameZh(final String nameZh) {
    this.nameZh = nameZh;
  }

  public void setDesc(final String desc) {
    this.desc = desc;
  }

  public void setType(final String type) {
    this.type = type;
  }

  public void setParentName(final String parentName) {
    this.parentName = parentName;
  }

  public void setHypernymPredicate(final String hypernymPredicate) {
    this.hypernymPredicate = hypernymPredicate;
  }

  public void setProperties(final List<PropertyModel> properties) {
    this.properties = properties;
  }

  public void setRelations(final List<EdgeTypeModel> relations) {
    this.relations = relations;
  }

  @Override
  public boolean equals(final Object o) {
    if (o == this) {
      return true;
    } else if (!(o instanceof NodeTypeModel)) {
      return false;
    } else {
      NodeTypeModel other = (NodeTypeModel) o;
      if (!other.canEqual(this)) {
        return false;
      } else {
        Object this$ontologyId = this.getOntologyId();
        Object other$ontologyId = other.getOntologyId();
        if (this$ontologyId == null
            ? other$ontologyId == null
            : this$ontologyId.equals(other$ontologyId)) {
          Object this$name = this.getName();
          Object other$name = other.getName();
          if (this$name == null ? other$name == null : this$name.equals(other$name)) {
            Object this$nameZh = this.getNameZh();
            Object other$nameZh = other.getNameZh();
            if (this$nameZh == null ? other$nameZh == null : this$nameZh.equals(other$nameZh)) {
              Object this$desc = this.getDesc();
              Object other$desc = other.getDesc();
              if (this$desc == null ? other$desc == null : this$desc.equals(other$desc)) {
                Object this$type = this.getType();
                Object other$type = other.getType();
                if (this$type == null ? other$type == null : this$type.equals(other$type)) {
                  Object this$parentName = this.getParentName();
                  Object other$parentName = other.getParentName();
                  if (this$parentName == null
                      ? other$parentName == null
                      : this$parentName.equals(other$parentName)) {
                    Object this$hypernymPredicate = this.getHypernymPredicate();
                    Object other$hypernymPredicate = other.getHypernymPredicate();
                    if (this$hypernymPredicate == null
                        ? other$hypernymPredicate == null
                        : this$hypernymPredicate.equals(other$hypernymPredicate)) {
                      Object this$properties = this.getProperties();
                      Object other$properties = other.getProperties();
                      if (this$properties == null
                          ? other$properties == null
                          : this$properties.equals(other$properties)) {
                        Object this$relations = this.getRelations();
                        Object other$relations = other.getRelations();
                        return this$relations == null
                            ? other$relations == null
                            : this$relations.equals(other$relations);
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
    return other instanceof NodeTypeModel;
  }

  @Override
  public int hashCode() {
    int PRIME = 59;
    int result = 1;
    Object $ontologyId = this.getOntologyId();
    result = result * 59 + ($ontologyId == null ? 43 : $ontologyId.hashCode());
    Object $name = this.getName();
    result = result * 59 + ($name == null ? 43 : $name.hashCode());
    Object $nameZh = this.getNameZh();
    result = result * 59 + ($nameZh == null ? 43 : $nameZh.hashCode());
    Object $desc = this.getDesc();
    result = result * 59 + ($desc == null ? 43 : $desc.hashCode());
    Object $type = this.getType();
    result = result * 59 + ($type == null ? 43 : $type.hashCode());
    Object $parentName = this.getParentName();
    result = result * 59 + ($parentName == null ? 43 : $parentName.hashCode());
    Object $hypernymPredicate = this.getHypernymPredicate();
    result = result * 59 + ($hypernymPredicate == null ? 43 : $hypernymPredicate.hashCode());
    Object $properties = this.getProperties();
    result = result * 59 + ($properties == null ? 43 : $properties.hashCode());
    Object $relations = this.getRelations();
    return result * 59 + ($relations == null ? 43 : $relations.hashCode());
  }

  @Override
  public String toString() {
    return "NodeTypeModel(ontologyId="
        + this.getOntologyId()
        + ", name="
        + this.getName()
        + ", nameZh="
        + this.getNameZh()
        + ", desc="
        + this.getDesc()
        + ", type="
        + this.getType()
        + ", parentName="
        + this.getParentName()
        + ", hypernymPredicate="
        + this.getHypernymPredicate()
        + ", properties="
        + this.getProperties()
        + ", relations="
        + this.getRelations()
        + ")";
  }
}
