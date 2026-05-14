package com.mingdao.agent.web.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * SpringDoc OpenAPI 配置
 */
@Configuration
public class SpringDocConfig {

    @Bean
    public OpenAPI mingdaoAgentOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Mingdao Agent API")
                        .description("明道云 Agent 工具框架 REST API")
                        .version("1.0.0"));
    }
}
