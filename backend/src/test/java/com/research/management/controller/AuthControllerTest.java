package com.research.management.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.research.management.common.TokenStore;
import com.research.management.dto.LoginRequest;
import com.research.management.dto.PasswordChangeRequest;
import com.research.management.entity.SysUser;
import com.research.management.mapper.UserMapper;
import com.research.management.security.JwtTokenProvider;
import com.research.management.service.AuthService;
import com.research.management.vo.LoginVO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @MockBean
    private TokenStore tokenStore;

    @MockBean
    private UserMapper userMapper;

    @Test
    void login_Success() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setUsername("researcher1");
        request.setPassword("123456");

        LoginVO loginVO = new LoginVO();
        loginVO.setToken("mock-token");
        loginVO.setUserId(1L);
        loginVO.setUsername("researcher1");
        loginVO.setRole("RESEARCHER");

        when(authService.login(any(LoginRequest.class))).thenReturn(loginVO);

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.token").value("mock-token"))
                .andExpect(jsonPath("$.data.role").value("RESEARCHER"));
    }

    @Test
    void login_ValidationFailure() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setUsername("");
        request.setPassword("");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().is5xxServerError());
    }

    @Test
    @WithMockUser
    void logout_Success() throws Exception {
        when(jwtTokenProvider.validateToken(any())).thenReturn(true);
        when(jwtTokenProvider.getUserId(any())).thenReturn(1L);
        when(tokenStore.get(any())).thenReturn("valid-token");

        mockMvc.perform(post("/api/auth/logout")
                .header("Authorization", "Bearer mock-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @WithMockUser
    void changePassword_Success() throws Exception {
        PasswordChangeRequest request = new PasswordChangeRequest();
        request.setOldPassword("oldPass");
        request.setNewPassword("newPass123");

        when(jwtTokenProvider.validateToken(any())).thenReturn(true);
        when(jwtTokenProvider.getUserId(any())).thenReturn(1L);
        when(tokenStore.get(any())).thenReturn("valid-token");

        mockMvc.perform(put("/api/auth/password")
                .header("Authorization", "Bearer mock-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void changePassword_Unauthorized() throws Exception {
        PasswordChangeRequest request = new PasswordChangeRequest();
        request.setOldPassword("oldPass");
        request.setNewPassword("newPass123");

        mockMvc.perform(put("/api/auth/password")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser
    void getInfo_Success() throws Exception {
        SysUser user = new SysUser();
        user.setId(1L);
        user.setUsername("researcher1");
        user.setRealName("张三");
        user.setRole("RESEARCHER");
        user.setDepartment("计算机学院");

        when(jwtTokenProvider.validateToken(any())).thenReturn(true);
        when(jwtTokenProvider.getUserId(any())).thenReturn(1L);
        when(jwtTokenProvider.getRole(any())).thenReturn("RESEARCHER");
        when(tokenStore.get(any())).thenReturn("valid-token");
        when(userMapper.selectById(1L)).thenReturn(user);

        mockMvc.perform(get("/api/auth/info")
                .header("Authorization", "Bearer mock-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.role").value("RESEARCHER"))
                .andExpect(jsonPath("$.data.realName").value("张三"));
    }
}
