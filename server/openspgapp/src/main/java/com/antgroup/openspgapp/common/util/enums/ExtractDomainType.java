package com.antgroup.openspgapp.common.util.enums;

import com.antgroup.openspgapp.common.util.utils.EnumSelectAnnotation;

@EnumSelectAnnotation
public enum ExtractDomainType {
  ENCYC("百科"),
  GOV("政务"),
  EVENT("事件");

  String text;

  private ExtractDomainType(String text) {
    this.text = text;
  }

  public String getText() {
    return this.text;
  }
}
