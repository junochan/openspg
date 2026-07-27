package com.antgroup.openspgapp.biz.schema.model;

import com.antgroup.openspg.core.schema.model.OntologyId;
import com.antgroup.openspg.core.schema.model.semantic.LogicalRule;
import java.util.List;

public class EdgeTypeModel {
  private OntologyId ontologyId;
  private String name;
  private String nameZh;
  private String desc;
  private Boolean inherited;
  private Boolean semanticRelation;
  private String sourceType;
  private String targetType;
  private LogicalRule rule;
  private List<PropertyModel> properties;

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

  public Boolean getInherited() {
    return this.inherited;
  }

  public Boolean getSemanticRelation() {
    return this.semanticRelation;
  }

  public String getSourceType() {
    return this.sourceType;
  }

  public String getTargetType() {
    return this.targetType;
  }

  public LogicalRule getRule() {
    return this.rule;
  }

  public List<PropertyModel> getProperties() {
    return this.properties;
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

  public void setInherited(final Boolean inherited) {
    this.inherited = inherited;
  }

  public void setSemanticRelation(final Boolean semanticRelation) {
    this.semanticRelation = semanticRelation;
  }

  public void setSourceType(final String sourceType) {
    this.sourceType = sourceType;
  }

  public void setTargetType(final String targetType) {
    this.targetType = targetType;
  }

  public void setRule(final LogicalRule rule) {
    this.rule = rule;
  }

  public void setProperties(final List<PropertyModel> properties) {
    this.properties = properties;
  }

  @Override
  public boolean equals(final Object o) {
    if (o == this) {
      return true;
    } else if (!(o instanceof EdgeTypeModel)) {
      return false;
    } else {
      EdgeTypeModel other = (EdgeTypeModel) o;
      if (!other.canEqual(this)) {
        return false;
      } else {
        Object this$inherited = this.getInherited();
        Object other$inherited = other.getInherited();
        if (this$inherited == null
            ? other$inherited == null
            : this$inherited.equals(other$inherited)) {
          Object this$semanticRelation = this.getSemanticRelation();
          Object other$semanticRelation = other.getSemanticRelation();
          if (this$semanticRelation == null
              ? other$semanticRelation == null
              : this$semanticRelation.equals(other$semanticRelation)) {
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
                    Object this$sourceType = this.getSourceType();
                    Object other$sourceType = other.getSourceType();
                    if (this$sourceType == null
                        ? other$sourceType == null
                        : this$sourceType.equals(other$sourceType)) {
                      Object this$targetType = this.getTargetType();
                      Object other$targetType = other.getTargetType();
                      if (this$targetType == null
                          ? other$targetType == null
                          : this$targetType.equals(other$targetType)) {
                        Object this$rule = this.getRule();
                        Object other$rule = other.getRule();
                        if (this$rule == null ? other$rule == null : this$rule.equals(other$rule)) {
                          Object this$properties = this.getProperties();
                          Object other$properties = other.getProperties();
                          return this$properties == null
                              ? other$properties == null
                              : this$properties.equals(other$properties);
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
    return other instanceof EdgeTypeModel;
  }

  @Override
  public int hashCode() {
    int PRIME = 59;
    int result = 1;
    Object $inherited = this.getInherited();
    result = result * 59 + ($inherited == null ? 43 : $inherited.hashCode());
    Object $semanticRelation = this.getSemanticRelation();
    result = result * 59 + ($semanticRelation == null ? 43 : $semanticRelation.hashCode());
    Object $ontologyId = this.getOntologyId();
    result = result * 59 + ($ontologyId == null ? 43 : $ontologyId.hashCode());
    Object $name = this.getName();
    result = result * 59 + ($name == null ? 43 : $name.hashCode());
    Object $nameZh = this.getNameZh();
    result = result * 59 + ($nameZh == null ? 43 : $nameZh.hashCode());
    Object $desc = this.getDesc();
    result = result * 59 + ($desc == null ? 43 : $desc.hashCode());
    Object $sourceType = this.getSourceType();
    result = result * 59 + ($sourceType == null ? 43 : $sourceType.hashCode());
    Object $targetType = this.getTargetType();
    result = result * 59 + ($targetType == null ? 43 : $targetType.hashCode());
    Object $rule = this.getRule();
    result = result * 59 + ($rule == null ? 43 : $rule.hashCode());
    Object $properties = this.getProperties();
    return result * 59 + ($properties == null ? 43 : $properties.hashCode());
  }

  @Override
  public String toString() {
    return "EdgeTypeModel(ontologyId="
        + this.getOntologyId()
        + ", name="
        + this.getName()
        + ", nameZh="
        + this.getNameZh()
        + ", desc="
        + this.getDesc()
        + ", inherited="
        + this.getInherited()
        + ", semanticRelation="
        + this.getSemanticRelation()
        + ", sourceType="
        + this.getSourceType()
        + ", targetType="
        + this.getTargetType()
        + ", rule="
        + this.getRule()
        + ", properties="
        + this.getProperties()
        + ")";
  }
}
