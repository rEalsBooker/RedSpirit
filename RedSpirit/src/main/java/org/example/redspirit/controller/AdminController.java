package org.example.redspirit.controller;

import jakarta.servlet.http.HttpSession;
import org.example.redspirit.common.Result;
import org.example.redspirit.entity.RedCase;
import org.example.redspirit.entity.User;
import org.example.redspirit.service.CaseService;
import org.example.redspirit.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private CaseService caseService;

    // ====================== 用户管理 ======================

    @GetMapping("/users")
    public Result<List<User>> getAllUsers(HttpSession session) {
        if (!isAdmin(session)) return Result.forbidden("无权限");
        List<User> users = userService.findAll();
        users.forEach(u -> u.setPassword(null)); // 隐藏密码
        return Result.success(users);
    }

    @PostMapping("/users/{uid}/status")
    public Result<String> toggleUserStatus(@PathVariable Integer uid,
                                           @RequestBody User req,
                                           HttpSession session) {
        if (!isAdmin(session)) return Result.forbidden("无权限");
        User current = (User) session.getAttribute("currentUser");
        if (uid.equals(current.getUid())) {
            return Result.error("不能冻结/解冻自己的账号");
        }
        Integer status = req.getStatus(); // 0冻结 1正常
        boolean success = userService.updateStatus(uid, status);
        return success ? Result.success(status == 0 ? "用户已冻结" : "用户已解冻")
                : Result.error("操作失败");
    }

    @DeleteMapping("/users/{uid}")
    public Result<String> deleteUser(@PathVariable Integer uid, HttpSession session) {
        if (!isAdmin(session)) return Result.forbidden("无权限");
        User current = (User) session.getAttribute("currentUser");
        if (uid.equals(current.getUid())) {
            return Result.error("不能删除自己的账号");
        }
        boolean success = userService.deleteUser(uid);
        return success ? Result.success("用户已删除") : Result.error("删除失败");
    }

    // ====================== 案例审核与管理 ======================

    // 待审核列表
    @GetMapping("/cases/pending")
    public Result<List<RedCase>> getPendingCases(HttpSession session) {
        if (!isAdmin(session)) return Result.forbidden("无权限");
        return Result.success(caseService.getPendingCases());
    }

    // 所有案例列表（用于内容维护）
    @GetMapping("/cases/all")
    public Result<List<RedCase>> getAllCases(HttpSession session) {
        if (!isAdmin(session)) return Result.forbidden("无权限");
        return Result.success(caseService.getAllAdminCases());
    }

    // 审核操作：通过或驳回
    @PostMapping("/cases/{cid}/review")
    public Result<String> reviewCase(@PathVariable Integer cid,
                                     @RequestBody RedCase req,
                                     HttpSession session) {
        if (!isAdmin(session)) return Result.forbidden("无权限");
        Integer status = req.getStatus(); // 1通过 2驳回
        if (status != 1 && status != 2) {
            return Result.error("无效状态");
        }
        boolean success = caseService.reviewCase(cid, status);
        return success ? Result.success(status == 1 ? "案例已通过" : "案例已驳回")
                : Result.error("审核失败");
    }

    // 修改案例（内容维护）
    @PutMapping("/cases/{cid}")
    public Result<String> updateCase(@PathVariable Integer cid,
                                     @RequestBody RedCase redCase,
                                     HttpSession session) {
        if (!isAdmin(session)) return Result.forbidden("无权限");
        redCase.setCid(cid);
        boolean success = caseService.updateByAdmin(redCase);
        return success ? Result.success("修改成功") : Result.error("修改失败");
    }

    // 删除案例
    @DeleteMapping("/cases/{cid}")
    public Result<String> deleteCase(@PathVariable Integer cid, HttpSession session) {
        if (!isAdmin(session)) return Result.forbidden("无权限");
        boolean success = caseService.deleteCase(cid);
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }

    // 权限判断工具方法
    private boolean isAdmin(HttpSession session) {
        User user = (User) session.getAttribute("currentUser");
        return user != null && "admin".equals(user.getRole());
    }
}
