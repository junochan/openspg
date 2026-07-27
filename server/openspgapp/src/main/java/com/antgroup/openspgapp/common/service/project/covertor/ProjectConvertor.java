package com.antgroup.openspgapp.common.service.project.covertor;

import com.alibaba.fastjson.JSON;
import com.antgroup.openspg.server.common.model.project.Project;
import com.antgroup.openspgapp.common.model.project.dto.ProjectDTO;
import org.apache.commons.lang3.StringUtils;

public class ProjectConvertor {
  public static ProjectDTO toProjectDTO(Project project) {
    if (project == null) {
      return null;
    } else {
      ProjectDTO projectDTO = new ProjectDTO();
      projectDTO.setId(project.getId());
      projectDTO.setName(project.getName());
      projectDTO.setDescription(project.getDescription());
      projectDTO.setNamespace(project.getNamespace());
      projectDTO.setTenantId(project.getTenantId());
      if (StringUtils.isNotBlank(project.getConfig())) {
        projectDTO.setConfig(JSON.parseObject(project.getConfig()));
      }

      projectDTO.setVisibility(project.getVisibility());
      projectDTO.setTag(project.getTag());
      return projectDTO;
    }
  }
}
