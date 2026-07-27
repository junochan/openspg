package com.antgroup.openspgapp.biz.schema.dto;

import com.antgroup.openspg.server.common.model.base.BaseDTO;
import java.io.Serializable;

public class AttrConsDTO extends BaseDTO implements Serializable {
  private String id;
  private String name;
  private String nameZh;
  private Object value;

  public AttrConsDTO() {}

  public AttrConsDTO(String name) {
    this.name = name;
  }

  public String getId() {
    return this.id;
  }

  public String getName() {
    return this.name;
  }

  public String getNameZh() {
    return this.nameZh;
  }

  public Object getValue() {
    return this.value;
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

  public void setValue(final Object value) {
    this.value = value;
  }

  @Override
  public boolean equals(final Object o) {
    if (o == this) {
      return true;
    } else if (!(o instanceof AttrConsDTO)) {
      return false;
    } else {
      AttrConsDTO other = (AttrConsDTO) o;
      if (!other.canEqual(this)) {
        return false;
      } else {
        Object this$id = this.getId();
        Object other$id = other.getId();
        if (this$id == null ? other$id == null : this$id.equals(other$id)) {
          Object this$name = this.getName();
          Object other$name = other.getName();
          if (this$name == null ? other$name == null : this$name.equals(other$name)) {
            Object this$nameZh = this.getNameZh();
            Object other$nameZh = other.getNameZh();
            if (this$nameZh == null ? other$nameZh == null : this$nameZh.equals(other$nameZh)) {
              Object this$value = this.getValue();
              Object other$value = other.getValue();
              return this$value == null ? other$value == null : this$value.equals(other$value);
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
    return other instanceof AttrConsDTO;
  }

  @Override
  public int hashCode() {
    int PRIME = 59;
    int result = 1;
    Object $id = this.getId();
    result = result * 59 + ($id == null ? 43 : $id.hashCode());
    Object $name = this.getName();
    result = result * 59 + ($name == null ? 43 : $name.hashCode());
    Object $nameZh = this.getNameZh();
    result = result * 59 + ($nameZh == null ? 43 : $nameZh.hashCode());
    Object $value = this.getValue();
    return result * 59 + ($value == null ? 43 : $value.hashCode());
  }

  @Override
  public String toString() {
    return "AttrConsDTO(id="
        + this.getId()
        + ", name="
        + this.getName()
        + ", nameZh="
        + this.getNameZh()
        + ", value="
        + this.getValue()
        + ")";
  }
}
