package com.lab.common.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class LoginVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** JWT 令牌，前端存 localStorage 并在请求头 Authorization 中携带 */
    private String token;

    private Long id;

    private String username;

    private String realName;

    /** 0 学生，1 管理员 */
    private Integer role;

    private String roleName;

    private String studentNo;
}
