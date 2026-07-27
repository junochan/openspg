package com.antgroup.openspgapp.infra.dao.mapper;

import com.antgroup.openspg.server.common.model.feedback.FeedbackQuery;
import com.antgroup.openspg.server.common.model.feedback.FeedbackStatistics;
import com.antgroup.openspg.server.infra.dao.dataobject.FeedbackDO;
import java.util.Date;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface FeedbackDOMapper {
  Long insert(FeedbackDO record);

  int deleteById(Long id);

  Long update(FeedbackDO record);

  FeedbackDO getById(Long id);

  List<FeedbackDO> query(FeedbackQuery record);

  FeedbackDO getByThreeCategory(
      @Param("moduleType") String moduleType, @Param("threeCategory") String threeCategory);

  List<FeedbackStatistics> countQAReactionType(
      @Param("appIdList") List<Long> appIdList, @Param("date") Date date);

  List<FeedbackDO> queryQAMaxGmtCreateByThreeCategory(@Param("taskIds") List<Long> taskIds);
}
