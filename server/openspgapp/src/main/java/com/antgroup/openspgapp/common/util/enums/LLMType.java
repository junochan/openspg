package com.antgroup.openspgapp.common.util.enums;

import com.antgroup.openspgapp.common.util.utils.EnumSelectAnnotation;

@EnumSelectAnnotation
public enum LLMType {
  DEFAULT("Default");

  String text;

  private LLMType(String text) {
    this.text = text;
  }

  public String getText() {
    return this.text;
  }
}
