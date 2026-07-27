package com.antgroup.openspgapp.common.util.enums;

import com.antgroup.openspgapp.common.util.utils.EnumSelectAnnotation;

@EnumSelectAnnotation
public enum BuilderJobType {
  FILE_EXTRACT("文件抽取"),
  YUQUE_EXTRACT("语雀抽取");

  String text;

  private BuilderJobType(String text) {
    this.text = text;
  }

  public String getText() {
    return this.text;
  }
}
