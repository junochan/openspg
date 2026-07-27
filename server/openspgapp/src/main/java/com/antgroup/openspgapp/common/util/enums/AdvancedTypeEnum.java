package com.antgroup.openspgapp.common.util.enums;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public enum AdvancedTypeEnum {
  ENTITY_TYPE("EntityType", "实体类型"),
  INDEX_TYPE("IndexType", "索引类型实体"),
  CONCEPT_TYPE("ConceptType", "概念类型"),
  EVENT_TYPE("EventType", "事件类型"),
  STANDARD_TYPE("StandardType", "标准类型");

  private String code;
  private String desc;
  private static final Map<AdvancedTypeEnum, Set<AdvancedTypeEnum>> CONVERSION_RULES =
      Collections.unmodifiableMap(
          new HashMap<AdvancedTypeEnum, Set<AdvancedTypeEnum>>() {
            {
              this.put(
                  AdvancedTypeEnum.INDEX_TYPE,
                  Collections.unmodifiableSet(
                      new HashSet<AdvancedTypeEnum>() {
                        {
                          this.add(AdvancedTypeEnum.ENTITY_TYPE);
                        }
                      }));
            }
          });

  private AdvancedTypeEnum(String code, String desc) {
    this.code = code;
    this.desc = desc;
  }

  public static AdvancedTypeEnum toEnumByCode(String code) {
    for (AdvancedTypeEnum advancedTypeEnum : values()) {
      if (advancedTypeEnum.getCode().equalsIgnoreCase(code)) {
        return advancedTypeEnum;
      }
    }

    throw new IllegalArgumentException("code is illegal");
  }

  public static AdvancedTypeEnum toEnum(String typeName) {
    for (AdvancedTypeEnum advancedTypeEnum : values()) {
      if (advancedTypeEnum.name().equalsIgnoreCase(typeName)) {
        return advancedTypeEnum;
      }
    }

    throw new IllegalArgumentException("typeName is illegal");
  }

  public static boolean canConvert(AdvancedTypeEnum old, AdvancedTypeEnum newType) {
    return old != null
        && newType != null
        && (old.equals(newType)
            || newType.equals(INDEX_TYPE)
            || CONVERSION_RULES.getOrDefault(old, Collections.emptySet()).contains(newType));
  }

  public String getCode() {
    return this.code;
  }

  public String getDesc() {
    return this.desc;
  }
}
