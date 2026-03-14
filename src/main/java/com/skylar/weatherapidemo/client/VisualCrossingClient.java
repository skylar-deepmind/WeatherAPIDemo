package com.skylar.weatherapidemo.client;

/**
 * Visual Crossing API 客户端。
 *
 * 设计意图：
 * - 将三方 API 的调用细节隔离，避免污染业务层。
 * - 便于后续更换天气数据源。
 *
 * 实现提示：：
 * 1. 组装请求 URL 与查询参数（城市名、单位、API Key）。
 * 2. 处理 HTTP 状态码与异常（4xx/5xx）。
 * 3. 解析返回 JSON 为内部对象。
 *
 * 边界情况与陷阱：
 * - 注意三方 API 的限流与配额限制。
 * - 超时设置要合理，避免线程被长时间阻塞。
 */
public interface VisualCrossingClient {

    /**
     * 根据城市名查询天气原始数据。
     *
     * 实现提示：：
     * 1. 对 city 做 URL 编码。
     * 2. 处理响应为空或字段缺失的情况。
     */
    String fetchRawWeather(String city);
}
