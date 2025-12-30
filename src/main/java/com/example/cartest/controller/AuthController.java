
package com.example.cartest.controller;//认证模块

import com.example.cartest.dto.LoginRequest;
import com.example.cartest.entity.User;
import com.example.cartest.service.UserService;
import com.example.cartest.util.SessionUtil;
import com.example.cartest.vo.ResultVO;
import jakarta.annotation.Resource;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {

    @Resource
    private UserService userService;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public ResultVO<User> login(@RequestBody LoginRequest loginRequest) {
        // 参数校验
        if (loginRequest.getUsername() == null || loginRequest.getUsername().trim().isEmpty()) {
            return ResultVO.badRequest("用户名不能为空");
        }
        if (loginRequest.getPassword() == null || loginRequest.getPassword().trim().isEmpty()) {
            return ResultVO.badRequest("密码不能为空");
        }

        // 验证用户
        User user = userService.login(loginRequest.getUsername(), loginRequest.getPassword());
        if (user == null) {
            return ResultVO.fail("用户名或密码错误");
        }

        // 设置Session
        SessionUtil.setUser(user);

        // 返回用户信息（不包含密码）
        user.setPassword(null);
        return ResultVO.success("登录成功", user);
    }

    /**
     * 用户登出
     */
    @PostMapping("/logout")
    public ResultVO<String> logout() {
        SessionUtil.clearUser();
        return ResultVO.success("退出成功");
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/current")
    public ResultVO<User> getCurrentUser() {
        User user = SessionUtil.getUser();
        if (user == null) {
            return ResultVO.fail("用户未登录");
        }
        user.setPassword(null); // 不返回密码
        return ResultVO.success("获取成功", user);
    }

    /**
     * 检查登录状态
     */
    @GetMapping("/check")
    public ResultVO<Boolean> checkLogin() {
        boolean isLoggedIn = SessionUtil.isLoggedIn();
        return ResultVO.success("", isLoggedIn);
    }
}
