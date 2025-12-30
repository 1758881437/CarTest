package com.example.cartest.config;

import com.example.cartest.interceptor.AuthInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    private final AuthInterceptor authInterceptor;
    
    public WebConfig(AuthInterceptor authInterceptor) {
        this.authInterceptor = authInterceptor;
    }
    
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/**")      // 拦截所有API
                .addPathPatterns("/parking/**")  // 拦截停车相关页面
                .excludePathPatterns("/api/auth/**") // 放行登录相关API
                .excludePathPatterns("/login.html")  // 放行登录页
                .excludePathPatterns("/static/**");  // 放行静态资源
    }
}