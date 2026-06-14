package com.research.management.service;

import com.research.management.common.PageResult;
import com.research.management.dto.ExpenseAuditRequest;
import com.research.management.dto.ExpenseClaimRequest;
import com.research.management.entity.ExpenseClaim;

public interface ExpenseService {
    PageResult<ExpenseClaim> getExpenseList(int current, int size, String status, Long projectId, Long scopeUserId, String scopeDepartment);
    void submitExpenseClaim(Long userId, ExpenseClaimRequest request);
    PageResult<ExpenseClaim> getPendingCollegeExpenses(int current, int size, String scopeDepartment);
    PageResult<ExpenseClaim> getPendingFinanceExpenses(int current, int size);
    void collegeAuditExpense(Long auditorId, Long claimId, ExpenseAuditRequest request);
    void financeAuditExpense(Long auditorId, Long claimId, ExpenseAuditRequest request);
    void withdrawExpense(Long userId, Long claimId);
    void updateExpense(Long userId, Long claimId, ExpenseClaimRequest request);
    void resubmitExpense(Long userId, Long claimId);
    void payExpense(Long claimId);
}
