package com.stu.service;

import com.stu.dto.*;
import com.stu.vo.Result;

import java.util.Map;

public interface UserService {
    Result<?> register(RegisterRequest req);
    Result<Map<String, String>> login(LoginRequest req);
    Result<?> getProfile(Long userId);
    Result<?> updateProfile(Long userId, UpdateProfileRequest req);
    Result<?> changePassword(Long userId, ChangePasswordRequest req);
    Result<?> getStats(Long userId);
}
