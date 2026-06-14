package com.research.management.controller;

import com.research.management.common.Result;
import com.research.management.dto.BudgetItemRequest;
import com.research.management.entity.BudgetItem;
import com.research.management.service.BudgetService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/budget")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;

    @GetMapping("/{projectId}")
    public Result<List<BudgetItem>> getBudgetItems(@PathVariable Long projectId) {
        return Result.success(budgetService.getBudgetItems(projectId));
    }

    @PostMapping("/{projectId}/items")
    public Result<Void> addBudgetItem(@PathVariable Long projectId, @Valid @RequestBody BudgetItemRequest request) {
        budgetService.addBudgetItem(projectId, request);
        return Result.success();
    }

    @PutMapping("/items/{id}")
    public Result<Void> updateBudgetItem(@PathVariable Long id, @Valid @RequestBody BudgetItemRequest request) {
        Long projectId = request.getId();
        if (projectId == null) {
            throw new com.research.management.common.BusinessException("缺少项目ID");
        }
        budgetService.updateBudgetItem(projectId, id, request);
        return Result.success();
    }

    @DeleteMapping("/items/{id}")
    public Result<Void> deleteBudgetItem(@PathVariable Long id, @RequestParam Long projectId) {
        budgetService.deleteBudgetItem(projectId, id);
        return Result.success();
    }

    @GetMapping("/{projectId}/summary")
    public Result<Map<String, Object>> getBudgetSummary(@PathVariable Long projectId) {
        return Result.success(budgetService.getBudgetSummary(projectId));
    }
}
