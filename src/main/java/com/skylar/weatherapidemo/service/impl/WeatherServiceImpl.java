package com.skylar.weatherapidemo.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.skylar.weatherapidemo.client.VisualCrossingClient;
import com.skylar.weatherapidemo.dto.WeatherResponseDto;
import com.skylar.weatherapidemo.exception.ExternalApiException;
import com.skylar.weatherapidemo.exception.InvalidCityException;
import com.skylar.weatherapidemo.service.WeatherService;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

/**
 * 天气服务实现。
 * <p>
 * 设计意图：
 * - 组合缓存、限流、三方 API 调用等具体逻辑。
 * - 作为应用核心业务流程入口。
 * - [查缓存 -> 有就返回 -> 没有就查三方 -> 解析结果 -> 存入缓存 -> 返回]
 * <p>
 * 实现提示：：
 * 1. 调用限流组件，检查 clientIp 是否超过阈值。(已经利用interceptor实现)
 * 2. 先查 Redis 缓存（命中则直接返回）。
 * 3. 未命中则调用 Visual Crossing API。
 * 4. 解析三方响应并写入缓存，设置合理 TTL（如 12 小时）。
 * <p>
 * 边界情况与陷阱：
 * - 三方 API 超时或 5xx 时要给出友好的错误。
 * - 需要避免缓存击穿：高并发下可考虑锁或短期空值缓存。
 */
@Service
public class WeatherServiceImpl implements WeatherService {

    private final VisualCrossingClient weatherClient;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper; // Spring Boot 自动配置的 JSON 处理工具

    public WeatherServiceImpl(VisualCrossingClient weatherClient,
                              RedisTemplate<String, Object> redisTemplate,
                              ObjectMapper objectMapper) {
        this.weatherClient = weatherClient;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    /**
     * 获取指定城市/景点的当前天气。
     *
     * 实现提示：：
     * 1. 调用限流组件校验 clientIp。
     * 2. 查询 Redis 缓存并处理命中/未命中分支。
     * 3. 调用三方 API 并解析结果。
     * 4. 写入缓存并设置 TTL。
     *
     * 边界情况与陷阱：
     * - 同一 city 的高并发请求需要处理缓存击穿问题。
     * - clientIp 可能为空（代理或测试环境），需给出默认策略。
     */
    public WeatherResponseDto getWeatherByCity(String city, String clientIp) {
        // 1. 参数清洗与校验
        if (city == null || city.trim().isEmpty()) {
            throw new InvalidCityException("城市名称不能为空");
        }
        // 统一转成小写并去除首尾空格，防止 "Beijing" 和 "beijing " 在 Redis 里存成两份
        String normalizedCity = city.trim().toLowerCase();

        // 2. 尝试从 Redis 缓存中获取
        String cacheKey = "weather:" + normalizedCity;
        Object cachedData = redisTemplate.opsForValue().get(cacheKey);

        if (cachedData != null) {
            // 缓存命中！因为我们配置了 JSON 序列化器，这里实际上反序列化成了一个 LinkedHashMap
            // 我们需要将它安全地转回 WeatherResponseDto 对象
            return objectMapper.convertValue(cachedData, WeatherResponseDto.class);
        }

        // 3. 缓存未命中，调用第三方 API 抓取原始数据
        String rawJsonData = weatherClient.fetchRawWeather(normalizedCity);

        // 4. 解析庞大的第三方 JSON，提取我们需要的那几个字段
        WeatherResponseDto responseDto = parseRawJsonToDto(normalizedCity, rawJsonData);

        // 5. 存入 Redis 缓存，设置 12 小时过期
        redisTemplate.opsForValue().set(cacheKey, responseDto, Duration.ofHours(12));

        return responseDto;
    }

    /**
     * 内部辅助方法：解析第三方返回的 JSON
     */
    private WeatherResponseDto parseRawJsonToDto(String city, String rawJsonData) {
        try {
            // 将字符串转为可遍历的 JSON 树状节点
            JsonNode rootNode = objectMapper.readTree(rawJsonData);

            // Visual Crossing 的当前天气数据通常在 currentConditions 节点下
            JsonNode current = rootNode.path("currentConditions");
            if (current.isMissingNode()) {
                throw new ExternalApiException("第三方 API 返回的数据格式异常，缺少 currentConditions 节点");
            }

            WeatherResponseDto dto = new WeatherResponseDto();
            // 首字母大写处理一下城市名显得更正式
            dto.setCity(city.substring(0, 1).toUpperCase() + city.substring(1));
            // 提取温度和湿度
            dto.setTemperatureCelsius(current.path("temp").asDouble());
            dto.setHumidity(current.path("humidity").asDouble());
            // 提取天气描述（如 "Partly cloudy"）
            dto.setDescription(current.path("conditions").asText());
            dto.setUpdatedAt(Instant.now());

            return dto;
        } catch (JsonProcessingException e) {
            throw new ExternalApiException("解析第三方天气数据失败");
        }
    }
}
