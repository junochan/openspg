package com.antgroup.openspgapp.biz.reasoner.impl;

import com.antgroup.openspgapp.biz.reasoner.SessionManager;
import com.antgroup.openspgapp.core.reasoner.model.Session;
import com.antgroup.openspgapp.core.reasoner.service.SessionService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SessionManagerImpl implements SessionManager {
  @Autowired private SessionService sessionService;

  @Override
  public Session createSession(Session session) {
    return this.sessionService.create(session);
  }

  @Override
  public Integer updateSession(Session session) {
    return this.sessionService.update(session);
  }

  @Override
  public Integer deleteSession(Session session) {
    return this.sessionService.delete(session);
  }

  @Override
  public List<Session> queryRecentSession(
      Long projectId, String userNo, String type, Integer limit) {
    return (List<Session>)
        this.sessionService.getSessionList(projectId, userNo, type, 0, limit)._1();
  }

  @Override
  public Session query(Long id) {
    return this.sessionService.query(id);
  }

  @Override
  public Long queryPageCount(Long appId, String userNo, String type, String keyword) {
    return this.sessionService.queryPageCount(appId, userNo, type, keyword);
  }

  @Override
  public List<Session> queryPage(
      Long appId, String userNo, String type, String keyword, Long pageNo, Long pagSize) {
    return this.sessionService.queryPage(appId, userNo, type, keyword, pageNo, pagSize);
  }
}
