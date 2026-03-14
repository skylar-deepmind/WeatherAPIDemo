https://roadmap.sh/projects/weather-api-wrapper-service

# Weather API Wrapper Service Demo

这是一个基于 Spring Boot 的天气查询封装服务 Demo，使用 Visual Crossing Timeline Weather API 作为上游数据源，并在本地用 Redis 做缓存与限流。当前版本已能正常运行并完成基础功能。

## Architecture
```
Client
  |
  v
Spring MVC Controller (WeatherController)
  |
  v
Service Layer (WeatherServiceImpl)
  |        \
  |         --> Redis (Cache + Rate Limit Counter)
  |
  v
External API Client (VisualCrossingClientImpl)
  |
  v
Visual Crossing API
```

## Request Flow
1. 客户端请求 `GET /api/weather?city=Beijing`
2. `RateLimitInterceptor` 读取客户端 IP 并做限流计数
3. `WeatherController` 校验参数并调用 `WeatherService`
4. `WeatherServiceImpl` 优先从 Redis 缓存读取
5. 缓存未命中则调用 `VisualCrossingClientImpl` 请求上游 API
6. 解析上游响应，组装 `WeatherResponseDto`
7. 将结果写入 Redis（默认 12 小时 TTL）
8. 返回标准 JSON 响应

## Features
- 查询城市/景点的当前天气
- Redis 缓存（避免频繁打上游）
- 基于客户端 IP 的限流
- 统一的异常响应结构
- 环境变量集中管理配置

## Tech Stack
- Java 17
- Spring Boot 3
- Redis
- Jackson

## Project Structure
- controller：API 入口
- service：业务逻辑
- client：三方 API 调用
- config：Redis、RestTemplate、限流等配置
- exception：统一异常与处理器
- dto：对外响应数据结构
- util：工具类

## Quick Start
1. 启动 Redis
2. 设置环境变量
- `VISUAL_CROSSING_API_KEY`
- `REDIS_HOST`（默认 `localhost`）
- `REDIS_PORT`（默认 `6379`）
- `REDIS_PASSWORD`（可为空）
- `RATE_LIMIT_PER_MINUTE`（默认 `60`）
3. 运行项目
```bash
./mvnw spring-boot:run
```
4. 发起请求
```bash
curl "http://localhost:8080/api/weather?city=Beijing"
```

## API Response (Example)
```json
{
  "city": "Beijing",
  "description": "Partly cloudy",
  "temperatureCelsius": 22.3,
  "humidity": 56.0,
  "updatedAt": "2026-03-14T10:12:30Z"
}
```

## Common Troubleshooting
- 500 错误 + Redis 连接失败：确认 Redis 已启动并检查 `REDIS_HOST/REDIS_PORT`
- 500 错误 + API Key 未配置：检查 `VISUAL_CROSSING_API_KEY`
- 请求过于频繁返回 429：请降低请求频率或提高 `RATE_LIMIT_PER_MINUTE`

## Notes
- `favicon.ico` 的 404 日志是浏览器自动请求图标导致，可忽略。
- 如果你想扩展功能（例如多日天气、单位切换、缓存策略升级），建议从 `WeatherServiceImpl` 开始。
