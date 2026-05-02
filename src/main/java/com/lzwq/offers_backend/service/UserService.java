package com.lzwq.offers_backend.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lzwq.offers_backend.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserService {
    User getUserByOpenid(String openid);

    User getUserByAlipayOpenid(String alipayOpenid);

    Optional<User> getUserById(Long id);

    User createOrUpdateUser(User user);

    void deleteUser(Long id);

    User updateUserRole(Long userId, String role);

    List<User> getAllUsers();

    User getUserByUsername(String username);

    User passwordLogin(String username, String password);

    User register(String username, String password);

    long getUserCount();

    Page<User> getUsersByPage(String keyword, String status, int pageNum, int pageSize);

    User updateUser(User user);
}
