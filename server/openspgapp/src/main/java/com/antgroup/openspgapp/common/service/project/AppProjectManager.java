package com.antgroup.openspgapp.common.service.project;

import com.alibaba.fastjson.JSONObject;
import com.antgroup.openspg.server.common.model.project.Project;
import com.antgroup.openspgapp.common.model.project.dto.ProjectDTO;
import com.antgroup.openspgapp.server.api.facade.dto.Page;
import java.util.List;

public interface AppProjectManager {
  Page<List<ProjectDTO>> getProjectList(
      String keyword,
      List<Long> projectIdList,
      boolean isOwner,
      String visibility,
      Long pageNo,
      Long pageSize);

  boolean deleteProject(Long projectId);

  JSONObject getProjectEmbedding(Long projectId);

  JSONObject getAppChatConfigAndCheck(Long appId);

  void checkAppConfig(Long appId);

  Project queryById(Long projectId);
}
