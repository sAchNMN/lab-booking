package com.lab.javaee.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lab.common.entity.User;
import com.lab.javaee.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 启动时做一次「密码加密迁移」。
 * <p>
 * 场景：schema.sql 里的初始账号可能还是明文，或者从旧系统导入的明文密码。
 * 这里在启动时统一升级成 BCrypt，既保证登录可用，也避免明文落库。
 * 答辩时可以作为「安全加固」的一个小点来讲。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PasswordMigrationRunner implements CommandLineRunner {

    private final UserMapper userMapper;
    private final BCryptPasswordEncoder encoder;

    @Override
    public void run(String... args) {
        try {
            List<User> users = userMapper.selectList(new LambdaQueryWrapper<>());
            int upgraded = 0;
            for (User user : users) {
                String pwd = user.getPassword();
                if (pwd != null && !pwd.startsWith("$2")) {
                    User update = new User();
                    update.setId(user.getId());
                    update.setPassword(encoder.encode(pwd));
                    userMapper.updateById(update);
                    upgraded++;
                }
            }
            if (upgraded > 0) {
                log.info("已将 {} 个账号的明文密码升级为 BCrypt 密文", upgraded);
            }
        } catch (Exception e) {
            // 数据库没启动时不要直接让应用崩溃，给一条能看懂的提示
            log.warn("跳过密码迁移：数据库连接失败，请检查 MySQL 是否启动、"
                    + "application.yml 中的账号密码是否正确。原因：{}", e.getMessage());
        }
    }
}
