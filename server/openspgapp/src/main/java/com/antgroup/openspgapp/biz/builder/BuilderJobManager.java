package com.antgroup.openspgapp.biz.builder;

import com.antgroup.openspg.server.api.facade.Paged;
import com.antgroup.openspg.server.common.model.bulider.BuilderJob;

public interface BuilderJobManager {
  BuilderJob queryById(Long id);

  Paged<BuilderJob> query(
      Long projectId, String createUser, String keyword, Integer start, Integer limit);

  BuilderJob submit(BuilderJob job);

  Long update(BuilderJob task);

  int delete(Long id);
}
