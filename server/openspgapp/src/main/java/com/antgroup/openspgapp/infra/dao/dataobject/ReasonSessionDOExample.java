package com.antgroup.openspgapp.infra.dao.dataobject;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ReasonSessionDOExample {
  protected String orderByClause;
  protected boolean distinct;
  protected List<ReasonSessionDOExample.Criteria> oredCriteria = new ArrayList<>();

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

  public List<ReasonSessionDOExample.Criteria> getOredCriteria() {
    return this.oredCriteria;
  }

  public void or(ReasonSessionDOExample.Criteria criteria) {
    this.oredCriteria.add(criteria);
  }

  public ReasonSessionDOExample.Criteria or() {
    ReasonSessionDOExample.Criteria criteria = this.createCriteriaInternal();
    this.oredCriteria.add(criteria);
    return criteria;
  }

  public ReasonSessionDOExample.Criteria createCriteria() {
    ReasonSessionDOExample.Criteria criteria = this.createCriteriaInternal();
    if (this.oredCriteria.size() == 0) {
      this.oredCriteria.add(criteria);
    }

    return criteria;
  }

  protected ReasonSessionDOExample.Criteria createCriteriaInternal() {
    return new ReasonSessionDOExample.Criteria();
  }

  public void clear() {
    this.oredCriteria.clear();
    this.orderByClause = null;
    this.distinct = false;
  }

  public static class Criteria extends ReasonSessionDOExample.GeneratedCriteria {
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
    protected List<ReasonSessionDOExample.Criterion> criteria = new ArrayList<>();

    public boolean isValid() {
      return this.criteria.size() > 0;
    }

    public List<ReasonSessionDOExample.Criterion> getAllCriteria() {
      return this.criteria;
    }

    public List<ReasonSessionDOExample.Criterion> getCriteria() {
      return this.criteria;
    }

    protected void addCriterion(String condition) {
      if (condition == null) {
        throw new RuntimeException("Value for condition cannot be null");
      } else {
        this.criteria.add(new ReasonSessionDOExample.Criterion(condition));
      }
    }

    protected void addCriterion(String condition, Object value, String property) {
      if (value == null) {
        throw new RuntimeException("Value for " + property + " cannot be null");
      } else {
        this.criteria.add(new ReasonSessionDOExample.Criterion(condition, value));
      }
    }

    protected void addCriterion(String condition, Object value1, Object value2, String property) {
      if (value1 != null && value2 != null) {
        this.criteria.add(new ReasonSessionDOExample.Criterion(condition, value1, value2));
      } else {
        throw new RuntimeException("Between values for " + property + " cannot be null");
      }
    }

    public ReasonSessionDOExample.Criteria andIdIsNull() {
      this.addCriterion("id is null");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andIdIsNotNull() {
      this.addCriterion("id is not null");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andIdEqualTo(Long value) {
      this.addCriterion("id =", value, "id");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andIdNotEqualTo(Long value) {
      this.addCriterion("id <>", value, "id");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andIdGreaterThan(Long value) {
      this.addCriterion("id >", value, "id");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andIdGreaterThanOrEqualTo(Long value) {
      this.addCriterion("id >=", value, "id");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andIdLessThan(Long value) {
      this.addCriterion("id <", value, "id");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andIdLessThanOrEqualTo(Long value) {
      this.addCriterion("id <=", value, "id");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andIdIn(List<Long> values) {
      this.addCriterion("id in", values, "id");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andIdNotIn(List<Long> values) {
      this.addCriterion("id not in", values, "id");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andIdBetween(Long value1, Long value2) {
      this.addCriterion("id between", value1, value2, "id");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andIdNotBetween(Long value1, Long value2) {
      this.addCriterion("id not between", value1, value2, "id");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andProjectIdIsNull() {
      this.addCriterion("project_id is null");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andProjectIdIsNotNull() {
      this.addCriterion("project_id is not null");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andProjectIdEqualTo(Long value) {
      this.addCriterion("project_id =", value, "projectId");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andProjectIdNotEqualTo(Long value) {
      this.addCriterion("project_id <>", value, "projectId");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andProjectIdGreaterThan(Long value) {
      this.addCriterion("project_id >", value, "projectId");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andProjectIdGreaterThanOrEqualTo(Long value) {
      this.addCriterion("project_id >=", value, "projectId");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andProjectIdLessThan(Long value) {
      this.addCriterion("project_id <", value, "projectId");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andProjectIdLessThanOrEqualTo(Long value) {
      this.addCriterion("project_id <=", value, "projectId");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andProjectIdIn(List<Long> values) {
      this.addCriterion("project_id in", values, "projectId");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andProjectIdNotIn(List<Long> values) {
      this.addCriterion("project_id not in", values, "projectId");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andProjectIdBetween(Long value1, Long value2) {
      this.addCriterion("project_id between", value1, value2, "projectId");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andProjectIdNotBetween(Long value1, Long value2) {
      this.addCriterion("project_id not between", value1, value2, "projectId");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andUserNoEqualTo(String value) {
      this.addCriterion("user_no =", value, "userNo");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andTypeEqualTo(String value) {
      this.addCriterion("type =", value, "type");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andAppIdEqualTo(Long value) {
      this.addCriterion("app_id =", value, "appId");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andNameIsNull() {
      this.addCriterion("name is null");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andNameIsNotNull() {
      this.addCriterion("name is not null");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andNameEqualTo(String value) {
      this.addCriterion("name =", value, "name");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andNameNotEqualTo(String value) {
      this.addCriterion("name <>", value, "name");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andNameGreaterThan(String value) {
      this.addCriterion("name >", value, "name");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andNameGreaterThanOrEqualTo(String value) {
      this.addCriterion("name >=", value, "name");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andNameLessThan(String value) {
      this.addCriterion("name <", value, "name");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andNameLessThanOrEqualTo(String value) {
      this.addCriterion("name <=", value, "name");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andNameLike(String value) {
      this.addCriterion("name like", value, "name");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andNameNotLike(String value) {
      this.addCriterion("name not like", value, "name");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andNameIn(List<String> values) {
      this.addCriterion("name in", values, "name");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andNameNotIn(List<String> values) {
      this.addCriterion("name not in", values, "name");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andNameBetween(String value1, String value2) {
      this.addCriterion("name between", value1, value2, "name");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andNameNotBetween(String value1, String value2) {
      this.addCriterion("name not between", value1, value2, "name");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andGmtCreateIsNull() {
      this.addCriterion("gmt_create is null");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andGmtCreateIsNotNull() {
      this.addCriterion("gmt_create is not null");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andGmtCreateEqualTo(Date value) {
      this.addCriterion("gmt_create =", value, "gmtCreate");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andGmtCreateNotEqualTo(Date value) {
      this.addCriterion("gmt_create <>", value, "gmtCreate");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andGmtCreateGreaterThan(Date value) {
      this.addCriterion("gmt_create >", value, "gmtCreate");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andGmtCreateGreaterThanOrEqualTo(Date value) {
      this.addCriterion("gmt_create >=", value, "gmtCreate");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andGmtCreateLessThan(Date value) {
      this.addCriterion("gmt_create <", value, "gmtCreate");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andGmtCreateLessThanOrEqualTo(Date value) {
      this.addCriterion("gmt_create <=", value, "gmtCreate");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andGmtCreateIn(List<Date> values) {
      this.addCriterion("gmt_create in", values, "gmtCreate");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andGmtCreateNotIn(List<Date> values) {
      this.addCriterion("gmt_create not in", values, "gmtCreate");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andGmtCreateBetween(Date value1, Date value2) {
      this.addCriterion("gmt_create between", value1, value2, "gmtCreate");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andGmtCreateNotBetween(Date value1, Date value2) {
      this.addCriterion("gmt_create not between", value1, value2, "gmtCreate");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andGmtModifiedIsNull() {
      this.addCriterion("gmt_modified is null");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andGmtModifiedIsNotNull() {
      this.addCriterion("gmt_modified is not null");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andGmtModifiedEqualTo(Date value) {
      this.addCriterion("gmt_modified =", value, "gmtModified");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andGmtModifiedNotEqualTo(Date value) {
      this.addCriterion("gmt_modified <>", value, "gmtModified");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andGmtModifiedGreaterThan(Date value) {
      this.addCriterion("gmt_modified >", value, "gmtModified");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andGmtModifiedGreaterThanOrEqualTo(Date value) {
      this.addCriterion("gmt_modified >=", value, "gmtModified");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andGmtModifiedLessThan(Date value) {
      this.addCriterion("gmt_modified <", value, "gmtModified");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andGmtModifiedLessThanOrEqualTo(Date value) {
      this.addCriterion("gmt_modified <=", value, "gmtModified");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andGmtModifiedIn(List<Date> values) {
      this.addCriterion("gmt_modified in", values, "gmtModified");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andGmtModifiedNotIn(List<Date> values) {
      this.addCriterion("gmt_modified not in", values, "gmtModified");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andGmtModifiedBetween(Date value1, Date value2) {
      this.addCriterion("gmt_modified between", value1, value2, "gmtModified");
      return (ReasonSessionDOExample.Criteria) this;
    }

    public ReasonSessionDOExample.Criteria andGmtModifiedNotBetween(Date value1, Date value2) {
      this.addCriterion("gmt_modified not between", value1, value2, "gmtModified");
      return (ReasonSessionDOExample.Criteria) this;
    }
  }
}
