package com.community.config;

import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 乐观锁配置
 *
 * @author community
 */
@Configuration
public class OptimisticLockerConfig {

    /**
     * 乐观锁插件
     * <p>
     * 使用方式：
     * 1. 实体类中添加 @Version 注解
     * 2. 更新时先查询获取最新版本
     * 3. 更新时自动带上 version 条件
     */
    @Bean
    public MybatisPlusInterceptor optimisticLockerInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new OptimisticLockerInnerInterceptor());
        return interceptor;
    }
}
