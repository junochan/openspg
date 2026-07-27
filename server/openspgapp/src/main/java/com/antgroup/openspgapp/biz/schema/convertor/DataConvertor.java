package com.antgroup.openspgapp.biz.schema.convertor;

import com.antgroup.openspg.server.api.facade.dto.service.response.SPGTypeInstance;
import com.antgroup.openspg.server.common.model.data.EntitySampleData;

public class DataConvertor {
  public static EntitySampleData toEntitySampleData(SPGTypeInstance spgTypeInstance) {
    if (null == spgTypeInstance) {
      return null;
    } else {
      EntitySampleData entitySampleData = new EntitySampleData();
      entitySampleData.setId(spgTypeInstance.getId());
      entitySampleData.setLabel(spgTypeInstance.getSpgType());
      entitySampleData.setProperties(spgTypeInstance.getProperties());
      return entitySampleData;
    }
  }
}
