package com.example.cartest.service;

import com.example.cartest.entity.User;
import com.example.cartest.mapper.UserMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.time.LocalDateTime;

/**
 * 用户服务类（完整可用版）
 * 解决登录、注册、信息查询的核心逻辑
 */
@Service // 必须加这个注解，让Spring识别为服务类
public class UserService {

    @Resource
    private UserMapper userMapper;

    // ------------------- 核心方法1：登录验证（适配你的AuthController） -------------------
    /**
     * 用户登录验证（加密密码校验，和控制器逻辑一致）
     * @param username 用户名
     * @param password 明文密码
     * @return 登录成功的用户（不含密码），失败返回null
     */
    public User login(String username, String password) {
        // 1. 调用Mapper查询用户（注意：这里用selectByUsername，和你控制器里的调用名一致）
        User user = userMapper.selectByUsername(username.toLowerCase());
        if (user == null) {
            return null; // 用户不存在
        }

        // 2. 检查账户状态
        if (user.getStatus() != null && user.getStatus() == 0) {
            return null; // 账户禁用
        }

        // 3. MD5加密验证密码（和控制器里的加密逻辑一致）
        String encryptedPassword = DigestUtils.md5DigestAsHex(password.getBytes());
        if (!encryptedPassword.equals(user.getPassword())) {
            return null; // 密码错误
        }

        // 4. 脱敏：清空密码，避免返回
        user.setPassword(null);
        return user;
    }

    // ------------------- 核心方法2：根据用户名查用户 -------------------
    public User getUserByUsername(String username) {
        User user = userMapper.selectByUsername(username);
        if (user != null) {
            user.setPassword(null); // 不返回密码
        }
        return user;
    }

    // ------------------- 核心方法3：注册用户 -------------------
    public boolean register(User user) {
        // 检查用户名是否已存在
        if (userMapper.selectByUsername(user.getUsername()) != null) {
            return false; // 用户名已存在
        }

        // 密码加密
        String encryptedPassword = DigestUtils.md5DigestAsHex(user.getPassword().getBytes());
        user.setPassword(encryptedPassword);

        // 设置默认值
        user.setCreateTime(LocalDateTime.now());
        user.setStatus(1); // 启用状态
        user.setRole("USER"); // 默认普通用户

        // 插入数据库
        return userMapper.insert(user) > 0;
    }

    // ------------------- 核心方法4：更新最后登录时间 -------------------
    public boolean updateLastLoginTime(Integer userId) {
        if (userId == null || userId <= 0) {
            return false;
        }
        User user = new User();
        user.setId(userId);
        user.setLastLoginTime(LocalDateTime.now());
        return userMapper.updateLoginTime(user) > 0;
    }

    // ------------------- 兼容你原来的authenticate方法（避免改控制器） -------------------
    /**
     * 兼容你原来的authenticate方法，避免控制器代码报错
     */
    public User authenticate(String username, String password) {
        // 直接调用上面的login方法，保持逻辑一致
        return this.login(username, password);
    }
}