package com.antgroup.openspgapp.biz.schema.dto;

import com.antgroup.openspg.server.common.model.base.BaseDTO;
import java.io.Serializable;
import java.util.Date;

public class LogicRuleDTO extends BaseDTO implements Serializable {
  private EntityTypeDTO startEntity;
  private ObjectType objectType;
  private String name;
  private String nameZh;
  private String resourceId;
  private String semanticType;
  private String ruleType;
  private String ruleId;
  private Integer version;
  private Boolean isMaster;
  private String expression;
  private String status;
  private String userNo;
  private String scope;
  private Date modifiedDate;

  public EntityTypeDTO getStartEntity() {
    return this.startEntity;
  }

  public ObjectType getObjectType() {
    return this.objectType;
  }

  public String getName() {
    return this.name;
  }

  public String getNameZh() {
    return this.nameZh;
  }

  public String getResourceId() {
    return this.resourceId;
  }

  public String getSemanticType() {
    return this.semanticType;
  }

  public String getRuleType() {
    return this.ruleType;
  }

  public String getRuleId() {
    return this.ruleId;
  }

  public Integer getVersion() {
    return this.version;
  }

  public Boolean getIsMaster() {
    return this.isMaster;
  }

  public String getExpression() {
    return this.expression;
  }

  public String getStatus() {
    return this.status;
  }

  public String getUserNo() {
    return this.userNo;
  }

  public String getScope() {
    return this.scope;
  }

  public Date getModifiedDate() {
    return this.modifiedDate;
  }

  public void setStartEntity(final EntityTypeDTO startEntity) {
    this.startEntity = startEntity;
  }

  public void setObjectType(final ObjectType objectType) {
    this.objectType = objectType;
  }

  public void setName(final String name) {
    this.name = name;
  }

  public void setNameZh(final String nameZh) {
    this.nameZh = nameZh;
  }

  public void setResourceId(final String resourceId) {
    this.resourceId = resourceId;
  }

  public void setSemanticType(final String semanticType) {
    this.semanticType = semanticType;
  }

  public void setRuleType(final String ruleType) {
    this.ruleType = ruleType;
  }

  public void setRuleId(final String ruleId) {
    this.ruleId = ruleId;
  }

  public void setVersion(final Integer version) {
    this.version = version;
  }

  public void setIsMaster(final Boolean isMaster) {
    this.isMaster = isMaster;
  }

  public void setExpression(final String expression) {
    this.expression = expression;
  }

  public void setStatus(final String status) {
    this.status = status;
  }

  public void setUserNo(final String userNo) {
    this.userNo = userNo;
  }

  public void setScope(final String scope) {
    this.scope = scope;
  }

  public void setModifiedDate(final Date modifiedDate) {
    this.modifiedDate = modifiedDate;
  }

  @Override
  public boolean equals(final Object o) {
    if (o == this) {
      return true;
    } else if (!(o instanceof LogicRuleDTO)) {
      return false;
    } else {
      LogicRuleDTO other = (LogicRuleDTO) o;
      if (!other.canEqual(this)) {
        return false;
      } else {
        Object this$version = this.getVersion();
        Object other$version = other.getVersion();
        if (this$version == null ? other$version == null : this$version.equals(other$version)) {
          Object this$isMaster = this.getIsMaster();
          Object other$isMaster = other.getIsMaster();
          if (this$isMaster == null
              ? other$isMaster == null
              : this$isMaster.equals(other$isMaster)) {
            Object this$startEntity = this.getStartEntity();
            Object other$startEntity = other.getStartEntity();
            if (this$startEntity == null
                ? other$startEntity == null
                : this$startEntity.equals(other$startEntity)) {
              Object this$objectType = this.getObjectType();
              Object other$objectType = other.getObjectType();
              if (this$objectType == null
                  ? other$objectType == null
                  : this$objectType.equals(other$objectType)) {
                Object this$name = this.getName();
                Object other$name = other.getName();
                if (this$name == null ? other$name == null : this$name.equals(other$name)) {
                  Object this$nameZh = this.getNameZh();
                  Object other$nameZh = other.getNameZh();
                  if (this$nameZh == null
                      ? other$nameZh == null
                      : this$nameZh.equals(other$nameZh)) {
                    Object this$resourceId = this.getResourceId();
                    Object other$resourceId = other.getResourceId();
                    if (this$resourceId == null
                        ? other$resourceId == null
                        : this$resourceId.equals(other$resourceId)) {
                      Object this$semanticType = this.getSemanticType();
                      Object other$semanticType = other.getSemanticType();
                      if (this$semanticType == null
                          ? other$semanticType == null
                          : this$semanticType.equals(other$semanticType)) {
                        Object this$ruleType = this.getRuleType();
                        Object other$ruleType = other.getRuleType();
                        if (this$ruleType == null
                            ? other$ruleType == null
                            : this$ruleType.equals(other$ruleType)) {
                          Object this$ruleId = this.getRuleId();
                          Object other$ruleId = other.getRuleId();
                          if (this$ruleId == null
                              ? other$ruleId == null
                              : this$ruleId.equals(other$ruleId)) {
                            Object this$expression = this.getExpression();
                            Object other$expression = other.getExpression();
                            if (this$expression == null
                                ? other$expression == null
                                : this$expression.equals(other$expression)) {
                              Object this$status = this.getStatus();
                              Object other$status = other.getStatus();
                              if (this$status == null
                                  ? other$status == null
                                  : this$status.equals(other$status)) {
                                Object this$userNo = this.getUserNo();
                                Object other$userNo = other.getUserNo();
                                if (this$userNo == null
                                    ? other$userNo == null
                                    : this$userNo.equals(other$userNo)) {
                                  Object this$scope = this.getScope();
                                  Object other$scope = other.getScope();
                                  if (this$scope == null
                                      ? other$scope == null
                                      : this$scope.equals(other$scope)) {
                                    Object this$modifiedDate = this.getModifiedDate();
                                    Object other$modifiedDate = other.getModifiedDate();
                                    return this$modifiedDate == null
                                        ? other$modifiedDate == null
                                        : this$modifiedDate.equals(other$modifiedDate);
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
    return other instanceof LogicRuleDTO;
  }

  @Override
  public int hashCode() {
    int PRIME = 59;
    int result = 1;
    Object $version = this.getVersion();
    result = result * 59 + ($version == null ? 43 : $version.hashCode());
    Object $isMaster = this.getIsMaster();
    result = result * 59 + ($isMaster == null ? 43 : $isMaster.hashCode());
    Object $startEntity = this.getStartEntity();
    result = result * 59 + ($startEntity == null ? 43 : $startEntity.hashCode());
    Object $objectType = this.getObjectType();
    result = result * 59 + ($objectType == null ? 43 : $objectType.hashCode());
    Object $name = this.getName();
    result = result * 59 + ($name == null ? 43 : $name.hashCode());
    Object $nameZh = this.getNameZh();
    result = result * 59 + ($nameZh == null ? 43 : $nameZh.hashCode());
    Object $resourceId = this.getResourceId();
    result = result * 59 + ($resourceId == null ? 43 : $resourceId.hashCode());
    Object $semanticType = this.getSemanticType();
    result = result * 59 + ($semanticType == null ? 43 : $semanticType.hashCode());
    Object $ruleType = this.getRuleType();
    result = result * 59 + ($ruleType == null ? 43 : $ruleType.hashCode());
    Object $ruleId = this.getRuleId();
    result = result * 59 + ($ruleId == null ? 43 : $ruleId.hashCode());
    Object $expression = this.getExpression();
    result = result * 59 + ($expression == null ? 43 : $expression.hashCode());
    Object $status = this.getStatus();
    result = result * 59 + ($status == null ? 43 : $status.hashCode());
    Object $userNo = this.getUserNo();
    result = result * 59 + ($userNo == null ? 43 : $userNo.hashCode());
    Object $scope = this.getScope();
    result = result * 59 + ($scope == null ? 43 : $scope.hashCode());
    Object $modifiedDate = this.getModifiedDate();
    return result * 59 + ($modifiedDate == null ? 43 : $modifiedDate.hashCode());
  }

  @Override
  public String toString() {
    return "LogicRuleDTO(startEntity="
        + this.getStartEntity()
        + ", objectType="
        + this.getObjectType()
        + ", name="
        + this.getName()
        + ", nameZh="
        + this.getNameZh()
        + ", resourceId="
        + this.getResourceId()
        + ", semanticType="
        + this.getSemanticType()
        + ", ruleType="
        + this.getRuleType()
        + ", ruleId="
        + this.getRuleId()
        + ", version="
        + this.getVersion()
        + ", isMaster="
        + this.getIsMaster()
        + ", expression="
        + this.getExpression()
        + ", status="
        + this.getStatus()
        + ", userNo="
        + this.getUserNo()
        + ", scope="
        + this.getScope()
        + ", modifiedDate="
        + this.getModifiedDate()
        + ")";
  }
}
