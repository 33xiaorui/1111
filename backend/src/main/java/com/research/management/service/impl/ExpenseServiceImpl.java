package com.research.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.research.management.common.BusinessException;
import com.research.management.common.PageResult;
import com.research.management.dto.ExpenseAuditRequest;
import com.research.management.dto.ExpenseClaimRequest;
import com.research.management.entity.ExpenseAudit;
import com.research.management.entity.ExpenseClaim;
import com.research.management.mapper.ExpenseAuditMapper;
import com.research.management.mapper.ExpenseClaimMapper;
import com.research.management.service.ExpenseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseClaimMapper expenseClaimMapper;
    private final ExpenseAuditMapper expenseAuditMapper;

    @Override
    public PageResult<ExpenseClaim> getExpenseList(int current, int size, String status, Long projectId, Long scopeUserId, String scopeDepartment) {
        LambdaQueryWrapper<ExpenseClaim> wrapper = new LambdaQueryWrapper<>();
        if (scopeUserId != null) {
            wrapper.eq(ExpenseClaim::getApplicantId, scopeUserId);
        } else if (scopeDepartment != null) {
            wrapper.apply("applicant_id IN (SELECT id FROM sys_user WHERE department = {0})", scopeDepartment);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(ExpenseClaim::getStatus, status);
        }
        if (projectId != null) {
            wrapper.eq(ExpenseClaim::getProjectId, projectId);
        }
        wrapper.orderByDesc(ExpenseClaim::getApplyDate);
        Page<ExpenseClaim> page = expenseClaimMapper.selectPage(new Page<>(current, size), wrapper);
        return new PageResult<>(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public void submitExpenseClaim(Long userId, ExpenseClaimRequest request) {
        ExpenseClaim claim = new ExpenseClaim();
        claim.setProjectId(request.getProjectId());
        claim.setApplicantId(userId);
        claim.setCategory(request.getCategory());
        claim.setAmount(request.getAmount());
        claim.setInvoiceNo(request.getInvoiceNo());
        claim.setStatus("PENDING_COLLEGE");
        claim.setApplyDate(LocalDateTime.now());
        claim.setDescription(request.getDescription());
        claim.setInvoiceFile(request.getInvoiceFile());
        claim.setPayeeAccount(request.getPayeeAccount());
        claim.setPayeeName(request.getPayeeName());
        expenseClaimMapper.insert(claim);
    }

    @Override
    public PageResult<ExpenseClaim> getPendingCollegeExpenses(int current, int size, String scopeDepartment) {
        LambdaQueryWrapper<ExpenseClaim> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExpenseClaim::getStatus, "PENDING_COLLEGE");
        if (scopeDepartment != null) {
            wrapper.apply("applicant_id IN (SELECT id FROM sys_user WHERE department = {0})", scopeDepartment);
        }
        wrapper.orderByAsc(ExpenseClaim::getApplyDate);
        Page<ExpenseClaim> page = expenseClaimMapper.selectPage(new Page<>(current, size), wrapper);
        return new PageResult<>(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public PageResult<ExpenseClaim> getPendingFinanceExpenses(int current, int size) {
        LambdaQueryWrapper<ExpenseClaim> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExpenseClaim::getStatus, "PENDING_FINANCE");
        wrapper.orderByAsc(ExpenseClaim::getApplyDate);
        Page<ExpenseClaim> page = expenseClaimMapper.selectPage(new Page<>(current, size), wrapper);
        return new PageResult<>(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public void collegeAuditExpense(Long auditorId, Long claimId, ExpenseAuditRequest request) {
        if (!"APPROVED".equals(request.getResult()) && !"REJECTED".equals(request.getResult())) {
            throw new BusinessException("审核结果只能为 APPROVED 或 REJECTED");
        }
        ExpenseClaim claim = expenseClaimMapper.selectById(claimId);
        if (claim == null) {
            throw new BusinessException("报销申请不存在");
        }
        if (!"PENDING_COLLEGE".equals(claim.getStatus())) {
            throw new BusinessException("该申请不在院系审核阶段，无法审核");
        }
        ExpenseAudit audit = new ExpenseAudit();
        audit.setClaimId(claimId);
        audit.setAuditorId(auditorId);
        audit.setAuditType("COLLEGE");
        audit.setResult(request.getResult());
        audit.setOpinion(request.getOpinion());
        audit.setAuditTime(LocalDateTime.now());
        expenseAuditMapper.insert(audit);
        claim.setCollegeOpinion(request.getOpinion());
        claim.setCollegeAuditTime(LocalDateTime.now());
        claim.setStatus("APPROVED".equals(request.getResult()) ? "PENDING_FINANCE" : "REJECTED");
        expenseClaimMapper.updateById(claim);
    }

    @Override
    public void financeAuditExpense(Long auditorId, Long claimId, ExpenseAuditRequest request) {
        if (!"APPROVED".equals(request.getResult()) && !"REJECTED".equals(request.getResult())) {
            throw new BusinessException("审核结果只能为 APPROVED 或 REJECTED");
        }
        ExpenseClaim claim = expenseClaimMapper.selectById(claimId);
        if (claim == null) {
            throw new BusinessException("报销申请不存在");
        }
        if (!"PENDING_FINANCE".equals(claim.getStatus())) {
            throw new BusinessException("该申请不在财务审核阶段，无法审核");
        }
        ExpenseAudit audit = new ExpenseAudit();
        audit.setClaimId(claimId);
        audit.setAuditorId(auditorId);
        audit.setAuditType("FINANCE");
        audit.setResult(request.getResult());
        audit.setOpinion(request.getOpinion());
        audit.setAuditTime(LocalDateTime.now());
        expenseAuditMapper.insert(audit);
        claim.setFinanceOpinion(request.getOpinion());
        claim.setFinanceAuditTime(LocalDateTime.now());
        claim.setStatus("APPROVED".equals(request.getResult()) ? "APPROVED" : "REJECTED");
        expenseClaimMapper.updateById(claim);
    }

    @Override
    public void withdrawExpense(Long userId, Long claimId) {
        ExpenseClaim claim = expenseClaimMapper.selectById(claimId);
        if (claim == null) {
            throw new BusinessException("报销申请不存在");
        }
        if (!userId.equals(claim.getApplicantId())) {
            throw new BusinessException("只能撤回自己的报销申请");
        }
        if (!"PENDING_COLLEGE".equals(claim.getStatus())) {
            throw new BusinessException("只有待院系审核的申请才能撤回");
        }
        ExpenseAudit audit = new ExpenseAudit();
        audit.setClaimId(claimId);
        audit.setAuditorId(userId);
        audit.setAuditType("WITHDRAW");
        audit.setResult("WITHDRAWN");
        audit.setOpinion("申请人撤回");
        audit.setAuditTime(LocalDateTime.now());
        expenseAuditMapper.insert(audit);
        claim.setStatus("WITHDRAWN");
        expenseClaimMapper.updateById(claim);
    }

    @Override
    public void updateExpense(Long userId, Long claimId, ExpenseClaimRequest request) {
        ExpenseClaim claim = expenseClaimMapper.selectById(claimId);
        if (claim == null) {
            throw new BusinessException("报销申请不存在");
        }
        if (!userId.equals(claim.getApplicantId())) {
            throw new BusinessException("只能修改自己的报销申请");
        }
        if (!"WITHDRAWN".equals(claim.getStatus())) {
            throw new BusinessException("只有已撤回的申请才能修改");
        }
        claim.setCategory(request.getCategory());
        claim.setAmount(request.getAmount());
        claim.setInvoiceNo(request.getInvoiceNo());
        claim.setDescription(request.getDescription());
        claim.setInvoiceFile(request.getInvoiceFile());
        claim.setPayeeAccount(request.getPayeeAccount());
        claim.setPayeeName(request.getPayeeName());
        expenseClaimMapper.updateById(claim);
    }

    @Override
    public void resubmitExpense(Long userId, Long claimId) {
        ExpenseClaim claim = expenseClaimMapper.selectById(claimId);
        if (claim == null) {
            throw new BusinessException("报销申请不存在");
        }
        if (!userId.equals(claim.getApplicantId())) {
            throw new BusinessException("只能重新提交自己的报销申请");
        }
        if (!"WITHDRAWN".equals(claim.getStatus())) {
            throw new BusinessException("只有已撤回的申请才能重新提交");
        }
        claim.setStatus("PENDING_COLLEGE");
        claim.setApplyDate(LocalDateTime.now());
        expenseClaimMapper.updateById(claim);
    }

    @Override
    public void payExpense(Long claimId) {
        ExpenseClaim claim = expenseClaimMapper.selectById(claimId);
        if (claim == null) {
            throw new BusinessException("报销申请不存在");
        }
        if (!"APPROVED".equals(claim.getStatus())) {
            throw new BusinessException("只有已通过的报销才能打款");
        }
        claim.setStatus("PAID");
        claim.setPayTime(LocalDateTime.now());
        expenseClaimMapper.updateById(claim);
    }
}
