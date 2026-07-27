package com.antgroup.openspgapp.infra.dao.dataobject;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ReasonTaskDOExample {
  protected String orderByClause;
  protected boolean distinct;
  protected List<ReasonTaskDOExample.Criteria> oredCriteria = new ArrayList<>();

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

  public List<ReasonTaskDOExample.Criteria> getOredCriteria() {
    return this.oredCriteria;
  }

  public void or(ReasonTaskDOExample.Criteria criteria) {
    this.oredCriteria.add(criteria);
  }

  public ReasonTaskDOExample.Criteria or() {
    ReasonTaskDOExample.Criteria criteria = this.createCriteriaInternal();
    this.oredCriteria.add(criteria);
    return criteria;
  }

  public ReasonTaskDOExample.Criteria createCriteria() {
    ReasonTaskDOExample.Criteria criteria = this.createCriteriaInternal();
    if (this.oredCriteria.size() == 0) {
      this.oredCriteria.add(criteria);
    }

    return criteria;
  }

  protected ReasonTaskDOExample.Criteria createCriteriaInternal() {
    return new ReasonTaskDOExample.Criteria();
  }

  public void clear() {
    this.oredCriteria.clear();
    this.orderByClause = null;
    this.distinct = false;
  }

  public static class Criteria extends ReasonTaskDOExample.GeneratedCriteria {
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
    protected List<ReasonTaskDOExample.Criterion> criteria = new ArrayList<>();

    public boolean isValid() {
      return this.criteria.size() > 0;
    }

    public List<ReasonTaskDOExample.Criterion> getAllCriteria() {
      return this.criteria;
    }

    public List<ReasonTaskDOExample.Criterion> getCriteria() {
      return this.criteria;
    }

    protected void addCriterion(String condition) {
      if (condition == null) {
        throw new RuntimeException("Value for condition cannot be null");
      } else {
        this.criteria.add(new ReasonTaskDOExample.Criterion(condition));
      }
    }

    protected void addCriterion(String condition, Object value, String property) {
      if (value == null) {
        throw new RuntimeException("Value for " + property + " cannot be null");
      } else {
        this.criteria.add(new ReasonTaskDOExample.Criterion(condition, value));
      }
    }

    protected void addCriterion(String condition, Object value1, Object value2, String property) {
      if (value1 != null && value2 != null) {
        this.criteria.add(new ReasonTaskDOExample.Criterion(condition, value1, value2));
      } else {
        throw new RuntimeException("Between values for " + property + " cannot be null");
      }
    }

    public ReasonTaskDOExample.Criteria andIdIsNull() {
      this.addCriterion("id is null");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andIdIsNotNull() {
      this.addCriterion("id is not null");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andIdEqualTo(Long value) {
      this.addCriterion("id =", value, "id");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andIdNotEqualTo(Long value) {
      this.addCriterion("id <>", value, "id");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andIdGreaterThan(Long value) {
      this.addCriterion("id >", value, "id");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andIdGreaterThanOrEqualTo(Long value) {
      this.addCriterion("id >=", value, "id");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andIdLessThan(Long value) {
      this.addCriterion("id <", value, "id");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andIdLessThanOrEqualTo(Long value) {
      this.addCriterion("id <=", value, "id");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andIdIn(List<Long> values) {
      this.addCriterion("id in", values, "id");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andIdNotIn(List<Long> values) {
      this.addCriterion("id not in", values, "id");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andIdBetween(Long value1, Long value2) {
      this.addCriterion("id between", value1, value2, "id");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andIdNotBetween(Long value1, Long value2) {
      this.addCriterion("id not between", value1, value2, "id");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andProjectIdIsNull() {
      this.addCriterion("project_id is null");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andProjectIdIsNotNull() {
      this.addCriterion("project_id is not null");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andProjectIdEqualTo(Long value) {
      this.addCriterion("project_id =", value, "projectId");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andProjectIdNotEqualTo(Long value) {
      this.addCriterion("project_id <>", value, "projectId");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andProjectIdGreaterThan(Long value) {
      this.addCriterion("project_id >", value, "projectId");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andProjectIdGreaterThanOrEqualTo(Long value) {
      this.addCriterion("project_id >=", value, "projectId");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andProjectIdLessThan(Long value) {
      this.addCriterion("project_id <", value, "projectId");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andProjectIdLessThanOrEqualTo(Long value) {
      this.addCriterion("project_id <=", value, "projectId");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andProjectIdIn(List<Long> values) {
      this.addCriterion("project_id in", values, "projectId");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andProjectIdNotIn(List<Long> values) {
      this.addCriterion("project_id not in", values, "projectId");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andProjectIdBetween(Long value1, Long value2) {
      this.addCriterion("project_id between", value1, value2, "projectId");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andProjectIdNotBetween(Long value1, Long value2) {
      this.addCriterion("project_id not between", value1, value2, "projectId");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andUserNoEqualTo(String value) {
      this.addCriterion("user_no =", value, "userNo");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andSessionIdIsNull() {
      this.addCriterion("session_id is null");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andSessionIdIsNotNull() {
      this.addCriterion("session_id is not null");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andSessionIdEqualTo(Long value) {
      this.addCriterion("session_id =", value, "sessionId");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andSessionIdNotEqualTo(Long value) {
      this.addCriterion("session_id <>", value, "sessionId");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andSessionIdGreaterThan(Long value) {
      this.addCriterion("session_id >", value, "sessionId");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andSessionIdGreaterThanOrEqualTo(Long value) {
      this.addCriterion("session_id >=", value, "sessionId");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andSessionIdLessThan(Long value) {
      this.addCriterion("session_id <", value, "sessionId");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andSessionIdLessThanOrEqualTo(Long value) {
      this.addCriterion("session_id <=", value, "sessionId");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andSessionIdIn(List<Long> values) {
      this.addCriterion("session_id in", values, "sessionId");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andSessionIdNotIn(List<Long> values) {
      this.addCriterion("session_id not in", values, "sessionId");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andSessionIdBetween(Long value1, Long value2) {
      this.addCriterion("session_id between", value1, value2, "sessionId");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andSessionIdNotBetween(Long value1, Long value2) {
      this.addCriterion("session_id not between", value1, value2, "sessionId");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andGmtCreateIsNull() {
      this.addCriterion("gmt_create is null");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andGmtCreateIsNotNull() {
      this.addCriterion("gmt_create is not null");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andGmtCreateEqualTo(Date value) {
      this.addCriterion("gmt_create =", value, "gmtCreate");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andGmtCreateNotEqualTo(Date value) {
      this.addCriterion("gmt_create <>", value, "gmtCreate");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andGmtCreateGreaterThan(Date value) {
      this.addCriterion("gmt_create >", value, "gmtCreate");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andGmtCreateGreaterThanOrEqualTo(Date value) {
      this.addCriterion("gmt_create >=", value, "gmtCreate");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andGmtCreateLessThan(Date value) {
      this.addCriterion("gmt_create <", value, "gmtCreate");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andGmtCreateLessThanOrEqualTo(Date value) {
      this.addCriterion("gmt_create <=", value, "gmtCreate");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andGmtCreateIn(List<Date> values) {
      this.addCriterion("gmt_create in", values, "gmtCreate");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andGmtCreateNotIn(List<Date> values) {
      this.addCriterion("gmt_create not in", values, "gmtCreate");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andGmtCreateBetween(Date value1, Date value2) {
      this.addCriterion("gmt_create between", value1, value2, "gmtCreate");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andGmtCreateNotBetween(Date value1, Date value2) {
      this.addCriterion("gmt_create not between", value1, value2, "gmtCreate");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andGmtModifiedIsNull() {
      this.addCriterion("gmt_modified is null");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andGmtModifiedIsNotNull() {
      this.addCriterion("gmt_modified is not null");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andGmtModifiedEqualTo(Date value) {
      this.addCriterion("gmt_modified =", value, "gmtModified");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andGmtModifiedNotEqualTo(Date value) {
      this.addCriterion("gmt_modified <>", value, "gmtModified");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andGmtModifiedGreaterThan(Date value) {
      this.addCriterion("gmt_modified >", value, "gmtModified");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andGmtModifiedGreaterThanOrEqualTo(Date value) {
      this.addCriterion("gmt_modified >=", value, "gmtModified");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andGmtModifiedLessThan(Date value) {
      this.addCriterion("gmt_modified <", value, "gmtModified");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andGmtModifiedLessThanOrEqualTo(Date value) {
      this.addCriterion("gmt_modified <=", value, "gmtModified");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andGmtModifiedIn(List<Date> values) {
      this.addCriterion("gmt_modified in", values, "gmtModified");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andGmtModifiedNotIn(List<Date> values) {
      this.addCriterion("gmt_modified not in", values, "gmtModified");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andGmtModifiedBetween(Date value1, Date value2) {
      this.addCriterion("gmt_modified between", value1, value2, "gmtModified");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andGmtModifiedNotBetween(Date value1, Date value2) {
      this.addCriterion("gmt_modified not between", value1, value2, "gmtModified");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andMarkIsNull() {
      this.addCriterion("mark is null");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andMarkIsNotNull() {
      this.addCriterion("mark is not null");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andMarkEqualTo(String value) {
      this.addCriterion("mark =", value, "mark");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andMarkNotEqualTo(String value) {
      this.addCriterion("mark <>", value, "mark");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andMarkGreaterThan(String value) {
      this.addCriterion("mark >", value, "mark");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andMarkGreaterThanOrEqualTo(String value) {
      this.addCriterion("mark >=", value, "mark");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andMarkLessThan(String value) {
      this.addCriterion("mark <", value, "mark");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andMarkLessThanOrEqualTo(String value) {
      this.addCriterion("mark <=", value, "mark");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andMarkLike(String value) {
      this.addCriterion("mark like", value, "mark");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andMarkNotLike(String value) {
      this.addCriterion("mark not like", value, "mark");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andMarkIn(List<String> values) {
      this.addCriterion("mark in", values, "mark");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andMarkNotIn(List<String> values) {
      this.addCriterion("mark not in", values, "mark");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andMarkBetween(String value1, String value2) {
      this.addCriterion("mark between", value1, value2, "mark");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andMarkNotBetween(String value1, String value2) {
      this.addCriterion("mark not between", value1, value2, "mark");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andStatusIsNull() {
      this.addCriterion("status is null");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andStatusIsNotNull() {
      this.addCriterion("status is not null");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andStatusEqualTo(String value) {
      this.addCriterion("status =", value, "status");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andStatusNotEqualTo(String value) {
      this.addCriterion("status <>", value, "status");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andStatusGreaterThan(String value) {
      this.addCriterion("status >", value, "status");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andStatusGreaterThanOrEqualTo(String value) {
      this.addCriterion("status >=", value, "status");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andStatusLessThan(String value) {
      this.addCriterion("status <", value, "status");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andStatusLessThanOrEqualTo(String value) {
      this.addCriterion("status <=", value, "status");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andStatusLike(String value) {
      this.addCriterion("status like", value, "status");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andStatusNotLike(String value) {
      this.addCriterion("status not like", value, "status");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andStatusIn(List<String> values) {
      this.addCriterion("status in", values, "status");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andStatusNotIn(List<String> values) {
      this.addCriterion("status not in", values, "status");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andStatusBetween(String value1, String value2) {
      this.addCriterion("status between", value1, value2, "status");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andStatusNotBetween(String value1, String value2) {
      this.addCriterion("status not between", value1, value2, "status");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andDslLike(String value) {
      this.addCriterion("dsl like", "%" + value + "%", "dsl");
      return (ReasonTaskDOExample.Criteria) this;
    }

    public ReasonTaskDOExample.Criteria andNlLike(String value) {
      this.addCriterion("nl like", "%" + value + "%", "nl");
      return (ReasonTaskDOExample.Criteria) this;
    }
  }
}
