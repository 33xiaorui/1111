package com.research.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.research.management.common.BusinessException;
import com.research.management.dto.BudgetItemRequest;
import com.research.management.entity.BudgetItem;
import com.research.management.entity.ResearchProject;
import com.research.management.mapper.BudgetItemMapper;
import com.research.management.mapper.ProjectMapper;
import com.research.management.service.BudgetService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BudgetServiceImpl implements BudgetService {

    private final BudgetItemMapper budgetItemMapper;
    private final ProjectMapper projectMapper;

    @Override
    public List<BudgetItem> getBudgetItems(Long projectId) {
        LambdaQueryWrapper<BudgetItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BudgetItem::getProjectId, projectId);
        wrapper.orderByAsc(BudgetItem::getCategory);
        return budgetItemMapper.selectList(wrapper);
    }

    @Override
    public void addBudgetItem(Long projectId, BudgetItemRequest request) {
        checkBudgetBeforeAdd(projectId, request.getAmount());
        BudgetItem item = new BudgetItem();
        item.setProjectId(projectId);
        item.setCategory(request.getCategory());
        item.setAmount(request.getAmount());
        item.setDescription(request.getDescription());
        budgetItemMapper.insert(item);
    }

    @Override
    public void updateBudgetItem(Long projectId, Long itemId, BudgetItemRequest request) {
        BudgetItem item = budgetItemMapper.selectById(itemId);
        if (item == null || !item.getProjectId().equals(projectId)) {
            throw new BusinessException("预算项不存在");
        }
        checkBudgetBeforeUpdate(projectId, item.getAmount(), request.getAmount());
        item.setCategory(request.getCategory());
        item.setAmount(request.getAmount());
        item.setDescription(request.getDescription());
        budgetItemMapper.updateById(item);
    }

    @Override
    public void deleteBudgetItem(Long projectId, Long itemId) {
        BudgetItem item = budgetItemMapper.selectById(itemId);
        if (item == null || !item.getProjectId().equals(projectId)) {
            throw new BusinessException("预算项不存在");
        }
        budgetItemMapper.deleteById(itemId);
    }

    @Override
    public Map<String, Object> getBudgetSummary(Long projectId) {
        ResearchProject project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException("项目不存在");
        }
        LambdaQueryWrapper<BudgetItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BudgetItem::getProjectId, projectId);
        List<BudgetItem> items = budgetItemMapper.selectList(wrapper);
        BigDecimal totalAllocated = items.stream()
                .map(BudgetItem::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal remaining = project.getBudgetTotal().subtract(totalAllocated);
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalBudget", project.getBudgetTotal());
        summary.put("totalAllocated", totalAllocated);
        summary.put("remaining", remaining);
        return summary;
    }

    private void checkBudgetBeforeAdd(Long projectId, BigDecimal newAmount) {
        ResearchProject project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException("项目不存在");
        }
        LambdaQueryWrapper<BudgetItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BudgetItem::getProjectId, projectId);
        List<BudgetItem> items = budgetItemMapper.selectList(wrapper);
        BigDecimal currentTotal = items.stream()
                .map(BudgetItem::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (currentTotal.add(newAmount).compareTo(project.getBudgetTotal()) > 0) {
            throw new BusinessException("预算总额超出项目预算上限");
        }
    }

    private void checkBudgetBeforeUpdate(Long projectId, BigDecimal oldAmount, BigDecimal newAmount) {
        ResearchProject project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException("项目不存在");
        }
        LambdaQueryWrapper<BudgetItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BudgetItem::getProjectId, projectId);
        List<BudgetItem> items = budgetItemMapper.selectList(wrapper);
        BigDecimal currentTotal = items.stream()
                .map(BudgetItem::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal newTotal = currentTotal.subtract(oldAmount).add(newAmount);
        if (newTotal.compareTo(project.getBudgetTotal()) > 0) {
            throw new BusinessException("预算总额超出项目预算上限");
        }
    }
}
