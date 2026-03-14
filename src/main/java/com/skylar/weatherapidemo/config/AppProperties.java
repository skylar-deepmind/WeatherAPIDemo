package com.skylar.weatherapidemo.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 应用配置属性，统一从环境变量读取。
 *
 * 设计意图：
 * - 将三方 API Key、Redis 连接、限流参数集中管理。
 * - 避免散落在代码中的硬编码。
 *
 * 实现提示：：
 * 1. 在 application.properties 中配置前缀与环境变量映射。
 * 2. 使用 @ConfigurationProperties 绑定字段。
 * 3. 在启动类上启用配置扫描（@ConfigurationPropertiesScan）。
 *
 * 边界情况与陷阱：
 * - 关键配置缺失时应在启动时失败并给出明确提示。
 * - 不要在日志中输出完整密钥。
 */
@Configuration
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private String visualCrossingApiKey;
    private String redisHost;
    private Integer redisPort;
    private String redisPassword;
    private Integer rateLimitPerMinute;

    public String getVisualCrossingApiKey() {
        return visualCrossingApiKey;
    }

    public void setVisualCrossingApiKey(String visualCrossingApiKey) {
        this.visualCrossingApiKey = visualCrossingApiKey;
    }

    public String getRedisHost() {
        return redisHost;
    }

    public void setRedisHost(String redisHost) {
        this.redisHost = redisHost;
    }

    public Integer getRedisPort() {
        return redisPort;
    }

    public void setRedisPort(Integer redisPort) {
        this.redisPort = redisPort;
    }

    public String getRedisPassword() {
        return redisPassword;
    }

    public void setRedisPassword(String redisPassword) {
        this.redisPassword = redisPassword;
    }

    public Integer getRateLimitPerMinute() {
        return rateLimitPerMinute;
    }

    public void setRateLimitPerMinute(Integer rateLimitPerMinute) {
        this.rateLimitPerMinute = rateLimitPerMinute;
    }
}
