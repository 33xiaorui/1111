package com.research.management.controller;

import com.research.management.common.PageResult;
import com.research.management.common.Result;
import com.research.management.dto.ProjectApplyRequest;
import com.research.management.entity.ResearchProject;
import com.research.management.entity.SysUser;
import com.research.management.mapper.UserMapper;
import com.research.management.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;
    private final UserMapper userMapper;

    @PostMapping
    public Result<Void> createProject(@Valid @RequestBody ProjectApplyRequest request) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getDetails();
        projectService.createProject(userId, request);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> updateProject(@PathVariable Long id, @Valid @RequestBody ProjectApplyRequest request) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getDetails();
        projectService.updateProject(userId, id, request);
        return Result.success();
    }

    @PutMapping("/{id}/submit")
    public Result<Void> submitProject(@PathVariable Long id) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getDetails();
        projectService.submitProject(userId, id);
        return Result.success();
    }

    @GetMapping
    public Result<PageResult<ResearchProject>> getProjectList(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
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

        return Result.success(projectService.getProjectList(current, size, status, keyword, scopeUserId, scopeDepartment));
    }

    @GetMapping("/{id}")
    public Result<ResearchProject> getProjectDetail(@PathVariable Long id) {
        return Result.success(projectService.getProjectDetail(id));
    }

    @GetMapping("/my")
    public Result<PageResult<ResearchProject>> getMyProjects(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = (Long) SecurityContextHolder.getContext().getAuthentication().getDetails();
        return Result.success(projectService.getMyProjects(current, size, userId));
    }
}
