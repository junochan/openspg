package com.antgroup.openspgapp.common.util.enums;

import com.antgroup.openspgapp.common.util.utils.EnumSelectAnnotation;

@EnumSelectAnnotation
public enum SLS {
  project("{\"cn\":\"project\",\"required\":true}"),
  endPoint("{\"cn\":\"endPoint\",\"required\":true}"),
  logStore("{\"cn\":\"logStore\",\"required\":true}"),
  accessId("{\"cn\":\"accessId\",\"required\":true}"),
  accessKey("{\"cn\":\"accessKey\",\"required\":true}"),
  layout("{\"cn\":\"layout\",\"required\":true}");

  String text;

  private SLS(String text) {
    this.text = text;
  }

  public String getText() {
    return this.text;
  }
}
