package com.antgroup.openspgapp.biz.schema.dto;

import java.util.Map;

public class ConceptDTO {
  private String id;
  private String name;
  private String nameZh;
  private String primaryKey;
  private Boolean metaConcept = false;
  private String conceptParentType;
  private String conceptDescription;
  private String conceptDescriptionZh;
  private String label;
  private Integer subTypeCount;
  private Map<String, Object> properties;

  public String getId() {
    return this.id;
  }

  public String getName() {
    return this.name;
  }

  public String getNameZh() {
    return this.nameZh;
  }

  public String getPrimaryKey() {
    return this.primaryKey;
  }

  public Boolean getMetaConcept() {
    return this.metaConcept;
  }

  public String getConceptParentType() {
    return this.conceptParentType;
  }

  public String getConceptDescription() {
    return this.conceptDescription;
  }

  public String getConceptDescriptionZh() {
    return this.conceptDescriptionZh;
  }

  public String getLabel() {
    return this.label;
  }

  public Integer getSubTypeCount() {
    return this.subTypeCount;
  }

  public Map<String, Object> getProperties() {
    return this.properties;
  }

  public void setId(final String id) {
    this.id = id;
  }

  public void setName(final String name) {
    this.name = name;
  }

  public void setNameZh(final String nameZh) {
    this.nameZh = nameZh;
  }

  public void setPrimaryKey(final String primaryKey) {
    this.primaryKey = primaryKey;
  }

  public void setMetaConcept(final Boolean metaConcept) {
    this.metaConcept = metaConcept;
  }

  public void setConceptParentType(final String conceptParentType) {
    this.conceptParentType = conceptParentType;
  }

  public void setConceptDescription(final String conceptDescription) {
    this.conceptDescription = conceptDescription;
  }

  public void setConceptDescriptionZh(final String conceptDescriptionZh) {
    this.conceptDescriptionZh = conceptDescriptionZh;
  }

  public void setLabel(final String label) {
    this.label = label;
  }

  public void setSubTypeCount(final Integer subTypeCount) {
    this.subTypeCount = subTypeCount;
  }

  public void setProperties(final Map<String, Object> properties) {
    this.properties = properties;
  }

  @Override
  public boolean equals(final Object o) {
    if (o == this) {
      return true;
    } else if (!(o instanceof ConceptDTO)) {
      return false;
    } else {
      ConceptDTO other = (ConceptDTO) o;
      if (!other.canEqual(this)) {
        return false;
      } else {
        Object this$metaConcept = this.getMetaConcept();
        Object other$metaConcept = other.getMetaConcept();
        if (this$metaConcept == null
            ? other$metaConcept == null
            : this$metaConcept.equals(other$metaConcept)) {
          Object this$subTypeCount = this.getSubTypeCount();
          Object other$subTypeCount = other.getSubTypeCount();
          if (this$subTypeCount == null
              ? other$subTypeCount == null
              : this$subTypeCount.equals(other$subTypeCount)) {
            Object this$id = this.getId();
            Object other$id = other.getId();
            if (this$id == null ? other$id == null : this$id.equals(other$id)) {
              Object this$name = this.getName();
              Object other$name = other.getName();
              if (this$name == null ? other$name == null : this$name.equals(other$name)) {
                Object this$nameZh = this.getNameZh();
                Object other$nameZh = other.getNameZh();
                if (this$nameZh == null ? other$nameZh == null : this$nameZh.equals(other$nameZh)) {
                  Object this$primaryKey = this.getPrimaryKey();
                  Object other$primaryKey = other.getPrimaryKey();
                  if (this$primaryKey == null
                      ? other$primaryKey == null
                      : this$primaryKey.equals(other$primaryKey)) {
                    Object this$conceptParentType = this.getConceptParentType();
                    Object other$conceptParentType = other.getConceptParentType();
                    if (this$conceptParentType == null
                        ? other$conceptParentType == null
                        : this$conceptParentType.equals(other$conceptParentType)) {
                      Object this$conceptDescription = this.getConceptDescription();
                      Object other$conceptDescription = other.getConceptDescription();
                      if (this$conceptDescription == null
                          ? other$conceptDescription == null
                          : this$conceptDescription.equals(other$conceptDescription)) {
                        Object this$conceptDescriptionZh = this.getConceptDescriptionZh();
                        Object other$conceptDescriptionZh = other.getConceptDescriptionZh();
                        if (this$conceptDescriptionZh == null
                            ? other$conceptDescriptionZh == null
                            : this$conceptDescriptionZh.equals(other$conceptDescriptionZh)) {
                          Object this$label = this.getLabel();
                          Object other$label = other.getLabel();
                          if (this$label == null
                              ? other$label == null
                              : this$label.equals(other$label)) {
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
        } else {
          return false;
        }
      }
    }
  }

  protected boolean canEqual(final Object other) {
    return other instanceof ConceptDTO;
  }

  @Override
  public int hashCode() {
    int PRIME = 59;
    int result = 1;
    Object $metaConcept = this.getMetaConcept();
    result = result * 59 + ($metaConcept == null ? 43 : $metaConcept.hashCode());
    Object $subTypeCount = this.getSubTypeCount();
    result = result * 59 + ($subTypeCount == null ? 43 : $subTypeCount.hashCode());
    Object $id = this.getId();
    result = result * 59 + ($id == null ? 43 : $id.hashCode());
    Object $name = this.getName();
    result = result * 59 + ($name == null ? 43 : $name.hashCode());
    Object $nameZh = this.getNameZh();
    result = result * 59 + ($nameZh == null ? 43 : $nameZh.hashCode());
    Object $primaryKey = this.getPrimaryKey();
    result = result * 59 + ($primaryKey == null ? 43 : $primaryKey.hashCode());
    Object $conceptParentType = this.getConceptParentType();
    result = result * 59 + ($conceptParentType == null ? 43 : $conceptParentType.hashCode());
    Object $conceptDescription = this.getConceptDescription();
    result = result * 59 + ($conceptDescription == null ? 43 : $conceptDescription.hashCode());
    Object $conceptDescriptionZh = this.getConceptDescriptionZh();
    result = result * 59 + ($conceptDescriptionZh == null ? 43 : $conceptDescriptionZh.hashCode());
    Object $label = this.getLabel();
    result = result * 59 + ($label == null ? 43 : $label.hashCode());
    Object $properties = this.getProperties();
    return result * 59 + ($properties == null ? 43 : $properties.hashCode());
  }

  @Override
  public String toString() {
    return "ConceptDTO(id="
        + this.getId()
        + ", name="
        + this.getName()
        + ", nameZh="
        + this.getNameZh()
        + ", primaryKey="
        + this.getPrimaryKey()
        + ", metaConcept="
        + this.getMetaConcept()
        + ", conceptParentType="
        + this.getConceptParentType()
        + ", conceptDescription="
        + this.getConceptDescription()
        + ", conceptDescriptionZh="
        + this.getConceptDescriptionZh()
        + ", label="
        + this.getLabel()
        + ", subTypeCount="
        + this.getSubTypeCount()
        + ", properties="
        + this.getProperties()
        + ")";
  }
}
