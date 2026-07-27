package com.antgroup.openspgapp.biz.schema;

import com.antgroup.openspg.server.common.model.data.EntitySampleData;
import java.util.List;

public interface DataManager {
  List<EntitySampleData> getTypeSampleData(Long projectId, String name, Integer limit);
}
