package com.example.cartest.util;

import com.example.cartest.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
public class SessionUtil {

    /**
     * 获取当前请求的HttpServletRequest
     */
    private static HttpServletRequest getRequest() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes)
                    RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                return attributes.getRequest();
            }
        } catch (Exception e) {
            System.err.println("❌ 获取HttpServletRequest失败: " + e.getMessage());
        }
        return null;
    }

    /**
     * 设置用户信息到Session
     */
    public static void setUser(User user) {
        HttpServletRequest request = getRequest();
        if (request != null) {
            HttpSession session = request.getSession(true);
            session.setAttribute("user", user);
            session.setAttribute("userId", user.getId());
            session.setAttribute("username", user.getUsername());
            session.setAttribute("role", user.getRole());
            session.setMaxInactiveInterval(30 * 60); // 30分钟超时
            System.out.println("✅ SessionUtil设置用户: " + user.getUsername() + ", Session ID: " + session.getId());
        } else {
            System.err.println("❌ SessionUtil: 无法获取HttpServletRequest");
        }
    }

    /**
     * 从Session获取用户信息
     */
    public static User getUser() {
        HttpServletRequest request = getRequest();
        if (request != null) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                User user = (User) session.getAttribute("user");
                if (user != null) {
                    return user;
                }
            }
        }
        return null;
    }

    /**
     * 检查是否登录
     */
    public static boolean isLoggedIn() {
        return getUser() != null;
    }

    /**
     * 清除Session
     */
    public static void clearUser() {
        HttpServletRequest request = getRequest();
        if (request != null) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.removeAttribute("user");
                session.removeAttribute("userId");
                session.removeAttribute("username");
                session.invalidate();
                System.out.println("✅ SessionUtil清除用户Session");
            }
        }
    }

    /**
     * 获取当前用户ID
     */
    public static Integer getUserId() {
        User user = getUser();
        return user != null ? user.getId() : null;
    }

    /**
     * 获取当前用户名
     */
    public static String getUsername() {
        User user = getUser();
        return user != null ? user.getUsername() : null;
    }

    /**
     * 设置当前用户（别名方法，与setUser相同）
     */
    public static void setCurrentUser(User user) {
        setUser(user);
    }

    /**
     * 获取当前用户（别名方法，与getUser相同）
     */
    public static User getCurrentUser() {
        return getUser();
    }
}