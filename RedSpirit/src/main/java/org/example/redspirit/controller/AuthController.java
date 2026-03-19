// File: src/main/java/org/example/redspirit/controller/AuthController.java
package org.example.redspirit.controller;

import jakarta.servlet.http.HttpSession;
import org.example.redspirit.common.Result;
import org.example.redspirit.entity.User;
import org.example.redspirit.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器
 * 处理用户登录、注册、登出等请求
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    /**
     * 用户登录
     * 
     * @param loginRequest 登录请求体
     * @param session      HTTP会话
     * @return 登录结果
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginRequest,
            HttpSession session) {
        String username = loginRequest.get("username");
        String password = loginRequest.get("password");

        if (username == null || username.trim().isEmpty()) {
            return Result.error("用户名不能为空");
        }
        if (password == null || password.trim().isEmpty()) {
            return Result.error("密码不能为空");
        }

        User user = userService.login(username.trim(), password);
        if (user != null) {
            // 保存用户信息到Session
            session.setAttribute("currentUser", user);

            // 返回用户信息（不包含密码）
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("uid", user.getUid());
            userInfo.put("username", user.getUsername());
            userInfo.put("email", user.getEmail());
            userInfo.put("role", user.getRole());

            return Result.success("登录成功", userInfo);
        } else {
            return Result.error("用户名或密码错误，或账号已被冻结");
        }
    }

    /**
     * 用户注册
     * 
     * @param user    注册用户信息
     * @param session HTTP会话
     * @return 注册结果
     */
    @PostMapping("/register")
    public Result<Map<String, Object>> register(@RequestBody User user, HttpSession session) {
        // 验证必填字段
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            return Result.error("用户名不能为空");
        }
        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            return Result.error("密码不能为空");
        }
        if (user.getUsername().length() < 3 || user.getUsername().length() > 16) {
            return Result.error("用户名长度需为3-16位字符");
        }
        if (user.getPassword().length() < 6) {
            return Result.error("密码长度至少6位");
        }

        // 检查用户名是否已存在
        if (userService.existsByUsername(user.getUsername().trim())) {
            return Result.error("用户名已被使用");
        }

        // 检查邮箱是否已存在
        if (user.getEmail() != null && !user.getEmail().trim().isEmpty()) {
            if (userService.existsByEmail(user.getEmail().trim())) {
                return Result.error("邮箱已被注册");
            }
        }

        // 设置默认角色和状态
        user.setUsername(user.getUsername().trim());
        if (user.getRole() == null || user.getRole().trim().isEmpty()) {
            user.setRole("user");
        }
        user.setStatus(1);

        // 执行注册
        boolean success = userService.register(user);
        if (success) {
            // 注册成功后自动登录
            User registeredUser = userService.findByUsername(user.getUsername());
            session.setAttribute("currentUser", registeredUser);

            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("uid", registeredUser.getUid());
            userInfo.put("username", registeredUser.getUsername());
            userInfo.put("email", registeredUser.getEmail());
            userInfo.put("role", registeredUser.getRole());

            return Result.success("注册成功", userInfo);
        } else {
            return Result.error("注册失败，请稍后重试");
        }
    }

    /**
     * 用户登出
     * 
     * @param session HTTP会话
     * @return 登出结果
     */
    @PostMapping("/logout")
    public Result<String> logout(HttpSession session) {
        session.removeAttribute("currentUser");
        session.invalidate();
        return Result.success("退出登录成功");
    }

    /**
     * 获取当前登录用户信息
     * 
     * @param session HTTP会话
     * @return 用户信息
     */
    @GetMapping("/current")
    public Result<Map<String, Object>> getCurrentUser(HttpSession session) {
        User user = (User) session.getAttribute("currentUser");
        if (user != null) {
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("uid", user.getUid());
            userInfo.put("username", user.getUsername());
            userInfo.put("email", user.getEmail());
            userInfo.put("role", user.getRole());
            return Result.success(userInfo);
        } else {
            return Result.error(401, "未登录");
        }
    }

    /**
     * 检查用户名是否可用
     * 
     * @param username 用户名
     * @return 检查结果
     */
    @GetMapping("/check-username")
    public Result<Boolean> checkUsername(@RequestParam String username) {
        boolean exists = userService.existsByUsername(username);
        if (exists) {
            return Result.error("用户名已被使用");
        }
        return Result.success("用户名可用", true);
    }
}
