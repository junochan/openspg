package com.antgroup.openspgapp.core.reasoner.service.repository.impl;

import com.alibaba.fastjson.JSON;
import com.antgroup.openspg.common.util.DateTimeUtils;
import com.antgroup.openspg.common.util.StringUtils;
import com.antgroup.openspgapp.core.reasoner.model.task.MarkEnum;
import com.antgroup.openspgapp.core.reasoner.model.task.StatusEnum;
import com.antgroup.openspgapp.core.reasoner.model.task.Task;
import com.antgroup.openspgapp.core.reasoner.model.task.result.Edge;
import com.antgroup.openspgapp.core.reasoner.model.task.result.Node;
import com.antgroup.openspgapp.core.reasoner.model.task.result.Path;
import com.antgroup.openspgapp.core.reasoner.model.task.result.TableResult;
import com.antgroup.openspgapp.core.reasoner.service.repository.ReasonTaskRepository;
import com.antgroup.openspgapp.core.reasoner.service.utils.Utils;
import com.antgroup.openspgapp.infra.dao.dataobject.ReasonTaskDOExample;
import com.antgroup.openspgapp.infra.dao.dataobject.ReasonTaskDOExample.Criteria;
import com.antgroup.openspgapp.infra.dao.dataobject.ReasonTaskDOWithBLOBs;
import com.antgroup.openspgapp.infra.dao.dataobject.TaskStatistics;
import com.antgroup.openspgapp.infra.dao.mapper.ReasonTaskDOMapper;
import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

@Repository
public class ReasonTaskRepositoryImpl implements ReasonTaskRepository {
  @Autowired private ReasonTaskDOMapper reasonTaskDOMapper;

  @Override
  public long count(Long sessionId, String userNo, String mark) {
    ReasonTaskDOExample example = new ReasonTaskDOExample();
    Criteria criteria = example.createCriteria();
    if (null != sessionId) {
      criteria.andSessionIdEqualTo(sessionId);
    }

    if (StringUtils.isNotEmpty(userNo)) {
      criteria.andUserNoEqualTo(userNo);
    }

    if (null != mark) {
      criteria.andMarkEqualTo(mark);
    }

    return this.reasonTaskDOMapper.countByExample(example);
  }

  @Override
  public Task query(Long id) {
    return convert(this.reasonTaskDOMapper.selectByPrimaryKey(id));
  }

  @Override
  public List<Task> queryTasks(
      Long projectId,
      String userNo,
      Long sessionId,
      String mark,
      String keyword,
      Long startTaskId,
      Integer limit) {
    ReasonTaskDOExample example = new ReasonTaskDOExample();
    if (StringUtils.isEmpty(keyword)) {
      this.addTaskQuery(example, projectId, userNo, sessionId, mark, startTaskId);
    } else {
      Criteria criteria1 =
          this.addTaskQuery(example, projectId, userNo, sessionId, mark, startTaskId);
      criteria1.andDslLike(keyword);
      Criteria criteria2 =
          this.addTaskQuery(example, projectId, userNo, sessionId, mark, startTaskId);
      criteria2.andNlLike(keyword);
    }

    example.setOrderByClause("id DESC limit " + limit);
    List<ReasonTaskDOWithBLOBs> reasonTaskDOWithBLOBsList =
        this.reasonTaskDOMapper.selectByExampleWithBLOBs(example);
    return reasonTaskDOWithBLOBsList.stream()
        .map(ReasonTaskRepositoryImpl::convert)
        .collect(Collectors.toList());
  }

  private Criteria addTaskQuery(
      ReasonTaskDOExample example,
      Long projectId,
      String userNo,
      Long sessionId,
      String mark,
      Long startTaskId) {
    Criteria criteria = example.or();
    if (null != projectId) {
      criteria.andProjectIdEqualTo(projectId);
    }

    if (null != sessionId) {
      criteria.andSessionIdEqualTo(sessionId);
    }

    if (StringUtils.isNotBlank(userNo)) {
      criteria.andUserNoEqualTo(userNo);
    }

    if (null != mark) {
      criteria.andMarkEqualTo(mark);
    }

    if (null != startTaskId && startTaskId > 0L) {
      criteria.andIdLessThan(startTaskId);
    }

    return criteria;
  }

  @Override
  public Task create(Task task) {
    ReasonTaskDOWithBLOBs reasonTaskDOWithBLOBs = convert(task);
    reasonTaskDOWithBLOBs.setGmtCreate(DateTimeUtils.getDateWithoutMs());
    int cnt = this.reasonTaskDOMapper.insertSelective(reasonTaskDOWithBLOBs);
    if (cnt < 0) {
      throw new RuntimeException("create task error");
    } else {
      return convert(reasonTaskDOWithBLOBs);
    }
  }

  @Override
  public int update(Task task) {
    ReasonTaskDOWithBLOBs convert = convert(task);
    convert.setGmtModified(new Date());
    return this.reasonTaskDOMapper.updateByPrimaryKeySelective(convert(task));
  }

  @Override
  public int deleteTaskInSession(Long sessionId) {
    ReasonTaskDOExample example = new ReasonTaskDOExample();
    Criteria criteria = example.createCriteria();
    criteria.andSessionIdEqualTo(sessionId);
    return this.reasonTaskDOMapper.deleteByExample(example);
  }

  @Override
  public int updateStatusToRunning(Long id) {
    ReasonTaskDOExample example = new ReasonTaskDOExample();
    Criteria criteria = example.createCriteria();
    criteria.andIdEqualTo(id);
    criteria.andStatusEqualTo(StatusEnum.INIT.name());
    ReasonTaskDOWithBLOBs record = new ReasonTaskDOWithBLOBs();
    record.setStatus(StatusEnum.RUNNING.name());
    return this.reasonTaskDOMapper.updateByExampleSelective(record, example);
  }

  @Override
  public int updateStatusToExtracting(Long id) {
    ReasonTaskDOExample example = new ReasonTaskDOExample();
    Criteria criteria = example.createCriteria();
    criteria.andIdEqualTo(id);
    criteria.andStatusEqualTo(StatusEnum.RUNNING.name());
    ReasonTaskDOWithBLOBs record = new ReasonTaskDOWithBLOBs();
    record.setStatus(StatusEnum.EXTRACTING.name());
    return this.reasonTaskDOMapper.updateByExampleSelective(record, example);
  }

  @Override
  public int updateReactionTypeByPrimaryKey(String reactionType, Long id) {
    return this.reasonTaskDOMapper.updateReactionTypeByPrimaryKey(reactionType, id);
  }

  private static Task convert(ReasonTaskDOWithBLOBs reasonTaskDOWithBLOBs) {
    if (reasonTaskDOWithBLOBs == null) {
      return null;
    } else {
      Task task = new Task();
      task.setId(reasonTaskDOWithBLOBs.getId());
      task.setProjectId(reasonTaskDOWithBLOBs.getProjectId());
      task.setAppId(reasonTaskDOWithBLOBs.getProjectId());
      task.setUserNo(reasonTaskDOWithBLOBs.getUserNo());
      task.setSessionId(reasonTaskDOWithBLOBs.getSessionId());
      task.setDsl(reasonTaskDOWithBLOBs.getDsl());
      task.setNl(reasonTaskDOWithBLOBs.getNl());
      task.setGmtModified(reasonTaskDOWithBLOBs.getGmtModified());
      task.setGmtCreate(reasonTaskDOWithBLOBs.getGmtCreate());
      task.setReactionType(reasonTaskDOWithBLOBs.getReactionType());
      if (StringUtils.isNotEmpty(reasonTaskDOWithBLOBs.getParams())) {
        task.setParams(Utils.parseParams(reasonTaskDOWithBLOBs.getParams()));
      }

      if (StringUtils.isNotEmpty(reasonTaskDOWithBLOBs.getMark())) {
        task.setMark(MarkEnum.valueOf(reasonTaskDOWithBLOBs.getMark()));
      }

      if (StringUtils.isNotEmpty(reasonTaskDOWithBLOBs.getStatus())) {
        if (StatusEnum.RUNNING.name().equals(reasonTaskDOWithBLOBs.getStatus())
            && Math.abs(DateDiff(reasonTaskDOWithBLOBs.getGmtModified(), new Date()).toDays())
                > 1L) {
          task.setStatus(StatusEnum.TIMEOUT);
        } else {
          task.setStatus(StatusEnum.valueOf(reasonTaskDOWithBLOBs.getStatus()));
        }
      }

      task.setResultMessage(reasonTaskDOWithBLOBs.getResultMessage());
      if (StringUtils.isNotEmpty(reasonTaskDOWithBLOBs.getResultTable())) {
        task.setResultTable(
            (TableResult)
                JSON.parseObject(reasonTaskDOWithBLOBs.getResultTable(), TableResult.class));
      }

      if (StringUtils.isNotEmpty(reasonTaskDOWithBLOBs.getResultNodes())) {
        task.setResultNodes(JSON.parseArray(reasonTaskDOWithBLOBs.getResultNodes(), Node.class));
      }

      if (StringUtils.isNotEmpty(reasonTaskDOWithBLOBs.getResultEdges())) {
        task.setResultEdges(JSON.parseArray(reasonTaskDOWithBLOBs.getResultEdges(), Edge.class));
      }

      if (StringUtils.isNotEmpty(reasonTaskDOWithBLOBs.getResultPaths())) {
        task.setResultPaths(JSON.parseArray(reasonTaskDOWithBLOBs.getResultPaths(), Path.class));
      }

      return task;
    }
  }

  private static Duration DateDiff(Date date1, Date date2) {
    Instant instant1 = date1.toInstant();
    Instant instant2 = date2.toInstant();
    return Duration.between(instant1, instant2);
  }

  private static ReasonTaskDOWithBLOBs convert(Task task) {
    ReasonTaskDOWithBLOBs reasonTaskDOWithBLOBs = new ReasonTaskDOWithBLOBs();
    reasonTaskDOWithBLOBs.setId(task.getId());
    if (null != task.getAppId()) {
      reasonTaskDOWithBLOBs.setProjectId(task.getAppId());
    } else {
      reasonTaskDOWithBLOBs.setProjectId(task.getProjectId());
    }

    reasonTaskDOWithBLOBs.setUserNo(task.getUserNo());
    reasonTaskDOWithBLOBs.setSessionId(task.getSessionId());
    reasonTaskDOWithBLOBs.setDsl(task.getDsl());
    reasonTaskDOWithBLOBs.setNl(task.getNl());
    if (null != task.getParams()) {
      reasonTaskDOWithBLOBs.setParams(JSON.toJSONString(task.getParams()));
    }

    if (null != task.getMark()) {
      reasonTaskDOWithBLOBs.setMark(task.getMark().name());
    }

    if (null != task.getStatus()) {
      reasonTaskDOWithBLOBs.setStatus(task.getStatus().name());
    }

    reasonTaskDOWithBLOBs.setResultMessage(task.getResultMessage());
    if (null != task.getResultTable()) {
      reasonTaskDOWithBLOBs.setResultTable(JSON.toJSONString(task.getResultTable()));
    }

    if (null != task.getResultNodes()) {
      reasonTaskDOWithBLOBs.setResultNodes(JSON.toJSONString(task.getResultNodes()));
    }

    if (null != task.getResultEdges()) {
      reasonTaskDOWithBLOBs.setResultEdges(JSON.toJSONString(task.getResultEdges()));
    }

    if (null != task.getResultPaths()) {
      reasonTaskDOWithBLOBs.setResultPaths(JSON.toJSONString(task.getResultPaths()));
    }

    return reasonTaskDOWithBLOBs;
  }

  @Override
  public long queryPageCount(Long sessionId, String userNo, String keyword) {
    return this.reasonTaskDOMapper.queryPageCount(sessionId, userNo, keyword);
  }

  @Override
  public List<Task> queryPage(
      Long sessionId, String userNo, String keyword, Long pageNo, Long pageSize) {
    long start = (pageNo - 1L) * pageSize;
    List<ReasonTaskDOWithBLOBs> tasks =
        this.reasonTaskDOMapper.queryPage(sessionId, userNo, keyword, start, pageSize);
    return CollectionUtils.isEmpty(tasks)
        ? Collections.emptyList()
        : tasks.stream().map(ReasonTaskRepositoryImpl::convert).collect(Collectors.toList());
  }

  @Override
  public List<TaskStatistics> countTaskType(List<Long> appIdList, Date date) {
    return !CollectionUtils.isEmpty(appIdList) && date != null
        ? this.reasonTaskDOMapper.countTaskType(appIdList, date)
        : Collections.emptyList();
  }
}
