package com.mingdao.agent.core.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 明道云 Agent 配置属性
 */
@Data
@ConfigurationProperties(prefix = "mingdao.agent")
public class MingdaoAgentProperties {

    /** 明道云实例基础 URL */
    private String baseUrl = "https://your-instance.mingdaoyun.cn";

    /** 应用 Key */
    private String appKey;

    /** 应用 Secret（用于生成签名） */
    private String appSecret;

    /** HTTP 请求超时（秒） */
    private int connectTimeout = 10;

    /** HTTP 读取超时（秒） */
    private int readTimeout = 30;

    /** 请求重试次数 */
    private int maxRetries = 3;

    /** H2 数据库文件路径 */
    private String h2DataPath = "./data/agent";

    /** 是否启用 MCP 服务端 */
    private boolean mcpEnabled = true;

    /** MCP 服务端口 */
    private int mcpPort = 3000;
}
