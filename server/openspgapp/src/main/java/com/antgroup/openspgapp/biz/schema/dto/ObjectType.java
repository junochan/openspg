package com.antgroup.openspgapp.biz.schema.dto;

import com.antgroup.openspg.server.common.model.base.BaseDTO;
import java.io.Serializable;

public class ObjectType extends BaseDTO implements Serializable {
  private Long id;
  private String name;
  private String nameZh;

  public Long getId() {
    return this.id;
  }

  public String getName() {
    return this.name;
  }

  public String getNameZh() {
    return this.nameZh;
  }

  public void setId(final Long id) {
    this.id = id;
  }

  public void setName(final String name) {
    this.name = name;
  }

  public void setNameZh(final String nameZh) {
    this.nameZh = nameZh;
  }

  @Override
  public boolean equals(final Object o) {
    if (o == this) {
      return true;
    } else if (!(o instanceof ObjectType)) {
      return false;
    } else {
      ObjectType other = (ObjectType) o;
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
            return this$nameZh == null ? other$nameZh == null : this$nameZh.equals(other$nameZh);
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
    return other instanceof ObjectType;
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
    return result * 59 + ($nameZh == null ? 43 : $nameZh.hashCode());
  }

  @Override
  public String toString() {
    return "ObjectType(id="
        + this.getId()
        + ", name="
        + this.getName()
        + ", nameZh="
        + this.getNameZh()
        + ")";
  }
}
