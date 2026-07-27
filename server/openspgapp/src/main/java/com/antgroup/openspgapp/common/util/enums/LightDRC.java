package com.antgroup.openspgapp.common.util.enums;

import com.antgroup.openspgapp.common.util.utils.EnumSelectAnnotation;

@EnumSelectAnnotation
public enum LightDRC {
  drcGuid("{\"cn\":\"drcGuid\",\"required\":false}"),
  drcSite("{\"cn\":\"drcSite\",\"required\":false}");

  String text;

  private LightDRC(String text) {
    this.text = text;
  }

  public String getText() {
    return this.text;
  }
}
