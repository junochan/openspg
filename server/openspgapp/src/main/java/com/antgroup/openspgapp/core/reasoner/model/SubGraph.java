package com.antgroup.openspgapp.core.reasoner.model;

import com.antgroup.openspgapp.core.reasoner.model.task.result.Edge;
import com.antgroup.openspgapp.core.reasoner.model.task.result.Node;
import com.google.common.collect.Lists;
import java.util.List;

public class SubGraph {
  private List<Node> resultNodes = Lists.newArrayList();
  private List<Edge> resultEdges = Lists.newArrayList();

  public List<Node> getResultNodes() {
    return this.resultNodes;
  }

  public List<Edge> getResultEdges() {
    return this.resultEdges;
  }

  public void setResultNodes(final List<Node> resultNodes) {
    this.resultNodes = resultNodes;
  }

  public void setResultEdges(final List<Edge> resultEdges) {
    this.resultEdges = resultEdges;
  }

  @Override
  public boolean equals(final Object o) {
    if (o == this) {
      return true;
    } else if (!(o instanceof SubGraph)) {
      return false;
    } else {
      SubGraph other = (SubGraph) o;
      if (!other.canEqual(this)) {
        return false;
      } else {
        Object this$resultNodes = this.getResultNodes();
        Object other$resultNodes = other.getResultNodes();
        if (this$resultNodes == null
            ? other$resultNodes == null
            : this$resultNodes.equals(other$resultNodes)) {
          Object this$resultEdges = this.getResultEdges();
          Object other$resultEdges = other.getResultEdges();
          return this$resultEdges == null
              ? other$resultEdges == null
              : this$resultEdges.equals(other$resultEdges);
        } else {
          return false;
        }
      }
    }
  }

  protected boolean canEqual(final Object other) {
    return other instanceof SubGraph;
  }

  @Override
  public int hashCode() {
    int PRIME = 59;
    int result = 1;
    Object $resultNodes = this.getResultNodes();
    result = result * 59 + ($resultNodes == null ? 43 : $resultNodes.hashCode());
    Object $resultEdges = this.getResultEdges();
    return result * 59 + ($resultEdges == null ? 43 : $resultEdges.hashCode());
  }

  @Override
  public String toString() {
    return "SubGraph(resultNodes="
        + this.getResultNodes()
        + ", resultEdges="
        + this.getResultEdges()
        + ")";
  }
}
