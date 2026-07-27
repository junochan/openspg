package com.antgroup.openspgapp.core.reasoner.service.repository;

import com.antgroup.openspgapp.core.reasoner.model.Session;
import com.antgroup.openspgapp.infra.dao.dataobject.SessionStatistics;
import java.util.Date;
import java.util.List;
import scala.Tuple2;

public interface ReasonSessionRepository {
  int create(Session session);

  Session query(Long id);

  int update(Session session);

  int delete(Long id);

  Tuple2<List<Session>, Long> querySessionList(Session session, int start, int limit);

  Long queryPageCount(Long appId, String userNo, String type, String keyword);

  List<Session> queryPage(
      Long appId, String userNo, String type, String keyword, Long pageNo, Long pagSize);

  List<SessionStatistics> countUserUses(List<Long> appIdList, Date date);

  Long countAllUserUses(Date date);
}
