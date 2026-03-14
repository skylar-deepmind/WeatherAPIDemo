package com.skylar.weatherapidemo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Redis 缓存配置。
 *
 * 设计意图：
 * - 统一 Redis 连接与序列化设置。
 * - 为缓存读写提供可复用的 Bean。
 *
 * 实现提示：：
 * 1. 通过环境变量读取 Redis 主机、端口、密码等信息。
 * 2. 配置连接工厂（Lettuce/Jedis）。
 * 3. 设置序列化方式（建议使用 JSON，避免 JDK 序列化）。
 *
 * 边界情况与陷阱：
 * - 密码为空时要允许无密码连接。
 * - 注意序列化兼容性，字段变更时需要考虑旧缓存。
 */
@Configuration
public class RedisCacheConfig {

    /**
     * 创建 Redis 连接工厂。
     *
     * 实现提示：：
     * 1. 读取配置并初始化连接信息。
     * 2. 设置连接池参数（最大连接数、超时等）。
     *
     * 边界情况与陷阱：
     * - Redis 不可用时要快速失败或降级。
     */
    @Bean
    public RedisConnectionFactory redisConnectionFactory(AppProperties appProperties) {

        RedisStandaloneConfiguration config = new RedisStandaloneConfiguration();
        config.setHostName(appProperties.getRedisHost());
        config.setPort(appProperties.getRedisPort());

        // 仅当密码不为空时设置密码
        if (appProperties.getRedisPassword() !=null && !appProperties.getRedisPassword().isEmpty()){
            config.setPassword(appProperties.getRedisPassword());
        }

        return new LettuceConnectionFactory(config);
    }

    /**
     * 创建 RedisTemplate，用于缓存读写。
     *
     * 实现提示：：
     * 1. 配置 key/value 的序列化器。
     * 2. 设置连接工厂。
     *
     * 边界情况与陷阱：
     * - 序列化器不一致会导致反序列化失败。
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);

        //Key->StringRedisSerializer
        StringRedisSerializer stringRedisSerializer = new StringRedisSerializer();
        template.setKeySerializer(stringRedisSerializer);
        template.setHashKeySerializer(stringRedisSerializer);

        // Value -> JsonRedisSerializer (支持 Java 时间类型)
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        GenericJackson2JsonRedisSerializer jsonRedisSerializer =
                new GenericJackson2JsonRedisSerializer(objectMapper);
        template.setValueSerializer(jsonRedisSerializer);
        template.setHashValueSerializer(jsonRedisSerializer);

        template.afterPropertiesSet();

        return template;
    }
}
