package com.antgroup.openspgapp.common.util.enums;

import com.antgroup.openspgapp.common.util.utils.EnumSelectAnnotation;

@EnumSelectAnnotation
public enum Kafka {
  bootstrapServers("{\"cn\":\"bootstrapServers\",\"required\":true}"),
  topic("{\"cn\":\"topic\",\"required\":true}");

  String text;

  private Kafka(String text) {
    this.text = text;
  }

  public String getText() {
    return this.text;
  }
}
