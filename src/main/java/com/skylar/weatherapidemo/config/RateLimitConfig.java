package com.skylar.weatherapidemo.config;

import com.skylar.weatherapidemo.config.interceptor.RateLimitInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web 配置：注册限流拦截器。
 *
 * 设计意图：
 * - 将限流逻辑放在请求入口处统一处理。
 * - 避免控制器里散落限流判断。
 *
 * 实现提示：：
 * 1. 注入 RateLimitInterceptor。
 * 2. 设置拦截路径（如 /api/weather/**）。
 * 3. 可排除健康检查或静态资源路径。
 *
 * 边界情况与陷阱：
 * - 过度拦截会影响其他接口的可用性。
 */
@Configuration
public class RateLimitConfig implements WebMvcConfigurer {

    private final RateLimitInterceptor rateLimitInterceptor;

    public RateLimitConfig(RateLimitInterceptor rateLimitInterceptor) {
        this.rateLimitInterceptor = rateLimitInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 将拦截器注册到 Spring MVC 中
        registry.addInterceptor(rateLimitInterceptor)
                // 只拦截天气相关的 API
                .addPathPatterns("/api/weather/**");
        // 如果有健康检查端点 /actuator/health，可以通过 .excludePathPatterns() 排除
    }
}
