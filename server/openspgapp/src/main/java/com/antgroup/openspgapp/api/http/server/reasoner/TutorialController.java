package com.antgroup.openspgapp.api.http.server.reasoner;

import com.antgroup.openspg.server.api.http.server.HttpBizCallback;
import com.antgroup.openspg.server.api.http.server.HttpBizTemplate;
import com.antgroup.openspg.server.api.http.server.HttpResult;
import com.antgroup.openspg.server.biz.common.util.AssertUtils;
import com.antgroup.openspgapp.biz.reasoner.TutorialManager;
import com.antgroup.openspgapp.core.reasoner.model.Tutorial;
import com.antgroup.openspgapp.server.api.facade.dto.reasoner.tutorial.QueryTutorialRequest;
import com.antgroup.openspgapp.server.api.facade.dto.reasoner.tutorial.TutorialRequest;
import com.antgroup.openspgapp.server.api.facade.dto.reasoner.tutorial.TutorialResponse;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping({"/public/v1/reasoner/tutorial"})
public class TutorialController {
  @Autowired private TutorialManager tutorialManager;

  @RequestMapping(
      value = {"/list"},
      method = {RequestMethod.GET})
  @ResponseBody
  public HttpResult<List<TutorialResponse>> list(QueryTutorialRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<List<TutorialResponse>>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("request", request);
            AssertUtils.assertParamObjectIsNotNull("projectId", request.getProjectId());
          }

          public List<TutorialResponse> action() {
            List<Tutorial> tutorialList =
                TutorialController.this.tutorialManager.queryTutorials(
                    request.getProjectId(), request.getKeyword());
            return tutorialList.stream().map(Utils::convert).collect(Collectors.toList());
          }
        });
  }

  @RequestMapping(
      value = {"/create"},
      method = {RequestMethod.POST})
  @ResponseBody
  public HttpResult<TutorialResponse> create(@RequestBody TutorialRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<TutorialResponse>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("request", request);
            AssertUtils.assertParamObjectIsNotNull("projectId", request.getProjectId());
          }

          public TutorialResponse action() {
            TutorialController.this.tutorialManager.create(Utils.convert(request));
            return null;
          }
        });
  }

  @RequestMapping(
      value = {"/update"},
      method = {RequestMethod.POST})
  @ResponseBody
  public HttpResult<TutorialResponse> update(@RequestBody TutorialRequest request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<TutorialResponse>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("request", request);
            AssertUtils.assertParamObjectIsNotNull("projectId", request.getId());
          }

          public TutorialResponse action() {
            TutorialController.this.tutorialManager.update(Utils.convert(request));
            return null;
          }
        });
  }
}
