package com.research.management.service;

import com.research.management.dto.BudgetItemRequest;
import com.research.management.entity.BudgetItem;

import java.util.List;
import java.util.Map;

public interface BudgetService {
    List<BudgetItem> getBudgetItems(Long projectId);
    void addBudgetItem(Long projectId, BudgetItemRequest request);
    void updateBudgetItem(Long projectId, Long itemId, BudgetItemRequest request);
    void deleteBudgetItem(Long projectId, Long itemId);
    Map<String, Object> getBudgetSummary(Long projectId);
}
