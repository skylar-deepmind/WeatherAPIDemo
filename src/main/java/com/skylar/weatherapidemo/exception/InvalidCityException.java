package com.skylar.weatherapidemo.exception;

/**
 * 城市参数无效异常。
 *
 * 设计意图：
 * - 当用户输入为空、过长或不符合格式时抛出。
 *
 * 实现提示：：
 * 1. 在参数校验失败时抛出该异常。
 * 2. 在全局异常处理中转换为 400 响应。
 *
 * 边界情况与陷阱：
 * - 不要把原始非法输入直接写入日志或响应中，避免日志污染。
 */
public class InvalidCityException extends RuntimeException {

    public InvalidCityException(String message) {
        super(message);
    }
}
