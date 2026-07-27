package com.antgroup.openspgapp.biz.schema.impl;

import com.antgroup.openspg.server.api.facade.dto.service.request.SPGTypeSamplingRequest;
import com.antgroup.openspg.server.api.facade.dto.service.response.SPGTypeInstance;
import com.antgroup.openspg.server.biz.service.SamplingManager;
import com.antgroup.openspg.server.common.model.data.EntitySampleData;
import com.antgroup.openspgapp.biz.schema.DataManager;
import com.antgroup.openspgapp.biz.schema.convertor.DataConvertor;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class DataManagerImpl implements DataManager {
  @Autowired private SamplingManager samplingManager;

  @Override
  public List<EntitySampleData> getTypeSampleData(Long projectId, String name, Integer limit) {
    if (limit <= 0) {
      limit = 10;
    }

    SPGTypeSamplingRequest spgTypeSamplingRequest = new SPGTypeSamplingRequest();
    spgTypeSamplingRequest.setSpgType(name);
    spgTypeSamplingRequest.setLimit(limit);
    spgTypeSamplingRequest.setProjectId(projectId);
    List<SPGTypeInstance> spgTypeInstances =
        this.samplingManager.spgTypeSampling(spgTypeSamplingRequest);
    return CollectionUtils.isEmpty(spgTypeInstances)
        ? Collections.emptyList()
        : spgTypeInstances.stream()
            .filter(instance -> !"_root".equals(instance.getId()))
            .map(DataConvertor::toEntitySampleData)
            .collect(Collectors.toList());
  }
}
