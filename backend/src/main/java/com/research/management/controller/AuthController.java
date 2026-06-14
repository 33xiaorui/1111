package com.research.management.controller;

import com.research.management.common.Result;
import com.research.management.dto.LoginRequest;
import com.research.management.dto.PasswordChangeRequest;
import com.research.management.security.JwtAuthenticationFilter;
import com.research.management.security.JwtTokenProvider;
import com.research.management.service.AuthService;
import com.research.management.vo.LoginVO;
import com.research.management.entity.SysUser;
import com.research.management.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserMapper userMapper;
    private final JwtTokenProvider jwtTokenProvider;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(authService.login(request));
    }

    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        String token = jwtAuthenticationFilter.extractToken(request);
        if (token != null && jwtTokenProvider.validateToken(token)) {
            authService.logout(jwtTokenProvider.getUserId(token));
        }
        return Result.success();
    }

    @PutMapping("/password")
    public Result<Void> changePassword(HttpServletRequest request, @Valid @RequestBody PasswordChangeRequest body) {
        String token = jwtAuthenticationFilter.extractToken(request);
        if (token == null || !jwtTokenProvider.validateToken(token)) return Result.error(401, "未登录");
        Long userId = jwtTokenProvider.getUserId(token);
        authService.changePassword(userId, body);
        return Result.success();
    }

    @GetMapping("/info")
    public Result<LoginVO> info(HttpServletRequest request) {
        String token = jwtAuthenticationFilter.extractToken(request);
        if (token == null || !jwtTokenProvider.validateToken(token)) return Result.error(401, "未登录");
        Long userId = jwtTokenProvider.getUserId(token);
        SysUser user = userMapper.selectById(userId);
        LoginVO vo = new LoginVO();
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setRole(user.getRole());
        vo.setDepartment(user.getDepartment());
        return Result.success(vo);
    }
}
