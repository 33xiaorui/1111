package com.research.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.research.management.common.BusinessException;
import com.research.management.common.PageResult;
import com.research.management.dto.ProjectApplyRequest;
import com.research.management.entity.ResearchProject;
import com.research.management.mapper.ProjectMapper;
import com.research.management.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Arrays;

@Service
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {

    private final ProjectMapper projectMapper;

    @Override
    public void createProject(Long userId, ProjectApplyRequest request) {
        ResearchProject project = new ResearchProject();
        project.setProjectName(request.getProjectName());
        project.setProjectType(request.getProjectType());
        project.setBudgetTotal(request.getBudgetTotal());
        project.setDescription(request.getDescription());
        project.setApplicantId(userId);
        project.setStatus("DRAFT");
        project.setCreateTime(LocalDateTime.now());
        projectMapper.insert(project);
    }

    @Override
    public void updateProject(Long userId, Long projectId, ProjectApplyRequest request) {
        ResearchProject project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException("项目不存在");
        }
        if (!project.getApplicantId().equals(userId)) {
            throw new BusinessException("无权修改此项目");
        }
        if (!"DRAFT".equals(project.getStatus())) {
            throw new BusinessException("仅草稿状态可修改");
        }
        project.setProjectName(request.getProjectName());
        project.setProjectType(request.getProjectType());
        project.setBudgetTotal(request.getBudgetTotal());
        project.setDescription(request.getDescription());
        projectMapper.updateById(project);
    }

    @Override
    public void submitProject(Long userId, Long projectId) {
        ResearchProject project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException("项目不存在");
        }
        if (!project.getApplicantId().equals(userId)) {
            throw new BusinessException("无权提交此项目");
        }
        if (!"DRAFT".equals(project.getStatus())) {
            throw new BusinessException("仅草稿状态可提交");
        }
        project.setStatus("PENDING_COLLEGE");
        project.setApplyDate(LocalDateTime.now());
        projectMapper.updateById(project);
    }

    @Override
    public PageResult<ResearchProject> getProjectList(int current, int size, String status, String keyword, Long scopeUserId, String scopeDepartment) {
        LambdaQueryWrapper<ResearchProject> wrapper = new LambdaQueryWrapper<>();
        if (scopeUserId != null) {
            wrapper.eq(ResearchProject::getApplicantId, scopeUserId);
        } else if (scopeDepartment != null) {
            wrapper.apply("applicant_id IN (SELECT id FROM sys_user WHERE department = {0})", scopeDepartment);
        }
        if (StringUtils.hasText(status)) {
            if (status.contains(",")) {
                String[] statuses = status.split(",");
                wrapper.in(ResearchProject::getStatus, Arrays.asList(statuses));
            } else {
                wrapper.eq(ResearchProject::getStatus, status);
            }
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(ResearchProject::getProjectName, keyword);
        }
        wrapper.orderByDesc(ResearchProject::getCreateTime);
        Page<ResearchProject> page = projectMapper.selectPage(new Page<>(current, size), wrapper);
        return new PageResult<>(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public ResearchProject getProjectDetail(Long projectId) {
        ResearchProject project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException("项目不存在");
        }
        return project;
    }

    @Override
    public PageResult<ResearchProject> getMyProjects(int current, int size, Long userId) {
        LambdaQueryWrapper<ResearchProject> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ResearchProject::getApplicantId, userId);
        wrapper.orderByDesc(ResearchProject::getCreateTime);
        Page<ResearchProject> page = projectMapper.selectPage(new Page<>(current, size), wrapper);
        return new PageResult<>(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }
}
