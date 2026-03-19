// File: src/main/java/org/example/redspirit/config/WebConfig.java
package org.example.redspirit.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Web配置类
 * 配置静态资源映射等
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${upload.path:./uploads}")
    private String uploadPath;

    /**
     * 配置静态资源映射
     * 将上传文件目录映射到/uploads/路径
     * 使用与CaseController相同的路径解析逻辑，确保一致性
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 解析上传目录的绝对路径（与CaseController保持一致）
        String resolvedPath = resolveUploadPath(uploadPath);

        // 上传文件的访问路径映射
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + resolvedPath + "/");
    }

    /**
     * 解析上传路径，与CaseController保持完全一致的逻辑
     */
    private String resolveUploadPath(String configuredPath) {
        String pathStr = (configuredPath == null || configuredPath.isBlank()) ? "./uploads" : configuredPath;
        Path path = Paths.get(pathStr);
        if (!path.isAbsolute()) {
            Path homeBase = Paths.get(System.getProperty("user.home"), "redspirit");
            path = homeBase.resolve(path).normalize();
        } else {
            path = path.normalize();
        }
        return path.toString();
    }
}
