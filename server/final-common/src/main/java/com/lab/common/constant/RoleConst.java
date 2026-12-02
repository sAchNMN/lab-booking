package com.lab.common.constant;

/**
 * 角色常量。0 = 学生，1 = 管理员。
 * 用 tinyint 而不是角色表，是为了让 JavaWeb 课的 JDBC 示例保持简单；
 * 真实项目应拆成 user / role / user_role 三张表（答辩可主动提这一点）。
 */
public final class RoleConst {

    public static final int STUDENT = 0;
    public static final int ADMIN = 1;

    private RoleConst() {
    }

    public static boolean isAdmin(Integer role) {
        return role != null && role == ADMIN;
    }
}
