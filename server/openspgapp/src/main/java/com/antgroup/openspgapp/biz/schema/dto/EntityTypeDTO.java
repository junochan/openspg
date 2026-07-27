package com.antgroup.openspgapp.biz.schema.dto;

import com.antgroup.openspg.server.common.model.base.BaseDTO;
import com.google.common.collect.Lists;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class EntityTypeDTO extends BaseDTO implements Serializable {
  private static final long serialVersionUID = -5388525486345368694L;
  private Long id;
  private String name;
  private String nameZh;
  private String description;
  private List<PropertyDTO> inheritedPropertyList = Lists.newArrayList();
  private List<PropertyDTO> propertyList = Lists.newArrayList();
  private List<RelationTypeDTO> relations = new ArrayList<>(2);
  private Long parentId;
  private String parentName;
  private Long belongToProject;
  private String belongToProjectName;
  private Date createTime;
  private Date modifiedTime;
  private String entityCategory;
  private String category;
  private List<AttrConsDTO> constraints;
  private String lockStatus;
  private String refSource;
  private String yuQueUrl;
  private List<String> subGraphs;
  private String examplePk;
  private Boolean wellChosen;
  private Map<String, Object> extInfo;
  private String groupName;
  private List<String> typeOwner;

  public EntityTypeDTO() {}

  public EntityTypeDTO(String name, String nameZh, Long id) {
    this.name = name;
    this.nameZh = nameZh;
    this.id = id;
  }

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

  public List<PropertyDTO> getInheritedPropertyList() {
    return this.inheritedPropertyList;
  }

  public List<PropertyDTO> getPropertyList() {
    return this.propertyList;
  }

  public List<RelationTypeDTO> getRelations() {
    return this.relations;
  }

  public Long getParentId() {
    return this.parentId;
  }

  public String getParentName() {
    return this.parentName;
  }

  public Long getBelongToProject() {
    return this.belongToProject;
  }

  public String getBelongToProjectName() {
    return this.belongToProjectName;
  }

  public Date getCreateTime() {
    return this.createTime;
  }

  public Date getModifiedTime() {
    return this.modifiedTime;
  }

  public String getEntityCategory() {
    return this.entityCategory;
  }

  public String getCategory() {
    return this.category;
  }

  public List<AttrConsDTO> getConstraints() {
    return this.constraints;
  }

  public String getLockStatus() {
    return this.lockStatus;
  }

  public String getRefSource() {
    return this.refSource;
  }

  public String getYuQueUrl() {
    return this.yuQueUrl;
  }

  public List<String> getSubGraphs() {
    return this.subGraphs;
  }

  public String getExamplePk() {
    return this.examplePk;
  }

  public Boolean getWellChosen() {
    return this.wellChosen;
  }

  public Map<String, Object> getExtInfo() {
    return this.extInfo;
  }

  public String getGroupName() {
    return this.groupName;
  }

  public List<String> getTypeOwner() {
    return this.typeOwner;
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

  public void setInheritedPropertyList(final List<PropertyDTO> inheritedPropertyList) {
    this.inheritedPropertyList = inheritedPropertyList;
  }

  public void setPropertyList(final List<PropertyDTO> propertyList) {
    this.propertyList = propertyList;
  }

  public void setRelations(final List<RelationTypeDTO> relations) {
    this.relations = relations;
  }

  public void setParentId(final Long parentId) {
    this.parentId = parentId;
  }

  public void setParentName(final String parentName) {
    this.parentName = parentName;
  }

  public void setBelongToProject(final Long belongToProject) {
    this.belongToProject = belongToProject;
  }

  public void setBelongToProjectName(final String belongToProjectName) {
    this.belongToProjectName = belongToProjectName;
  }

  public void setCreateTime(final Date createTime) {
    this.createTime = createTime;
  }

  public void setModifiedTime(final Date modifiedTime) {
    this.modifiedTime = modifiedTime;
  }

  public void setEntityCategory(final String entityCategory) {
    this.entityCategory = entityCategory;
  }

  public void setCategory(final String category) {
    this.category = category;
  }

  public void setConstraints(final List<AttrConsDTO> constraints) {
    this.constraints = constraints;
  }

  public void setLockStatus(final String lockStatus) {
    this.lockStatus = lockStatus;
  }

  public void setRefSource(final String refSource) {
    this.refSource = refSource;
  }

  public void setYuQueUrl(final String yuQueUrl) {
    this.yuQueUrl = yuQueUrl;
  }

  public void setSubGraphs(final List<String> subGraphs) {
    this.subGraphs = subGraphs;
  }

  public void setExamplePk(final String examplePk) {
    this.examplePk = examplePk;
  }

  public void setWellChosen(final Boolean wellChosen) {
    this.wellChosen = wellChosen;
  }

  public void setExtInfo(final Map<String, Object> extInfo) {
    this.extInfo = extInfo;
  }

  public void setGroupName(final String groupName) {
    this.groupName = groupName;
  }

  public void setTypeOwner(final List<String> typeOwner) {
    this.typeOwner = typeOwner;
  }

  @Override
  public boolean equals(final Object o) {
    if (o == this) {
      return true;
    } else if (!(o instanceof EntityTypeDTO)) {
      return false;
    } else {
      EntityTypeDTO other = (EntityTypeDTO) o;
      if (!other.canEqual(this)) {
        return false;
      } else {
        Object this$id = this.getId();
        Object other$id = other.getId();
        if (this$id == null ? other$id == null : this$id.equals(other$id)) {
          Object this$parentId = this.getParentId();
          Object other$parentId = other.getParentId();
          if (this$parentId == null
              ? other$parentId == null
              : this$parentId.equals(other$parentId)) {
            Object this$belongToProject = this.getBelongToProject();
            Object other$belongToProject = other.getBelongToProject();
            if (this$belongToProject == null
                ? other$belongToProject == null
                : this$belongToProject.equals(other$belongToProject)) {
              Object this$wellChosen = this.getWellChosen();
              Object other$wellChosen = other.getWellChosen();
              if (this$wellChosen == null
                  ? other$wellChosen == null
                  : this$wellChosen.equals(other$wellChosen)) {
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
                      Object this$inheritedPropertyList = this.getInheritedPropertyList();
                      Object other$inheritedPropertyList = other.getInheritedPropertyList();
                      if (this$inheritedPropertyList == null
                          ? other$inheritedPropertyList == null
                          : this$inheritedPropertyList.equals(other$inheritedPropertyList)) {
                        Object this$propertyList = this.getPropertyList();
                        Object other$propertyList = other.getPropertyList();
                        if (this$propertyList == null
                            ? other$propertyList == null
                            : this$propertyList.equals(other$propertyList)) {
                          Object this$relations = this.getRelations();
                          Object other$relations = other.getRelations();
                          if (this$relations == null
                              ? other$relations == null
                              : this$relations.equals(other$relations)) {
                            Object this$parentName = this.getParentName();
                            Object other$parentName = other.getParentName();
                            if (this$parentName == null
                                ? other$parentName == null
                                : this$parentName.equals(other$parentName)) {
                              Object this$belongToProjectName = this.getBelongToProjectName();
                              Object other$belongToProjectName = other.getBelongToProjectName();
                              if (this$belongToProjectName == null
                                  ? other$belongToProjectName == null
                                  : this$belongToProjectName.equals(other$belongToProjectName)) {
                                Object this$createTime = this.getCreateTime();
                                Object other$createTime = other.getCreateTime();
                                if (this$createTime == null
                                    ? other$createTime == null
                                    : this$createTime.equals(other$createTime)) {
                                  Object this$modifiedTime = this.getModifiedTime();
                                  Object other$modifiedTime = other.getModifiedTime();
                                  if (this$modifiedTime == null
                                      ? other$modifiedTime == null
                                      : this$modifiedTime.equals(other$modifiedTime)) {
                                    Object this$entityCategory = this.getEntityCategory();
                                    Object other$entityCategory = other.getEntityCategory();
                                    if (this$entityCategory == null
                                        ? other$entityCategory == null
                                        : this$entityCategory.equals(other$entityCategory)) {
                                      Object this$category = this.getCategory();
                                      Object other$category = other.getCategory();
                                      if (this$category == null
                                          ? other$category == null
                                          : this$category.equals(other$category)) {
                                        Object this$constraints = this.getConstraints();
                                        Object other$constraints = other.getConstraints();
                                        if (this$constraints == null
                                            ? other$constraints == null
                                            : this$constraints.equals(other$constraints)) {
                                          Object this$lockStatus = this.getLockStatus();
                                          Object other$lockStatus = other.getLockStatus();
                                          if (this$lockStatus == null
                                              ? other$lockStatus == null
                                              : this$lockStatus.equals(other$lockStatus)) {
                                            Object this$refSource = this.getRefSource();
                                            Object other$refSource = other.getRefSource();
                                            if (this$refSource == null
                                                ? other$refSource == null
                                                : this$refSource.equals(other$refSource)) {
                                              Object this$yuQueUrl = this.getYuQueUrl();
                                              Object other$yuQueUrl = other.getYuQueUrl();
                                              if (this$yuQueUrl == null
                                                  ? other$yuQueUrl == null
                                                  : this$yuQueUrl.equals(other$yuQueUrl)) {
                                                Object this$subGraphs = this.getSubGraphs();
                                                Object other$subGraphs = other.getSubGraphs();
                                                if (this$subGraphs == null
                                                    ? other$subGraphs == null
                                                    : this$subGraphs.equals(other$subGraphs)) {
                                                  Object this$examplePk = this.getExamplePk();
                                                  Object other$examplePk = other.getExamplePk();
                                                  if (this$examplePk == null
                                                      ? other$examplePk == null
                                                      : this$examplePk.equals(other$examplePk)) {
                                                    Object this$extInfo = this.getExtInfo();
                                                    Object other$extInfo = other.getExtInfo();
                                                    if (this$extInfo == null
                                                        ? other$extInfo == null
                                                        : this$extInfo.equals(other$extInfo)) {
                                                      Object this$groupName = this.getGroupName();
                                                      Object other$groupName = other.getGroupName();
                                                      if (this$groupName == null
                                                          ? other$groupName == null
                                                          : this$groupName.equals(
                                                              other$groupName)) {
                                                        Object this$typeOwner = this.getTypeOwner();
                                                        Object other$typeOwner =
                                                            other.getTypeOwner();
                                                        return this$typeOwner == null
                                                            ? other$typeOwner == null
                                                            : this$typeOwner.equals(
                                                                other$typeOwner);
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
    return other instanceof EntityTypeDTO;
  }

  @Override
  public int hashCode() {
    int PRIME = 59;
    int result = 1;
    Object $id = this.getId();
    result = result * 59 + ($id == null ? 43 : $id.hashCode());
    Object $parentId = this.getParentId();
    result = result * 59 + ($parentId == null ? 43 : $parentId.hashCode());
    Object $belongToProject = this.getBelongToProject();
    result = result * 59 + ($belongToProject == null ? 43 : $belongToProject.hashCode());
    Object $wellChosen = this.getWellChosen();
    result = result * 59 + ($wellChosen == null ? 43 : $wellChosen.hashCode());
    Object $name = this.getName();
    result = result * 59 + ($name == null ? 43 : $name.hashCode());
    Object $nameZh = this.getNameZh();
    result = result * 59 + ($nameZh == null ? 43 : $nameZh.hashCode());
    Object $description = this.getDescription();
    result = result * 59 + ($description == null ? 43 : $description.hashCode());
    Object $inheritedPropertyList = this.getInheritedPropertyList();
    result =
        result * 59 + ($inheritedPropertyList == null ? 43 : $inheritedPropertyList.hashCode());
    Object $propertyList = this.getPropertyList();
    result = result * 59 + ($propertyList == null ? 43 : $propertyList.hashCode());
    Object $relations = this.getRelations();
    result = result * 59 + ($relations == null ? 43 : $relations.hashCode());
    Object $parentName = this.getParentName();
    result = result * 59 + ($parentName == null ? 43 : $parentName.hashCode());
    Object $belongToProjectName = this.getBelongToProjectName();
    result = result * 59 + ($belongToProjectName == null ? 43 : $belongToProjectName.hashCode());
    Object $createTime = this.getCreateTime();
    result = result * 59 + ($createTime == null ? 43 : $createTime.hashCode());
    Object $modifiedTime = this.getModifiedTime();
    result = result * 59 + ($modifiedTime == null ? 43 : $modifiedTime.hashCode());
    Object $entityCategory = this.getEntityCategory();
    result = result * 59 + ($entityCategory == null ? 43 : $entityCategory.hashCode());
    Object $category = this.getCategory();
    result = result * 59 + ($category == null ? 43 : $category.hashCode());
    Object $constraints = this.getConstraints();
    result = result * 59 + ($constraints == null ? 43 : $constraints.hashCode());
    Object $lockStatus = this.getLockStatus();
    result = result * 59 + ($lockStatus == null ? 43 : $lockStatus.hashCode());
    Object $refSource = this.getRefSource();
    result = result * 59 + ($refSource == null ? 43 : $refSource.hashCode());
    Object $yuQueUrl = this.getYuQueUrl();
    result = result * 59 + ($yuQueUrl == null ? 43 : $yuQueUrl.hashCode());
    Object $subGraphs = this.getSubGraphs();
    result = result * 59 + ($subGraphs == null ? 43 : $subGraphs.hashCode());
    Object $examplePk = this.getExamplePk();
    result = result * 59 + ($examplePk == null ? 43 : $examplePk.hashCode());
    Object $extInfo = this.getExtInfo();
    result = result * 59 + ($extInfo == null ? 43 : $extInfo.hashCode());
    Object $groupName = this.getGroupName();
    result = result * 59 + ($groupName == null ? 43 : $groupName.hashCode());
    Object $typeOwner = this.getTypeOwner();
    return result * 59 + ($typeOwner == null ? 43 : $typeOwner.hashCode());
  }

  @Override
  public String toString() {
    return "EntityTypeDTO(id="
        + this.getId()
        + ", name="
        + this.getName()
        + ", nameZh="
        + this.getNameZh()
        + ", description="
        + this.getDescription()
        + ", inheritedPropertyList="
        + this.getInheritedPropertyList()
        + ", propertyList="
        + this.getPropertyList()
        + ", relations="
        + this.getRelations()
        + ", parentId="
        + this.getParentId()
        + ", parentName="
        + this.getParentName()
        + ", belongToProject="
        + this.getBelongToProject()
        + ", belongToProjectName="
        + this.getBelongToProjectName()
        + ", createTime="
        + this.getCreateTime()
        + ", modifiedTime="
        + this.getModifiedTime()
        + ", entityCategory="
        + this.getEntityCategory()
        + ", category="
        + this.getCategory()
        + ", constraints="
        + this.getConstraints()
        + ", lockStatus="
        + this.getLockStatus()
        + ", refSource="
        + this.getRefSource()
        + ", yuQueUrl="
        + this.getYuQueUrl()
        + ", subGraphs="
        + this.getSubGraphs()
        + ", examplePk="
        + this.getExamplePk()
        + ", wellChosen="
        + this.getWellChosen()
        + ", extInfo="
        + this.getExtInfo()
        + ", groupName="
        + this.getGroupName()
        + ", typeOwner="
        + this.getTypeOwner()
        + ")";
  }
}
