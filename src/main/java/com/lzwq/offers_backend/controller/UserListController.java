package com.lzwq.offers_backend.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lzwq.offers_backend.common.PageResult;
import com.lzwq.offers_backend.common.Result;
import com.lzwq.offers_backend.entity.User;
import com.lzwq.offers_backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserListController {
    @Autowired
    private UserService userService;

    @GetMapping("/list")
    public Result<PageResult<User>> getUserList(
            @RequestParam(required = false, defaultValue = "") String keyword,
            @RequestParam(required = false, defaultValue = "") String status,
            @RequestParam(required = false, defaultValue = "1") int pageNum,
            @RequestParam(required = false, defaultValue = "10") int pageSize) {
        Page<User> page = userService.getUsersByPage(keyword, status, pageNum, pageSize);
        return Result.success(new PageResult<>(page.getRecords(), page.getTotal(), pageNum, pageSize));
    }
}
