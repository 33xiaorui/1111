package com.research.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.research.management.common.BusinessException;
import com.research.management.common.PageResult;
import com.research.management.entity.ExpenseSettlement;
import com.research.management.entity.ResearchProject;
import com.research.management.mapper.ProjectMapper;
import com.research.management.mapper.SettlementMapper;
import com.research.management.service.SettlementService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SettlementServiceImpl implements SettlementService {

    private final SettlementMapper settlementMapper;
    private final ProjectMapper projectMapper;

    @Override
    public PageResult<Map<String, Object>> getSettlementList(int current, int size) {
        List<Map<String, Object>> all = settlementMapper.selectSettlementList();
        int total = all.size();
        int from = (current - 1) * size;
        int to = Math.min(from + size, total);
        List<Map<String, Object>> page = from < total ? all.subList(from, to) : List.of();
        return new PageResult<>(page, total, current, size);
    }

    @Override
    @Transactional
    public Map<String, Object> settleProject(Long projectId, Long handlerId) {
        ResearchProject project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException("项目不存在");
        }
        if (!"APPROVED".equals(project.getStatus())) {
            throw new BusinessException("仅已通过的项目可结算");
        }

        LambdaQueryWrapper<ExpenseSettlement> exists = new LambdaQueryWrapper<>();
        exists.eq(ExpenseSettlement::getProjectId, projectId);
        if (settlementMapper.selectCount(exists) > 0) {
            throw new BusinessException("该项目已结算");
        }

        BigDecimal totalBudget = project.getBudgetTotal();
        BigDecimal totalExpense = projectMapper.selectBudgetUsageByApplicant(project.getApplicantId()).stream()
                .filter(m -> projectId.equals(m.get("id")))
                .map(m -> (BigDecimal) m.get("totalExpense"))
                .findFirst().orElse(BigDecimal.ZERO);
        BigDecimal balance = totalBudget.subtract(totalExpense);

        ExpenseSettlement settlement = new ExpenseSettlement();
        settlement.setProjectId(projectId);
        settlement.setTotalBudget(totalBudget);
        settlement.setTotalExpense(totalExpense);
        settlement.setBalance(balance);
        settlement.setHandlerId(handlerId);
        settlement.setSettlementDate(LocalDateTime.now());
        settlement.setRemark("系统自动结算");
        settlementMapper.insert(settlement);

        project.setStatus("SETTLED");
        project.setUpdateTime(LocalDateTime.now());
        projectMapper.updateById(project);

        Map<String, Object> result = new HashMap<>();
        result.put("totalBudget", totalBudget);
        result.put("totalExpense", totalExpense);
        result.put("balance", balance);
        return result;
    }
}
