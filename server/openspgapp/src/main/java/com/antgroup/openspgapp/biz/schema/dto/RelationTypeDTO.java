package com.antgroup.openspgapp.biz.schema.dto;

import com.antgroup.openspg.server.common.model.base.BaseDTO;
import com.google.common.collect.Lists;
import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RelationTypeDTO extends BaseDTO implements Serializable {
  private Long id;
  private String name;
  private String nameZh;
  private String description;
  private Long originBelongToProject;
  private EntityTypeDTO startEntity;
  private EntityTypeDTO endEntity;
  private String relationDirectionEnumCode;
  private EntityTypeDTO startEntityTypeDetail;
  private EntityTypeDTO endEntityTypeDetail;
  private List<PropertyDTO> propertyList = Lists.newArrayList();
  private Long relationSource;
  private RelationTypeDTO onlineRelationTypeDetail;
  private String relationCategory;
  private String config;
  private Map<String, Object> extInfo = new HashMap<>();
  private LogicRuleDTO logicRuleDTO;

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

  public Long getOriginBelongToProject() {
    return this.originBelongToProject;
  }

  public EntityTypeDTO getStartEntity() {
    return this.startEntity;
  }

  public EntityTypeDTO getEndEntity() {
    return this.endEntity;
  }

  public String getRelationDirectionEnumCode() {
    return this.relationDirectionEnumCode;
  }

  public EntityTypeDTO getStartEntityTypeDetail() {
    return this.startEntityTypeDetail;
  }

  public EntityTypeDTO getEndEntityTypeDetail() {
    return this.endEntityTypeDetail;
  }

  public List<PropertyDTO> getPropertyList() {
    return this.propertyList;
  }

  public Long getRelationSource() {
    return this.relationSource;
  }

  public RelationTypeDTO getOnlineRelationTypeDetail() {
    return this.onlineRelationTypeDetail;
  }

  public String getRelationCategory() {
    return this.relationCategory;
  }

  public String getConfig() {
    return this.config;
  }

  public Map<String, Object> getExtInfo() {
    return this.extInfo;
  }

  public LogicRuleDTO getLogicRuleDTO() {
    return this.logicRuleDTO;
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

  public void setOriginBelongToProject(final Long originBelongToProject) {
    this.originBelongToProject = originBelongToProject;
  }

  public void setStartEntity(final EntityTypeDTO startEntity) {
    this.startEntity = startEntity;
  }

  public void setEndEntity(final EntityTypeDTO endEntity) {
    this.endEntity = endEntity;
  }

  public void setRelationDirectionEnumCode(final String relationDirectionEnumCode) {
    this.relationDirectionEnumCode = relationDirectionEnumCode;
  }

  public void setStartEntityTypeDetail(final EntityTypeDTO startEntityTypeDetail) {
    this.startEntityTypeDetail = startEntityTypeDetail;
  }

  public void setEndEntityTypeDetail(final EntityTypeDTO endEntityTypeDetail) {
    this.endEntityTypeDetail = endEntityTypeDetail;
  }

  public void setPropertyList(final List<PropertyDTO> propertyList) {
    this.propertyList = propertyList;
  }

  public void setRelationSource(final Long relationSource) {
    this.relationSource = relationSource;
  }

  public void setOnlineRelationTypeDetail(final RelationTypeDTO onlineRelationTypeDetail) {
    this.onlineRelationTypeDetail = onlineRelationTypeDetail;
  }

  public void setRelationCategory(final String relationCategory) {
    this.relationCategory = relationCategory;
  }

  public void setConfig(final String config) {
    this.config = config;
  }

  public void setExtInfo(final Map<String, Object> extInfo) {
    this.extInfo = extInfo;
  }

  public void setLogicRuleDTO(final LogicRuleDTO logicRuleDTO) {
    this.logicRuleDTO = logicRuleDTO;
  }

  @Override
  public boolean equals(final Object o) {
    if (o == this) {
      return true;
    } else if (!(o instanceof RelationTypeDTO)) {
      return false;
    } else {
      RelationTypeDTO other = (RelationTypeDTO) o;
      if (!other.canEqual(this)) {
        return false;
      } else {
        Object this$id = this.getId();
        Object other$id = other.getId();
        if (this$id == null ? other$id == null : this$id.equals(other$id)) {
          Object this$originBelongToProject = this.getOriginBelongToProject();
          Object other$originBelongToProject = other.getOriginBelongToProject();
          if (this$originBelongToProject == null
              ? other$originBelongToProject == null
              : this$originBelongToProject.equals(other$originBelongToProject)) {
            Object this$relationSource = this.getRelationSource();
            Object other$relationSource = other.getRelationSource();
            if (this$relationSource == null
                ? other$relationSource == null
                : this$relationSource.equals(other$relationSource)) {
              Object this$name = this.getName();
              Object other$name = other.getName();
              if (this$name == null ? other$name == null : this$name.equals(other$name)) {
                Object this$nameZh = this.getNameZh();
                Object other$nameZh = other.getNameZh();
                if (this$nameZh == null ? other$nameZh == null : this$nameZh.equals(other$nameZh)) {
                  Object this$description = this.getDescription();
                  Object other$description = other.getDescription();
                  if (this$description == null
                      ? other$description == null
                      : this$description.equals(other$description)) {
                    Object this$startEntity = this.getStartEntity();
                    Object other$startEntity = other.getStartEntity();
                    if (this$startEntity == null
                        ? other$startEntity == null
                        : this$startEntity.equals(other$startEntity)) {
                      Object this$endEntity = this.getEndEntity();
                      Object other$endEntity = other.getEndEntity();
                      if (this$endEntity == null
                          ? other$endEntity == null
                          : this$endEntity.equals(other$endEntity)) {
                        Object this$relationDirectionEnumCode = this.getRelationDirectionEnumCode();
                        Object other$relationDirectionEnumCode =
                            other.getRelationDirectionEnumCode();
                        if (this$relationDirectionEnumCode == null
                            ? other$relationDirectionEnumCode == null
                            : this$relationDirectionEnumCode.equals(
                                other$relationDirectionEnumCode)) {
                          Object this$startEntityTypeDetail = this.getStartEntityTypeDetail();
                          Object other$startEntityTypeDetail = other.getStartEntityTypeDetail();
                          if (this$startEntityTypeDetail == null
                              ? other$startEntityTypeDetail == null
                              : this$startEntityTypeDetail.equals(other$startEntityTypeDetail)) {
                            Object this$endEntityTypeDetail = this.getEndEntityTypeDetail();
                            Object other$endEntityTypeDetail = other.getEndEntityTypeDetail();
                            if (this$endEntityTypeDetail == null
                                ? other$endEntityTypeDetail == null
                                : this$endEntityTypeDetail.equals(other$endEntityTypeDetail)) {
                              Object this$propertyList = this.getPropertyList();
                              Object other$propertyList = other.getPropertyList();
                              if (this$propertyList == null
                                  ? other$propertyList == null
                                  : this$propertyList.equals(other$propertyList)) {
                                Object this$onlineRelationTypeDetail =
                                    this.getOnlineRelationTypeDetail();
                                Object other$onlineRelationTypeDetail =
                                    other.getOnlineRelationTypeDetail();
                                if (this$onlineRelationTypeDetail == null
                                    ? other$onlineRelationTypeDetail == null
                                    : this$onlineRelationTypeDetail.equals(
                                        other$onlineRelationTypeDetail)) {
                                  Object this$relationCategory = this.getRelationCategory();
                                  Object other$relationCategory = other.getRelationCategory();
                                  if (this$relationCategory == null
                                      ? other$relationCategory == null
                                      : this$relationCategory.equals(other$relationCategory)) {
                                    Object this$config = this.getConfig();
                                    Object other$config = other.getConfig();
                                    if (this$config == null
                                        ? other$config == null
                                        : this$config.equals(other$config)) {
                                      Object this$extInfo = this.getExtInfo();
                                      Object other$extInfo = other.getExtInfo();
                                      if (this$extInfo == null
                                          ? other$extInfo == null
                                          : this$extInfo.equals(other$extInfo)) {
                                        Object this$logicRuleDTO = this.getLogicRuleDTO();
                                        Object other$logicRuleDTO = other.getLogicRuleDTO();
                                        return this$logicRuleDTO == null
                                            ? other$logicRuleDTO == null
                                            : this$logicRuleDTO.equals(other$logicRuleDTO);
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
    return other instanceof RelationTypeDTO;
  }

  @Override
  public int hashCode() {
    int PRIME = 59;
    int result = 1;
    Object $id = this.getId();
    result = result * 59 + ($id == null ? 43 : $id.hashCode());
    Object $originBelongToProject = this.getOriginBelongToProject();
    result =
        result * 59 + ($originBelongToProject == null ? 43 : $originBelongToProject.hashCode());
    Object $relationSource = this.getRelationSource();
    result = result * 59 + ($relationSource == null ? 43 : $relationSource.hashCode());
    Object $name = this.getName();
    result = result * 59 + ($name == null ? 43 : $name.hashCode());
    Object $nameZh = this.getNameZh();
    result = result * 59 + ($nameZh == null ? 43 : $nameZh.hashCode());
    Object $description = this.getDescription();
    result = result * 59 + ($description == null ? 43 : $description.hashCode());
    Object $startEntity = this.getStartEntity();
    result = result * 59 + ($startEntity == null ? 43 : $startEntity.hashCode());
    Object $endEntity = this.getEndEntity();
    result = result * 59 + ($endEntity == null ? 43 : $endEntity.hashCode());
    Object $relationDirectionEnumCode = this.getRelationDirectionEnumCode();
    result =
        result * 59
            + ($relationDirectionEnumCode == null ? 43 : $relationDirectionEnumCode.hashCode());
    Object $startEntityTypeDetail = this.getStartEntityTypeDetail();
    result =
        result * 59 + ($startEntityTypeDetail == null ? 43 : $startEntityTypeDetail.hashCode());
    Object $endEntityTypeDetail = this.getEndEntityTypeDetail();
    result = result * 59 + ($endEntityTypeDetail == null ? 43 : $endEntityTypeDetail.hashCode());
    Object $propertyList = this.getPropertyList();
    result = result * 59 + ($propertyList == null ? 43 : $propertyList.hashCode());
    Object $onlineRelationTypeDetail = this.getOnlineRelationTypeDetail();
    result =
        result * 59
            + ($onlineRelationTypeDetail == null ? 43 : $onlineRelationTypeDetail.hashCode());
    Object $relationCategory = this.getRelationCategory();
    result = result * 59 + ($relationCategory == null ? 43 : $relationCategory.hashCode());
    Object $config = this.getConfig();
    result = result * 59 + ($config == null ? 43 : $config.hashCode());
    Object $extInfo = this.getExtInfo();
    result = result * 59 + ($extInfo == null ? 43 : $extInfo.hashCode());
    Object $logicRuleDTO = this.getLogicRuleDTO();
    return result * 59 + ($logicRuleDTO == null ? 43 : $logicRuleDTO.hashCode());
  }

  @Override
  public String toString() {
    return "RelationTypeDTO(id="
        + this.getId()
        + ", name="
        + this.getName()
        + ", nameZh="
        + this.getNameZh()
        + ", description="
        + this.getDescription()
        + ", originBelongToProject="
        + this.getOriginBelongToProject()
        + ", startEntity="
        + this.getStartEntity()
        + ", endEntity="
        + this.getEndEntity()
        + ", relationDirectionEnumCode="
        + this.getRelationDirectionEnumCode()
        + ", startEntityTypeDetail="
        + this.getStartEntityTypeDetail()
        + ", endEntityTypeDetail="
        + this.getEndEntityTypeDetail()
        + ", propertyList="
        + this.getPropertyList()
        + ", relationSource="
        + this.getRelationSource()
        + ", onlineRelationTypeDetail="
        + this.getOnlineRelationTypeDetail()
        + ", relationCategory="
        + this.getRelationCategory()
        + ", config="
        + this.getConfig()
        + ", extInfo="
        + this.getExtInfo()
        + ", logicRuleDTO="
        + this.getLogicRuleDTO()
        + ")";
  }
}
