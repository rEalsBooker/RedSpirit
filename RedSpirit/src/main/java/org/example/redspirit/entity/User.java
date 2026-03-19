// File: src/main/java/org/example/redspirit/entity/User.java
package org.example.redspirit.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 用户实体类
 * 对应数据库表 t_user
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    /**
     * 用户ID，主键
     */
    private Integer uid;

    /**
     * 登录账号
     */
    private String username;

    /**
     * 登录密码
     */
    private String password;

    /**
     * 邮箱地址
     */
    private String email;

    /**
     * 角色标识：admin-管理员, user-普通用户
     */
    private String role;

    /**
     * 状态：1-正常, 0-冻结
     */
    private Integer status;

    /**
     * 注册时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}
