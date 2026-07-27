package com.antgroup.openspgapp.server.api.facade.dto;

public class Page<T> {
  Long total;
  Long pageSize = 10L;
  Long pageNo = 1L;
  T data;

  public Page() {}

  public Page(Long pageSize, Long pageNo) {
    this.pageSize = pageSize;
    this.pageNo = pageNo;
  }

  public Long getTotal() {
    return this.total;
  }

  public Long getPageSize() {
    return this.pageSize;
  }

  public Long getPageNo() {
    return this.pageNo;
  }

  public T getData() {
    return this.data;
  }

  public void setTotal(final Long total) {
    this.total = total;
  }

  public void setPageSize(final Long pageSize) {
    this.pageSize = pageSize;
  }

  public void setPageNo(final Long pageNo) {
    this.pageNo = pageNo;
  }

  public void setData(final T data) {
    this.data = data;
  }
}
