package com.skylar.weatherapidemo.dto;

import java.time.Instant;

/**
 * 对外返回的天气响应 DTO。
 *
 * 设计意图：
 * - 与领域模型隔离，稳定对外字段。
 * - 便于后续版本迭代而不影响内部结构。
 *
 * 实现提示：：
 * 1. 明确要对外暴露的字段（温度、湿度、天气描述、更新时间等）。
 * 2. 字段命名保持清晰一致，必要时附加单位说明（例如摄氏度）。
 * 3. 建议使用不可变对象或只保留必要的 setter。
 *
 * 边界情况与陷阱：
 * - 三方 API 可能缺少部分字段，需要设置可为空。
 * - 时间字段注意时区转换与前端显示需求。
 */
public class WeatherResponseDto {

    private String city;
    private String description;
    private Double temperatureCelsius;
    private Double humidity;
    private Instant updatedAt;

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getTemperatureCelsius() {
        return temperatureCelsius;
    }

    public void setTemperatureCelsius(Double temperatureCelsius) {
        this.temperatureCelsius = temperatureCelsius;
    }

    public Double getHumidity() {
        return humidity;
    }

    public void setHumidity(Double humidity) {
        this.humidity = humidity;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
