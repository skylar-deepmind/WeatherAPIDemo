package com.skylar.weatherapidemo.service;

import com.skylar.weatherapidemo.dto.WeatherResponseDto;

/**
 * 天气服务接口。
 *
 * 设计意图：
 * - 抽象业务流程，控制器只依赖接口。
 * - 后续可替换实现（如 mock、不同三方天气源）。
 *
 * 实现提示：：
 * 1. 在实现类中按顺序：限流 -> 缓存查询 -> 三方 API -> 缓存写入。
 * 2. 对返回结构进行统一映射。
 * 3. 记录关键日志（命中缓存、三方 API 耗时等）。
 *
 * 边界情况与陷阱：
 * - 需防止缓存穿透（空值缓存或布隆过滤器等）。
 * - 调用三方 API 失败时要有降级策略或清晰错误提示。
 */
public interface WeatherService {

    /**
     * 获取指定城市/景点的当前天气。
     *
     * 实现提示：：
     * 1. 规范化 city（trim、小写等）。
     * 2. 使用 city 作为缓存 key 的一部分，注意一致性与可读性。
     * 3. 如果三方返回异常，转换为业务异常抛出。
     *
     * 边界情况与陷阱：
     * - city 为空或过长时需快速失败。
     */
    WeatherResponseDto getWeatherByCity(String city, String clientIp);
}
