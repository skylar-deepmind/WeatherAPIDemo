package com.skylar.weatherapidemo.client.impl;

import com.skylar.weatherapidemo.client.VisualCrossingClient;
import com.skylar.weatherapidemo.config.AppProperties;
import com.skylar.weatherapidemo.exception.ExternalApiException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class VisualCrossingClientImpl implements VisualCrossingClient {
    private final AppProperties appProperties;
    private final RestTemplate restTemplate;


    public VisualCrossingClientImpl(AppProperties appProperties, RestTemplate restTemplate) {
        this.appProperties = appProperties;
        this.restTemplate = restTemplate;
    }

    @Override
    public String fetchRawWeather(String city) {



        // 1. 获取配置中的 API Key
        String apiKey = appProperties.getVisualCrossingApiKey();
        if (apiKey == null || apiKey.isEmpty()) {
            throw new RuntimeException("API Key 未配置，请检查环境变量 VISUAL_CROSSING_API_KEY");
        }

        // 2. 优雅地拼装 URL，防止城市名包含空格或特殊字符导致请求失败
        // API 文档参考: https://weather.visualcrossing.com/VisualCrossingWebServices/rest/services/timeline/{city}?unitGroup=metric&key={key}&contentType=json
        String url = UriComponentsBuilder.fromHttpUrl("https://weather.visualcrossing.com/VisualCrossingWebServices/rest/services/timeline/")
                .path(city)
                .queryParam("unitGroup", "metric") // 使用公制单位（摄氏度）
                .queryParam("key", apiKey)
                .queryParam("contentType", "json")
                .toUriString();

        // 3. 发送请求并捕获可能的三方异常
        try {
            // getForObject 会自动发起 GET 请求并把响应体转为 String
            return restTemplate.getForObject(url, String.class);
        } catch (RestClientException e) {
            // 捕获 4xx/5xx 错误，或者超时，统一抛出我们的自定义异常
            throw new ExternalApiException("调用第三方天气 API 失败: " + e.getMessage());
        }
    }
}
