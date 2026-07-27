package com.antgroup.openspgapp.api.http.server.concept;

import com.antgroup.openspg.server.api.http.server.HttpBizCallback;
import com.antgroup.openspg.server.api.http.server.HttpBizTemplate;
import com.antgroup.openspg.server.api.http.server.HttpResult;
import com.antgroup.openspg.server.biz.common.util.AssertUtils;
import com.antgroup.openspgapp.biz.schema.AkgConceptManager;
import com.antgroup.openspgapp.biz.schema.dto.ConceptNodeDTO;
import com.antgroup.openspgapp.biz.schema.dto.ConceptTreeDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/concept/api/"})
public class AkgConceptController {
  @Autowired private AkgConceptManager akgConceptManager;

  @GetMapping({"/getConceptTree.json"})
  public HttpResult<ConceptTreeDTO> getConceptTree(Long projectId) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<ConceptTreeDTO>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("projectId", projectId);
          }

          public ConceptTreeDTO action() {
            return AkgConceptController.this.akgConceptManager.getConceptTree(projectId);
          }
        });
  }

  @GetMapping({"/getConceptDetail.json"})
  public HttpResult<ConceptNodeDTO> getConceptDetail(
      Long projectId, String primaryKey, String metaType) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<ConceptNodeDTO>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("projectId", projectId);
            AssertUtils.assertParamObjectIsNotNull("primaryKey", primaryKey);
            AssertUtils.assertParamObjectIsNotNull("metaType", metaType);
          }

          public ConceptNodeDTO action() {
            return AkgConceptController.this.akgConceptManager.getConceptDetail(
                projectId, primaryKey, metaType);
          }
        });
  }

  @GetMapping({"/expandConcept.json"})
  public HttpResult<ConceptTreeDTO> expandConcept(
      Long projectId, String primaryKey, String metaType) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<ConceptTreeDTO>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("projectId", projectId);
            AssertUtils.assertParamObjectIsNotNull("primaryKey", primaryKey);
            AssertUtils.assertParamObjectIsNotNull("metaType", metaType);
          }

          public ConceptTreeDTO action() {
            return AkgConceptController.this.akgConceptManager.expandConcept(
                projectId, primaryKey, metaType);
          }
        });
  }
}
