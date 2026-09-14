package com.petlife.base.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * <p>
 * RedissonConfig
 * </p>
 *
 * @author han
 * @since 2025/7/21
 */
@Configuration
/*
* Redisson 配置类
* */
public class RedissonConfig {
        @Bean
        public RedissonClient redisClient() {
            //配置
            Config config = new Config();
            config.useSingleServer().setAddress("redis://39.105.134.176:6379").setPassword("123456");
            return Redisson.create(config);
        }
}
