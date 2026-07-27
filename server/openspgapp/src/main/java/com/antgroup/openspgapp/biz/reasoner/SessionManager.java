package com.antgroup.openspgapp.biz.reasoner;

import com.antgroup.openspgapp.core.reasoner.model.Session;
import java.util.List;

public interface SessionManager {
  Session createSession(Session session);

  Integer updateSession(Session session);

  Integer deleteSession(Session session);

  List<Session> queryRecentSession(Long projectId, String userNo, String type, Integer limit);

  Session query(Long id);

  Long queryPageCount(Long appId, String userNo, String type, String keyword);

  List<Session> queryPage(
      Long appId, String userNo, String type, String keyword, Long pageNo, Long pagSize);
}
