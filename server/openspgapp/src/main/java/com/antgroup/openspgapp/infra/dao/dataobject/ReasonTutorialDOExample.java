package com.antgroup.openspgapp.infra.dao.dataobject;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ReasonTutorialDOExample {
  protected String orderByClause;
  protected boolean distinct;
  protected List<ReasonTutorialDOExample.Criteria> oredCriteria = new ArrayList<>();

  public void setOrderByClause(String orderByClause) {
    this.orderByClause = orderByClause;
  }

  public String getOrderByClause() {
    return this.orderByClause;
  }

  public void setDistinct(boolean distinct) {
    this.distinct = distinct;
  }

  public boolean isDistinct() {
    return this.distinct;
  }

  public List<ReasonTutorialDOExample.Criteria> getOredCriteria() {
    return this.oredCriteria;
  }

  public void or(ReasonTutorialDOExample.Criteria criteria) {
    this.oredCriteria.add(criteria);
  }

  public ReasonTutorialDOExample.Criteria or() {
    ReasonTutorialDOExample.Criteria criteria = this.createCriteriaInternal();
    this.oredCriteria.add(criteria);
    return criteria;
  }

  public ReasonTutorialDOExample.Criteria createCriteria() {
    ReasonTutorialDOExample.Criteria criteria = this.createCriteriaInternal();
    if (this.oredCriteria.size() == 0) {
      this.oredCriteria.add(criteria);
    }

    return criteria;
  }

  protected ReasonTutorialDOExample.Criteria createCriteriaInternal() {
    return new ReasonTutorialDOExample.Criteria();
  }

  public void clear() {
    this.oredCriteria.clear();
    this.orderByClause = null;
    this.distinct = false;
  }

  public static class Criteria extends ReasonTutorialDOExample.GeneratedCriteria {
    protected Criteria() {}
  }

  public static class Criterion {
    private String condition;
    private Object value;
    private Object secondValue;
    private boolean noValue;
    private boolean singleValue;
    private boolean betweenValue;
    private boolean listValue;
    private String typeHandler;

    public String getCondition() {
      return this.condition;
    }

    public Object getValue() {
      return this.value;
    }

    public Object getSecondValue() {
      return this.secondValue;
    }

    public boolean isNoValue() {
      return this.noValue;
    }

    public boolean isSingleValue() {
      return this.singleValue;
    }

    public boolean isBetweenValue() {
      return this.betweenValue;
    }

    public boolean isListValue() {
      return this.listValue;
    }

    public String getTypeHandler() {
      return this.typeHandler;
    }

    protected Criterion(String condition) {
      this.condition = condition;
      this.typeHandler = null;
      this.noValue = true;
    }

    protected Criterion(String condition, Object value, String typeHandler) {
      this.condition = condition;
      this.value = value;
      this.typeHandler = typeHandler;
      if (value instanceof List) {
        this.listValue = true;
      } else {
        this.singleValue = true;
      }
    }

    protected Criterion(String condition, Object value) {
      this(condition, value, null);
    }

    protected Criterion(String condition, Object value, Object secondValue, String typeHandler) {
      this.condition = condition;
      this.value = value;
      this.secondValue = secondValue;
      this.typeHandler = typeHandler;
      this.betweenValue = true;
    }

    protected Criterion(String condition, Object value, Object secondValue) {
      this(condition, value, secondValue, null);
    }
  }

  protected abstract static class GeneratedCriteria {
    protected List<ReasonTutorialDOExample.Criterion> criteria = new ArrayList<>();

    public boolean isValid() {
      return this.criteria.size() > 0;
    }

    public List<ReasonTutorialDOExample.Criterion> getAllCriteria() {
      return this.criteria;
    }

    public List<ReasonTutorialDOExample.Criterion> getCriteria() {
      return this.criteria;
    }

    protected void addCriterion(String condition) {
      if (condition == null) {
        throw new RuntimeException("Value for condition cannot be null");
      } else {
        this.criteria.add(new ReasonTutorialDOExample.Criterion(condition));
      }
    }

    protected void addCriterion(String condition, Object value, String property) {
      if (value == null) {
        throw new RuntimeException("Value for " + property + " cannot be null");
      } else {
        this.criteria.add(new ReasonTutorialDOExample.Criterion(condition, value));
      }
    }

    protected void addCriterion(String condition, Object value1, Object value2, String property) {
      if (value1 != null && value2 != null) {
        this.criteria.add(new ReasonTutorialDOExample.Criterion(condition, value1, value2));
      } else {
        throw new RuntimeException("Between values for " + property + " cannot be null");
      }
    }

    public ReasonTutorialDOExample.Criteria andIdIsNull() {
      this.addCriterion("id is null");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andIdIsNotNull() {
      this.addCriterion("id is not null");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andIdEqualTo(Long value) {
      this.addCriterion("id =", value, "id");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andIdNotEqualTo(Long value) {
      this.addCriterion("id <>", value, "id");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andIdGreaterThan(Long value) {
      this.addCriterion("id >", value, "id");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andIdGreaterThanOrEqualTo(Long value) {
      this.addCriterion("id >=", value, "id");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andIdLessThan(Long value) {
      this.addCriterion("id <", value, "id");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andIdLessThanOrEqualTo(Long value) {
      this.addCriterion("id <=", value, "id");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andIdIn(List<Long> values) {
      this.addCriterion("id in", values, "id");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andIdNotIn(List<Long> values) {
      this.addCriterion("id not in", values, "id");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andIdBetween(Long value1, Long value2) {
      this.addCriterion("id between", value1, value2, "id");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andIdNotBetween(Long value1, Long value2) {
      this.addCriterion("id not between", value1, value2, "id");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andProjectIdIsNull() {
      this.addCriterion("project_id is null");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andProjectIdIsNotNull() {
      this.addCriterion("project_id is not null");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andProjectIdEqualTo(Long value) {
      this.addCriterion("project_id =", value, "projectId");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andProjectIdNotEqualTo(Long value) {
      this.addCriterion("project_id <>", value, "projectId");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andProjectIdGreaterThan(Long value) {
      this.addCriterion("project_id >", value, "projectId");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andProjectIdGreaterThanOrEqualTo(Long value) {
      this.addCriterion("project_id >=", value, "projectId");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andProjectIdLessThan(Long value) {
      this.addCriterion("project_id <", value, "projectId");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andProjectIdLessThanOrEqualTo(Long value) {
      this.addCriterion("project_id <=", value, "projectId");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andProjectIdIn(List<Long> values) {
      this.addCriterion("project_id in", values, "projectId");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andProjectIdNotIn(List<Long> values) {
      this.addCriterion("project_id not in", values, "projectId");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andProjectIdBetween(Long value1, Long value2) {
      this.addCriterion("project_id between", value1, value2, "projectId");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andProjectIdNotBetween(Long value1, Long value2) {
      this.addCriterion("project_id not between", value1, value2, "projectId");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andGmtCreateIsNull() {
      this.addCriterion("gmt_create is null");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andGmtCreateIsNotNull() {
      this.addCriterion("gmt_create is not null");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andGmtCreateEqualTo(Date value) {
      this.addCriterion("gmt_create =", value, "gmtCreate");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andGmtCreateNotEqualTo(Date value) {
      this.addCriterion("gmt_create <>", value, "gmtCreate");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andGmtCreateGreaterThan(Date value) {
      this.addCriterion("gmt_create >", value, "gmtCreate");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andGmtCreateGreaterThanOrEqualTo(Date value) {
      this.addCriterion("gmt_create >=", value, "gmtCreate");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andGmtCreateLessThan(Date value) {
      this.addCriterion("gmt_create <", value, "gmtCreate");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andGmtCreateLessThanOrEqualTo(Date value) {
      this.addCriterion("gmt_create <=", value, "gmtCreate");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andGmtCreateIn(List<Date> values) {
      this.addCriterion("gmt_create in", values, "gmtCreate");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andGmtCreateNotIn(List<Date> values) {
      this.addCriterion("gmt_create not in", values, "gmtCreate");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andGmtCreateBetween(Date value1, Date value2) {
      this.addCriterion("gmt_create between", value1, value2, "gmtCreate");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andGmtCreateNotBetween(Date value1, Date value2) {
      this.addCriterion("gmt_create not between", value1, value2, "gmtCreate");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andGmtModifiedIsNull() {
      this.addCriterion("gmt_modified is null");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andGmtModifiedIsNotNull() {
      this.addCriterion("gmt_modified is not null");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andGmtModifiedEqualTo(Date value) {
      this.addCriterion("gmt_modified =", value, "gmtModified");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andGmtModifiedNotEqualTo(Date value) {
      this.addCriterion("gmt_modified <>", value, "gmtModified");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andGmtModifiedGreaterThan(Date value) {
      this.addCriterion("gmt_modified >", value, "gmtModified");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andGmtModifiedGreaterThanOrEqualTo(Date value) {
      this.addCriterion("gmt_modified >=", value, "gmtModified");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andGmtModifiedLessThan(Date value) {
      this.addCriterion("gmt_modified <", value, "gmtModified");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andGmtModifiedLessThanOrEqualTo(Date value) {
      this.addCriterion("gmt_modified <=", value, "gmtModified");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andGmtModifiedIn(List<Date> values) {
      this.addCriterion("gmt_modified in", values, "gmtModified");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andGmtModifiedNotIn(List<Date> values) {
      this.addCriterion("gmt_modified not in", values, "gmtModified");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andGmtModifiedBetween(Date value1, Date value2) {
      this.addCriterion("gmt_modified between", value1, value2, "gmtModified");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andGmtModifiedNotBetween(Date value1, Date value2) {
      this.addCriterion("gmt_modified not between", value1, value2, "gmtModified");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andEnableIsNull() {
      this.addCriterion("enable is null");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andEnableIsNotNull() {
      this.addCriterion("enable is not null");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andEnableEqualTo(Boolean value) {
      this.addCriterion("enable =", value, "enable");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andEnableNotEqualTo(Boolean value) {
      this.addCriterion("enable <>", value, "enable");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andEnableGreaterThan(Boolean value) {
      this.addCriterion("enable >", value, "enable");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andEnableGreaterThanOrEqualTo(Boolean value) {
      this.addCriterion("enable >=", value, "enable");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andEnableLessThan(Boolean value) {
      this.addCriterion("enable <", value, "enable");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andEnableLessThanOrEqualTo(Boolean value) {
      this.addCriterion("enable <=", value, "enable");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andEnableIn(List<Boolean> values) {
      this.addCriterion("enable in", values, "enable");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andEnableNotIn(List<Boolean> values) {
      this.addCriterion("enable not in", values, "enable");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andEnableBetween(Boolean value1, Boolean value2) {
      this.addCriterion("enable between", value1, value2, "enable");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andEnableNotBetween(Boolean value1, Boolean value2) {
      this.addCriterion("enable not between", value1, value2, "enable");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andNameIsNull() {
      this.addCriterion("name is null");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andNameIsNotNull() {
      this.addCriterion("name is not null");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andNameEqualTo(String value) {
      this.addCriterion("name =", value, "name");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andNameNotEqualTo(String value) {
      this.addCriterion("name <>", value, "name");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andNameGreaterThan(String value) {
      this.addCriterion("name >", value, "name");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andNameGreaterThanOrEqualTo(String value) {
      this.addCriterion("name >=", value, "name");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andNameLessThan(String value) {
      this.addCriterion("name <", value, "name");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andNameLessThanOrEqualTo(String value) {
      this.addCriterion("name <=", value, "name");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andNameLike(String value) {
      this.addCriterion("name like", value, "name");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andNameNotLike(String value) {
      this.addCriterion("name not like", value, "name");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andNameIn(List<String> values) {
      this.addCriterion("name in", values, "name");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andNameNotIn(List<String> values) {
      this.addCriterion("name not in", values, "name");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andNameBetween(String value1, String value2) {
      this.addCriterion("name between", value1, value2, "name");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andNameNotBetween(String value1, String value2) {
      this.addCriterion("name not between", value1, value2, "name");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andDslLike(String value) {
      this.addCriterion("dsl like", "%" + value + "%", "dsl");
      return (ReasonTutorialDOExample.Criteria) this;
    }

    public ReasonTutorialDOExample.Criteria andNlLike(String value) {
      this.addCriterion("nl like", "%" + value + "%", "nl");
      return (ReasonTutorialDOExample.Criteria) this;
    }
  }
}
