package com.antgroup.openspgapp.common.util.enums;

import com.antgroup.openspgapp.common.util.utils.EnumSelectAnnotation;

@EnumSelectAnnotation
public enum SofaMQ {
  endPoint("{\"cn\":\"endPoint\",\"required\":true}"),
  topic("{\"cn\":\"topic\",\"required\":true}"),
  group("{\"cn\":\"group\",\"required\":true}"),
  schemaRegistryUrl("{\"cn\":\"schemaRegistryUrl\",\"required\":true}");

  String text;

  private SofaMQ(String text) {
    this.text = text;
  }

  public String getText() {
    return this.text;
  }
}
