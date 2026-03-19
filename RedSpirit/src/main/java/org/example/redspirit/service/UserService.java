// File: src/main/java/org/example/redspirit/service/UserService.java
package org.example.redspirit.service;

import org.example.redspirit.entity.User;

import java.util.List;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 用户登录
     * 
     * @param username 用户名
     * @param password 密码
     * @return 登录成功返回用户对象，失败返回null
     */
    User login(String username, String password);

    /**
     * 用户注册
     * 
     * @param user 用户对象
     * @return 注册成功返回true
     */
    boolean register(User user);

    /**
     * 根据用户名查询用户
     * 
     * @param username 用户名
     * @return 用户对象
     */
    User findByUsername(String username);

    /**
     * 根据ID查询用户
     * 
     * @param uid 用户ID
     * @return 用户对象
     */
    User findById(Integer uid);

    /**
     * 查询所有用户
     * 
     * @return 用户列表
     */
    List<User> findAll();

    /**
     * 更新用户状态
     * 
     * @param uid    用户ID
     * @param status 状态
     * @return 是否成功
     */
    boolean updateStatus(Integer uid, Integer status);

    /**
     * 删除用户
     * 
     * @param uid 用户ID
     * @return 是否成功
     */
    boolean deleteUser(Integer uid);

    /**
     * 检查用户名是否已存在
     * 
     * @param username 用户名
     * @return 存在返回true
     */
    boolean existsByUsername(String username);

    /**
     * 检查邮箱是否已存在
     * 
     * @param email 邮箱
     * @return 存在返回true
     */
    boolean existsByEmail(String email);
}
