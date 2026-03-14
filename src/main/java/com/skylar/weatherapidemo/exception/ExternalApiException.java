package com.skylar.weatherapidemo.exception;

/**
 * 第三方 API 调用异常。
 *
 * 设计意图：
 * - 统一封装三方 API 的错误，避免控制器感知细节。
 *
 * 实现提示：：
 * 1. 当三方返回 4xx/5xx 或超时时抛出。
 * 2. 将错误码、状态码等必要信息封装到异常中。
 *
 * 边界情况与陷阱：
 * - 不要把三方响应体完整暴露给用户。
 */
public class ExternalApiException extends RuntimeException {

    public ExternalApiException(String message) {
        super(message);
    }
}
