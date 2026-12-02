package com.lab.javaee.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 登录用户信息，从 JWT 解析后放入 ThreadLocal，供 Service 层直接取用。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginUser implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String username;

    private String realName;

    /** 0 学生，1 管理员 */
    private Integer role;
}
