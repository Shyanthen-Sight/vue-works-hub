package com.tieedenn.backend.config;

import com.tieedenn.backend.interceptor.AuthInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    @Value("${file.upload-path}")
    private String uploadPath;

    public WebMvcConfig(AuthInterceptor authInterceptor) {
        this.authInterceptor = authInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/error");
    }


    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 只映射预览解压目录（iframe 无法带 Authorization 头，只能匿名访问 /preview/**）。
        // 原始上传文件（upload/zip、upload/image）不对外暴露，下载必须走 /api/files/{fileId}/download 做鉴权。
        String base = Paths.get(uploadPath).toAbsolutePath().normalize().toUri().toString();
        if (!base.endsWith("/")) {
            base = base + "/";
        }
        registry.addResourceHandler("/preview/**")
                .addResourceLocations(base + "preview/");
    }

}
