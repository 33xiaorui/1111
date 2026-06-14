package com.research.management.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.research.management.common.Result;
import com.research.management.entity.*;
import com.research.management.mapper.*;
import com.research.management.vo.StatisticsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final ProjectMapper projectMapper;
    private final ExpenseClaimMapper expenseClaimMapper;
    private final ApprovalMapper approvalMapper;
    private final ExpenseAuditMapper expenseAuditMapper;
    private final BudgetItemMapper budgetItemMapper;
    private final UserMapper userMapper;

    private static final Map<String, String> PROJECT_STATUS_MAP = new LinkedHashMap<String, String>() {{
        put("DRAFT", "草稿");
        put("PENDING_COLLEGE", "待学院审批");
        put("PENDING_SCHOOL", "待校级审批");
        put("APPROVED", "已通过");
        put("REJECTED", "已驳回");
        put("SETTLED", "已结算");
        put("CLOSED", "已关闭");
    }};

    private static final Map<String, String> PROJECT_TYPE_MAP = new LinkedHashMap<String, String>() {{
        put("NATIONAL", "国家级");
        put("PROVINCIAL", "省部级");
        put("SCHOOL", "校级");
        put("HORIZONTAL", "横向");
    }};

    private static final Map<String, String> EXPENSE_STATUS_MAP = new LinkedHashMap<String, String>() {{
        put("PENDING_COLLEGE", "待院系审核");
        put("PENDING_FINANCE", "待财务审核");
        put("APPROVED", "已通过");
        put("REJECTED", "已驳回");
        put("WITHDRAWN", "已撤回");
        put("PAID", "已打款");
    }};

    private static final Map<String, String> EXPENSE_CATEGORY_MAP = new LinkedHashMap<String, String>() {{
        put("TRAVEL", "差旅费");
        put("EQUIPMENT", "设备费");
        put("MATERIAL", "材料费");
        put("LABOR", "劳务费");
        put("MEETING", "会议费");
        put("PUBLISH", "出版费");
        put("OTHER", "其他");
    }};

    @GetMapping("/project")
    public Result<StatisticsVO> projectStatistics() {
        Long userId = getCurrentUserId();
        String role = getCurrentRole();
        StatisticsVO vo = new StatisticsVO();

        QueryWrapper<ResearchProject> statusQw = new QueryWrapper<>();
        statusQw.select("status as name", "COUNT(*) as value");
        applyProjectFilter(statusQw);
        statusQw.groupBy("status");
        List<Map<String, Object>> statusRaw = projectMapper.selectMaps(statusQw);
        vo.setStatusDistribution(statusRaw.stream().map(m -> {
            Map<String, Object> item = new LinkedHashMap<>();
            String name = (String) m.get("name");
            item.put("name", PROJECT_STATUS_MAP.getOrDefault(name, name));
            item.put("value", m.get("value"));
            return item;
        }).collect(Collectors.toList()));

        QueryWrapper<ResearchProject> typeQw = new QueryWrapper<>();
        typeQw.select("project_type as name", "COUNT(*) as value");
        applyProjectFilter(typeQw);
        typeQw.groupBy("project_type");
        List<Map<String, Object>> typeRaw = projectMapper.selectMaps(typeQw);
        vo.setTypeDistribution(typeRaw.stream().map(m -> {
            Map<String, Object> item = new LinkedHashMap<>();
            String name = (String) m.get("name");
            item.put("name", PROJECT_TYPE_MAP.getOrDefault(name, name));
            item.put("value", m.get("value"));
            return item;
        }).collect(Collectors.toList()));

        vo.setDepartmentDistribution(projectMapper.selectDepartmentDistribution());

        return Result.success(vo);
    }

    @GetMapping("/expense")
    public Result<StatisticsVO> expenseStatistics() {
        StatisticsVO vo = new StatisticsVO();

        QueryWrapper<ExpenseClaim> statusQw = new QueryWrapper<>();
        statusQw.select("status as name", "COUNT(*) as value", "SUM(amount) as amount");
        applyExpenseFilter(statusQw);
        statusQw.groupBy("status");
        List<Map<String, Object>> statusRaw = expenseClaimMapper.selectMaps(statusQw);
        vo.setStatusDistribution(statusRaw.stream().map(m -> {
            Map<String, Object> item = new LinkedHashMap<>();
            String name = (String) m.get("name");
            item.put("name", EXPENSE_STATUS_MAP.getOrDefault(name, name));
            item.put("value", m.get("value"));
            item.put("amount", m.get("amount"));
            return item;
        }).collect(Collectors.toList()));

        QueryWrapper<ExpenseClaim> catQw = new QueryWrapper<>();
        catQw.select("category as name", "SUM(amount) as value")
                .in("status", Arrays.asList("APPROVED", "PAID"));
        applyExpenseFilter(catQw);
        catQw.groupBy("category");
        List<Map<String, Object>> catRaw = expenseClaimMapper.selectMaps(catQw);
        vo.setCategoryDistribution(catRaw.stream().map(m -> {
            Map<String, Object> item = new LinkedHashMap<>();
            String name = (String) m.get("name");
            item.put("name", EXPENSE_CATEGORY_MAP.getOrDefault(name, name));
            item.put("value", m.get("value"));
            return item;
        }).collect(Collectors.toList()));

        return Result.success(vo);
    }

    @GetMapping("/finance")
    public Result<List<Map<String, Object>>> financeSummary() {
        Long userId = getCurrentUserId();
        String role = getCurrentRole();

        List<Map<String, Object>> list;
        if ("RESEARCHER".equals(role)) {
            list = projectMapper.selectBudgetUsageByApplicant(userId);
        } else if ("COLLEGE_ADMIN".equals(role)) {
            list = projectMapper.selectBudgetUsageByDepartment(getCurrentDepartment());
        } else {
            list = projectMapper.selectBudgetUsage();
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> row : list) {
            Map<String, Object> item = new LinkedHashMap<>(row);
            BigDecimal budgetTotal = toBigDecimal(row.get("budgetTotal"));
            BigDecimal totalExpense = toBigDecimal(row.get("totalExpense"));
            double rate = budgetTotal.compareTo(BigDecimal.ZERO) == 0 ? 0.0
                    : totalExpense.divide(budgetTotal, 4, RoundingMode.HALF_UP).doubleValue() * 100;
            item.put("executionRate", Math.round(rate * 100.0) / 100.0);
            result.add(item);
        }
        return Result.success(result);
    }

    @GetMapping("/monthly")
    public Result<List<Map<String, Object>>> monthlyTrend() {
        String role = getCurrentRole();

        QueryWrapper<ExpenseClaim> qw = new QueryWrapper<>();
        qw.select("DATE_FORMAT(apply_date, '%Y-%m') as month", "SUM(amount) as amount", "COUNT(*) as count")
                .in("status", Arrays.asList("APPROVED", "PAID"))
                .apply("apply_date >= DATE_SUB(CURDATE(), INTERVAL 6 MONTH)");

        if ("RESEARCHER".equals(role)) {
            qw.eq("applicant_id", getCurrentUserId());
        } else if ("COLLEGE_ADMIN".equals(role)) {
            qw.apply("applicant_id IN (SELECT id FROM sys_user WHERE department = {0})", getCurrentDepartment());
        }

        qw.groupBy("month").orderByAsc("month");
        return Result.success(expenseClaimMapper.selectMaps(qw));
    }

    @GetMapping("/recent")
    public Result<List<Map<String, Object>>> recentActivities() {
        Long userId = getCurrentUserId();
        String role = getCurrentRole();

        List<Map<String, Object>> activities = new ArrayList<>();

        if ("FINANCE".equals(role)) {
            List<Map<String, Object>> audits = expenseAuditMapper.selectRecentAudits();
            for (Map<String, Object> e : audits) {
                Long claimId = toLong(e.get("claimId"));
                Long operatorId = toLong(e.get("operatorId"));
                if (claimId != null) {
                    ExpenseClaim c = expenseClaimMapper.selectById(claimId);
                    if (c != null) {
                        ResearchProject p = projectMapper.selectById(c.getProjectId());
                        if (p != null) e.put("projectName", p.getProjectName());
                    }
                }
                if (operatorId != null) {
                    SysUser u = userMapper.selectById(operatorId);
                    if (u != null) e.put("operatorName", u.getRealName());
                }
                e.remove("claimId");
                e.remove("operatorId");
                activities.add(e);
            }
        } else if ("RESEARCHER".equals(role)) {
            List<Map<String, Object>> approvals = approvalMapper.selectRecentByApplicant(getCurrentUserId());
            for (Map<String, Object> a : approvals) {
                Long projectId = toLong(a.get("projectId"));
                Long operatorId = toLong(a.get("operatorId"));
                if (projectId != null) {
                    ResearchProject p = projectMapper.selectById(projectId);
                    if (p != null) a.put("projectName", p.getProjectName());
                }
                if (operatorId != null) {
                    SysUser u = userMapper.selectById(operatorId);
                    if (u != null) a.put("operatorName", u.getRealName());
                }
                a.remove("projectId");
                a.remove("operatorId");
                activities.add(a);
            }
            List<Map<String, Object>> audits = expenseAuditMapper.selectRecentByApplicant(getCurrentUserId());
            for (Map<String, Object> e : audits) {
                Long claimId = toLong(e.get("claimId"));
                Long operatorId = toLong(e.get("operatorId"));
                if (claimId != null) {
                    ExpenseClaim c = expenseClaimMapper.selectById(claimId);
                    if (c != null) {
                        ResearchProject p = projectMapper.selectById(c.getProjectId());
                        if (p != null) e.put("projectName", p.getProjectName());
                    }
                }
                if (operatorId != null) {
                    SysUser u = userMapper.selectById(operatorId);
                    if (u != null) e.put("operatorName", u.getRealName());
                }
                e.remove("claimId");
                e.remove("operatorId");
                activities.add(e);
            }
        } else if ("COLLEGE_ADMIN".equals(role)) {
            List<Map<String, Object>> approvals = approvalMapper.selectRecentByDepartment(getCurrentDepartment());
            for (Map<String, Object> a : approvals) {
                Long projectId = toLong(a.get("projectId"));
                Long operatorId = toLong(a.get("operatorId"));
                if (projectId != null) {
                    ResearchProject p = projectMapper.selectById(projectId);
                    if (p != null) a.put("projectName", p.getProjectName());
                }
                if (operatorId != null) {
                    SysUser u = userMapper.selectById(operatorId);
                    if (u != null) a.put("operatorName", u.getRealName());
                }
                a.remove("projectId");
                a.remove("operatorId");
                activities.add(a);
            }
            List<Map<String, Object>> audits = expenseAuditMapper.selectRecentByDepartment(getCurrentDepartment());
            for (Map<String, Object> e : audits) {
                Long claimId = toLong(e.get("claimId"));
                Long operatorId = toLong(e.get("operatorId"));
                if (claimId != null) {
                    ExpenseClaim c = expenseClaimMapper.selectById(claimId);
                    if (c != null) {
                        ResearchProject p = projectMapper.selectById(c.getProjectId());
                        if (p != null) e.put("projectName", p.getProjectName());
                    }
                }
                if (operatorId != null) {
                    SysUser u = userMapper.selectById(operatorId);
                    if (u != null) e.put("operatorName", u.getRealName());
                }
                e.remove("claimId");
                e.remove("operatorId");
                activities.add(e);
            }
        } else {
            List<Map<String, Object>> approvals = approvalMapper.selectRecentApprovals();
            for (Map<String, Object> a : approvals) {
                Long projectId = toLong(a.get("projectId"));
                Long operatorId = toLong(a.get("operatorId"));
                if (projectId != null) {
                    ResearchProject p = projectMapper.selectById(projectId);
                    if (p != null) a.put("projectName", p.getProjectName());
                }
                if (operatorId != null) {
                    SysUser u = userMapper.selectById(operatorId);
                    if (u != null) a.put("operatorName", u.getRealName());
                }
                a.remove("projectId");
                a.remove("operatorId");
                activities.add(a);
            }

            List<Map<String, Object>> audits = expenseAuditMapper.selectRecentAudits();
            for (Map<String, Object> e : audits) {
                Long claimId = toLong(e.get("claimId"));
                Long operatorId = toLong(e.get("operatorId"));
                if (claimId != null) {
                    ExpenseClaim c = expenseClaimMapper.selectById(claimId);
                    if (c != null) {
                        ResearchProject p = projectMapper.selectById(c.getProjectId());
                        if (p != null) e.put("projectName", p.getProjectName());
                    }
                }
                if (operatorId != null) {
                    SysUser u = userMapper.selectById(operatorId);
                    if (u != null) e.put("operatorName", u.getRealName());
                }
                e.remove("claimId");
                e.remove("operatorId");
                activities.add(e);
            }
        }

        activities.sort((a, b) -> {
            Object ta = a.get("time");
            Object tb = b.get("time");
            if (ta == null && tb == null) return 0;
            if (ta == null) return 1;
            if (tb == null) return -1;
            return ((Comparable) tb).compareTo(ta);
        });

        return Result.success(activities.stream().limit(10).collect(Collectors.toList()));
    }

    @GetMapping("/project/{id}/budget-usage")
    public Result<List<Map<String, Object>>> projectBudgetUsage(@PathVariable Long id) {
        QueryWrapper<BudgetItem> budgetQw = new QueryWrapper<>();
        budgetQw.select("category", "amount as budget")
                .eq("project_id", id);
        List<Map<String, Object>> budgets = budgetItemMapper.selectMaps(budgetQw);

        QueryWrapper<ExpenseClaim> expenseQw = new QueryWrapper<>();
        expenseQw.select("category as expCategory", "SUM(amount) as actual")
                .eq("project_id", id)
                .in("status", Arrays.asList("APPROVED", "PAID"))
                .groupBy("category");
        List<Map<String, Object>> expenses = expenseClaimMapper.selectMaps(expenseQw);
        Map<String, BigDecimal> expenseByCategory = new HashMap<>();
        for (Map<String, Object> e : expenses) {
            String cat = (String) e.get("expCategory");
            expenseByCategory.put(cat, toBigDecimal(e.get("actual")));
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> b : budgets) {
            String cat = (String) b.get("category");
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("category", EXPENSE_CATEGORY_MAP.getOrDefault(cat, cat));
            item.put("budget", b.get("budget"));
            item.put("actual", expenseByCategory.getOrDefault(cat, BigDecimal.ZERO));
            result.add(item);
        }

        for (Map.Entry<String, BigDecimal> entry : expenseByCategory.entrySet()) {
            boolean found = false;
            for (Map<String, Object> b : budgets) {
                if (entry.getKey().equals(b.get("category"))) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("category", EXPENSE_CATEGORY_MAP.getOrDefault(entry.getKey(), entry.getKey()));
                item.put("budget", BigDecimal.ZERO);
                item.put("actual", entry.getValue());
                result.add(item);
            }
        }

        return Result.success(result);
    }

    private BigDecimal toBigDecimal(Object obj) {
        if (obj == null) return BigDecimal.ZERO;
        if (obj instanceof BigDecimal) return (BigDecimal) obj;
        return new BigDecimal(obj.toString());
    }

    private Long toLong(Object obj) {
        if (obj == null) return null;
        if (obj instanceof Long) return (Long) obj;
        if (obj instanceof Number) return ((Number) obj).longValue();
        return Long.parseLong(obj.toString());
    }

    private Long getCurrentUserId() {
        return (Long) SecurityContextHolder.getContext().getAuthentication().getDetails();
    }

    private SysUser getCurrentUser() {
        Long userId = getCurrentUserId();
        return userMapper.selectById(userId);
    }

    private String getCurrentRole() {
        SysUser user = getCurrentUser();
        return user != null ? user.getRole() : null;
    }

    private String getCurrentDepartment() {
        SysUser user = getCurrentUser();
        return user != null ? user.getDepartment() : null;
    }

    private void applyProjectFilter(QueryWrapper<ResearchProject> qw) {
        String role = getCurrentRole();
        if ("RESEARCHER".equals(role)) {
            qw.eq("applicant_id", getCurrentUserId());
        } else if ("COLLEGE_ADMIN".equals(role)) {
            qw.apply("applicant_id IN (SELECT id FROM sys_user WHERE department = {0})", getCurrentDepartment());
        }
    }

    private void applyExpenseFilter(QueryWrapper<ExpenseClaim> qw) {
        String role = getCurrentRole();
        if ("RESEARCHER".equals(role)) {
            qw.eq("applicant_id", getCurrentUserId());
        } else if ("COLLEGE_ADMIN".equals(role)) {
            qw.apply("applicant_id IN (SELECT id FROM sys_user WHERE department = {0})", getCurrentDepartment());
        }
    }
}
