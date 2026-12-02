package com.lab.javaee;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 实验室设备预约系统 - Spring Boot 版（JavaEE 课程）
 * <p>
 * 启动后接口地址：http://localhost:8080/api/**
 */
@SpringBootApplication
@MapperScan("com.lab.javaee.mapper")
public class LabBookingApplication {

    public static void main(String[] args) {
        SpringApplication.run(LabBookingApplication.class, args);
        System.out.println("""

                ============================================================
                  实验室设备预约系统 后端已启动
                  接口地址 : http://localhost:8080/api
                  健康检查 : http://localhost:8080/api/ping
                  默认账号 : admin / 123456    student / 123456
                ============================================================
                """);
    }
}
