package com.lzwq.offers_backend.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lzwq.offers_backend.annotation.RequiresRoles;
import com.lzwq.offers_backend.common.JwtUtils;
import com.lzwq.offers_backend.common.PageResult;
import com.lzwq.offers_backend.common.Result;
import com.lzwq.offers_backend.dto.AuthResponse;
import com.lzwq.offers_backend.entity.User;
import com.lzwq.offers_backend.entity.UserLoginRequest;
import com.lzwq.offers_backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {
    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtils jwtUtils;

    @GetMapping("/openid/{openid}")
    public Result<User> getUserByOpenid(@PathVariable String openid) {
        User user = userService.getUserByOpenid(openid);
        return user != null ? Result.success(user) : Result.error("用户不存在");
    }

    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Long id) {
        return userService.getUserById(id).map(Result::success).orElse(Result.error("用户不存在"));
    }

    @PostMapping("/login")
    public Result<AuthResponse> login(@RequestBody User user) {
        User updatedUser = userService.createOrUpdateUser(user);
        if (updatedUser == null) {
            return Result.error("登录失败");
        }
        return Result.success(buildAuthResponse(updatedUser));
    }

    @DeleteMapping("/{id}")
    @RequiresRoles({"ADMIN"})
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success();
    }

    @GetMapping("/admin/list")
    @RequiresRoles({"ADMIN"})
    public Result<java.util.List<User>> getAllUsers() {
        return Result.success(userService.getAllUsers());
    }

    @PutMapping("/admin/role/{userId}")
    @RequiresRoles({"ADMIN"})
    public Result<User> updateUserRole(@PathVariable Long userId, @RequestParam String role) {
        User updatedUser = userService.updateUserRole(userId, role);
        return updatedUser != null ? Result.success(updatedUser) : Result.error("用户不存在");
    }

    @PostMapping("/password-login")
    public Result<AuthResponse> passwordLogin(@RequestBody UserLoginRequest request) {
        User user = userService.passwordLogin(request.getUsername(), request.getPassword());
        if (user == null) {
            return Result.error("用户名或密码错误，或账号已被禁用");
        }
        return Result.success(buildAuthResponse(user));
    }

    @PostMapping("/register")
    public Result<AuthResponse> register(
            @RequestBody(required = false) UserLoginRequest request,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String password) {
        String finalUsername = request != null && request.getUsername() != null ? request.getUsername() : username;
        String finalPassword = request != null && request.getPassword() != null ? request.getPassword() : password;
        if (finalUsername == null || finalUsername.isEmpty() || finalPassword == null || finalPassword.isEmpty()) {
            return Result.error("用户名和密码不能为空");
        }
        User user = userService.register(finalUsername, finalPassword);
        if (user == null) {
            return Result.error("用户名已存在");
        }
        return Result.success(buildAuthResponse(user));
    }

    @PostMapping("/miniapp/login")
    public Result<AuthResponse> miniAppLogin(@RequestBody UserLoginRequest request) {
        User user;
        if (request.getOpenid() != null) {
            user = new User();
            user.setOpenid(request.getOpenid());
            user.setNickName(request.getNickName());
            user.setAvatarUrl(request.getAvatarUrl());
            user.setGender(request.getGender());
            user = userService.createOrUpdateUser(user);
        } else if (request.getUsername() != null && request.getPassword() != null) {
            user = userService.passwordLogin(request.getUsername(), request.getPassword());
        } else {
            return Result.error("登录参数不完整");
        }

        return user != null ? Result.success(buildAuthResponse(user)) : Result.error("登录失败");
    }

    @GetMapping("/list")
    @RequiresRoles({"ADMIN"})
    public Result<PageResult<User>> getUserList(
            @RequestParam(required = false, defaultValue = "") String keyword,
            @RequestParam(required = false, defaultValue = "") String status,
            @RequestParam(required = false, defaultValue = "1") int pageNum,
            @RequestParam(required = false, defaultValue = "10") int pageSize) {
        Page<User> page = userService.getUsersByPage(keyword, status, pageNum, pageSize);
        return Result.success(new PageResult<>(page.getRecords(), page.getTotal(), pageNum, pageSize));
    }

    @PutMapping
    @RequiresRoles({"ADMIN"})
    public Result<User> updateUser(@RequestBody User user) {
        User updatedUser = userService.updateUser(user);
        return updatedUser != null ? Result.success(updatedUser) : Result.error("用户不存在");
    }

    @PutMapping("/status/{id}")
    @RequiresRoles({"ADMIN"})
    public Result<User> updateUserStatus(@PathVariable Long id, @RequestBody User request) {
        User user = userService.getUserById(id).orElse(null);
        if (user == null) {
            return Result.error("用户不存在");
        }
        user.setStatus(request.getStatus());
        return Result.success(userService.updateUser(user));
    }

    private AuthResponse buildAuthResponse(User user) {
        String token = jwtUtils.generateToken(user.getId(), user.getOpenid() != null ? user.getOpenid() : user.getAlipayOpenid(), user.getRole());
        user.setPassword(null);
        return new AuthResponse(token, user);
    }
}
