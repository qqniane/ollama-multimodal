package com.stu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.stu.dto.*;
import com.stu.entity.GenerationRecord;
import com.stu.entity.User;
import com.stu.exception.BusinessException;
import com.stu.mapper.GenerationRecordMapper;
import com.stu.mapper.UserMapper;
import com.stu.service.UserService;
import com.stu.utils.JwtUtils;
import com.stu.vo.Result;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final GenerationRecordMapper recordMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    public UserServiceImpl(UserMapper userMapper, GenerationRecordMapper recordMapper,
                           PasswordEncoder passwordEncoder, JwtUtils jwtUtils) {
        this.userMapper = userMapper;
        this.recordMapper = recordMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
    }

    @Override
    public Result<?> register(RegisterRequest req) {
        User exist = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, req.getUsername()));
        if (exist != null) {
            throw new BusinessException("用户名已存在");
        }
        User user = new User();
        user.setUsername(req.getUsername());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setPhone(req.getPhone());
        userMapper.insert(user);
        return Result.ok();
    }

    @Override
    public Result<Map<String, String>> login(LoginRequest req) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, req.getUsername()));
        if (user == null || !passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        String token = jwtUtils.generateToken(user.getId(), user.getUsername());
        Map<String, String> data = new HashMap<>();
        data.put("token", token);
        data.put("username", user.getUsername());
        data.put("userId", user.getId().toString());
        return Result.ok(data);
    }

    @Override
    public Result<?> getProfile(Long userId) {
        User user = userMapper.selectById(userId);
        user.setPassword(null);
        return Result.ok(user);
    }

    @Override
    public Result<?> updateProfile(Long userId, UpdateProfileRequest req) {
        User user = userMapper.selectById(userId);
        if (req.getPhone() != null) user.setPhone(req.getPhone());
        if (req.getAvatar() != null) user.setAvatar(req.getAvatar());
        userMapper.updateById(user);
        return Result.ok();
    }

    @Override
    public Result<?> changePassword(Long userId, ChangePasswordRequest req) {
        User user = userMapper.selectById(userId);
        if (!passwordEncoder.matches(req.getOldPassword(), user.getPassword())) {
            throw new BusinessException("旧密码错误");
        }
        user.setPassword(passwordEncoder.encode(req.getNewPassword()));
        userMapper.updateById(user);
        return Result.ok();
    }

    @Override
    public Result<?> getStats(Long userId) {
        Long total = recordMapper.selectCount(
                new LambdaQueryWrapper<GenerationRecord>().eq(GenerationRecord::getUserId, userId));
        Long imageGen = recordMapper.selectCount(
                new LambdaQueryWrapper<GenerationRecord>()
                        .eq(GenerationRecord::getUserId, userId)
                        .eq(GenerationRecord::getType, "IMAGE_GEN"));
        Long textDesc = recordMapper.selectCount(
                new LambdaQueryWrapper<GenerationRecord>()
                        .eq(GenerationRecord::getUserId, userId)
                        .eq(GenerationRecord::getType, "TEXT_DESC"));
        Long mixed = recordMapper.selectCount(
                new LambdaQueryWrapper<GenerationRecord>()
                        .eq(GenerationRecord::getUserId, userId)
                        .eq(GenerationRecord::getType, "MIXED"));
        Map<String, Long> stats = new HashMap<>();
        stats.put("total", total);
        stats.put("imageGen", imageGen);
        stats.put("textDesc", textDesc);
        stats.put("mixed", mixed);
        return Result.ok(stats);
    }
}
