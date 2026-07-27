package com.antgroup.openspgapp.biz.schema.model;

import java.util.List;

public class SchemaModel {
  private String namespace;
  private List<NodeTypeModel> nodeTypeModels;

  public String getNamespace() {
    return this.namespace;
  }

  public List<NodeTypeModel> getNodeTypeModels() {
    return this.nodeTypeModels;
  }

  public void setNamespace(final String namespace) {
    this.namespace = namespace;
  }

  public void setNodeTypeModels(final List<NodeTypeModel> nodeTypeModels) {
    this.nodeTypeModels = nodeTypeModels;
  }

  @Override
  public boolean equals(final Object o) {
    if (o == this) {
      return true;
    } else if (!(o instanceof SchemaModel)) {
      return false;
    } else {
      SchemaModel other = (SchemaModel) o;
      if (!other.canEqual(this)) {
        return false;
      } else {
        Object this$namespace = this.getNamespace();
        Object other$namespace = other.getNamespace();
        if (this$namespace == null
            ? other$namespace == null
            : this$namespace.equals(other$namespace)) {
          Object this$nodeTypeModels = this.getNodeTypeModels();
          Object other$nodeTypeModels = other.getNodeTypeModels();
          return this$nodeTypeModels == null
              ? other$nodeTypeModels == null
              : this$nodeTypeModels.equals(other$nodeTypeModels);
        } else {
          return false;
        }
      }
    }
  }

  protected boolean canEqual(final Object other) {
    return other instanceof SchemaModel;
  }

  @Override
  public int hashCode() {
    int PRIME = 59;
    int result = 1;
    Object $namespace = this.getNamespace();
    result = result * 59 + ($namespace == null ? 43 : $namespace.hashCode());
    Object $nodeTypeModels = this.getNodeTypeModels();
    return result * 59 + ($nodeTypeModels == null ? 43 : $nodeTypeModels.hashCode());
  }

  @Override
  public String toString() {
    return "SchemaModel(namespace="
        + this.getNamespace()
        + ", nodeTypeModels="
        + this.getNodeTypeModels()
        + ")";
  }
}
