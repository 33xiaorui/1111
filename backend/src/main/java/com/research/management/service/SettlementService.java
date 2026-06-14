package com.research.management.service;

import com.research.management.common.PageResult;

import java.util.Map;

public interface SettlementService {
    PageResult<Map<String, Object>> getSettlementList(int current, int size);
    Map<String, Object> settleProject(Long projectId, Long handlerId);
}
