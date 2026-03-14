package com.skylar.weatherapidemo.exception;

import com.skylar.weatherapidemo.dto.ErrorResponseDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;


/**
 * 全局异常处理器。
 * <p>
 * 设计意图：
 * - 统一错误响应结构。
 * - 屏蔽内部异常细节，提供可读的错误信息。
 * <p>
 * 实现提示：：
 * 1. 为不同异常返回不同 HTTP 状态码。
 * 2. 记录必要日志（但不要记录敏感信息）。
 * 3. 生成 ErrorResponseDto 并返回。
 * <p>
 * 边界情况与陷阱：
 * - 避免捕获后吞掉异常导致无法定位问题。
 * - 不要将堆栈信息返回给客户端。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理城市参数无效异常。
     * <p>
     * 实现提示：：
     * 1. 返回 400 状态码。
     * 2. 错误码示例：WEATHER_400_INVALID_CITY。
     * <p>
     * 边界情况与陷阱：
     * - 不要回显用户的原始输入，避免日志或响应污染。
     */
    @ExceptionHandler(InvalidCityException.class)
    public ResponseEntity<ErrorResponseDto> handleInvalidCity(InvalidCityException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(buildError("WEATHER_400_INVALID_CITY", ex.getMessage()));
    }

    /**
     * 处理限流异常。
     * <p>
     * 实现提示：：
     * 1. 返回 429 状态码。
     * 2. 可在响应头中加入重试时间提示（Retry-After）。
     * <p>
     * 边界情况与陷阱：
     * - 避免为每次限流都打 ERROR 日志，可降级为 WARN。
     */
    @ExceptionHandler(RateLimitExceededException.class)
    public ResponseEntity<ErrorResponseDto> handleRateLimit(RateLimitExceededException ex) {
        return ResponseEntity
                .status(HttpStatus.TOO_MANY_REQUESTS)
                .header("Retry-After", "60")
                .body(buildError("RATE_LIMIT_429", ex.getMessage()));
    }

    /**
     * 处理第三方 API 调用异常。
     * <p>
     * 实现提示：：
     * 1. 根据异常类型返回 502/503 等状态码。
     * 2. 错误码示例：WEATHER_502_UPSTREAM。
     * <p>
     * 边界情况与陷阱：
     * - 不要把上游响应体完整返回给客户端。
     */
    @ExceptionHandler(ExternalApiException.class)
    public ResponseEntity<ErrorResponseDto> handleExternalApi(ExternalApiException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_GATEWAY)
                .body(buildError("WEATHER_502_UPSTREAM", ex.getMessage()));
    }

    /**
     * 兜底异常处理。
     * <p>
     * 实现提示：：
     * 1. 返回 500 状态码。
     * 2. 记录完整堆栈到日志，响应只返回简要信息。
     * <p>
     * 边界情况与陷阱：
     * - 避免把内部异常信息泄露给外部用户。
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> handleGeneric(Exception ex) {
        // 在生产环境中，这里通常会结合日志框架（如 slf4j）记录 ex 的完整堆栈
//        ex.printStackTrace();
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(buildError("INTERNAL_500", "系统内部异常，请稍后重试"));
    }

    /**
     * 组装统一错误响应。
     * <p>
     * 实现提示：：
     * 1. 填充错误码、错误信息与时间戳。
     * <p>
     * 边界情况与陷阱：
     * - message 不要包含敏感信息（如 API Key、内部路径）。
     */
    private ErrorResponseDto buildError(String code, String message) {
        ErrorResponseDto error = new ErrorResponseDto();
        error.setCode(code);
        error.setMessage(message);
        error.setTimestamp(Instant.now());

        return error;
    }
}
