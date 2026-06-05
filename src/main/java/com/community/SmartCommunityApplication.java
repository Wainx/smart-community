package com.community;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 智慧社区服务管理平台 - 启动类
 *
 * @author community
 */
@SpringBootApplication
@MapperScan("com.community.module.*.mapper")
@EnableAsync
@EnableScheduling
public class SmartCommunityApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartCommunityApplication.class, args);
        System.out.println("============================================");
        System.out.println("   智慧社区服务管理平台启动成功！");
        System.out.println("   接口文档: http://localhost:8080/doc.html");
        System.out.println("============================================");
    }
}
