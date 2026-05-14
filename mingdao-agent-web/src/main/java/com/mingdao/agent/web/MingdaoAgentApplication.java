package com.mingdao.agent.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * 明道云 Agent 应用启动类
 */
@SpringBootApplication(scanBasePackages = {
        "com.mingdao.agent.core",
        "com.mingdao.agent.capability",
        "com.mingdao.agent.plugin.migration",
        "com.mingdao.agent.web"
})
@EnableConfigurationProperties
public class MingdaoAgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(MingdaoAgentApplication.class, args);
    }
}
