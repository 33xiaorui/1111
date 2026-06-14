package com.research.management.service.impl;

import com.research.management.common.BusinessException;
import com.research.management.common.TokenStore;
import com.research.management.dto.LoginRequest;
import com.research.management.dto.PasswordChangeRequest;
import com.research.management.entity.SysUser;
import com.research.management.mapper.UserMapper;
import com.research.management.security.JwtTokenProvider;
import com.research.management.service.AuthService;
import com.research.management.vo.LoginVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final TokenStore tokenStore;

    @Override
    public LoginVO login(LoginRequest request) {
        String failKey = "login_fail:" + request.getUsername();
        Object failCount = tokenStore.get(failKey);
        if (failCount != null && Integer.parseInt(failCount.toString()) >= 5) {
            throw new BusinessException("登录失败次数过多，请5分钟后再试");
        }

        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, request.getUsername()));
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            long count = tokenStore.increment(failKey, 1);
            if (count == 1) {
                tokenStore.expire(failKey, 5, TimeUnit.MINUTES);
            }
            throw new BusinessException("用户名或密码错误");
        }

        if (user.getStatus() == 0) {
            throw new BusinessException("账号已禁用");
        }

        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername(), user.getRole());
        tokenStore.set("token:" + user.getId(), token, 2, TimeUnit.HOURS);
        tokenStore.delete(failKey);

        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setRole(user.getRole());
        vo.setDepartment(user.getDepartment());
        return vo;
    }

    @Override
    public void logout(Long userId) {
        tokenStore.delete("token:" + userId);
    }

    @Override
    public void changePassword(Long userId, PasswordChangeRequest request) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        if (request.getNewPassword() == null || request.getNewPassword().length() < 6) {
            throw new BusinessException("新密码长度不能少于6位");
        }
        if (request.getNewPassword().equals(request.getOldPassword())) {
            throw new BusinessException("新密码不能与原密码相同");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userMapper.updateById(user);
        tokenStore.delete("token:" + userId);
    }
}
