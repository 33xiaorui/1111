package com.research.management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.research.management.common.PageResult;
import com.research.management.dto.ProjectApplyRequest;
import com.research.management.entity.ResearchProject;

public interface ProjectService {
    void createProject(Long userId, ProjectApplyRequest request);
    void updateProject(Long userId, Long projectId, ProjectApplyRequest request);
    void submitProject(Long userId, Long projectId);
    PageResult<ResearchProject> getProjectList(int current, int size, String status, String keyword, Long scopeUserId, String scopeDepartment);
    ResearchProject getProjectDetail(Long projectId);
    PageResult<ResearchProject> getMyProjects(int current, int size, Long userId);
}
