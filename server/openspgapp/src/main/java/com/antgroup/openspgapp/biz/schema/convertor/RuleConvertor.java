package com.antgroup.openspgapp.biz.schema.convertor;

import com.antgroup.openspg.core.schema.model.semantic.LogicalRule;
import com.antgroup.openspgapp.biz.schema.dto.LogicRuleDTO;

public class RuleConvertor {
  public static LogicRuleDTO toRuleDTO(LogicalRule logicalRule) {
    if (null == logicalRule) {
      return null;
    } else {
      LogicRuleDTO ruleDTO = new LogicRuleDTO();
      ruleDTO.setModifiedDate(logicalRule.getModifiedDate());
      ruleDTO.setRuleId(logicalRule.getCode().getCode());
      ruleDTO.setVersion(logicalRule.getVersion());
      ruleDTO.setExpression(logicalRule.getContent());
      ruleDTO.setStatus(logicalRule.getStatus().name());
      ruleDTO.setIsMaster(logicalRule.getMaster());
      ruleDTO.setUserNo(logicalRule.getCreator().getUserId());
      return ruleDTO;
    }
  }
}
