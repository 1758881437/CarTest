package com.example.cartest.mapper;

import com.example.cartest.entity.User;
import org.apache.ibatis.annotations.*;

@Mapper
public interface UserMapper {

    // ------------------- 你原有保留的方法 -------------------
    /**
     * 根据用户名查询用户（你原来的方法，保留）
     */
    @Select("SELECT id, username, password, real_name as realName, " +
            "role, create_time as createTime, update_time as updateTime, " +
            "status, last_login_time as lastLoginTime " + // 补充User实体的所有字段，避免查询不全
            "FROM user WHERE username = #{username}")
    User findByUsername(@Param("username") String username);

    /**
     * 验证用户名和密码（你原来的方法，保留，建议仅作备用）
     */
    @Select("SELECT id, username, password, real_name as realName, role, " +
            "status, last_login_time as lastLoginTime " + // 补充字段
            "FROM user WHERE username = #{username} AND password = #{password}")
    User validateUser(@Param("username") String username,
                      @Param("password") String password);

    // ------------------- 新增适配UserService的方法（关键） -------------------
    /**
     * 兼容Service/Controller中调用的selectByUsername（映射到你原有findByUsername）
     * 避免改Service代码，直接别名映射
     */
    default User selectByUsername(String username) {
        return findByUsername(username);
    }

    /**
     * 插入用户（注册用）
     */
    @Insert("INSERT INTO user (username, password, real_name, role, status, " +
            "create_time, update_time, last_login_time) " +
            "VALUES (#{username}, #{password}, #{realName}, #{role}, #{status}, " +
            "#{createTime}, #{updateTime}, #{lastLoginTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id") // 自动生成主键ID
    int insert(User user);

    /**
     * 更新最后登录时间（登录用）
     */
    @Update("UPDATE user SET last_login_time = #{lastLoginTime}, " +
            "update_time = #{updateTime} WHERE id = #{id}")
    int updateLoginTime(User user);
}