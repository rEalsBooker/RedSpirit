// File: src/main/java/org/example/redspirit/service/impl/UserServiceImpl.java
package org.example.redspirit.service.impl;

import org.example.redspirit.entity.User;
import org.example.redspirit.mapper.UserMapper;
import org.example.redspirit.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public User login(String username, String password) {
        User user = userMapper.findByUsername(username);
        if (user != null && user.getPassword().equals(password)) {
            // 检查用户状态是否正常
            if (user.getStatus() == 1) {
                return user;
            }
        }
        return null;
    }

    @Override
    public boolean register(User user) {
        // 检查用户名是否已存在
        if (existsByUsername(user.getUsername())) {
            return false;
        }
        // 检查邮箱是否已存在
        if (user.getEmail() != null && existsByEmail(user.getEmail())) {
            return false;
        }
        // 设置默认值
        if (user.getRole() == null) {
            user.setRole("user");
        }
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        return userMapper.insert(user) > 0;
    }

    @Override
    public User findByUsername(String username) {
        return userMapper.findByUsername(username);
    }

    @Override
    public User findById(Integer uid) {
        return userMapper.findById(uid);
    }

    @Override
    public List<User> findAll() {
        return userMapper.findAll();
    }

    @Override
    public boolean updateStatus(Integer uid, Integer status) {
        return userMapper.updateStatus(uid, status) > 0;
    }

    @Override
    public boolean deleteUser(Integer uid) {
        return userMapper.deleteById(uid) > 0;
    }

    @Override
    public boolean existsByUsername(String username) {
        return userMapper.findByUsername(username) != null;
    }

    @Override
    public boolean existsByEmail(String email) {
        return userMapper.findByEmail(email) != null;
    }
}
