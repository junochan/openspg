package com.antgroup.openspgapp.biz.schema.model;

import com.antgroup.openspg.core.schema.model.OntologyId;
import com.antgroup.openspg.core.schema.model.constraint.Constraint;
import com.antgroup.openspg.core.schema.model.semantic.LogicalRule;
import java.util.List;

public class PropertyModel {
  private OntologyId ontologyId;
  private String name;
  private String nameZh;
  private String type;
  private String desc;
  private Boolean inherited;
  private String index;
  private LogicalRule rule;
  private Constraint constraint;
  private List<PropertyModel> subProperties;

  public OntologyId getOntologyId() {
    return this.ontologyId;
  }

  public String getName() {
    return this.name;
  }

  public String getNameZh() {
    return this.nameZh;
  }

  public String getType() {
    return this.type;
  }

  public String getDesc() {
    return this.desc;
  }

  public Boolean getInherited() {
    return this.inherited;
  }

  public String getIndex() {
    return this.index;
  }

  public LogicalRule getRule() {
    return this.rule;
  }

  public Constraint getConstraint() {
    return this.constraint;
  }

  public List<PropertyModel> getSubProperties() {
    return this.subProperties;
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

  public void setType(final String type) {
    this.type = type;
  }

  public void setDesc(final String desc) {
    this.desc = desc;
  }

  public void setInherited(final Boolean inherited) {
    this.inherited = inherited;
  }

  public void setIndex(final String index) {
    this.index = index;
  }

  public void setRule(final LogicalRule rule) {
    this.rule = rule;
  }

  public void setConstraint(final Constraint constraint) {
    this.constraint = constraint;
  }

  public void setSubProperties(final List<PropertyModel> subProperties) {
    this.subProperties = subProperties;
  }

  @Override
  public boolean equals(final Object o) {
    if (o == this) {
      return true;
    } else if (!(o instanceof PropertyModel)) {
      return false;
    } else {
      PropertyModel other = (PropertyModel) o;
      if (!other.canEqual(this)) {
        return false;
      } else {
        Object this$inherited = this.getInherited();
        Object other$inherited = other.getInherited();
        if (this$inherited == null
            ? other$inherited == null
            : this$inherited.equals(other$inherited)) {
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
                Object this$type = this.getType();
                Object other$type = other.getType();
                if (this$type == null ? other$type == null : this$type.equals(other$type)) {
                  Object this$desc = this.getDesc();
                  Object other$desc = other.getDesc();
                  if (this$desc == null ? other$desc == null : this$desc.equals(other$desc)) {
                    Object this$index = this.getIndex();
                    Object other$index = other.getIndex();
                    if (this$index == null ? other$index == null : this$index.equals(other$index)) {
                      Object this$rule = this.getRule();
                      Object other$rule = other.getRule();
                      if (this$rule == null ? other$rule == null : this$rule.equals(other$rule)) {
                        Object this$constraint = this.getConstraint();
                        Object other$constraint = other.getConstraint();
                        if (this$constraint == null
                            ? other$constraint == null
                            : this$constraint.equals(other$constraint)) {
                          Object this$subProperties = this.getSubProperties();
                          Object other$subProperties = other.getSubProperties();
                          return this$subProperties == null
                              ? other$subProperties == null
                              : this$subProperties.equals(other$subProperties);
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
    return other instanceof PropertyModel;
  }

  @Override
  public int hashCode() {
    int PRIME = 59;
    int result = 1;
    Object $inherited = this.getInherited();
    result = result * 59 + ($inherited == null ? 43 : $inherited.hashCode());
    Object $ontologyId = this.getOntologyId();
    result = result * 59 + ($ontologyId == null ? 43 : $ontologyId.hashCode());
    Object $name = this.getName();
    result = result * 59 + ($name == null ? 43 : $name.hashCode());
    Object $nameZh = this.getNameZh();
    result = result * 59 + ($nameZh == null ? 43 : $nameZh.hashCode());
    Object $type = this.getType();
    result = result * 59 + ($type == null ? 43 : $type.hashCode());
    Object $desc = this.getDesc();
    result = result * 59 + ($desc == null ? 43 : $desc.hashCode());
    Object $index = this.getIndex();
    result = result * 59 + ($index == null ? 43 : $index.hashCode());
    Object $rule = this.getRule();
    result = result * 59 + ($rule == null ? 43 : $rule.hashCode());
    Object $constraint = this.getConstraint();
    result = result * 59 + ($constraint == null ? 43 : $constraint.hashCode());
    Object $subProperties = this.getSubProperties();
    return result * 59 + ($subProperties == null ? 43 : $subProperties.hashCode());
  }

  @Override
  public String toString() {
    return "PropertyModel(ontologyId="
        + this.getOntologyId()
        + ", name="
        + this.getName()
        + ", nameZh="
        + this.getNameZh()
        + ", type="
        + this.getType()
        + ", desc="
        + this.getDesc()
        + ", inherited="
        + this.getInherited()
        + ", index="
        + this.getIndex()
        + ", rule="
        + this.getRule()
        + ", constraint="
        + this.getConstraint()
        + ", subProperties="
        + this.getSubProperties()
        + ")";
  }
}
