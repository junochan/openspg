package com.antgroup.openspgapp.core.reasoner.service.impl;

import com.antgroup.openspgapp.core.reasoner.model.Session;
import com.antgroup.openspgapp.core.reasoner.service.SessionService;
import com.antgroup.openspgapp.core.reasoner.service.repository.ReasonSessionRepository;
import com.antgroup.openspgapp.core.reasoner.service.repository.ReasonTaskRepository;
import com.antgroup.openspgapp.infra.dao.dataobject.SessionStatistics;
import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import scala.Tuple2;

@Service
public class SessionServiceImpl implements SessionService {
  @Autowired private ReasonSessionRepository reasonSessionRepository;
  @Autowired private ReasonTaskRepository reasonTaskRepository;

  @Override
  public Session create(Session session) {
    int cnt = this.reasonSessionRepository.create(session);
    if (cnt <= 0) {
      throw new RuntimeException("create session error");
    } else {
      return session;
    }
  }

  @Override
  public Session query(Long id) {
    return this.reasonSessionRepository.query(id);
  }

  @Override
  public Integer update(Session session) {
    return this.reasonSessionRepository.update(session);
  }

  @Override
  public Integer delete(Session session) {
    this.reasonTaskRepository.deleteTaskInSession(session.getId());
    return this.reasonSessionRepository.delete(session.getId());
  }

  @Override
  public Tuple2<List<Session>, Long> getSessionList(
      Long projectId, String userNo, String type, Integer start, Integer limit) {
    Session session = new Session(null, projectId, userNo, null, null);
    session.setType(type);
    return this.reasonSessionRepository.querySessionList(session, start, limit);
  }

  @Override
  public Long queryPageCount(Long appId, String userNo, String type, String keyword) {
    return this.reasonSessionRepository.queryPageCount(appId, userNo, type, keyword);
  }

  @Override
  public List<Session> queryPage(
      Long appId, String userNo, String type, String keyword, Long pageNo, Long pagSize) {
    return this.reasonSessionRepository.queryPage(appId, userNo, type, keyword, pageNo, pagSize);
  }

  @Override
  public List<SessionStatistics> countUserUses(List<Long> appIdList, Date date) {
    return this.reasonSessionRepository.countUserUses(appIdList, date);
  }

  @Override
  public Long countAllUserUses(Date date) {
    return this.reasonSessionRepository.countAllUserUses(date);
  }
}
