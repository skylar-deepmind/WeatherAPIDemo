package com.skylar.weatherapidemo.config;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

/**
 * RestTemplate 配置。
 *
 * 设计意图：
 * - 提供可注入的 RestTemplate Bean，供三方 API 客户端使用。
 * - 统一超时设置，避免请求无响应导致线程阻塞。
 *
 * 实现提示：：
 * 1. 根据实际情况调整连接超时和读取超时。
 * 2. 可按需添加拦截器（日志、重试、Header 注入）。
 *
 * 边界情况与陷阱：
 * - 超时过长会导致线程堆积；过短可能导致正常请求失败。
 */
@Configuration
public class RestTemplateConfig {

    /**
     * 创建 RestTemplate Bean。
     */
    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder
                .connectTimeout(Duration.ofSeconds(5))
                .readTimeout(Duration.ofSeconds(8))
                .build();
    }
}
