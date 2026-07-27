package com.antgroup.openspgapp.biz.schema;

import com.antgroup.openspgapp.biz.schema.dto.LogicRuleDTO;
import java.util.List;

public interface RuleManager {
  List<LogicRuleDTO> getProjectRule(Long projectId);
}
