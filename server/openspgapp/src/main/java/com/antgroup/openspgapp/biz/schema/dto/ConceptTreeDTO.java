package com.antgroup.openspgapp.biz.schema.dto;

import java.util.ArrayList;
import java.util.List;

public class ConceptTreeDTO {
  private ConceptDTO conceptDTO;
  private List<ConceptTreeDTO> children = new ArrayList<>();

  public ConceptDTO getConceptDTO() {
    return this.conceptDTO;
  }

  public List<ConceptTreeDTO> getChildren() {
    return this.children;
  }

  public void setConceptDTO(final ConceptDTO conceptDTO) {
    this.conceptDTO = conceptDTO;
  }

  public void setChildren(final List<ConceptTreeDTO> children) {
    this.children = children;
  }

  @Override
  public boolean equals(final Object o) {
    if (o == this) {
      return true;
    } else if (!(o instanceof ConceptTreeDTO)) {
      return false;
    } else {
      ConceptTreeDTO other = (ConceptTreeDTO) o;
      if (!other.canEqual(this)) {
        return false;
      } else {
        Object this$conceptDTO = this.getConceptDTO();
        Object other$conceptDTO = other.getConceptDTO();
        if (this$conceptDTO == null
            ? other$conceptDTO == null
            : this$conceptDTO.equals(other$conceptDTO)) {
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
    return other instanceof ConceptTreeDTO;
  }

  @Override
  public int hashCode() {
    int PRIME = 59;
    int result = 1;
    Object $conceptDTO = this.getConceptDTO();
    result = result * 59 + ($conceptDTO == null ? 43 : $conceptDTO.hashCode());
    Object $children = this.getChildren();
    return result * 59 + ($children == null ? 43 : $children.hashCode());
  }

  @Override
  public String toString() {
    return "ConceptTreeDTO(conceptDTO="
        + this.getConceptDTO()
        + ", children="
        + this.getChildren()
        + ")";
  }
}
