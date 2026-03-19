// File: src/main/java/org/example/redspirit/mapper/UserMapper.java
package org.example.redspirit.mapper;

import org.apache.ibatis.annotations.*;
import org.example.redspirit.entity.User;

import java.util.List;

/**
 * 用户Mapper接口
 * 负责用户相关的数据库操作
 */
@Mapper
public interface UserMapper {

    /**
     * 根据用户名查询用户
     * 
     * @param username 用户名
     * @return 用户对象
     */
    @Select("SELECT * FROM t_user WHERE username = #{username}")
    User findByUsername(@Param("username") String username);

    /**
     * 根据ID查询用户
     * 
     * @param uid 用户ID
     * @return 用户对象
     */
    @Select("SELECT * FROM t_user WHERE uid = #{uid}")
    User findById(@Param("uid") Integer uid);

    /**
     * 根据邮箱查询用户
     * 
     * @param email 邮箱
     * @return 用户对象
     */
    @Select("SELECT * FROM t_user WHERE email = #{email}")
    User findByEmail(@Param("email") String email);

    /**
     * 插入新用户
     * 
     * @param user 用户对象
     * @return 影响行数
     */
    @Insert("INSERT INTO t_user (username, password, email, role, status) " +
            "VALUES (#{username}, #{password}, #{email}, #{role}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "uid")
    int insert(User user);

    /**
     * 更新用户信息
     * 
     * @param user 用户对象
     * @return 影响行数
     */
    @Update("UPDATE t_user SET username=#{username}, email=#{email}, " +
            "role=#{role}, status=#{status} WHERE uid=#{uid}")
    int update(User user);

    /**
     * 更新用户密码
     * 
     * @param uid      用户ID
     * @param password 新密码
     * @return 影响行数
     */
    @Update("UPDATE t_user SET password=#{password} WHERE uid=#{uid}")
    int updatePassword(@Param("uid") Integer uid, @Param("password") String password);

    /**
     * 删除用户
     * 
     * @param uid 用户ID
     * @return 影响行数
     */
    @Delete("DELETE FROM t_user WHERE uid = #{uid}")
    int deleteById(@Param("uid") Integer uid);

    /**
     * 查询所有用户（管理员功能）
     * 
     * @return 用户列表
     */
    @Select("SELECT * FROM t_user ORDER BY create_time DESC")
    List<User> findAll();

    /**
     * 根据角色查询用户
     * 
     * @param role 角色标识
     * @return 用户列表
     */
    @Select("SELECT * FROM t_user WHERE role = #{role} ORDER BY create_time DESC")
    List<User> findByRole(@Param("role") String role);

    /**
     * 更新用户状态（冻结/解冻）
     * 
     * @param uid    用户ID
     * @param status 状态
     * @return 影响行数
     */
    @Update("UPDATE t_user SET status=#{status} WHERE uid=#{uid}")
    int updateStatus(@Param("uid") Integer uid, @Param("status") Integer status);
}
