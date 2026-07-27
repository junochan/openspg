package com.antgroup.openspgapp.biz.schema;

import com.antgroup.openspgapp.biz.schema.dto.ConceptNodeDTO;
import com.antgroup.openspgapp.biz.schema.dto.ConceptTreeDTO;

public interface AkgConceptManager {
  ConceptTreeDTO getConceptTree(Long projectId);

  ConceptNodeDTO getConceptDetail(Long projectId, String primaryKey, String metaType);

  ConceptTreeDTO expandConcept(Long projectId, String primaryKey, String metaType);
}
