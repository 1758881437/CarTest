package com.example.cartest.interceptor;

import com.example.cartest.util.SessionUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 放行登录相关接口和静态资源
        String uri = request.getRequestURI();
        
        // 放行的路径
        if (uri.startsWith("/api/auth/") || 
            uri.startsWith("/login.html") || 
            uri.startsWith("/static/") || 
            uri.startsWith("/css/") || 
            uri.startsWith("/js/") || 
            uri.startsWith("/images/")) {
            return true;
        }
        
        // 检查是否登录
        if (!SessionUtil.isLoggedIn()) {
            // 如果是API请求，返回JSON错误
            if (uri.startsWith("/api/")) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":401,\"msg\":\"请先登录\",\"data\":null}");
            } else {
                // 重定向到登录页
                response.sendRedirect("/login.html");
            }
            return false;
        }
        
        return true;
    }
}