package com.research.management.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.research.management.common.PageResult;
import com.research.management.common.TokenStore;
import com.research.management.dto.ProjectApplyRequest;
import com.research.management.entity.ResearchProject;
import com.research.management.entity.SysUser;
import com.research.management.mapper.UserMapper;
import com.research.management.security.JwtTokenProvider;
import com.research.management.service.ProjectService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProjectService projectService;

    @MockBean
    private UserMapper userMapper;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @MockBean
    private TokenStore tokenStore;

    @BeforeEach
    void setUpSecurity() {
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken("researcher1", null,
                        Collections.singletonList(new SimpleGrantedAuthority("ROLE_RESEARCHER")));
        auth.setDetails(1L);
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @Test
    void createProject_Success() throws Exception {
        ProjectApplyRequest request = new ProjectApplyRequest();
        request.setProjectName("测试项目");
        request.setProjectType("国家自然科学基金");
        request.setBudgetTotal(new BigDecimal("100000"));
        request.setDescription("描述");

        when(jwtTokenProvider.validateToken(any())).thenReturn(true);
        when(tokenStore.get(any())).thenReturn("valid-token");

        mockMvc.perform(post("/api/projects")
                .header("Authorization", "Bearer mock-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(projectService).createProject(anyLong(), any(ProjectApplyRequest.class));
    }

    @Test
    void updateProject_Success() throws Exception {
        ProjectApplyRequest request = new ProjectApplyRequest();
        request.setProjectName("更新项目");
        request.setProjectType("省自然科学基金");
        request.setBudgetTotal(new BigDecimal("200000"));
        request.setDescription("更新描述");

        when(jwtTokenProvider.validateToken(any())).thenReturn(true);
        when(tokenStore.get(any())).thenReturn("valid-token");

        mockMvc.perform(put("/api/projects/1")
                .header("Authorization", "Bearer mock-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(projectService).updateProject(anyLong(), eq(1L), any(ProjectApplyRequest.class));
    }

    @Test
    void getProjectList_ForResearcher() throws Exception {
        SysUser user = new SysUser();
        user.setId(1L);
        user.setRole("RESEARCHER");
        user.setDepartment("计算机学院");

        when(jwtTokenProvider.validateToken(any())).thenReturn(true);
        when(tokenStore.get(any())).thenReturn("valid-token");
        when(userMapper.selectById(anyLong())).thenReturn(user);
        when(projectService.getProjectList(anyInt(), anyInt(), any(), any(), anyLong(), any()))
                .thenReturn(new PageResult<>(Collections.emptyList(), 0, 1, 10));

        mockMvc.perform(get("/api/projects")
                .param("current", "1")
                .param("size", "10")
                .header("Authorization", "Bearer mock-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void getProjectDetail_Success() throws Exception {
        ResearchProject project = new ResearchProject();
        project.setId(1L);
        project.setProjectName("测试项目");

        when(jwtTokenProvider.validateToken(any())).thenReturn(true);
        when(tokenStore.get(any())).thenReturn("valid-token");
        when(projectService.getProjectDetail(1L)).thenReturn(project);

        mockMvc.perform(get("/api/projects/1")
                .header("Authorization", "Bearer mock-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.projectName").value("测试项目"));
    }

    @Test
    void getMyProjects_Success() throws Exception {
        when(jwtTokenProvider.validateToken(any())).thenReturn(true);
        when(tokenStore.get(any())).thenReturn("valid-token");
        when(projectService.getMyProjects(anyInt(), anyInt(), anyLong()))
                .thenReturn(new PageResult<>(Collections.emptyList(), 0, 1, 10));

        mockMvc.perform(get("/api/projects/my")
                .param("current", "1")
                .param("size", "10")
                .header("Authorization", "Bearer mock-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void createProject_Unauthenticated() throws Exception {
        SecurityContextHolder.clearContext();

        ProjectApplyRequest request = new ProjectApplyRequest();
        request.setProjectName("测试");
        request.setProjectType("类型");
        request.setBudgetTotal(new BigDecimal("1000"));

        mockMvc.perform(post("/api/projects")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }
}
