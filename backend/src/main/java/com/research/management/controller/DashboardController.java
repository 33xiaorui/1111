package com.research.management.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.research.management.common.Result;
import com.research.management.entity.ExpenseAudit;
import com.research.management.entity.ExpenseClaim;
import com.research.management.entity.ProjectApproval;
import com.research.management.entity.ResearchProject;
import com.research.management.entity.SysUser;
import com.research.management.mapper.ApprovalMapper;
import com.research.management.mapper.ExpenseAuditMapper;
import com.research.management.mapper.ExpenseClaimMapper;
import com.research.management.mapper.ProjectMapper;
import com.research.management.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final ProjectMapper projectMapper;
    private final ExpenseClaimMapper expenseClaimMapper;
    private final ApprovalMapper approvalMapper;
    private final ExpenseAuditMapper expenseAuditMapper;
    private final UserMapper userMapper;

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> data = new HashMap<>();
        data.put("totalProjects", projectMapper.selectCount(null));
        data.put("pendingApproval", projectMapper.selectCount(
                new LambdaQueryWrapper<ResearchProject>().in(ResearchProject::getStatus, "PENDING_COLLEGE", "PENDING_SCHOOL")));
        data.put("pendingExpense", expenseClaimMapper.selectCount(
                new LambdaQueryWrapper<ExpenseClaim>().in(ExpenseClaim::getStatus,
                        Arrays.asList("PENDING_COLLEGE", "PENDING_FINANCE"))));

        LambdaQueryWrapper<ExpenseClaim> wrapper = new LambdaQueryWrapper<ExpenseClaim>()
                .in(ExpenseClaim::getStatus, Arrays.asList("APPROVED", "PAID"))
                .select(ExpenseClaim::getAmount);
        List<ExpenseClaim> approved = expenseClaimMapper.selectList(wrapper);
        BigDecimal totalExpense = approved.stream()
                .map(ExpenseClaim::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        data.put("totalExpense", totalExpense);
        return Result.success(data);
    }

    @GetMapping("/summary")
    public Result<Map<String, Object>> summary() {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getDetails();
        SysUser user = userMapper.selectById(userId);
        String role = user.getRole();

        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();

        Map<String, Object> data = new HashMap<>();

        switch (role) {
            case "RESEARCHER": {
                data.put("totalProjects", projectMapper.selectCount(
                        new LambdaQueryWrapper<ResearchProject>().eq(ResearchProject::getApplicantId, userId)));

                data.put("pendingApproval", projectMapper.selectCount(
                        new LambdaQueryWrapper<ResearchProject>()
                                .eq(ResearchProject::getApplicantId, userId)
                                .in(ResearchProject::getStatus, "PENDING_COLLEGE", "PENDING_SCHOOL")));

                data.put("pendingExpense", expenseClaimMapper.selectCount(
                        new LambdaQueryWrapper<ExpenseClaim>()
                                .eq(ExpenseClaim::getApplicantId, userId)
                                .in(ExpenseClaim::getStatus,
                                        Arrays.asList("PENDING_COLLEGE", "PENDING_FINANCE"))));

                List<ExpenseClaim> approved = expenseClaimMapper.selectList(
                        new LambdaQueryWrapper<ExpenseClaim>()
                                .eq(ExpenseClaim::getApplicantId, userId)
                                .in(ExpenseClaim::getStatus, Arrays.asList("APPROVED", "PAID"))
                                .select(ExpenseClaim::getAmount));
                BigDecimal total = approved.stream()
                        .map(ExpenseClaim::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                data.put("totalExpense", total);
                break;
            }
            case "COLLEGE_ADMIN": {
                data.put("totalProjects", projectMapper.selectCount(null));

                data.put("pendingApproval", projectMapper.selectCount(
                        new LambdaQueryWrapper<ResearchProject>().eq(ResearchProject::getStatus, "PENDING_COLLEGE")));

                data.put("pendingExpense", expenseClaimMapper.selectCount(
                        new LambdaQueryWrapper<ExpenseClaim>()
                                .eq(ExpenseClaim::getStatus, "PENDING_COLLEGE")));

                data.put("monthlyApproved", approvalMapper.selectCount(
                        new LambdaQueryWrapper<ProjectApproval>()
                                .eq(ProjectApproval::getApprovalLevel, "COLLEGE")
                                .eq(ProjectApproval::getResult, "APPROVED")
                                .ge(ProjectApproval::getApproveTime, monthStart)));

                List<ResearchProject> allProjects = projectMapper.selectList(
                        new LambdaQueryWrapper<ResearchProject>().select(ResearchProject::getBudgetTotal));
                BigDecimal totalBudget = allProjects.stream()
                        .map(ResearchProject::getBudgetTotal)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                data.put("totalBudget", totalBudget);
                break;
            }
            case "SCHOOL_ADMIN": {
                data.put("totalProjects", projectMapper.selectCount(null));

                data.put("pendingApproval", projectMapper.selectCount(
                        new LambdaQueryWrapper<ResearchProject>().eq(ResearchProject::getStatus, "PENDING_SCHOOL")));

                List<ResearchProject> allProjects = projectMapper.selectList(
                        new LambdaQueryWrapper<ResearchProject>().select(ResearchProject::getBudgetTotal));
                BigDecimal totalBudget = allProjects.stream()
                        .map(ResearchProject::getBudgetTotal)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                data.put("totalBudget", totalBudget);

                List<ExpenseClaim> approved = expenseClaimMapper.selectList(
                        new LambdaQueryWrapper<ExpenseClaim>()
                                .in(ExpenseClaim::getStatus, Arrays.asList("APPROVED", "PAID"))
                                .select(ExpenseClaim::getAmount));
                BigDecimal totalExpense = approved.stream()
                        .map(ExpenseClaim::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                data.put("totalExpense", totalExpense);
                break;
            }
            case "FINANCE": {
                data.put("pendingExpense", expenseClaimMapper.selectCount(
                        new LambdaQueryWrapper<ExpenseClaim>().in(ExpenseClaim::getStatus,
                                Arrays.asList("PENDING_COLLEGE", "PENDING_FINANCE"))));

                data.put("pendingAudit", expenseClaimMapper.selectCount(
                        new LambdaQueryWrapper<ExpenseClaim>().eq(ExpenseClaim::getStatus, "PENDING_FINANCE")));

                data.put("monthlyAudited", expenseAuditMapper.selectCount(
                        new LambdaQueryWrapper<ExpenseAudit>()
                                .ge(ExpenseAudit::getAuditTime, monthStart)));

                List<ExpenseClaim> monthlyApproved = expenseClaimMapper.selectList(
                        new LambdaQueryWrapper<ExpenseClaim>()
                                .in(ExpenseClaim::getStatus, Arrays.asList("APPROVED", "PAID"))
                                .ge(ExpenseClaim::getApplyDate, monthStart)
                                .select(ExpenseClaim::getAmount));
                BigDecimal monthlyAmount = monthlyApproved.stream()
                        .map(ExpenseClaim::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                data.put("monthlyAmount", monthlyAmount);

                Long totalCount = expenseClaimMapper.selectCount(null);
                Long nonRejectedCount = expenseClaimMapper.selectCount(
                        new LambdaQueryWrapper<ExpenseClaim>().in(ExpenseClaim::getStatus,
                                Arrays.asList("APPROVED", "PAID")));
                if (totalCount == 0) {
                    data.put("passRate", 0);
                } else {
                    data.put("passRate", new BigDecimal(nonRejectedCount)
                            .multiply(new BigDecimal("100"))
                            .divide(new BigDecimal(totalCount), 2, RoundingMode.HALF_UP));
                }

                List<ExpenseClaim> pendingClaims = expenseClaimMapper.selectList(
                        new LambdaQueryWrapper<ExpenseClaim>()
                                .in(ExpenseClaim::getStatus,
                                        Arrays.asList("PENDING_COLLEGE", "PENDING_FINANCE"))
                                .select(ExpenseClaim::getAmount));
                BigDecimal totalPending = pendingClaims.stream()
                        .map(ExpenseClaim::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                data.put("totalPending", totalPending);

                List<ResearchProject> allProjects = projectMapper.selectList(
                        new LambdaQueryWrapper<ResearchProject>().select(ResearchProject::getBudgetTotal));
                BigDecimal totalBudget = allProjects.stream()
                        .map(ResearchProject::getBudgetTotal)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                data.put("totalBudget", totalBudget);
                data.put("totalReimbursed", monthlyAmount);

                List<ExpenseClaim> allApproved = expenseClaimMapper.selectList(
                        new LambdaQueryWrapper<ExpenseClaim>()
                                .in(ExpenseClaim::getStatus, Arrays.asList("APPROVED", "PAID"))
                                .select(ExpenseClaim::getAmount));
                BigDecimal totalAmount = allApproved.stream()
                        .map(ExpenseClaim::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                data.put("totalAmount", totalAmount);
                break;
            }
            default: {
                data.put("totalProjects", 0);
                data.put("pendingApproval", 0);
            }
        }

        return Result.success(data);
    }
}
