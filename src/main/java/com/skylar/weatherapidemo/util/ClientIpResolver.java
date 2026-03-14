package com.skylar.weatherapidemo.util;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 客户端 IP 解析工具。
 * <p>
 * 设计意图：
 * - 统一处理反向代理场景下的 IP 获取逻辑。
 * - 供限流与日志记录使用。
 * <p>
 * 实现提示：：
 * 1. 优先读取 X-Forwarded-For / X-Real-IP 等头部。
 * 2. 如果不存在，回退到 request.getRemoteAddr()。
 * 3. 解析多级代理时取第一个可信 IP。
 * <p>
 * 边界情况与陷阱：
 * - 头部可能被伪造，需要结合部署环境设置可信代理。
 * - IPv6 与 IPv4 的格式差异需要兼容。
 */
public class ClientIpResolver {

    private ClientIpResolver() {
        // 工具类不需要实例化
    }

    /**
     * 获取客户端 IP。
     */
    public static String resolve(HttpServletRequest request) {

        // 优先从反向代理的 Header 中获取
        // 优先读取 X-Forwarded-For
        String ip = request.getHeader("X-Forwarded-For");

        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }

        // 若失败则尝试读取 X-Real-IP
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            // 如果没有代理，直接获取远程地址
            ip = request.getRemoteAddr();
        }

        // 处理多个 IP 逗号拼接的情况（取第一个有效 IP）
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }

        return ip;

    }
}
