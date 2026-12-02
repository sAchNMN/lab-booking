package com.lab.javaee.security;

import com.lab.common.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 工具类。
 * <p>
 * 为什么用 JWT 而不是 Session：前后端分离后，前端跨域、多端访问，
 * 服务端无状态更易水平扩展。JavaWeb 模块里我保留了 Session 方案，
 * 正好形成「有状态 vs 无状态」的对比（答辩可直接讲这一点）。
 */
@Component
public class JwtUtil {

    @Value("${lab.jwt.secret}")
    private String secret;

    @Value("${lab.jwt.expire}")
    private long expire;

    private SecretKey key() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String generate(User user) {
        Date now = new Date();
        return Jwts.builder()
                .subject(String.valueOf(user.getId()))
                .claim("username", user.getUsername())
                .claim("realName", user.getRealName())
                .claim("role", user.getRole())
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expire))
                .signWith(key())
                .compact();
    }

    /**
     * 解析 token，非法或过期返回 null。
     */
    public LoginUser parse(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(key())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            LoginUser user = new LoginUser();
            user.setId(Long.valueOf(claims.getSubject()));
            user.setUsername(claims.get("username", String.class));
            user.setRealName(claims.get("realName", String.class));
            user.setRole(claims.get("role", Integer.class));
            return user;
        } catch (Exception e) {
            return null;
        }
    }
}
