package com.research.management.service.impl;

import com.research.management.common.BusinessException;
import com.research.management.common.TokenStore;
import com.research.management.dto.LoginRequest;
import com.research.management.dto.PasswordChangeRequest;
import com.research.management.entity.SysUser;
import com.research.management.mapper.UserMapper;
import com.research.management.security.JwtTokenProvider;
import com.research.management.vo.LoginVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserMapper userMapper;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtTokenProvider jwtTokenProvider;
    @Mock
    private TokenStore tokenStore;

    @InjectMocks
    private AuthServiceImpl authService;

    private SysUser testUser;

    @BeforeEach
    void setUp() {
        testUser = new SysUser();
        testUser.setId(1L);
        testUser.setUsername("researcher1");
        testUser.setPassword("encodedPassword");
        testUser.setRealName("张三");
        testUser.setRole("RESEARCHER");
        testUser.setDepartment("计算机学院");
        testUser.setStatus(1);
    }

    @Test
    void login_Success() {
        LoginRequest request = new LoginRequest();
        request.setUsername("researcher1");
        request.setPassword("123456");

        when(tokenStore.get("login_fail:researcher1")).thenReturn(null);
        when(userMapper.selectOne(any())).thenReturn(testUser);
        when(passwordEncoder.matches("123456", "encodedPassword")).thenReturn(true);
        when(jwtTokenProvider.generateToken(1L, "researcher1", "RESEARCHER")).thenReturn("mock-token");

        LoginVO result = authService.login(request);

        assertNotNull(result);
        assertEquals("mock-token", result.getToken());
        assertEquals(1L, result.getUserId());
        assertEquals("researcher1", result.getUsername());
        assertEquals("RESEARCHER", result.getRole());
        assertEquals("计算机学院", result.getDepartment());
        verify(tokenStore).delete("login_fail:researcher1");
        verify(tokenStore).set(eq("token:1"), eq("mock-token"), eq(2L), any());
    }

    @Test
    void login_FailTooManyAttempts() {
        LoginRequest request = new LoginRequest();
        request.setUsername("researcher1");
        request.setPassword("123456");

        when(tokenStore.get("login_fail:researcher1")).thenReturn(5);

        BusinessException ex = assertThrows(BusinessException.class, () -> authService.login(request));
        assertTrue(ex.getMessage().contains("登录失败次数过多"));
        verify(userMapper, never()).selectOne(any());
    }

    @Test
    void login_WrongPassword() {
        LoginRequest request = new LoginRequest();
        request.setUsername("researcher1");
        request.setPassword("wrong");

        when(tokenStore.get("login_fail:researcher1")).thenReturn(null);
        when(userMapper.selectOne(any())).thenReturn(testUser);
        when(passwordEncoder.matches("wrong", "encodedPassword")).thenReturn(false);
        when(tokenStore.increment("login_fail:researcher1", 1)).thenReturn(1L);

        BusinessException ex = assertThrows(BusinessException.class, () -> authService.login(request));
        assertTrue(ex.getMessage().contains("用户名或密码错误"));
    }

    @Test
    void login_UserNotFound() {
        LoginRequest request = new LoginRequest();
        request.setUsername("unknown");
        request.setPassword("123456");

        when(tokenStore.get("login_fail:unknown")).thenReturn(null);
        when(userMapper.selectOne(any())).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class, () -> authService.login(request));
        assertTrue(ex.getMessage().contains("用户名或密码错误"));
    }

    @Test
    void login_DisabledAccount() {
        LoginRequest request = new LoginRequest();
        request.setUsername("disabledUser");
        request.setPassword("123456");
        testUser.setStatus(0);

        when(tokenStore.get("login_fail:disabledUser")).thenReturn(null);
        when(userMapper.selectOne(any())).thenReturn(testUser);
        when(passwordEncoder.matches("123456", "encodedPassword")).thenReturn(true);

        BusinessException ex = assertThrows(BusinessException.class, () -> authService.login(request));
        assertTrue(ex.getMessage().contains("账号已禁用"));
    }

    @Test
    void logout_Success() {
        authService.logout(1L);
        verify(tokenStore).delete("token:1");
    }

    @Test
    void changePassword_Success() {
        PasswordChangeRequest request = new PasswordChangeRequest();
        request.setOldPassword("oldPass");
        request.setNewPassword("newPass123");

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(passwordEncoder.matches("oldPass", "encodedPassword")).thenReturn(true);
        when(passwordEncoder.encode("newPass123")).thenReturn("newEncodedPassword");

        authService.changePassword(1L, request);

        verify(userMapper).updateById(testUser);
        assertEquals("newEncodedPassword", testUser.getPassword());
        verify(tokenStore).delete("token:1");
    }

    @Test
    void changePassword_UserNotFound() {
        PasswordChangeRequest request = new PasswordChangeRequest();
        request.setOldPassword("oldPass");
        request.setNewPassword("newPass123");

        when(userMapper.selectById(99L)).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class, () -> authService.changePassword(99L, request));
        assertTrue(ex.getMessage().contains("用户不存在"));
    }

    @Test
    void changePassword_WrongOldPassword() {
        PasswordChangeRequest request = new PasswordChangeRequest();
        request.setOldPassword("wrongOld");
        request.setNewPassword("newPass123");

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(passwordEncoder.matches("wrongOld", "encodedPassword")).thenReturn(false);

        BusinessException ex = assertThrows(BusinessException.class, () -> authService.changePassword(1L, request));
        assertTrue(ex.getMessage().contains("原密码错误"));
    }

    @Test
    void changePassword_NewPasswordTooShort() {
        PasswordChangeRequest request = new PasswordChangeRequest();
        request.setOldPassword("oldPass");
        request.setNewPassword("12345");

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(passwordEncoder.matches("oldPass", "encodedPassword")).thenReturn(true);

        BusinessException ex = assertThrows(BusinessException.class, () -> authService.changePassword(1L, request));
        assertTrue(ex.getMessage().contains("新密码长度不能少于6位"));
    }

    @Test
    void changePassword_NewPasswordSameAsOld() {
        PasswordChangeRequest request = new PasswordChangeRequest();
        request.setOldPassword("oldPass");
        request.setNewPassword("oldPass");

        when(userMapper.selectById(1L)).thenReturn(testUser);
        when(passwordEncoder.matches("oldPass", "encodedPassword")).thenReturn(true);

        BusinessException ex = assertThrows(BusinessException.class, () -> authService.changePassword(1L, request));
        assertTrue(ex.getMessage().contains("新密码不能与原密码相同"));
    }
}
