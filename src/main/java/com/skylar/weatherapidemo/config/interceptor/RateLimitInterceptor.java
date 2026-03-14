package com.skylar.weatherapidemo.config.interceptor;

import com.skylar.weatherapidemo.config.AppProperties;
import com.skylar.weatherapidemo.exception.RateLimitExceededException;
import com.skylar.weatherapidemo.util.ClientIpResolver;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.Duration;

/**
 * 基于客户端 IP 的限流拦截器。
 *
 * 设计意图：
 * - 在进入控制器之前阻断过量请求。
 * - 与业务逻辑解耦，统一处理限流。
 *
 * 实现提示：：
 * 1. 解析客户端 IP（可借助工具类）。
 * 2. 根据 IP + 路径 进行限流计数。
 * 3. 超过阈值时抛出自定义异常。
 *
 * 边界情况与陷阱：
 * - 代理场景下 IP 获取不准确会导致误限流。
 * - 计数器存储需考虑并发安全与性能（Redis/本地内存）。
 */
@Component
public class RateLimitInterceptor implements HandlerInterceptor {
    // 这里使用 StringRedisTemplate 是因为限流计数只需简单的字符串/数字操作
    private final StringRedisTemplate stringRedisTemplate;
    private final AppProperties appProperties;

    public RateLimitInterceptor(StringRedisTemplate stringRedisTemplate, AppProperties appProperties) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.appProperties = appProperties;
    }

    /**
     * 在请求进入控制器之前执行限流判断。
     *
     * 实现提示：：
     * 1. 获取客户端 IP（可使用 ClientIpResolver）。
     * 2. 计算当前窗口内请求次数。
     * 3. 超过阈值抛出 RateLimitExceededException。
     *
     * 边界情况与陷阱：
     * - 高并发场景要保证计数的原子性。
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 1. 获取用户真实 IP
        String clientIp = ClientIpResolver.resolve(request);

        // 2. 拼装 Redis Key（例如：rate_limit:192.168.1.100）
        String redisKey = "rate_limit:" + clientIp;

        // 3. 核心限流算法：利用 Redis 的 INCR 原子操作
        Long requestCount = stringRedisTemplate.opsForValue().increment(redisKey);

        // 4. 如果是该 IP 的第一次请求，设置一个 1 分钟的过期时间（固定窗口的起点）
        if (requestCount != null && requestCount == 1) {
            stringRedisTemplate.expire(redisKey, Duration.ofMinutes(1));
        }

        // 5. 校验是否超限
        Integer limit = appProperties.getRateLimitPerMinute();
        if (requestCount != null && requestCount > limit) {
            // 抛出我们之前定义好的异常，GlobalExceptionHandler 会自动将其转换为 429 响应
            throw new RateLimitExceededException("当前 IP 访问频率过高，每分钟限制 " + limit + " 次请求");
        }

        // 放行
        return true;
    }
}
