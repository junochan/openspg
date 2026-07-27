package com.antgroup.openspgapp.biz.schema.dto;

import java.util.Map;

public class ConceptNodeDTO {
  private String id;
  private String label;
  private String name;
  private String nameZh;
  private String primaryKey;
  private String description;
  private String descriptionZh;
  private Boolean metaConcept;
  private Map<String, Object> properties;
  private Map<String, Object> parentProps;

  public String getId() {
    return this.id;
  }

  public String getLabel() {
    return this.label;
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

  public String getDescription() {
    return this.description;
  }

  public String getDescriptionZh() {
    return this.descriptionZh;
  }

  public Boolean getMetaConcept() {
    return this.metaConcept;
  }

  public Map<String, Object> getProperties() {
    return this.properties;
  }

  public Map<String, Object> getParentProps() {
    return this.parentProps;
  }

  public void setId(final String id) {
    this.id = id;
  }

  public void setLabel(final String label) {
    this.label = label;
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

  public void setDescription(final String description) {
    this.description = description;
  }

  public void setDescriptionZh(final String descriptionZh) {
    this.descriptionZh = descriptionZh;
  }

  public void setMetaConcept(final Boolean metaConcept) {
    this.metaConcept = metaConcept;
  }

  public void setProperties(final Map<String, Object> properties) {
    this.properties = properties;
  }

  public void setParentProps(final Map<String, Object> parentProps) {
    this.parentProps = parentProps;
  }

  @Override
  public boolean equals(final Object o) {
    if (o == this) {
      return true;
    } else if (!(o instanceof ConceptNodeDTO)) {
      return false;
    } else {
      ConceptNodeDTO other = (ConceptNodeDTO) o;
      if (!other.canEqual(this)) {
        return false;
      } else {
        Object this$metaConcept = this.getMetaConcept();
        Object other$metaConcept = other.getMetaConcept();
        if (this$metaConcept == null
            ? other$metaConcept == null
            : this$metaConcept.equals(other$metaConcept)) {
          Object this$id = this.getId();
          Object other$id = other.getId();
          if (this$id == null ? other$id == null : this$id.equals(other$id)) {
            Object this$label = this.getLabel();
            Object other$label = other.getLabel();
            if (this$label == null ? other$label == null : this$label.equals(other$label)) {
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
                    Object this$description = this.getDescription();
                    Object other$description = other.getDescription();
                    if (this$description == null
                        ? other$description == null
                        : this$description.equals(other$description)) {
                      Object this$descriptionZh = this.getDescriptionZh();
                      Object other$descriptionZh = other.getDescriptionZh();
                      if (this$descriptionZh == null
                          ? other$descriptionZh == null
                          : this$descriptionZh.equals(other$descriptionZh)) {
                        Object this$properties = this.getProperties();
                        Object other$properties = other.getProperties();
                        if (this$properties == null
                            ? other$properties == null
                            : this$properties.equals(other$properties)) {
                          Object this$parentProps = this.getParentProps();
                          Object other$parentProps = other.getParentProps();
                          return this$parentProps == null
                              ? other$parentProps == null
                              : this$parentProps.equals(other$parentProps);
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
    return other instanceof ConceptNodeDTO;
  }

  @Override
  public int hashCode() {
    int PRIME = 59;
    int result = 1;
    Object $metaConcept = this.getMetaConcept();
    result = result * 59 + ($metaConcept == null ? 43 : $metaConcept.hashCode());
    Object $id = this.getId();
    result = result * 59 + ($id == null ? 43 : $id.hashCode());
    Object $label = this.getLabel();
    result = result * 59 + ($label == null ? 43 : $label.hashCode());
    Object $name = this.getName();
    result = result * 59 + ($name == null ? 43 : $name.hashCode());
    Object $nameZh = this.getNameZh();
    result = result * 59 + ($nameZh == null ? 43 : $nameZh.hashCode());
    Object $primaryKey = this.getPrimaryKey();
    result = result * 59 + ($primaryKey == null ? 43 : $primaryKey.hashCode());
    Object $description = this.getDescription();
    result = result * 59 + ($description == null ? 43 : $description.hashCode());
    Object $descriptionZh = this.getDescriptionZh();
    result = result * 59 + ($descriptionZh == null ? 43 : $descriptionZh.hashCode());
    Object $properties = this.getProperties();
    result = result * 59 + ($properties == null ? 43 : $properties.hashCode());
    Object $parentProps = this.getParentProps();
    return result * 59 + ($parentProps == null ? 43 : $parentProps.hashCode());
  }

  @Override
  public String toString() {
    return "ConceptNodeDTO(id="
        + this.getId()
        + ", label="
        + this.getLabel()
        + ", name="
        + this.getName()
        + ", nameZh="
        + this.getNameZh()
        + ", primaryKey="
        + this.getPrimaryKey()
        + ", description="
        + this.getDescription()
        + ", descriptionZh="
        + this.getDescriptionZh()
        + ", metaConcept="
        + this.getMetaConcept()
        + ", properties="
        + this.getProperties()
        + ", parentProps="
        + this.getParentProps()
        + ")";
  }
}
