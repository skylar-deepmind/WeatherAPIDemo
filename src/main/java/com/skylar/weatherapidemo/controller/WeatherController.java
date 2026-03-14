package com.skylar.weatherapidemo.controller;

import com.skylar.weatherapidemo.dto.WeatherResponseDto;
import com.skylar.weatherapidemo.service.WeatherService;
import com.skylar.weatherapidemo.util.ClientIpResolver;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 天气查询接口入口。
 * <p>
 * 设计意图：
 * - 对外暴露一个简洁稳定的 RESTful API。
 * - 统一接收城市名称参数，并交由服务层完成缓存、限流、三方调用等流程。
 * <p>
 * 实现提示：：
 * 1. 校验请求参数（例如空值、过长、非法字符）。
 * 2. 提取客户端 IP（优先读取反向代理头，必要时退回到 request.getRemoteAddr）。
 * 3. 调用 WeatherService 获取结果。
 * 4. 统一包装响应，保证返回字段稳定。
 * <p>
 * 边界情况与陷阱：
 * - 用户可能传入不存在的城市或景点名称，需返回可读错误。
 * - 反向代理头可能被伪造，需结合部署环境做白名单或可信代理配置。
 * - 需要考虑请求参数编码问题（URL 编码/空格/特殊字符）。
 */
@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    /**
     * 查询指定城市/景点的当前天气信息。
     * <p>
     * 实现提示：：
     * 1. 做参数规范化（trim、大小写、空格处理）。
     * 2. 交由服务层执行完整流程（限流 -> 缓存 -> 三方 API）。
     * 3. 将服务层返回的领域对象映射为 DTO。
     * <p>
     * 边界情况与陷阱：
     * - city 可能为 null 或空字符串。
     * - 城市名包含逗号或国家信息时，要明确你支持的格式。
     */
    @GetMapping
    public ResponseEntity<WeatherResponseDto> getWeather(
            @RequestParam("city") String city,
            HttpServletRequest request
    ) {
        // 1. 获取客户端真实 IP（虽然拦截器里已经拿过一次做限流，但这里拿出来传给 Service，方便后续扩展日志记录）
        String clientIp = ClientIpResolver.resolve(request);

        // 2. 调用核心业务逻辑
        WeatherResponseDto responseDto = weatherService.getWeatherByCity(city, clientIp);

        // 3. 将结果包装成 200 OK 的标准 HTTP 响应并返回
        return ResponseEntity.ok(responseDto);
    }
}
