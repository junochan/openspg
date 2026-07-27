package com.antgroup.openspgapp.biz.reasoner;

import com.antgroup.openspg.server.common.model.feedback.Feedback;
import java.util.List;

public interface FeedbackManager {
  Long insert(Feedback record);

  int deleteById(Long id);

  Long update(Feedback record);

  Feedback getById(Long id);

  List<Feedback> query(String moduleType);

  Feedback getByThreeCategory(String moduleType, String threeCategory);
}
