// File: src/main/java/org/example/redspirit/controller/CaseController.java
package org.example.redspirit.controller;

import jakarta.servlet.http.HttpSession;
import org.example.redspirit.common.Result;
import org.example.redspirit.entity.RedCase;
import org.example.redspirit.entity.User;
import org.example.redspirit.service.CaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 案例控制器
 * 处理红色案例相关的增删改查请求
 */
@RestController
@RequestMapping("/api/cases")
public class CaseController {

    @Autowired
    private CaseService caseService;

    // 文件上传路径
    @Value("${upload.path:./uploads}")
    private String uploadPath;

    /**
     * 获取最新案例（首页展示，6条）
     * 
     * @return 案例列表
     */
    @GetMapping("/latest")
    public List<RedCase> getLatestCases() {
        return caseService.getLatestCases(6);
    }

    /**
     * 获取所有已通过的案例
     * 
     * @return 案例列表
     */
    @GetMapping("/approved")
    public Result<List<RedCase>> getAllApprovedCases() {
        List<RedCase> cases = caseService.getAllApprovedCases();
        return Result.success(cases);
    }

    /**
     * 按分类获取案例
     * 
     * @param category 分类
     * @return 案例列表
     */
    @GetMapping("/category/{category}")
    public Result<List<RedCase>> getCasesByCategory(@PathVariable String category) {
        List<RedCase> cases = caseService.getCasesByCategory(category);
        return Result.success(cases);
    }

    /**
     * 搜索案例
     * 
     * @param keyword 关键词
     * @return 案例列表
     */
    @GetMapping("/search")
    public Result<List<RedCase>> searchCases(@RequestParam(required = false) String keyword) {
        List<RedCase> cases = caseService.searchCases(keyword);
        return Result.success(cases);
    }

    /**
     * 获取案例详情
     * 
     * @param id 案例ID
     * @return 案例详情
     */
    @GetMapping("/{id}")
    public Result<RedCase> getCaseDetail(@PathVariable Integer id) {
        RedCase redCase = caseService.findById(id);
        if (redCase != null) {
            return Result.success(redCase);
        }
        return Result.error("案例不存在");
    }

    /**
     * 提交新案例（投稿）
     * 
     * @param redCase 案例信息
     * @param session HTTP会话
     * @return 提交结果
     */
    @PostMapping("/submit")
    public Result<String> submitCase(@RequestBody RedCase redCase, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return Result.unauthorized("请先登录后再投稿");
        }

        // 验证必填字段
        if (redCase.getTitle() == null || redCase.getTitle().trim().isEmpty()) {
            return Result.error("标题不能为空");
        }
        if (redCase.getCategory() == null || redCase.getCategory().trim().isEmpty()) {
            return Result.error("请选择分类");
        }
        if (redCase.getContent() == null || redCase.getContent().trim().isEmpty()) {
            return Result.error("内容不能为空");
        }

        // 设置作者ID和待审核状态
        redCase.setAuthorId(currentUser.getUid());
        redCase.setStatus(0); // 待审核

        boolean success = caseService.submitCase(redCase);
        if (success) {
            return Result.success("投稿成功，请等待管理员审核");
        }
        return Result.error("投稿失败，请稍后重试");
    }

    /**
     * 获取当前用户的投稿记录
     * 
     * @param session HTTP会话
     * @return 投稿列表
     */
    @GetMapping("/my-submissions")
    public Result<List<RedCase>> getMySubmissions(HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return Result.unauthorized("请先登录");
        }

        List<RedCase> cases = caseService.getCasesByAuthor(currentUser.getUid());
        return Result.success(cases);
    }

    /**
     * 文件上传（图片/视频）
     * 
     * @param file    上传的文件
     * @param session HTTP会话
     * @return 文件访问路径
     */
    @PostMapping("/upload")
    public Result<Map<String, String>> uploadFile(@RequestParam("file") MultipartFile file,
            HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return Result.unauthorized("请先登录");
        }

        if (file.isEmpty()) {
            return Result.error("请选择要上传的文件");
        }

        // 文件大小限制已移除，允许大文件上传
        // 如需限制，可通过 application.properties 配置 spring.servlet.multipart.max-file-size

        // 获取文件扩展名
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        // 验证文件类型
        String[] allowedExtensions = { ".jpg", ".jpeg", ".png", ".gif", ".mp4", ".webm" };
        boolean isAllowed = false;
        for (String ext : allowedExtensions) {
            if (extension.toLowerCase().equals(ext)) {
                isAllowed = true;
                break;
            }
        }
        if (!isAllowed) {
            return Result.error("不支持的文件类型，仅支持: jpg, jpeg, png, gif, mp4, webm");
        }

        try {
            // 生成唯一文件名
            String newFileName = UUID.randomUUID().toString() + extension;

            // 确保上传目录存在（使用绝对路径，避免运行目录在临时目录导致路径不存在）
            Path uploadDirPath = resolveUploadDir(uploadPath);

            // 保存文件（使用 NIO，避免文件句柄空指针提示）
            Path destPath = uploadDirPath.resolve(newFileName);
            Files.copy(file.getInputStream(), destPath, StandardCopyOption.REPLACE_EXISTING);

            // 返回访问路径
            Map<String, String> result = new HashMap<>();
            result.put("url", "/uploads/" + newFileName);
            result.put("filename", newFileName);

            return Result.success("上传成功", result);
        } catch (IOException e) {
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 解析并创建上传目录，统一转换为绝对路径，避免硬编码到某个开发者账号。
     * 规则：
     * 1. 如果配置了绝对路径，直接使用。
     * 2. 如果是相对路径（默认 ./uploads），则锚定到用户 home 目录下的 redspirit 目录，避免运行目录落在临时目录导致路径错误。
     *
     * @param configuredPath 配置的上传路径（可能为相对路径）
     * @return 绝对路径
     * @throws IOException 创建目录失败时抛出
     */
    private Path resolveUploadDir(String configuredPath) throws IOException {
        String pathStr = configuredPath == null || configuredPath.isBlank() ? "./uploads" : configuredPath;
        Path path = Paths.get(pathStr);
        if (!path.isAbsolute()) {
            Path homeBase = Paths.get(System.getProperty("user.home"), "redspirit");
            path = homeBase.resolve(path).normalize();
        } else {
            path = path.normalize();
        }
        Files.createDirectories(path);
        return path;
    }

    // =============== 管理员接口 ===============

    /**
     * 获取待审核案例列表（管理员）
     * 
     * @param session HTTP会话
     * @return 待审核案例列表
     */
    @GetMapping("/admin/pending")
    public Result<List<RedCase>> getPendingCases(HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null || !"admin".equals(currentUser.getRole())) {
            return Result.forbidden("无权限访问");
        }

        List<RedCase> cases = caseService.getPendingCases();
        return Result.success(cases);
    }

    /**
     * 获取所有案例（管理员）
     * 
     * @param session HTTP会话
     * @return 所有案例
     */
    @GetMapping("/admin/all")
    public Result<List<RedCase>> getAllCases(HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null || !"admin".equals(currentUser.getRole())) {
            return Result.forbidden("无权限访问");
        }

        List<RedCase> cases = caseService.getAllCases();
        return Result.success(cases);
    }

    /**
     * 审核案例（管理员）
     * 
     * @param id          案例ID
     * @param requestBody 审核请求（包含status字段）
     * @param session     HTTP会话
     * @return 审核结果
     */
    @PostMapping("/admin/review/{id}")
    public Result<String> reviewCase(@PathVariable Integer id,
            @RequestBody Map<String, Integer> requestBody,
            HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null || !"admin".equals(currentUser.getRole())) {
            return Result.forbidden("无权限操作");
        }

        Integer status = requestBody.get("status");
        if (status == null || (status != 1 && status != 2)) {
            return Result.error("无效的审核状态");
        }

        boolean success = caseService.reviewCase(id, status);
        if (success) {
            String statusText = status == 1 ? "通过" : "驳回";
            return Result.success("案例已" + statusText);
        }
        return Result.error("审核操作失败");
    }

    /**
     * 删除案例（管理员）
     * 
     * @param id      案例ID
     * @param session HTTP会话
     * @return 删除结果
     */
    @DeleteMapping("/admin/{id}")
    public Result<String> deleteCase(@PathVariable Integer id, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null || !"admin".equals(currentUser.getRole())) {
            return Result.forbidden("无权限操作");
        }

        boolean success = caseService.deleteCase(id);
        if (success) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }
}
