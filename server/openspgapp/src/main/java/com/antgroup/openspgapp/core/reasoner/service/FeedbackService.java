package com.antgroup.openspgapp.core.reasoner.service;

import com.antgroup.openspg.server.common.model.feedback.Feedback;
import com.antgroup.openspg.server.common.model.feedback.FeedbackQuery;
import com.antgroup.openspg.server.common.model.feedback.FeedbackStatistics;
import java.util.Date;
import java.util.List;

public interface FeedbackService {
  Long insert(Feedback record);

  int deleteById(Long id);

  Long update(Feedback record);

  Feedback getById(Long id);

  List<Feedback> query(FeedbackQuery record);

  Feedback getByThreeCategory(String moduleType, String threeCategory);

  List<FeedbackStatistics> countQAReactionType(List<Long> appIdList, Date date);

  List<Feedback> queryQAMaxGmtCreateByThreeCategory(List<Long> taskIds);
}
