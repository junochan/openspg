package com.antgroup.openspgapp.server.api.facade.dto.schema;

import com.antgroup.openspg.server.common.model.base.BaseRequest;

public class SchemaSaveRequest extends BaseRequest {
  private String data;

  public String getData() {
    return this.data;
  }

  public void setData(final String data) {
    this.data = data;
  }

  public boolean equals(final Object o) {
    if (o == this) {
      return true;
    } else if (!(o instanceof SchemaSaveRequest)) {
      return false;
    } else {
      SchemaSaveRequest other = (SchemaSaveRequest) o;
      if (!other.canEqual(this)) {
        return false;
      } else {
        Object this$data = this.getData();
        Object other$data = other.getData();
        return this$data == null ? other$data == null : this$data.equals(other$data);
      }
    }
  }

  protected boolean canEqual(final Object other) {
    return other instanceof SchemaSaveRequest;
  }

  public int hashCode() {
    int PRIME = 59;
    int result = 1;
    Object $data = this.getData();
    return result * 59 + ($data == null ? 43 : $data.hashCode());
  }

  public String toString() {
    return "SchemaSaveRequest(data=" + this.getData() + ")";
  }
}
