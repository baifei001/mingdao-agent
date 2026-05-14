package com.mingdao.agent.core.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mingdao.agent.core.config.MingdaoAgentProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MingdaoApiClient 工厂 — 支持多凭证创建 API 客户端
 */
@Slf4j
@Component
public class MingdaoApiClientFactory {

    private final ObjectMapper objectMapper;
    private final MingdaoAgentProperties defaultProperties;
    private final Map<String, MingdaoApiClient> clientCache = new ConcurrentHashMap<>();

    @Autowired
    public MingdaoApiClientFactory(ObjectMapper objectMapper, MingdaoAgentProperties defaultProperties) {
        this.objectMapper = objectMapper;
        this.defaultProperties = defaultProperties;
    }

    /**
     * 获取默认 API 客户端（使用配置文件中的凭证）
     */
    public MingdaoApiClient getDefaultClient() {
        return getOrCreateClient("default", defaultProperties.getBaseUrl(),
                defaultProperties.getAppKey(), defaultProperties.getAppSecret());
    }

    /**
     * 根据凭证创建或获取 API 客户端
     * @param credentialId 凭证ID
     * @param baseUrl 实例URL
     * @param appKey 应用 Key
     * @param appSecret 应用 Secret
     */
    public MingdaoApiClient getOrCreateClient(String credentialId, String baseUrl, String appKey, String appSecret) {
        return clientCache.computeIfAbsent(credentialId, id -> {
            log.info("创建新的 API 客户端: credentialId={}, baseUrl={}", id, baseUrl);
            MingdaoAgentProperties props = new MingdaoAgentProperties();
            props.setBaseUrl(baseUrl);
            props.setAppKey(appKey);
            props.setAppSecret(appSecret);
            props.setConnectTimeout(defaultProperties.getConnectTimeout());
            props.setReadTimeout(defaultProperties.getReadTimeout());
            props.setMaxRetries(defaultProperties.getMaxRetries());
            return new MingdaoApiClient(objectMapper, props);
        });
    }

    /**
     * 清除指定凭证的客户端缓存
     */
    public void removeClient(String credentialId) {
        clientCache.remove(credentialId);
        log.info("已移除 API 客户端缓存: credentialId={}", credentialId);
    }

    /**
     * 清除所有客户端缓存
     */
    public void clearCache() {
        clientCache.clear();
        log.info("已清除所有 API 客户端缓存");
    }
}
