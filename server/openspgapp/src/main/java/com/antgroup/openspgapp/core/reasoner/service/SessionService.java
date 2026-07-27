package com.antgroup.openspgapp.core.reasoner.service;

import com.antgroup.openspgapp.core.reasoner.model.Session;
import com.antgroup.openspgapp.infra.dao.dataobject.SessionStatistics;
import java.util.Date;
import java.util.List;
import scala.Tuple2;

public interface SessionService {
  Session create(Session session);

  Session query(Long id);

  Integer update(Session session);

  Integer delete(Session session);

  Tuple2<List<Session>, Long> getSessionList(
      Long projectId, String userNo, String type, Integer start, Integer limit);

  Long queryPageCount(Long appId, String userNo, String type, String keyword);

  List<Session> queryPage(
      Long appId, String userNo, String type, String keyword, Long pageNo, Long pagSize);

  List<SessionStatistics> countUserUses(List<Long> appIdList, Date date);

  Long countAllUserUses(Date date);
}
