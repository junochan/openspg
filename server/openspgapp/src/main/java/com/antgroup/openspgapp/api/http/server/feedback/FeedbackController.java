package com.antgroup.openspgapp.api.http.server.feedback;

import com.antgroup.openspg.common.util.StringUtils;
import com.antgroup.openspg.common.util.enums.FeedbackTypeEnum;
import com.antgroup.openspg.common.util.enums.ReactionTypeEnum;
import com.antgroup.openspg.common.util.exception.SpgException;
import com.antgroup.openspg.common.util.exception.message.SpgMessageEnum;
import com.antgroup.openspg.reasoner.udf.utils.DateUtils;
import com.antgroup.openspg.server.api.http.server.HttpBizCallback;
import com.antgroup.openspg.server.api.http.server.HttpBizTemplate;
import com.antgroup.openspg.server.api.http.server.HttpResult;
import com.antgroup.openspg.server.biz.common.util.AssertUtils;
import com.antgroup.openspg.server.common.model.account.Account;
import com.antgroup.openspg.server.common.model.feedback.Feedback;
import com.antgroup.openspgapp.api.http.server.BaseController;
import com.antgroup.openspgapp.biz.reasoner.FeedbackManager;
import java.util.Date;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"v1/feedback"})
public class FeedbackController extends BaseController {
  @Autowired private FeedbackManager feedbackManager;

  @PostMapping
  @ResponseBody
  public HttpResult<Boolean> addFeedback(@RequestBody Feedback request) {
    return HttpBizTemplate.execute2(
        new HttpBizCallback<Boolean>() {
          public void check() {
            AssertUtils.assertParamObjectIsNotNull("request", request);
            AssertUtils.assertParamStringIsNotBlank("modelType", request.getModuleType());
            FeedbackTypeEnum.getReactionTypeEnum(request.getModuleType());
            AssertUtils.assertParamStringIsNotBlank("reactionType", request.getReactionType());
            ReactionTypeEnum.getReactionTypeEnum(request.getReactionType());
            AssertUtils.assertParamStringIsNotBlank("oneCategory", request.getOneCategory());
            if (StringUtils.equals(request.getModuleType(), FeedbackTypeEnum.QA.name())) {
              AssertUtils.assertParamStringIsNotBlank("twoCategory", request.getTwoCategory());
              AssertUtils.assertParamStringIsNotBlank("threeCategory", request.getThreeCategory());
              AssertUtils.assertParamStringIsNotBlank("fourCategory", request.getFourCategory());
              AssertUtils.assertParamStringIsNotBlank("fiveCategory", request.getFiveCategory());
              Feedback feedback =
                  FeedbackController.this.feedbackManager.getByThreeCategory(
                      request.getModuleType(), request.getThreeCategory());
              if (feedback != null) {
                if (StringUtils.equals(feedback.getReactionType(), request.getReactionType())) {
                  throw new SpgException(SpgMessageEnum.REACTION_TYPE_ERROR);
                }

                String taskDate = DateUtils.format(feedback.getGmtCreate(), "yyyyMMdd");
                String currDate = DateUtils.format(new Date(), "yyyyMMdd");
                if (!StringUtils.equals(taskDate, currDate)
                    && !StringUtils.equals(
                        feedback.getReactionType(), ReactionTypeEnum.DEFAULT.name())) {
                  throw new SpgException(SpgMessageEnum.CANNOT_EDITED_ERROR);
                }
              }
            }
          }

          public Boolean action() {
            if (StringUtils.isBlank(request.getUserNo())) {
              Account account = FeedbackController.this.getLoginAccount();
              request.setUserNo(account != null ? account.getWorkNo() : "system");
            }

            request.setCreator(request.getUserNo());
            request.setModifier(request.getUserNo());
            return FeedbackController.this.feedbackManager.insert(request) > 0L;
          }
        });
  }
}
