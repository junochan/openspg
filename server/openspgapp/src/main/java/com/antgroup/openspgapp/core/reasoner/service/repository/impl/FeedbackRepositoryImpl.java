package com.antgroup.openspgapp.core.reasoner.service.repository.impl;

import com.antgroup.openspg.server.common.model.feedback.Feedback;
import com.antgroup.openspg.server.common.model.feedback.FeedbackQuery;
import com.antgroup.openspg.server.common.model.feedback.FeedbackStatistics;
import com.antgroup.openspg.server.infra.dao.dataobject.FeedbackDO;
import com.antgroup.openspg.server.infra.dao.repository.common.convertor.FeedbackConvertor;
import com.antgroup.openspgapp.core.reasoner.service.repository.FeedbackRepository;
import com.antgroup.openspgapp.infra.dao.mapper.FeedbackDOMapper;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

@Repository
public class FeedbackRepositoryImpl implements FeedbackRepository {
  @Autowired private FeedbackDOMapper feedbackDOMapper;

  @Override
  public Long insert(Feedback record) {
    FeedbackDO feedbackDO = FeedbackConvertor.toDO(record);
    this.feedbackDOMapper.insert(feedbackDO);
    record.setId(feedbackDO.getId());
    return record.getId();
  }

  @Override
  public int deleteById(Long id) {
    return this.feedbackDOMapper.deleteById(id);
  }

  @Override
  public Long update(Feedback record) {
    return this.feedbackDOMapper.update(FeedbackConvertor.toDO(record));
  }

  @Override
  public Feedback getById(Long id) {
    return FeedbackConvertor.toModel(this.feedbackDOMapper.getById(id));
  }

  @Override
  public List<Feedback> query(FeedbackQuery record) {
    return FeedbackConvertor.toModelList(this.feedbackDOMapper.query(record));
  }

  @Override
  public Feedback getByThreeCategory(String moduleType, String threeCategory) {
    return FeedbackConvertor.toModel(
        this.feedbackDOMapper.getByThreeCategory(moduleType, threeCategory));
  }

  @Override
  public List<FeedbackStatistics> countQAReactionType(List<Long> appIdList, Date date) {
    return !CollectionUtils.isEmpty(appIdList) && date != null
        ? this.feedbackDOMapper.countQAReactionType(appIdList, date)
        : Collections.emptyList();
  }

  @Override
  public List<Feedback> queryQAMaxGmtCreateByThreeCategory(List<Long> taskIds) {
    return CollectionUtils.isEmpty(taskIds)
        ? Collections.emptyList()
        : FeedbackConvertor.toModelList(
            this.feedbackDOMapper.queryQAMaxGmtCreateByThreeCategory(taskIds));
  }
}
