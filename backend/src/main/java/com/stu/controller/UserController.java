package com.stu.controller;

import com.stu.dto.ChangePasswordRequest;
import com.stu.dto.UpdateProfileRequest;
import com.stu.service.UserService;
import com.stu.utils.FileUtils;
import com.stu.vo.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;
    private final FileUtils fileUtils;

    public UserController(UserService userService, FileUtils fileUtils) {
        this.userService = userService;
        this.fileUtils = fileUtils;
    }

    @GetMapping("/profile")
    public Result<?> getProfile(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return userService.getProfile(userId);
    }

    @PutMapping("/profile")
    public Result<?> updateProfile(HttpServletRequest request, @RequestBody UpdateProfileRequest req) {
        Long userId = (Long) request.getAttribute("userId");
        return userService.updateProfile(userId, req);
    }

    @PutMapping("/password")
    public Result<?> changePassword(HttpServletRequest request, @Valid @RequestBody ChangePasswordRequest req) {
        Long userId = (Long) request.getAttribute("userId");
        return userService.changePassword(userId, req);
    }

    @PostMapping("/avatar")
    public Result<?> uploadAvatar(HttpServletRequest request, @RequestParam("file") MultipartFile file) throws IOException {
        Long userId = (Long) request.getAttribute("userId");
        String url = fileUtils.saveFile(file, "avatars");
        UpdateProfileRequest req = new UpdateProfileRequest();
        req.setAvatar(url);
        return userService.updateProfile(userId, req);
    }

    @GetMapping("/stats")
    public Result<?> getStats(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return userService.getStats(userId);
    }
}
