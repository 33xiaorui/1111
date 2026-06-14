package com.research.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.research.management.common.BusinessException;
import com.research.management.common.PageResult;
import com.research.management.dto.ApprovalRequest;
import com.research.management.entity.ProjectApproval;
import com.research.management.entity.ResearchProject;
import com.research.management.mapper.ApprovalMapper;
import com.research.management.mapper.ProjectMapper;
import com.research.management.service.ApprovalService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ApprovalServiceImpl implements ApprovalService {

    private final ProjectMapper projectMapper;
    private final ApprovalMapper approvalMapper;

    @Override
    public PageResult<ResearchProject> getPendingApprovals(String approvalLevel, int current, int size) {
        String status;
        if ("COLLEGE".equals(approvalLevel)) {
            status = "PENDING_COLLEGE";
        } else if ("SCHOOL".equals(approvalLevel)) {
            status = "PENDING_SCHOOL";
        } else {
            throw new BusinessException("无效的审批级别");
        }
        LambdaQueryWrapper<ResearchProject> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ResearchProject::getStatus, status);
        wrapper.orderByAsc(ResearchProject::getApplyDate);
        Page<ResearchProject> page = projectMapper.selectPage(new Page<>(current, size), wrapper);
        return new PageResult<>(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public void approve(Long userId, String approvalLevel, ApprovalRequest request) {
        if (!"APPROVED".equals(request.getResult()) && !"REJECTED".equals(request.getResult())) {
            throw new BusinessException("审批结果只能为 APPROVED 或 REJECTED");
        }

        ResearchProject project = projectMapper.selectById(request.getProjectId());
        if (project == null) {
            throw new BusinessException("项目不存在");
        }

        String expectedStatus;
        if ("COLLEGE".equals(approvalLevel)) {
            expectedStatus = "PENDING_COLLEGE";
        } else if ("SCHOOL".equals(approvalLevel)) {
            expectedStatus = "PENDING_SCHOOL";
        } else {
            throw new BusinessException("无效的审批级别");
        }

        if (!expectedStatus.equals(project.getStatus())) {
            throw new BusinessException("项目当前状态不允许审批");
        }

        LambdaQueryWrapper<ProjectApproval> dupWrapper = new LambdaQueryWrapper<>();
        dupWrapper.eq(ProjectApproval::getProjectId, request.getProjectId())
                .eq(ProjectApproval::getApprovalLevel, approvalLevel);
        if (approvalMapper.selectCount(dupWrapper) > 0) {
            throw new BusinessException("该级别已审批，无法重复审批");
        }

        ProjectApproval approval = new ProjectApproval();
        approval.setProjectId(request.getProjectId());
        approval.setApproverId(userId);
        approval.setApprovalLevel(approvalLevel);
        approval.setResult(request.getResult());
        approval.setOpinion(request.getOpinion());
        approval.setApproveTime(LocalDateTime.now());
        approvalMapper.insert(approval);

        if ("REJECTED".equals(request.getResult())) {
            project.setStatus("REJECTED");
        } else if ("COLLEGE".equals(approvalLevel)) {
            project.setStatus("PENDING_SCHOOL");
        } else if ("SCHOOL".equals(approvalLevel)) {
            project.setStatus("APPROVED");
        }
        project.setUpdateTime(LocalDateTime.now());
        projectMapper.updateById(project);
    }
}
