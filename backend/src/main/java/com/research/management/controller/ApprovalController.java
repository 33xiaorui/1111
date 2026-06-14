package com.research.management.controller;

import com.research.management.common.PageResult;
import com.research.management.common.Result;
import com.research.management.dto.ApprovalRequest;
import com.research.management.entity.ResearchProject;
import com.research.management.entity.SysUser;
import com.research.management.mapper.ApprovalMapper;
import com.research.management.mapper.UserMapper;
import com.research.management.service.ApprovalService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/approvals")
@RequiredArgsConstructor
public class ApprovalController {

    private final ApprovalService approvalService;
    private final ApprovalMapper approvalMapper;
    private final UserMapper userMapper;

    @GetMapping("/pending")
    public Result<PageResult<ResearchProject>> getPendingApprovals(
            @RequestParam String level,
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(approvalService.getPendingApprovals(level, current, size));
    }

    @PostMapping
    public Result<Void> approve(@Valid @RequestBody ApprovalRequest request) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getDetails();
        approvalService.approve(userId, request.getApprovalLevel(), request);
        return Result.success();
    }

    @GetMapping("/history")
    public Result<PageResult<Map<String, Object>>> getApprovalHistory(
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String result,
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

        int total = approvalMapper.countHistoryScoped(level, result, scopeUserId, scopeDepartment);
        int offset = (current - 1) * size;
        List<Map<String, Object>> records = approvalMapper.selectHistoryPageScoped(level, result, offset, size, scopeUserId, scopeDepartment);
        if (records == null) {
            records = new ArrayList<>();
        }
        return Result.success(new PageResult<>(records, total, current, size));
    }

    @PostMapping("/batch")
    public Result<Void> batchApprove(@RequestBody Map<String, Object> body) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getDetails();
        @SuppressWarnings("unchecked")
        List<Number> projectIds = (List<Number>) body.get("projectIds");
        String approvalLevel = (String) body.get("approvalLevel");
        String result = (String) body.get("result");
        String opinion = (String) body.get("opinion");
        for (Number pid : projectIds) {
            ApprovalRequest request = new ApprovalRequest();
            request.setProjectId(pid.longValue());
            request.setApprovalLevel(approvalLevel);
            request.setResult(result);
            request.setOpinion(opinion);
            approvalService.approve(userId, approvalLevel, request);
        }
        return Result.success();
    }
}
