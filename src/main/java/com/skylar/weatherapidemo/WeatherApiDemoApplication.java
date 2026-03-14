package com.skylar.weatherapidemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Spring Boot 启动类。
 *
 * 设计意图：
 * - 作为应用的入口，负责启动 Spring 容器。
 * - 扫描配置属性类，集中管理环境变量。
 *
 * 实现提示：：
 * 1. 如需要自定义 Banner 或启动日志，可在此配置。
 * 2. 若启用额外模块（如定时任务），可在此添加注解。
 *
 * 边界情况与陷阱：
 * - 关键配置缺失可能导致启动失败，建议在启动阶段校验。
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class WeatherApiDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(WeatherApiDemoApplication.class, args);
    }

}
