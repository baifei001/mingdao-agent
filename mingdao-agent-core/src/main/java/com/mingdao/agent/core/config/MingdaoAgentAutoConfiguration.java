package com.mingdao.agent.core.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mingdao.agent.core.api.MingdaoApiClient;
import com.mingdao.agent.core.credential.CredentialManagerImpl;
import com.mingdao.agent.core.mcp.McpEngine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 明道云 Agent 自动配置
 */
@Configuration
@EnableConfigurationProperties(MingdaoAgentProperties.class)
public class MingdaoAgentAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public ObjectMapper objectMapper() {
        return new com.fasterxml.jackson.databind.ObjectMapper()
                .registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule())
                .disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .disable(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    }

    @Bean
    @ConditionalOnMissingBean
    public MingdaoApiClient mingdaoApiClient(ObjectMapper objectMapper, MingdaoAgentProperties properties) {
        return new MingdaoApiClient(objectMapper, properties);
    }

    @Bean
    @ConditionalOnMissingBean
    public McpEngine mcpEngine(ObjectMapper objectMapper) {
        return new McpEngine(objectMapper);
    }
}
