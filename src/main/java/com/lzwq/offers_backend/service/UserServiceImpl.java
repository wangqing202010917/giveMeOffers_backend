package com.lzwq.offers_backend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lzwq.offers_backend.common.PasswordUtils;
import com.lzwq.offers_backend.entity.User;
import com.lzwq.offers_backend.enums.RoleEnum;
import com.lzwq.offers_backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserRepository userRepository;

    @Override
    public User getUserByOpenid(String openid) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("openid", openid);
        return userRepository.selectOne(wrapper);
    }

    @Override
    public User getUserByAlipayOpenid(String alipayOpenid) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("alipay_openid", alipayOpenid);
        return userRepository.selectOne(wrapper);
    }

    @Override
    public Optional<User> getUserById(Long id) {
        return Optional.ofNullable(userRepository.selectById(id));
    }

    @Override
    public User createOrUpdateUser(User user) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        if (user.getOpenid() != null) {
            wrapper.eq("openid", user.getOpenid());
        } else if (user.getAlipayOpenid() != null) {
            wrapper.eq("alipay_openid", user.getAlipayOpenid());
        } else if (user.getUsername() != null) {
            wrapper.eq("username", user.getUsername());
        } else {
            return null;
        }

        User existingUser = userRepository.selectOne(wrapper);
        if (existingUser != null) {
            existingUser.setNickName(user.getNickName());
            existingUser.setAvatarUrl(user.getAvatarUrl());
            existingUser.setGender(user.getGender());
            if (user.getAlipayOpenid() != null) {
                existingUser.setAlipayOpenid(user.getAlipayOpenid());
            }
            if (user.getOpenid() != null) {
                existingUser.setOpenid(user.getOpenid());
            }
            if (user.getUsername() != null) {
                existingUser.setUsername(user.getUsername());
            }
            if (user.getPassword() != null) {
                existingUser.setPassword(PasswordUtils.encode(user.getPassword()));
            }
            if (user.getPhone() != null) {
                existingUser.setPhone(user.getPhone());
            }
            if (user.getEmail() != null) {
                existingUser.setEmail(user.getEmail());
            }
            if (user.getStatus() != null) {
                existingUser.setStatus(user.getStatus());
            }
            if (user.getRole() != null) {
                existingUser.setRole(user.getRole());
            }
            existingUser.setUpdateTime(new Date());
            userRepository.updateById(existingUser);
            return existingUser;
        }

        if (user.getPassword() != null) {
            user.setPassword(PasswordUtils.encode(user.getPassword()));
        }
        if (user.getRole() == null) {
            user.setRole(RoleEnum.USER.getValue());
        }
        if (user.getStatus() == null) {
            user.setStatus("ENABLED");
        }
        Date now = new Date();
        user.setCreateTime(now);
        user.setUpdateTime(now);
        userRepository.insert(user);
        return user;
    }

    @Override
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    @Override
    public User updateUserRole(Long userId, String role) {
        User user = userRepository.selectById(userId);
        if (user != null && (RoleEnum.USER.getValue().equals(role) || RoleEnum.ADMIN.getValue().equals(role))) {
            user.setRole(role);
            user.setUpdateTime(new Date());
            userRepository.updateById(user);
        }
        return user;
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.selectList(null);
    }

    @Override
    public User getUserByUsername(String username) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("username", username);
        return userRepository.selectOne(wrapper);
    }

    @Override
    public User passwordLogin(String username, String password) {
        User user = getUserByUsername(username);
        if (user == null || "DISABLED".equals(user.getStatus())) {
            return null;
        }
        return PasswordUtils.matches(password, user.getPassword()) ? user : null;
    }

    @Override
    public User register(String username, String password) {
        if (getUserByUsername(username) != null) {
            return null;
        }
        User user = new User();
        user.setUsername(username);
        user.setNickName(username);
        user.setPassword(PasswordUtils.encode(password));
        user.setRole(userRepository.selectCount(null) == 0 ? RoleEnum.ADMIN.getValue() : RoleEnum.USER.getValue());
        user.setStatus("ENABLED");
        Date now = new Date();
        user.setCreateTime(now);
        user.setUpdateTime(now);
        userRepository.insert(user);
        return user;
    }

    @Override
    public long getUserCount() {
        return userRepository.selectCount(null);
    }

    @Override
    public Page<User> getUsersByPage(String keyword, String status, int pageNum, int pageSize) {
        Page<User> page = new Page<>(pageNum, pageSize);
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like("username", keyword)
                    .or().like("nick_name", keyword)
                    .or().like("phone", keyword)
                    .or().like("email", keyword));
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("create_time");
        return userRepository.selectPage(page, wrapper);
    }

    @Override
    public User updateUser(User user) {
        if (user == null || user.getId() == null) {
            return null;
        }
        User existingUser = userRepository.selectById(user.getId());
        if (existingUser == null) {
            return null;
        }
        existingUser.setNickName(user.getNickName());
        existingUser.setPhone(user.getPhone());
        existingUser.setEmail(user.getEmail());
        existingUser.setRole(user.getRole());
        existingUser.setStatus(user.getStatus());
        existingUser.setUpdateTime(new Date());
        userRepository.updateById(existingUser);
        return existingUser;
    }
}
