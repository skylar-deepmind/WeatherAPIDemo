package com.skylar.weatherapidemo;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * WAR 部署的 Servlet 初始化器。
 *
 * 设计意图：
 * - 当项目以 WAR 方式部署到外部 Tomcat 时，提供启动入口。
 *
 * 实现提示：：
 * 1. 若只使用内嵌容器，可忽略此类。
 *
 * 边界情况与陷阱：
 * - 打包方式切换为 JAR 时，此类可保留但不会被使用。
 */
public class ServletInitializer extends SpringBootServletInitializer {

    /**
     * 配置应用源。
     *
     * 实现提示：：
     * 1. 如需自定义启动配置，可在此扩展。
     */
    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(WeatherApiDemoApplication.class);
    }

}
