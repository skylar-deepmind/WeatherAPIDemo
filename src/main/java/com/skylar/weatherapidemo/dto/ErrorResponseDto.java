package com.skylar.weatherapidemo.dto;

import java.time.Instant;

/**
 * 统一错误响应 DTO。
 *
 * 设计意图：
 * - 给前端/调用方提供稳定的错误结构。
 * - 方便定位问题（错误码 + 可读信息 + 时间戳）。
 *
 * 实现提示：：
 * 1. 设计错误码体系（如 WEATHER_404、RATE_LIMIT_429）。
 * 2. message 保持简洁明确，避免泄漏敏感内部信息。
 * 3. 增加可选的 traceId 以便日志关联。
 *
 * 边界情况与陷阱：
 * - 不要把第三方原始报错直接返回给用户（可能包含密钥或内部信息）。
 * - message 国际化需求可能在后期出现。
 */
public class ErrorResponseDto {

    private String code;
    private String message;
    private Instant timestamp;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }
}
