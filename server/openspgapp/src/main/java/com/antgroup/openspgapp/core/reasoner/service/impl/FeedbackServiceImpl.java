package com.antgroup.openspgapp.core.reasoner.service.impl;

import com.antgroup.openspg.server.common.model.feedback.Feedback;
import com.antgroup.openspg.server.common.model.feedback.FeedbackQuery;
import com.antgroup.openspg.server.common.model.feedback.FeedbackStatistics;
import com.antgroup.openspgapp.core.reasoner.service.FeedbackService;
import com.antgroup.openspgapp.core.reasoner.service.repository.FeedbackRepository;
import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FeedbackServiceImpl implements FeedbackService {
  @Autowired private FeedbackRepository feedbackRepository;

  @Override
  public Long insert(Feedback record) {
    return this.feedbackRepository.insert(record);
  }

  @Override
  public int deleteById(Long id) {
    return this.feedbackRepository.deleteById(id);
  }

  @Override
  public Long update(Feedback record) {
    return this.feedbackRepository.update(record);
  }

  @Override
  public Feedback getById(Long id) {
    return this.feedbackRepository.getById(id);
  }

  @Override
  public List<Feedback> query(FeedbackQuery record) {
    return this.feedbackRepository.query(record);
  }

  @Override
  public Feedback getByThreeCategory(String moduleType, String threeCategory) {
    return this.feedbackRepository.getByThreeCategory(moduleType, threeCategory);
  }

  @Override
  public List<FeedbackStatistics> countQAReactionType(List<Long> appIdList, Date date) {
    return this.feedbackRepository.countQAReactionType(appIdList, date);
  }

  @Override
  public List<Feedback> queryQAMaxGmtCreateByThreeCategory(List<Long> taskIds) {
    return this.feedbackRepository.queryQAMaxGmtCreateByThreeCategory(taskIds);
  }
}
