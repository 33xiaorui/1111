package com.research.management.service;

import com.research.management.common.PageResult;
import com.research.management.dto.ApprovalRequest;
import com.research.management.entity.ResearchProject;

public interface ApprovalService {
    PageResult<ResearchProject> getPendingApprovals(String approvalLevel, int current, int size);
    void approve(Long userId, String approvalLevel, ApprovalRequest request);
}
