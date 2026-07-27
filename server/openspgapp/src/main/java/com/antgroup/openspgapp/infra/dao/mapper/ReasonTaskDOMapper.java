package com.antgroup.openspgapp.infra.dao.mapper;

import com.antgroup.openspgapp.infra.dao.dataobject.ReasonTaskDO;
import com.antgroup.openspgapp.infra.dao.dataobject.ReasonTaskDOExample;
import com.antgroup.openspgapp.infra.dao.dataobject.ReasonTaskDOWithBLOBs;
import com.antgroup.openspgapp.infra.dao.dataobject.TaskStatistics;
import java.util.Date;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface ReasonTaskDOMapper {
  long countByExample(ReasonTaskDOExample example);

  int deleteByExample(ReasonTaskDOExample example);

  int deleteByPrimaryKey(Long id);

  int insert(ReasonTaskDOWithBLOBs record);

  int insertSelective(ReasonTaskDOWithBLOBs record);

  List<ReasonTaskDOWithBLOBs> selectByExampleWithBLOBs(ReasonTaskDOExample example);

  List<ReasonTaskDO> selectByExample(ReasonTaskDOExample example);

  ReasonTaskDOWithBLOBs selectByPrimaryKey(Long id);

  int updateByExampleSelective(
      @Param("record") ReasonTaskDOWithBLOBs record, @Param("example") ReasonTaskDOExample example);

  int updateByExampleWithBLOBs(
      @Param("record") ReasonTaskDOWithBLOBs record, @Param("example") ReasonTaskDOExample example);

  int updateByExample(
      @Param("record") ReasonTaskDO record, @Param("example") ReasonTaskDOExample example);

  int updateByPrimaryKeySelective(ReasonTaskDOWithBLOBs record);

  int updateByPrimaryKeyWithBLOBs(ReasonTaskDOWithBLOBs record);

  int updateByPrimaryKey(ReasonTaskDO record);

  int updateReactionTypeByPrimaryKey(
      @Param("reactionType") String reactionType, @Param("id") Long id);

  long queryPageCount(
      @Param("sessionId") Long sessionId,
      @Param("userNo") String userNo,
      @Param("keyword") String keyword);

  List<ReasonTaskDOWithBLOBs> queryPage(
      @Param("sessionId") Long sessionId,
      @Param("userNo") String userNo,
      @Param("keyword") String keyword,
      @Param("start") Long start,
      @Param("pageSize") Long pageSize);

  List<TaskStatistics> countTaskType(
      @Param("appIdList") List<Long> appIdList, @Param("date") Date date);
}
