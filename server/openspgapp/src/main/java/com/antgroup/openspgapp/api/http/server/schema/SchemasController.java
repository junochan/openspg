package com.antgroup.openspgapp.api.http.server.schema;

import com.alibaba.fastjson.JSONObject;
import com.antgroup.openspg.server.api.http.server.HttpBizCallback;
import com.antgroup.openspg.server.api.http.server.HttpBizTemplate;
import com.antgroup.openspg.server.api.http.server.HttpResult;
import com.antgroup.openspg.server.biz.common.util.AssertUtils;
import com.antgroup.openspgapp.api.http.server.BaseController;
import com.antgroup.openspgapp.biz.schema.AppSchemaManager;
import com.antgroup.openspgapp.biz.schema.dto.EntityTypeDTO;
import com.antgroup.openspgapp.biz.schema.dto.ProjectSchemaDTO;
import com.antgroup.openspgapp.biz.schema.dto.RelationTypeDTO;
import com.antgroup.openspgapp.biz.schema.dto.SchemaTreeDTO;
import com.antgroup.openspgapp.server.api.facade.dto.schema.SchemaSaveRequest;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/v1/schemas"})
public class SchemasController extends BaseController {
  @Autowired private AppSchemaManager appSchemaManager;

  @GetMapping({"/tree/{projectId}"})
  public HttpResult<SchemaTreeDTO> getSchemaTreeWithProject(@PathVariable Long projectId) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<SchemaTreeDTO>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("projectId", projectId);
          }

          public SchemaTreeDTO action() {
            return SchemasController.this.appSchemaManager.getProjectEntityType(projectId);
          }
        });
  }

  @GetMapping({"/graph/{projectId}"})
  public HttpResult<ProjectSchemaDTO> getSchemaAndRelation(@PathVariable Long projectId) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<ProjectSchemaDTO>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("projectId", projectId);
          }

          public ProjectSchemaDTO action() {
            return SchemasController.this.appSchemaManager.getProjectSchemaDetail(projectId);
          }
        });
  }

  @GetMapping({"/entity/{id}"})
  public HttpResult<EntityTypeDTO> getSchemaEntityProperties(@PathVariable Long id) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<EntityTypeDTO>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("id", id);
          }

          public EntityTypeDTO action() {
            return SchemasController.this.appSchemaManager.getEntityTypeById(id);
          }
        });
  }

  @GetMapping({"/relation/{id}"})
  public HttpResult<RelationTypeDTO> getSchemaRelationProperties(@PathVariable Long id) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<RelationTypeDTO>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("id", id);
          }

          public RelationTypeDTO action() {
            return SchemasController.this.appSchemaManager.getRelationTypeById(id);
          }
        });
  }

  @ResponseBody
  @PostMapping
  public HttpResult<Map<String, Object>> saveSchema(@RequestBody SchemaSaveRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Map<String, Object>>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("request", request);
            AssertUtils.assertParamStringIsNotBlank("data", request.getData());
          }

          public Map<String, Object> action() {
            return SchemasController.this.appSchemaManager.saveSchema(request.getData());
          }
        });
  }

  @GetMapping({"/getSchemaScript"})
  public HttpResult<String> getSchemaScript(Long projectId) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<String>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("projectId", projectId);
          }

          public String action() {
            return SchemasController.this.appSchemaManager.getSchemaScript(projectId);
          }
        });
  }

  @GetMapping({"/getSchemaNameMap"})
  public HttpResult<Map<String, String>> getSchemaNameMap(Long projectId) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Map<String, String>>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("projectId", projectId);
          }

          public Map<String, String> action() {
            return SchemasController.this.appSchemaManager.getSchemaPropertyNameMap(projectId);
          }
        });
  }

  @GetMapping({"/getProjectDetailSchemaInfo"})
  public HttpResult<ProjectSchemaDTO> getProjectDetailSchemaInfo(Long projectId) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<ProjectSchemaDTO>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("projectId", projectId);
          }

          public ProjectSchemaDTO action() {
            return SchemasController.this.appSchemaManager.getProjectSchemaDetail(projectId);
          }
        });
  }

  @GetMapping({"/getDynamicConfig"})
  public HttpResult<Map<String, JSONObject>> getDynamicConfig(
      String type, @RequestParam List<Long> ids) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Map<String, JSONObject>>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("type", type);
            AssertUtils.assertParamCollectionIsNotEmpty("ids", ids);
          }

          public Map<String, JSONObject> action() {
            return SchemasController.this.appSchemaManager.getDynamicConfig(type, ids);
          }
        });
  }
}
