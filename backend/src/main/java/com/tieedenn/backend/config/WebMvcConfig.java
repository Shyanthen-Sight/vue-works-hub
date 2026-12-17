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
        String base = Paths.get(uploadPath).toAbsolutePath().normalize().toUri().toString();
        if (!base.endsWith("/")) {
            base = base + "/";
        }
        registry.addResourceHandler("/preview/**")
                .addResourceLocations(base + "preview/");
        registry.addResourceHandler("/upload/**")
                .addResourceLocations(base);
    }

}
