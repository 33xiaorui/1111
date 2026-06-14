package com.research.management.controller;

import com.research.management.common.BusinessException;
import com.research.management.common.PageResult;
import com.research.management.common.Result;
import com.research.management.dto.ExpenseAuditRequest;
import com.research.management.dto.ExpenseClaimRequest;
import com.research.management.entity.ExpenseClaim;
import com.research.management.entity.SysUser;
import com.research.management.mapper.ExpenseClaimMapper;
import com.research.management.mapper.UserMapper;
import com.research.management.service.ExpenseService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/expenses")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;
    private final ExpenseClaimMapper expenseClaimMapper;
    private final UserMapper userMapper;

    @GetMapping
    public Result<PageResult<ExpenseClaim>> getExpenseList(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long projectId) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getDetails();
        SysUser user = userMapper.selectById(userId);
        String role = user.getRole();
        String department = user.getDepartment();

        Long scopeUserId = null;
        String scopeDepartment = null;
        if ("RESEARCHER".equals(role)) {
            scopeUserId = userId;
        } else if ("COLLEGE_ADMIN".equals(role)) {
            scopeDepartment = department;
        }

        return Result.success(expenseService.getExpenseList(current, size, status, projectId, scopeUserId, scopeDepartment));
    }

    @GetMapping("/pending-college")
    public Result<PageResult<ExpenseClaim>> getPendingCollegeExpenses(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getDetails();
        SysUser user = userMapper.selectById(userId);
        String department = user.getDepartment();
        return Result.success(expenseService.getPendingCollegeExpenses(current, size, department));
    }

    @GetMapping("/pending-finance")
    public Result<PageResult<ExpenseClaim>> getPendingFinanceExpenses(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(expenseService.getPendingFinanceExpenses(current, size));
    }

    @PostMapping
    public Result<Void> submitExpenseClaim(@Valid @RequestBody ExpenseClaimRequest request) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getDetails();
        expenseService.submitExpenseClaim(userId, request);
        return Result.success();
    }

    @PostMapping("/{id}/college-audit")
    public Result<Void> collegeAuditExpense(@PathVariable Long id, @Valid @RequestBody ExpenseAuditRequest request) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getDetails();
        expenseService.collegeAuditExpense(userId, id, request);
        return Result.success();
    }

    @PostMapping("/{id}/finance-audit")
    public Result<Void> financeAuditExpense(@PathVariable Long id, @Valid @RequestBody ExpenseAuditRequest request) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getDetails();
        expenseService.financeAuditExpense(userId, id, request);
        return Result.success();
    }

    @PostMapping("/{id}/withdraw")
    public Result<Void> withdrawExpense(@PathVariable Long id) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getDetails();
        expenseService.withdrawExpense(userId, id);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> updateExpense(@PathVariable Long id, @Valid @RequestBody ExpenseClaimRequest request) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getDetails();
        expenseService.updateExpense(userId, id, request);
        return Result.success();
    }

    @PostMapping("/{id}/resubmit")
    public Result<Void> resubmitExpense(@PathVariable Long id) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getDetails();
        expenseService.resubmitExpense(userId, id);
        return Result.success();
    }

    @PostMapping("/{id}/pay")
    public Result<Void> payExpense(@PathVariable Long id) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getDetails();
        SysUser user = userMapper.selectById(userId);
        if (!"FINANCE".equals(user.getRole())) {
            throw new BusinessException("仅财务人员可打款");
        }
        expenseService.payExpense(id);
        return Result.success();
    }

    @GetMapping("/history")
    public Result<PageResult<Map<String, Object>>> getExpenseHistory(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getDetails();
        SysUser user = userMapper.selectById(userId);
        String role = user.getRole();
        String department = user.getDepartment();

        Long scopeUserId = null;
        String scopeDepartment = null;
        if ("RESEARCHER".equals(role)) {
            scopeUserId = userId;
        } else if ("COLLEGE_ADMIN".equals(role)) {
            scopeDepartment = department;
        }

        int total = expenseClaimMapper.countHistoryScoped(status, category, scopeUserId, scopeDepartment);
        int offset = (current - 1) * size;
        List<Map<String, Object>> records = expenseClaimMapper.selectHistoryPageScoped(status, category, offset, size, scopeUserId, scopeDepartment);
        if (records == null) {
            records = new ArrayList<>();
        }
        return Result.success(new PageResult<>(records, total, current, size));
    }

    @GetMapping("/{id}")
    public Result<ExpenseClaim> getExpenseDetail(@PathVariable Long id) {
        ExpenseClaim claim = expenseClaimMapper.selectById(id);
        if (claim == null) {
            throw new BusinessException("报销申请不存在");
        }
        return Result.success(claim);
    }
}
