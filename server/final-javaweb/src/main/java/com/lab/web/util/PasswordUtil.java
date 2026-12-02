package com.lab.web.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码工具。与 Spring Boot 版共用 BCrypt，因此两个系统可以登录同一批账号。
 */
public final class PasswordUtil {

    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();

    private PasswordUtil() {
    }

    public static String encode(String raw) {
        return ENCODER.encode(raw);
    }

    public static boolean matches(String raw, String encoded) {
        if (raw == null || encoded == null) {
            return false;
        }
        // 兼容尚未迁移的明文密码
        if (!encoded.startsWith("$2")) {
            return raw.equals(encoded);
        }
        return ENCODER.matches(raw, encoded);
    }
}
