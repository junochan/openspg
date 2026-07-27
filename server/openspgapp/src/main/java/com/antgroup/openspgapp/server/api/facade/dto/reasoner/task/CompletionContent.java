package com.antgroup.openspgapp.server.api.facade.dto.reasoner.task;

import com.alibaba.fastjson.JSONObject;
import java.util.List;

public class CompletionContent {
  private String answer;
  private List<JSONObject> reference;
  private String think;
  private JSONObject metrics;
  private List<JSONObject> subgraph;

  public String getAnswer() {
    return this.answer;
  }

  public List<JSONObject> getReference() {
    return this.reference;
  }

  public String getThink() {
    return this.think;
  }

  public JSONObject getMetrics() {
    return this.metrics;
  }

  public List<JSONObject> getSubgraph() {
    return this.subgraph;
  }

  public void setAnswer(final String answer) {
    this.answer = answer;
  }

  public void setReference(final List<JSONObject> reference) {
    this.reference = reference;
  }

  public void setThink(final String think) {
    this.think = think;
  }

  public void setMetrics(final JSONObject metrics) {
    this.metrics = metrics;
  }

  public void setSubgraph(final List<JSONObject> subgraph) {
    this.subgraph = subgraph;
  }

  @Override
  public boolean equals(final Object o) {
    if (o == this) {
      return true;
    } else if (!(o instanceof CompletionContent)) {
      return false;
    } else {
      CompletionContent other = (CompletionContent) o;
      if (!other.canEqual(this)) {
        return false;
      } else {
        Object this$answer = this.getAnswer();
        Object other$answer = other.getAnswer();
        if (this$answer == null ? other$answer == null : this$answer.equals(other$answer)) {
          Object this$reference = this.getReference();
          Object other$reference = other.getReference();
          if (this$reference == null
              ? other$reference == null
              : this$reference.equals(other$reference)) {
            Object this$think = this.getThink();
            Object other$think = other.getThink();
            if (this$think == null ? other$think == null : this$think.equals(other$think)) {
              Object this$metrics = this.getMetrics();
              Object other$metrics = other.getMetrics();
              if (this$metrics == null
                  ? other$metrics == null
                  : this$metrics.equals(other$metrics)) {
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
      }
    }
  }

  protected boolean canEqual(final Object other) {
    return other instanceof CompletionContent;
  }

  @Override
  public int hashCode() {
    int PRIME = 59;
    int result = 1;
    Object $answer = this.getAnswer();
    result = result * 59 + ($answer == null ? 43 : $answer.hashCode());
    Object $reference = this.getReference();
    result = result * 59 + ($reference == null ? 43 : $reference.hashCode());
    Object $think = this.getThink();
    result = result * 59 + ($think == null ? 43 : $think.hashCode());
    Object $metrics = this.getMetrics();
    result = result * 59 + ($metrics == null ? 43 : $metrics.hashCode());
    Object $subgraph = this.getSubgraph();
    return result * 59 + ($subgraph == null ? 43 : $subgraph.hashCode());
  }

  @Override
  public String toString() {
    return "CompletionContent(answer="
        + this.getAnswer()
        + ", reference="
        + this.getReference()
        + ", think="
        + this.getThink()
        + ", metrics="
        + this.getMetrics()
        + ", subgraph="
        + this.getSubgraph()
        + ")";
  }
}
