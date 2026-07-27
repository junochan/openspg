package com.antgroup.openspgapp.core.builder.model;

import com.antgroup.openspg.server.common.model.base.BaseModel;
import com.antgroup.openspg.server.common.model.job.SubGraph;
import com.google.common.collect.Lists;
import java.util.List;

public class CaPipeline extends BaseModel {
  private static final long serialVersionUID = 6779235839815592435L;
  private List<CaPipeline.Node> nodes = Lists.newArrayList();
  private List<CaPipeline.Edge> edges = Lists.newArrayList();
  private String type;

  public CaPipeline.Node getNode(String nodeId) {
    for (CaPipeline.Node node : this.nodes) {
      if (node.getId().equals(nodeId)) {
        return node;
      }
    }

    return null;
  }

  public List<CaPipeline.Node> getNodes() {
    return this.nodes;
  }

  public List<CaPipeline.Edge> getEdges() {
    return this.edges;
  }

  public String getType() {
    return this.type;
  }

  public void setNodes(final List<CaPipeline.Node> nodes) {
    this.nodes = nodes;
  }

  public void setEdges(final List<CaPipeline.Edge> edges) {
    this.edges = edges;
  }

  public void setType(final String type) {
    this.type = type;
  }

  public boolean equals(final Object o) {
    if (o == this) {
      return true;
    } else if (!(o instanceof CaPipeline)) {
      return false;
    } else {
      CaPipeline other = (CaPipeline) o;
      if (!other.canEqual(this)) {
        return false;
      } else {
        Object this$nodes = this.getNodes();
        Object other$nodes = other.getNodes();
        if (this$nodes == null ? other$nodes == null : this$nodes.equals(other$nodes)) {
          Object this$edges = this.getEdges();
          Object other$edges = other.getEdges();
          if (this$edges == null ? other$edges == null : this$edges.equals(other$edges)) {
            Object this$type = this.getType();
            Object other$type = other.getType();
            return this$type == null ? other$type == null : this$type.equals(other$type);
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
    return other instanceof CaPipeline;
  }

  public int hashCode() {
    int PRIME = 59;
    int result = 1;
    Object $nodes = this.getNodes();
    result = result * 59 + ($nodes == null ? 43 : $nodes.hashCode());
    Object $edges = this.getEdges();
    result = result * 59 + ($edges == null ? 43 : $edges.hashCode());
    Object $type = this.getType();
    return result * 59 + ($type == null ? 43 : $type.hashCode());
  }

  public String toString() {
    return "CaPipeline(nodes="
        + this.getNodes()
        + ", edges="
        + this.getEdges()
        + ", type="
        + this.getType()
        + ")";
  }

  public static class Edge extends BaseModel {
    private String from;
    private String to;

    public String getFrom() {
      return this.from;
    }

    public String getTo() {
      return this.to;
    }

    public void setFrom(final String from) {
      this.from = from;
    }

    public void setTo(final String to) {
      this.to = to;
    }

    public boolean equals(final Object o) {
      if (o == this) {
        return true;
      } else if (!(o instanceof CaPipeline.Edge)) {
        return false;
      } else {
        CaPipeline.Edge other = (CaPipeline.Edge) o;
        if (!other.canEqual(this)) {
          return false;
        } else {
          Object this$from = this.getFrom();
          Object other$from = other.getFrom();
          if (this$from == null ? other$from == null : this$from.equals(other$from)) {
            Object this$to = this.getTo();
            Object other$to = other.getTo();
            return this$to == null ? other$to == null : this$to.equals(other$to);
          } else {
            return false;
          }
        }
      }
    }

    protected boolean canEqual(final Object other) {
      return other instanceof CaPipeline.Edge;
    }

    public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $from = this.getFrom();
      result = result * 59 + ($from == null ? 43 : $from.hashCode());
      Object $to = this.getTo();
      return result * 59 + ($to == null ? 43 : $to.hashCode());
    }

    public String toString() {
      return "CaPipeline.Edge(from=" + this.getFrom() + ", to=" + this.getTo() + ")";
    }
  }

  public static class Node extends BaseModel {
    private String id;
    private String state;
    private String question;
    private String answer;
    private String logs;
    private String title;
    private List<SubGraph> subgraph;

    public String getId() {
      return this.id;
    }

    public String getState() {
      return this.state;
    }

    public String getQuestion() {
      return this.question;
    }

    public String getAnswer() {
      return this.answer;
    }

    public String getLogs() {
      return this.logs;
    }

    public String getTitle() {
      return this.title;
    }

    public List<SubGraph> getSubgraph() {
      return this.subgraph;
    }

    public void setId(final String id) {
      this.id = id;
    }

    public void setState(final String state) {
      this.state = state;
    }

    public void setQuestion(final String question) {
      this.question = question;
    }

    public void setAnswer(final String answer) {
      this.answer = answer;
    }

    public void setLogs(final String logs) {
      this.logs = logs;
    }

    public void setTitle(final String title) {
      this.title = title;
    }

    public void setSubgraph(final List<SubGraph> subgraph) {
      this.subgraph = subgraph;
    }

    public boolean equals(final Object o) {
      if (o == this) {
        return true;
      } else if (!(o instanceof CaPipeline.Node)) {
        return false;
      } else {
        CaPipeline.Node other = (CaPipeline.Node) o;
        if (!other.canEqual(this)) {
          return false;
        } else {
          Object this$id = this.getId();
          Object other$id = other.getId();
          if (this$id == null ? other$id == null : this$id.equals(other$id)) {
            Object this$state = this.getState();
            Object other$state = other.getState();
            if (this$state == null ? other$state == null : this$state.equals(other$state)) {
              Object this$question = this.getQuestion();
              Object other$question = other.getQuestion();
              if (this$question == null
                  ? other$question == null
                  : this$question.equals(other$question)) {
                Object this$answer = this.getAnswer();
                Object other$answer = other.getAnswer();
                if (this$answer == null ? other$answer == null : this$answer.equals(other$answer)) {
                  Object this$logs = this.getLogs();
                  Object other$logs = other.getLogs();
                  if (this$logs == null ? other$logs == null : this$logs.equals(other$logs)) {
                    Object this$title = this.getTitle();
                    Object other$title = other.getTitle();
                    if (this$title == null ? other$title == null : this$title.equals(other$title)) {
                      Object this$subgraph = this.getSubgraph();
                      Object other$subgraph = other.getSubgraph();
                      return this$subgraph == null
                          ? other$subgraph == null
                          : this$subgraph.equals(other$subgraph);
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
      return other instanceof CaPipeline.Node;
    }

    public int hashCode() {
      int PRIME = 59;
      int result = 1;
      Object $id = this.getId();
      result = result * 59 + ($id == null ? 43 : $id.hashCode());
      Object $state = this.getState();
      result = result * 59 + ($state == null ? 43 : $state.hashCode());
      Object $question = this.getQuestion();
      result = result * 59 + ($question == null ? 43 : $question.hashCode());
      Object $answer = this.getAnswer();
      result = result * 59 + ($answer == null ? 43 : $answer.hashCode());
      Object $logs = this.getLogs();
      result = result * 59 + ($logs == null ? 43 : $logs.hashCode());
      Object $title = this.getTitle();
      result = result * 59 + ($title == null ? 43 : $title.hashCode());
      Object $subgraph = this.getSubgraph();
      return result * 59 + ($subgraph == null ? 43 : $subgraph.hashCode());
    }

    public String toString() {
      return "CaPipeline.Node(id="
          + this.getId()
          + ", state="
          + this.getState()
          + ", question="
          + this.getQuestion()
          + ", answer="
          + this.getAnswer()
          + ", logs="
          + this.getLogs()
          + ", title="
          + this.getTitle()
          + ", subgraph="
          + this.getSubgraph()
          + ")";
    }
  }
}
