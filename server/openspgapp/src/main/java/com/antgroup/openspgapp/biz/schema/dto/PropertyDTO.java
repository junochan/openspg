package com.antgroup.openspgapp.biz.schema.dto;

import com.antgroup.openspg.server.common.model.base.BaseDTO;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PropertyDTO extends BaseDTO implements Serializable {
  private Long id;
  private String name;
  private String nameZh;
  private String description;
  private Long rangeId;
  private String rangeName;
  private String rangeNameZh;
  private Long rangeEntityId;
  private String rangeEntityName;
  private String rangeEntityNameZh;
  private String propertyToRelationName;
  private String propertyToRelationNameZh;
  private String propertyCategoryEnum;
  private String propertyTagEnum;
  private Boolean spreadable = false;
  private String maskType;
  private List<AttrConsDTO> constraints;
  private Long propertySource;
  private String propertySourceName;
  private Boolean aggregation;
  private Map<String, Object> extInfo = new HashMap<>();
  private String propType;
  private String valueTag;
  private LogicRuleDTO logicRule;
  private Boolean logicProperty;
  private Boolean defaultTime = false;
  private String config;
  private List<PropertyDTO> subPropertyList = new ArrayList<>();

  public Long getId() {
    return this.id;
  }

  public String getName() {
    return this.name;
  }

  public String getNameZh() {
    return this.nameZh;
  }

  public String getDescription() {
    return this.description;
  }

  public Long getRangeId() {
    return this.rangeId;
  }

  public String getRangeName() {
    return this.rangeName;
  }

  public String getRangeNameZh() {
    return this.rangeNameZh;
  }

  public Long getRangeEntityId() {
    return this.rangeEntityId;
  }

  public String getRangeEntityName() {
    return this.rangeEntityName;
  }

  public String getRangeEntityNameZh() {
    return this.rangeEntityNameZh;
  }

  public String getPropertyToRelationName() {
    return this.propertyToRelationName;
  }

  public String getPropertyToRelationNameZh() {
    return this.propertyToRelationNameZh;
  }

  public String getPropertyCategoryEnum() {
    return this.propertyCategoryEnum;
  }

  public String getPropertyTagEnum() {
    return this.propertyTagEnum;
  }

  public Boolean getSpreadable() {
    return this.spreadable;
  }

  public String getMaskType() {
    return this.maskType;
  }

  public List<AttrConsDTO> getConstraints() {
    return this.constraints;
  }

  public Long getPropertySource() {
    return this.propertySource;
  }

  public String getPropertySourceName() {
    return this.propertySourceName;
  }

  public Boolean getAggregation() {
    return this.aggregation;
  }

  public Map<String, Object> getExtInfo() {
    return this.extInfo;
  }

  public String getPropType() {
    return this.propType;
  }

  public String getValueTag() {
    return this.valueTag;
  }

  public LogicRuleDTO getLogicRule() {
    return this.logicRule;
  }

  public Boolean getLogicProperty() {
    return this.logicProperty;
  }

  public Boolean getDefaultTime() {
    return this.defaultTime;
  }

  public String getConfig() {
    return this.config;
  }

  public List<PropertyDTO> getSubPropertyList() {
    return this.subPropertyList;
  }

  public void setId(final Long id) {
    this.id = id;
  }

  public void setName(final String name) {
    this.name = name;
  }

  public void setNameZh(final String nameZh) {
    this.nameZh = nameZh;
  }

  public void setDescription(final String description) {
    this.description = description;
  }

  public void setRangeId(final Long rangeId) {
    this.rangeId = rangeId;
  }

  public void setRangeName(final String rangeName) {
    this.rangeName = rangeName;
  }

  public void setRangeNameZh(final String rangeNameZh) {
    this.rangeNameZh = rangeNameZh;
  }

  public void setRangeEntityId(final Long rangeEntityId) {
    this.rangeEntityId = rangeEntityId;
  }

  public void setRangeEntityName(final String rangeEntityName) {
    this.rangeEntityName = rangeEntityName;
  }

  public void setRangeEntityNameZh(final String rangeEntityNameZh) {
    this.rangeEntityNameZh = rangeEntityNameZh;
  }

  public void setPropertyToRelationName(final String propertyToRelationName) {
    this.propertyToRelationName = propertyToRelationName;
  }

  public void setPropertyToRelationNameZh(final String propertyToRelationNameZh) {
    this.propertyToRelationNameZh = propertyToRelationNameZh;
  }

  public void setPropertyCategoryEnum(final String propertyCategoryEnum) {
    this.propertyCategoryEnum = propertyCategoryEnum;
  }

  public void setPropertyTagEnum(final String propertyTagEnum) {
    this.propertyTagEnum = propertyTagEnum;
  }

  public void setSpreadable(final Boolean spreadable) {
    this.spreadable = spreadable;
  }

  public void setMaskType(final String maskType) {
    this.maskType = maskType;
  }

  public void setConstraints(final List<AttrConsDTO> constraints) {
    this.constraints = constraints;
  }

  public void setPropertySource(final Long propertySource) {
    this.propertySource = propertySource;
  }

  public void setPropertySourceName(final String propertySourceName) {
    this.propertySourceName = propertySourceName;
  }

  public void setAggregation(final Boolean aggregation) {
    this.aggregation = aggregation;
  }

  public void setExtInfo(final Map<String, Object> extInfo) {
    this.extInfo = extInfo;
  }

  public void setPropType(final String propType) {
    this.propType = propType;
  }

  public void setValueTag(final String valueTag) {
    this.valueTag = valueTag;
  }

  public void setLogicRule(final LogicRuleDTO logicRule) {
    this.logicRule = logicRule;
  }

  public void setLogicProperty(final Boolean logicProperty) {
    this.logicProperty = logicProperty;
  }

  public void setDefaultTime(final Boolean defaultTime) {
    this.defaultTime = defaultTime;
  }

  public void setConfig(final String config) {
    this.config = config;
  }

  public void setSubPropertyList(final List<PropertyDTO> subPropertyList) {
    this.subPropertyList = subPropertyList;
  }

  @Override
  public boolean equals(final Object o) {
    if (o == this) {
      return true;
    } else if (!(o instanceof PropertyDTO)) {
      return false;
    } else {
      PropertyDTO other = (PropertyDTO) o;
      if (!other.canEqual(this)) {
        return false;
      } else {
        Object this$id = this.getId();
        Object other$id = other.getId();
        if (this$id == null ? other$id == null : this$id.equals(other$id)) {
          Object this$rangeId = this.getRangeId();
          Object other$rangeId = other.getRangeId();
          if (this$rangeId == null ? other$rangeId == null : this$rangeId.equals(other$rangeId)) {
            Object this$rangeEntityId = this.getRangeEntityId();
            Object other$rangeEntityId = other.getRangeEntityId();
            if (this$rangeEntityId == null
                ? other$rangeEntityId == null
                : this$rangeEntityId.equals(other$rangeEntityId)) {
              Object this$spreadable = this.getSpreadable();
              Object other$spreadable = other.getSpreadable();
              if (this$spreadable == null
                  ? other$spreadable == null
                  : this$spreadable.equals(other$spreadable)) {
                Object this$propertySource = this.getPropertySource();
                Object other$propertySource = other.getPropertySource();
                if (this$propertySource == null
                    ? other$propertySource == null
                    : this$propertySource.equals(other$propertySource)) {
                  Object this$aggregation = this.getAggregation();
                  Object other$aggregation = other.getAggregation();
                  if (this$aggregation == null
                      ? other$aggregation == null
                      : this$aggregation.equals(other$aggregation)) {
                    Object this$logicProperty = this.getLogicProperty();
                    Object other$logicProperty = other.getLogicProperty();
                    if (this$logicProperty == null
                        ? other$logicProperty == null
                        : this$logicProperty.equals(other$logicProperty)) {
                      Object this$defaultTime = this.getDefaultTime();
                      Object other$defaultTime = other.getDefaultTime();
                      if (this$defaultTime == null
                          ? other$defaultTime == null
                          : this$defaultTime.equals(other$defaultTime)) {
                        Object this$name = this.getName();
                        Object other$name = other.getName();
                        if (this$name == null ? other$name == null : this$name.equals(other$name)) {
                          Object this$nameZh = this.getNameZh();
                          Object other$nameZh = other.getNameZh();
                          if (this$nameZh == null
                              ? other$nameZh == null
                              : this$nameZh.equals(other$nameZh)) {
                            Object this$description = this.getDescription();
                            Object other$description = other.getDescription();
                            if (this$description == null
                                ? other$description == null
                                : this$description.equals(other$description)) {
                              Object this$rangeName = this.getRangeName();
                              Object other$rangeName = other.getRangeName();
                              if (this$rangeName == null
                                  ? other$rangeName == null
                                  : this$rangeName.equals(other$rangeName)) {
                                Object this$rangeNameZh = this.getRangeNameZh();
                                Object other$rangeNameZh = other.getRangeNameZh();
                                if (this$rangeNameZh == null
                                    ? other$rangeNameZh == null
                                    : this$rangeNameZh.equals(other$rangeNameZh)) {
                                  Object this$rangeEntityName = this.getRangeEntityName();
                                  Object other$rangeEntityName = other.getRangeEntityName();
                                  if (this$rangeEntityName == null
                                      ? other$rangeEntityName == null
                                      : this$rangeEntityName.equals(other$rangeEntityName)) {
                                    Object this$rangeEntityNameZh = this.getRangeEntityNameZh();
                                    Object other$rangeEntityNameZh = other.getRangeEntityNameZh();
                                    if (this$rangeEntityNameZh == null
                                        ? other$rangeEntityNameZh == null
                                        : this$rangeEntityNameZh.equals(other$rangeEntityNameZh)) {
                                      Object this$propertyToRelationName =
                                          this.getPropertyToRelationName();
                                      Object other$propertyToRelationName =
                                          other.getPropertyToRelationName();
                                      if (this$propertyToRelationName == null
                                          ? other$propertyToRelationName == null
                                          : this$propertyToRelationName.equals(
                                              other$propertyToRelationName)) {
                                        Object this$propertyToRelationNameZh =
                                            this.getPropertyToRelationNameZh();
                                        Object other$propertyToRelationNameZh =
                                            other.getPropertyToRelationNameZh();
                                        if (this$propertyToRelationNameZh == null
                                            ? other$propertyToRelationNameZh == null
                                            : this$propertyToRelationNameZh.equals(
                                                other$propertyToRelationNameZh)) {
                                          Object this$propertyCategoryEnum =
                                              this.getPropertyCategoryEnum();
                                          Object other$propertyCategoryEnum =
                                              other.getPropertyCategoryEnum();
                                          if (this$propertyCategoryEnum == null
                                              ? other$propertyCategoryEnum == null
                                              : this$propertyCategoryEnum.equals(
                                                  other$propertyCategoryEnum)) {
                                            Object this$propertyTagEnum = this.getPropertyTagEnum();
                                            Object other$propertyTagEnum =
                                                other.getPropertyTagEnum();
                                            if (this$propertyTagEnum == null
                                                ? other$propertyTagEnum == null
                                                : this$propertyTagEnum.equals(
                                                    other$propertyTagEnum)) {
                                              Object this$maskType = this.getMaskType();
                                              Object other$maskType = other.getMaskType();
                                              if (this$maskType == null
                                                  ? other$maskType == null
                                                  : this$maskType.equals(other$maskType)) {
                                                Object this$constraints = this.getConstraints();
                                                Object other$constraints = other.getConstraints();
                                                if (this$constraints == null
                                                    ? other$constraints == null
                                                    : this$constraints.equals(other$constraints)) {
                                                  Object this$propertySourceName =
                                                      this.getPropertySourceName();
                                                  Object other$propertySourceName =
                                                      other.getPropertySourceName();
                                                  if (this$propertySourceName == null
                                                      ? other$propertySourceName == null
                                                      : this$propertySourceName.equals(
                                                          other$propertySourceName)) {
                                                    Object this$extInfo = this.getExtInfo();
                                                    Object other$extInfo = other.getExtInfo();
                                                    if (this$extInfo == null
                                                        ? other$extInfo == null
                                                        : this$extInfo.equals(other$extInfo)) {
                                                      Object this$propType = this.getPropType();
                                                      Object other$propType = other.getPropType();
                                                      if (this$propType == null
                                                          ? other$propType == null
                                                          : this$propType.equals(other$propType)) {
                                                        Object this$valueTag = this.getValueTag();
                                                        Object other$valueTag = other.getValueTag();
                                                        if (this$valueTag == null
                                                            ? other$valueTag == null
                                                            : this$valueTag.equals(
                                                                other$valueTag)) {
                                                          Object this$logicRule =
                                                              this.getLogicRule();
                                                          Object other$logicRule =
                                                              other.getLogicRule();
                                                          if (this$logicRule == null
                                                              ? other$logicRule == null
                                                              : this$logicRule.equals(
                                                                  other$logicRule)) {
                                                            Object this$config = this.getConfig();
                                                            Object other$config = other.getConfig();
                                                            if (this$config == null
                                                                ? other$config == null
                                                                : this$config.equals(
                                                                    other$config)) {
                                                              Object this$subPropertyList =
                                                                  this.getSubPropertyList();
                                                              Object other$subPropertyList =
                                                                  other.getSubPropertyList();
                                                              return this$subPropertyList == null
                                                                  ? other$subPropertyList == null
                                                                  : this$subPropertyList.equals(
                                                                      other$subPropertyList);
                                                            } else {
                                                              return false;
                                                            }
                                                          } else {
                                                            return false;
                                                          }
                                                        } else {
                                                          return false;
                                                        }
                                                      } else {
                                                        return false;
                                                      }
                                                    } else {
                                                      return false;
                                                    }
                                                  } else {
                                                    return false;
                                                  }
                                                } else {
                                                  return false;
                                                }
                                              } else {
                                                return false;
                                              }
                                            } else {
                                              return false;
                                            }
                                          } else {
                                            return false;
                                          }
                                        } else {
                                          return false;
                                        }
                                      } else {
                                        return false;
                                      }
                                    } else {
                                      return false;
                                    }
                                  } else {
                                    return false;
                                  }
                                } else {
                                  return false;
                                }
                              } else {
                                return false;
                              }
                            } else {
                              return false;
                            }
                          } else {
                            return false;
                          }
                        } else {
                          return false;
                        }
                      } else {
                        return false;
                      }
                    } else {
                      return false;
                    }
                  } else {
                    return false;
                  }
                } else {
                  return false;
                }
              } else {
                return false;
              }
            } else {
              return false;
            }
          } else {
            return false;
          }
        } else {
          return false;
        }
      }
    }
  }

  protected boolean canEqual(final Object other) {
    return other instanceof PropertyDTO;
  }

  @Override
  public int hashCode() {
    int PRIME = 59;
    int result = 1;
    Object $id = this.getId();
    result = result * 59 + ($id == null ? 43 : $id.hashCode());
    Object $rangeId = this.getRangeId();
    result = result * 59 + ($rangeId == null ? 43 : $rangeId.hashCode());
    Object $rangeEntityId = this.getRangeEntityId();
    result = result * 59 + ($rangeEntityId == null ? 43 : $rangeEntityId.hashCode());
    Object $spreadable = this.getSpreadable();
    result = result * 59 + ($spreadable == null ? 43 : $spreadable.hashCode());
    Object $propertySource = this.getPropertySource();
    result = result * 59 + ($propertySource == null ? 43 : $propertySource.hashCode());
    Object $aggregation = this.getAggregation();
    result = result * 59 + ($aggregation == null ? 43 : $aggregation.hashCode());
    Object $logicProperty = this.getLogicProperty();
    result = result * 59 + ($logicProperty == null ? 43 : $logicProperty.hashCode());
    Object $defaultTime = this.getDefaultTime();
    result = result * 59 + ($defaultTime == null ? 43 : $defaultTime.hashCode());
    Object $name = this.getName();
    result = result * 59 + ($name == null ? 43 : $name.hashCode());
    Object $nameZh = this.getNameZh();
    result = result * 59 + ($nameZh == null ? 43 : $nameZh.hashCode());
    Object $description = this.getDescription();
    result = result * 59 + ($description == null ? 43 : $description.hashCode());
    Object $rangeName = this.getRangeName();
    result = result * 59 + ($rangeName == null ? 43 : $rangeName.hashCode());
    Object $rangeNameZh = this.getRangeNameZh();
    result = result * 59 + ($rangeNameZh == null ? 43 : $rangeNameZh.hashCode());
    Object $rangeEntityName = this.getRangeEntityName();
    result = result * 59 + ($rangeEntityName == null ? 43 : $rangeEntityName.hashCode());
    Object $rangeEntityNameZh = this.getRangeEntityNameZh();
    result = result * 59 + ($rangeEntityNameZh == null ? 43 : $rangeEntityNameZh.hashCode());
    Object $propertyToRelationName = this.getPropertyToRelationName();
    result =
        result * 59 + ($propertyToRelationName == null ? 43 : $propertyToRelationName.hashCode());
    Object $propertyToRelationNameZh = this.getPropertyToRelationNameZh();
    result =
        result * 59
            + ($propertyToRelationNameZh == null ? 43 : $propertyToRelationNameZh.hashCode());
    Object $propertyCategoryEnum = this.getPropertyCategoryEnum();
    result = result * 59 + ($propertyCategoryEnum == null ? 43 : $propertyCategoryEnum.hashCode());
    Object $propertyTagEnum = this.getPropertyTagEnum();
    result = result * 59 + ($propertyTagEnum == null ? 43 : $propertyTagEnum.hashCode());
    Object $maskType = this.getMaskType();
    result = result * 59 + ($maskType == null ? 43 : $maskType.hashCode());
    Object $constraints = this.getConstraints();
    result = result * 59 + ($constraints == null ? 43 : $constraints.hashCode());
    Object $propertySourceName = this.getPropertySourceName();
    result = result * 59 + ($propertySourceName == null ? 43 : $propertySourceName.hashCode());
    Object $extInfo = this.getExtInfo();
    result = result * 59 + ($extInfo == null ? 43 : $extInfo.hashCode());
    Object $propType = this.getPropType();
    result = result * 59 + ($propType == null ? 43 : $propType.hashCode());
    Object $valueTag = this.getValueTag();
    result = result * 59 + ($valueTag == null ? 43 : $valueTag.hashCode());
    Object $logicRule = this.getLogicRule();
    result = result * 59 + ($logicRule == null ? 43 : $logicRule.hashCode());
    Object $config = this.getConfig();
    result = result * 59 + ($config == null ? 43 : $config.hashCode());
    Object $subPropertyList = this.getSubPropertyList();
    return result * 59 + ($subPropertyList == null ? 43 : $subPropertyList.hashCode());
  }

  @Override
  public String toString() {
    return "PropertyDTO(id="
        + this.getId()
        + ", name="
        + this.getName()
        + ", nameZh="
        + this.getNameZh()
        + ", description="
        + this.getDescription()
        + ", rangeId="
        + this.getRangeId()
        + ", rangeName="
        + this.getRangeName()
        + ", rangeNameZh="
        + this.getRangeNameZh()
        + ", rangeEntityId="
        + this.getRangeEntityId()
        + ", rangeEntityName="
        + this.getRangeEntityName()
        + ", rangeEntityNameZh="
        + this.getRangeEntityNameZh()
        + ", propertyToRelationName="
        + this.getPropertyToRelationName()
        + ", propertyToRelationNameZh="
        + this.getPropertyToRelationNameZh()
        + ", propertyCategoryEnum="
        + this.getPropertyCategoryEnum()
        + ", propertyTagEnum="
        + this.getPropertyTagEnum()
        + ", spreadable="
        + this.getSpreadable()
        + ", maskType="
        + this.getMaskType()
        + ", constraints="
        + this.getConstraints()
        + ", propertySource="
        + this.getPropertySource()
        + ", propertySourceName="
        + this.getPropertySourceName()
        + ", aggregation="
        + this.getAggregation()
        + ", extInfo="
        + this.getExtInfo()
        + ", propType="
        + this.getPropType()
        + ", valueTag="
        + this.getValueTag()
        + ", logicRule="
        + this.getLogicRule()
        + ", logicProperty="
        + this.getLogicProperty()
        + ", defaultTime="
        + this.getDefaultTime()
        + ", config="
        + this.getConfig()
        + ", subPropertyList="
        + this.getSubPropertyList()
        + ")";
  }
}
