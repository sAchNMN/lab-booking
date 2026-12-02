package com.lab.javaee.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 只注册一个 BCrypt 编码器 Bean。
 * <p>
 * 注意：这里没有引入 spring-boot-starter-security，
 * 所以不会产生默认的登录页和过滤器链，鉴权完全由自己的 JWT 拦截器负责。
 */
@Configuration
public class PasswordConfig {

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
