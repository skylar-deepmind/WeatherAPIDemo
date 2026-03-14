package com.skylar.weatherapidemo.exception;

/**
 * 请求超过限流阈值异常。
 *
 * 设计意图：
 * - 当单位时间内请求过多时抛出。
 *
 * 实现提示：：
 * 1. 在 RateLimitInterceptor 中检测并抛出。
 * 2. 全局异常处理返回 429。
 *
 * 边界情况与陷阱：
 * - 频繁触发的异常要避免大量日志写入影响性能。
 */
public class RateLimitExceededException extends RuntimeException {

    public RateLimitExceededException(String message) {
        super(message);
    }
}
