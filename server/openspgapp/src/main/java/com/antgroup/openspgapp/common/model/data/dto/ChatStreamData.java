package com.antgroup.openspgapp.common.model.data.dto;

import com.alibaba.fastjson.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class ChatStreamData {
  private Long id;
  private String answer;
  private String think;
  private String thinkCost;
  private String startTime;
  private String reasoner;
  private List<JSONObject> subgraph = new ArrayList<>();
  private List<JSONObject> reference = new ArrayList<>();

  public ChatStreamData() {}

  public ChatStreamData(Long id) {
    this.id = id;
  }

  public Long getId() {
    return this.id;
  }

  public String getAnswer() {
    return this.answer;
  }

  public String getThink() {
    return this.think;
  }

  public String getThinkCost() {
    return this.thinkCost;
  }

  public String getStartTime() {
    return this.startTime;
  }

  public String getReasoner() {
    return this.reasoner;
  }

  public List<JSONObject> getSubgraph() {
    return this.subgraph;
  }

  public List<JSONObject> getReference() {
    return this.reference;
  }

  public void setId(final Long id) {
    this.id = id;
  }

  public void setAnswer(final String answer) {
    this.answer = answer;
  }

  public void setThink(final String think) {
    this.think = think;
  }

  public void setThinkCost(final String thinkCost) {
    this.thinkCost = thinkCost;
  }

  public void setStartTime(final String startTime) {
    this.startTime = startTime;
  }

  public void setReasoner(final String reasoner) {
    this.reasoner = reasoner;
  }

  public void setSubgraph(final List<JSONObject> subgraph) {
    this.subgraph = subgraph;
  }

  public void setReference(final List<JSONObject> reference) {
    this.reference = reference;
  }

  @Override
  public boolean equals(final Object o) {
    if (o == this) {
      return true;
    } else if (!(o instanceof ChatStreamData)) {
      return false;
    } else {
      ChatStreamData other = (ChatStreamData) o;
      if (!other.canEqual(this)) {
        return false;
      } else {
        Object this$id = this.getId();
        Object other$id = other.getId();
        if (this$id == null ? other$id == null : this$id.equals(other$id)) {
          Object this$answer = this.getAnswer();
          Object other$answer = other.getAnswer();
          if (this$answer == null ? other$answer == null : this$answer.equals(other$answer)) {
            Object this$think = this.getThink();
            Object other$think = other.getThink();
            if (this$think == null ? other$think == null : this$think.equals(other$think)) {
              Object this$thinkCost = this.getThinkCost();
              Object other$thinkCost = other.getThinkCost();
              if (this$thinkCost == null
                  ? other$thinkCost == null
                  : this$thinkCost.equals(other$thinkCost)) {
                Object this$startTime = this.getStartTime();
                Object other$startTime = other.getStartTime();
                if (this$startTime == null
                    ? other$startTime == null
                    : this$startTime.equals(other$startTime)) {
                  Object this$reasoner = this.getReasoner();
                  Object other$reasoner = other.getReasoner();
                  if (this$reasoner == null
                      ? other$reasoner == null
                      : this$reasoner.equals(other$reasoner)) {
                    Object this$subgraph = this.getSubgraph();
                    Object other$subgraph = other.getSubgraph();
                    if (this$subgraph == null
                        ? other$subgraph == null
                        : this$subgraph.equals(other$subgraph)) {
                      Object this$reference = this.getReference();
                      Object other$reference = other.getReference();
                      return this$reference == null
                          ? other$reference == null
                          : this$reference.equals(other$reference);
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
    return other instanceof ChatStreamData;
  }

  @Override
  public int hashCode() {
    int PRIME = 59;
    int result = 1;
    Object $id = this.getId();
    result = result * 59 + ($id == null ? 43 : $id.hashCode());
    Object $answer = this.getAnswer();
    result = result * 59 + ($answer == null ? 43 : $answer.hashCode());
    Object $think = this.getThink();
    result = result * 59 + ($think == null ? 43 : $think.hashCode());
    Object $thinkCost = this.getThinkCost();
    result = result * 59 + ($thinkCost == null ? 43 : $thinkCost.hashCode());
    Object $startTime = this.getStartTime();
    result = result * 59 + ($startTime == null ? 43 : $startTime.hashCode());
    Object $reasoner = this.getReasoner();
    result = result * 59 + ($reasoner == null ? 43 : $reasoner.hashCode());
    Object $subgraph = this.getSubgraph();
    result = result * 59 + ($subgraph == null ? 43 : $subgraph.hashCode());
    Object $reference = this.getReference();
    return result * 59 + ($reference == null ? 43 : $reference.hashCode());
  }

  @Override
  public String toString() {
    return "ChatStreamData(id="
        + this.getId()
        + ", answer="
        + this.getAnswer()
        + ", think="
        + this.getThink()
        + ", thinkCost="
        + this.getThinkCost()
        + ", startTime="
        + this.getStartTime()
        + ", reasoner="
        + this.getReasoner()
        + ", subgraph="
        + this.getSubgraph()
        + ", reference="
        + this.getReference()
        + ")";
  }
}
