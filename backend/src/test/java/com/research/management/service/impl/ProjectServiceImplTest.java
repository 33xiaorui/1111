package com.research.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.research.management.common.BusinessException;
import com.research.management.common.PageResult;
import com.research.management.dto.ProjectApplyRequest;
import com.research.management.entity.ResearchProject;
import com.research.management.mapper.ProjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceImplTest {

    @Mock
    private ProjectMapper projectMapper;

    @InjectMocks
    private ProjectServiceImpl projectService;

    private ProjectApplyRequest request;
    private ResearchProject draftProject;
    private ResearchProject submittedProject;

    @BeforeEach
    void setUp() {
        request = new ProjectApplyRequest();
        request.setProjectName("测试项目");
        request.setProjectType("国家自然科学基金");
        request.setBudgetTotal(new BigDecimal("100000"));
        request.setDescription("项目描述");

        draftProject = new ResearchProject();
        draftProject.setId(1L);
        draftProject.setProjectName("测试项目");
        draftProject.setProjectType("国家自然科学基金");
        draftProject.setBudgetTotal(new BigDecimal("100000"));
        draftProject.setDescription("项目描述");
        draftProject.setApplicantId(1L);
        draftProject.setStatus("DRAFT");

        submittedProject = new ResearchProject();
        submittedProject.setId(2L);
        submittedProject.setProjectName("已提交项目");
        submittedProject.setStatus("PENDING_COLLEGE");
        submittedProject.setApplicantId(1L);
    }

    @Test
    void createProject_Success() {
        projectService.createProject(1L, request);
        verify(projectMapper).insert(any(ResearchProject.class));
    }

    @Test
    void updateProject_Success() {
        when(projectMapper.selectById(1L)).thenReturn(draftProject);

        projectService.updateProject(1L, 1L, request);

        verify(projectMapper).updateById(any(ResearchProject.class));
    }

    @Test
    void updateProject_NotFound() {
        when(projectMapper.selectById(99L)).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> projectService.updateProject(1L, 99L, request));
        assertTrue(ex.getMessage().contains("项目不存在"));
    }

    @Test
    void updateProject_NotOwner() {
        when(projectMapper.selectById(1L)).thenReturn(draftProject);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> projectService.updateProject(2L, 1L, request));
        assertTrue(ex.getMessage().contains("无权修改此项目"));
    }

    @Test
    void updateProject_NotDraftStatus() {
        when(projectMapper.selectById(2L)).thenReturn(submittedProject);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> projectService.updateProject(1L, 2L, request));
        assertTrue(ex.getMessage().contains("仅草稿状态可修改"));
    }

    @Test
    void submitProject_Success() {
        when(projectMapper.selectById(1L)).thenReturn(draftProject);

        projectService.submitProject(1L, 1L);

        verify(projectMapper).updateById(argThat(p ->
                "PENDING_COLLEGE".equals(p.getStatus()) && p.getApplyDate() != null));
    }

    @Test
    void submitProject_NotOwner() {
        when(projectMapper.selectById(1L)).thenReturn(draftProject);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> projectService.submitProject(2L, 1L));
        assertTrue(ex.getMessage().contains("无权提交此项目"));
    }

    @Test
    void submitProject_NotDraft() {
        when(projectMapper.selectById(2L)).thenReturn(submittedProject);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> projectService.submitProject(1L, 2L));
        assertTrue(ex.getMessage().contains("仅草稿状态可提交"));
    }

    @Test
    void submitProject_NotFound() {
        when(projectMapper.selectById(99L)).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> projectService.submitProject(1L, 99L));
        assertTrue(ex.getMessage().contains("项目不存在"));
    }

    @Test
    void getProjectList_WithPagination() {
        Page<ResearchProject> page = new Page<>(1, 10);
        page.setRecords(Collections.singletonList(draftProject));
        page.setTotal(1);
        when(projectMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        PageResult<ResearchProject> result = projectService.getProjectList(1, 10, null, null, null, null);

        assertEquals(1, result.getRecords().size());
        assertEquals(1, result.getTotal());
    }

    @Test
    void getProjectDetail_Success() {
        when(projectMapper.selectById(1L)).thenReturn(draftProject);

        ResearchProject result = projectService.getProjectDetail(1L);

        assertNotNull(result);
        assertEquals("测试项目", result.getProjectName());
    }

    @Test
    void getProjectDetail_NotFound() {
        when(projectMapper.selectById(99L)).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> projectService.getProjectDetail(99L));
        assertTrue(ex.getMessage().contains("项目不存在"));
    }

    @Test
    void getMyProjects_Success() {
        Page<ResearchProject> page = new Page<>(1, 10);
        page.setRecords(Collections.singletonList(draftProject));
        page.setTotal(1);
        when(projectMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        PageResult<ResearchProject> result = projectService.getMyProjects(1, 10, 1L);

        assertEquals(1, result.getRecords().size());
    }
}
