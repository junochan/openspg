package com.antgroup.openspgapp.infra.dao.mapper;

import com.antgroup.openspgapp.infra.dao.dataobject.ReasonSessionDO;
import com.antgroup.openspgapp.infra.dao.dataobject.ReasonSessionDOExample;
import com.antgroup.openspgapp.infra.dao.dataobject.SessionStatistics;
import java.util.Date;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface ReasonSessionDOMapper {
  long countByExample(ReasonSessionDOExample example);

  int deleteByExample(ReasonSessionDOExample example);

  int deleteByPrimaryKey(Long id);

  int insert(ReasonSessionDO record);

  int insertSelective(ReasonSessionDO record);

  List<ReasonSessionDO> selectByExampleWithBLOBs(ReasonSessionDOExample example);

  List<ReasonSessionDO> selectByExample(ReasonSessionDOExample example);

  ReasonSessionDO selectByPrimaryKey(Long id);

  int updateByExampleSelective(
      @Param("record") ReasonSessionDO record, @Param("example") ReasonSessionDOExample example);

  int updateByExampleWithBLOBs(
      @Param("record") ReasonSessionDO record, @Param("example") ReasonSessionDOExample example);

  int updateByExample(
      @Param("record") ReasonSessionDO record, @Param("example") ReasonSessionDOExample example);

  int updateByPrimaryKeySelective(ReasonSessionDO record);

  int updateByPrimaryKeyWithBLOBs(ReasonSessionDO record);

  int updateByPrimaryKey(ReasonSessionDO record);

  Long queryPageCount(
      @Param("appId") Long appId,
      @Param("userNo") String userNo,
      @Param("type") String type,
      @Param("keyword") String keyword);

  List<ReasonSessionDO> queryPage(
      @Param("appId") Long appId,
      @Param("userNo") String userNo,
      @Param("type") String type,
      @Param("keyword") String keyword,
      @Param("start") Long start,
      @Param("size") Long size);

  List<SessionStatistics> countUserUses(
      @Param("appIdList") List<Long> appIdList, @Param("date") Date date);

  Long countAllUserUses(@Param("date") Date date);
}
