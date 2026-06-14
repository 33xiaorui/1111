package com.research.management.service;

import com.research.management.dto.LoginRequest;
import com.research.management.dto.PasswordChangeRequest;
import com.research.management.vo.LoginVO;

public interface AuthService {
    LoginVO login(LoginRequest request);
    void logout(Long userId);
    void changePassword(Long userId, PasswordChangeRequest request);
}
