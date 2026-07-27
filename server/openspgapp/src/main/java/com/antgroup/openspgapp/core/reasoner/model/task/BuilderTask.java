package com.antgroup.openspgapp.core.reasoner.model.task;

public class BuilderTask extends Task {
  private String document;
  private String instruction;

  public String getDocument() {
    return this.document;
  }

  public void setDocument(String document) {
    this.document = document;
  }

  public String getInstruction() {
    return this.instruction;
  }

  public void setInstruction(String instruction) {
    this.instruction = instruction;
  }
}
