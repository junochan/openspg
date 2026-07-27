package com.antgroup.openspgapp.core.reasoner.service.repository.impl;

import com.antgroup.openspgapp.core.reasoner.model.Session;
import com.antgroup.openspgapp.core.reasoner.service.repository.ReasonSessionRepository;
import com.antgroup.openspgapp.infra.dao.dataobject.ReasonSessionDO;
import com.antgroup.openspgapp.infra.dao.dataobject.ReasonSessionDOExample;
import com.antgroup.openspgapp.infra.dao.dataobject.ReasonSessionDOExample.Criteria;
import com.antgroup.openspgapp.infra.dao.dataobject.SessionStatistics;
import com.antgroup.openspgapp.infra.dao.mapper.ReasonSessionDOMapper;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import scala.Tuple2;

@Repository
public class ReasonSessionRepositoryImpl implements ReasonSessionRepository {
  @Autowired private ReasonSessionDOMapper reasonSessionDOMapper;

  @Override
  public int create(Session session) {
    ReasonSessionDO reasonSessionDO = convert(session);
    int cnt = this.reasonSessionDOMapper.insertSelective(reasonSessionDO);
    session.setId(reasonSessionDO.getId());
    return cnt;
  }

  @Override
  public Session query(Long id) {
    return this.convert(this.reasonSessionDOMapper.selectByPrimaryKey(id));
  }

  @Override
  public int update(Session session) {
    return this.reasonSessionDOMapper.updateByPrimaryKeySelective(convert(session));
  }

  @Override
  public int delete(Long id) {
    return this.reasonSessionDOMapper.deleteByPrimaryKey(id);
  }

  @Override
  public Tuple2<List<Session>, Long> querySessionList(Session session, int start, int limit) {
    PageHelper.offsetPage(start, limit);
    ReasonSessionDOExample example = new ReasonSessionDOExample();
    Criteria criteria = example.createCriteria();
    if (null != session.getId()) {
      criteria.andIdEqualTo(session.getId());
    }

    if (null != session.getProjectId()) {
      criteria.andProjectIdEqualTo(session.getProjectId());
    }

    if (StringUtils.isNotBlank(session.getUserNo())) {
      criteria.andUserNoEqualTo(session.getUserNo());
    }

    if (null != session.getType()) {
      criteria.andTypeEqualTo(session.getType());
    }

    example.setOrderByClause("id DESC");
    List<ReasonSessionDO> sessionDOList =
        this.reasonSessionDOMapper.selectByExampleWithBLOBs(example);
    Page<ReasonSessionDO> listWithPage = (Page<ReasonSessionDO>) sessionDOList;
    List<Session> sessionList =
        listWithPage.stream().map(this::convert).collect(Collectors.toList());
    return new Tuple2(sessionList, listWithPage.getTotal());
  }

  private static ReasonSessionDO convert(Session session) {
    ReasonSessionDO reasonSessionDO = new ReasonSessionDO();
    reasonSessionDO.setId(session.getId());
    reasonSessionDO.setProjectId(session.getProjectId());
    reasonSessionDO.setUserNo(session.getUserNo());
    reasonSessionDO.setName(session.getName());
    reasonSessionDO.setDescription(session.getDescription());
    reasonSessionDO.setType(session.getType());
    return reasonSessionDO;
  }

  private Session convert(ReasonSessionDO sessionDO) {
    if (null == sessionDO) {
      return null;
    } else {
      Session session =
          new Session(
              sessionDO.getId(),
              sessionDO.getProjectId(),
              sessionDO.getUserNo(),
              sessionDO.getName(),
              sessionDO.getDescription());
      session.setType(sessionDO.getType());
      return session;
    }
  }

  @Override
  public Long queryPageCount(Long appId, String userNo, String type, String keyword) {
    return this.reasonSessionDOMapper.queryPageCount(appId, userNo, type, keyword);
  }

  @Override
  public List<Session> queryPage(
      Long appId, String userNo, String type, String keyword, Long pageNo, Long pagSize) {
    long start = (pageNo - 1L) * pagSize;
    List<ReasonSessionDO> reasonSessionDOS =
        this.reasonSessionDOMapper.queryPage(appId, userNo, type, keyword, start, pagSize);
    return CollectionUtils.isEmpty(reasonSessionDOS)
        ? Collections.emptyList()
        : reasonSessionDOS.stream().map(this::convert).collect(Collectors.toList());
  }

  @Override
  public List<SessionStatistics> countUserUses(List<Long> appIdList, Date date) {
    return !CollectionUtils.isEmpty(appIdList) && date != null
        ? this.reasonSessionDOMapper.countUserUses(appIdList, date)
        : Collections.emptyList();
  }

  @Override
  public Long countAllUserUses(Date date) {
    return this.reasonSessionDOMapper.countAllUserUses(date);
  }
}
