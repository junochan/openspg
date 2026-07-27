package com.antgroup.openspgapp.common.util.enums;

public enum CloudSiteEnum {
  ANT("ant"),
  PUBLIC("public");

  private String value;

  private CloudSiteEnum(String value) {
    this.value = value;
  }

  public static CloudSiteEnum getByValue(String value) {
    for (CloudSiteEnum kgCloudSiteEnum : values()) {
      if (kgCloudSiteEnum.getValue().equals(value)) {
        return kgCloudSiteEnum;
      }
    }

    throw new RuntimeException("invalid KgCloudSiteEnum value:" + value);
  }

  public String getValue() {
    return this.value;
  }

  public void setValue(String value) {
    this.value = value;
  }
}
