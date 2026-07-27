package com.antgroup.openspgapp.biz.reasoner;

import com.antgroup.openspgapp.core.reasoner.model.Tutorial;
import java.util.List;

public interface TutorialManager {
  List<Tutorial> queryTutorials(Long projectId, String keyword);

  void create(Tutorial tutorial);

  void update(Tutorial tutorial);
}
