package com.antgroup.openspgapp.biz.reasoner.impl;

import com.antgroup.openspg.common.util.StringUtils;
import com.antgroup.openspg.common.util.enums.FeedbackTypeEnum;
import com.antgroup.openspg.server.common.model.feedback.Feedback;
import com.antgroup.openspg.server.common.model.feedback.FeedbackQuery;
import com.antgroup.openspgapp.biz.reasoner.FeedbackManager;
import com.antgroup.openspgapp.core.reasoner.service.FeedbackService;
import com.antgroup.openspgapp.core.reasoner.service.repository.ReasonTaskRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FeedbackManagerImpl implements FeedbackManager {
  @Autowired private FeedbackService feedbackService;
  @Autowired private ReasonTaskRepository reasonTaskRepository;

  @Transactional(
      value = "transactionManager",
      rollbackFor = {Exception.class})
  @Override
  public Long insert(Feedback record) {
    if (StringUtils.equals(record.getModuleType(), FeedbackTypeEnum.QA.name())) {
      this.reasonTaskRepository.updateReactionTypeByPrimaryKey(
          record.getReactionType(), Long.valueOf(record.getThreeCategory()));
    }

    return this.feedbackService.insert(record);
  }

  @Override
  public int deleteById(Long id) {
    return this.feedbackService.deleteById(id);
  }

  @Override
  public Long update(Feedback record) {
    return this.feedbackService.update(record);
  }

  @Override
  public Feedback getById(Long id) {
    return this.feedbackService.getById(id);
  }

  @Override
  public List<Feedback> query(String moduleType) {
    FeedbackQuery query = new FeedbackQuery();
    query.setModuleType(moduleType);
    return this.feedbackService.query(query);
  }

  @Override
  public Feedback getByThreeCategory(String moduleType, String threeCategory) {
    return this.feedbackService.getByThreeCategory(moduleType, threeCategory);
  }
}
