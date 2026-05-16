package com.mingdao.agent.core.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mingdao.agent.common.constant.MingdaoApiConst;
import com.mingdao.agent.common.enums.ErrorCode;
import com.mingdao.agent.common.exception.MingdaoApiException;
import com.mingdao.agent.core.config.MingdaoAgentProperties;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 明道云 OpenAPI HTTP 客户端 — 基于 OkHttp3 封装，支持重试和错误处理
 */
@Slf4j
public class MingdaoApiClient {

    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final MingdaoAgentProperties properties;

    public MingdaoApiClient(ObjectMapper objectMapper, MingdaoAgentProperties properties) {
        this.objectMapper = objectMapper;
        this.properties = properties;
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(Duration.ofSeconds(properties.getConnectTimeout()))
                .readTimeout(Duration.ofSeconds(properties.getReadTimeout()))
                .addInterceptor(new MingdaoRequestInterceptor(properties))
                .build();
    }

    /**
     * 发送 GET 请求
     */
    public JsonNode get(String path, Map<String, String> queryParams) throws MingdaoApiException {
        HttpUrl.Builder urlBuilder = HttpUrl.parse(properties.getBaseUrl() + path).newBuilder();
        if (queryParams != null) {
            queryParams.forEach(urlBuilder::addQueryParameter);
        }
        Request request = new Request.Builder()
                .url(urlBuilder.build())
                .get()
                .build();
        return executeWithRetry(request);
    }

    /**
     * 发送 POST 请求
     */
    public JsonNode post(String path, Object body) throws MingdaoApiException {
        try {
            RequestBody requestBody = RequestBody.create(
                    objectMapper.writeValueAsString(body),
                    MediaType.parse("application/json")
            );
            Request request = new Request.Builder()
                    .url(properties.getBaseUrl() + path)
                    .post(requestBody)
                    .build();
            return executeWithRetry(request);
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            throw new MingdaoApiException(ErrorCode.MINGDAO_API_ERROR, "请求序列化失败: " + e.getMessage(), e);
        }
    }

    /**
     * 发送 PUT 请求
     */
    public JsonNode put(String path, Object body) throws MingdaoApiException {
        try {
            RequestBody requestBody = RequestBody.create(
                    objectMapper.writeValueAsString(body),
                    MediaType.parse("application/json")
            );
            Request request = new Request.Builder()
                    .url(properties.getBaseUrl() + path)
                    .put(requestBody)
                    .build();
            return executeWithRetry(request);
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            throw new MingdaoApiException(ErrorCode.MINGDAO_API_ERROR, "请求序列化失败: " + e.getMessage(), e);
        }
    }

    /**
     * 发送 DELETE 请求
     */
    public JsonNode delete(String path) throws MingdaoApiException {
        Request request = new Request.Builder()
                .url(properties.getBaseUrl() + path)
                .delete()
                .build();
        return executeWithRetry(request);
    }

    /**
     * 带重试的请求执行
     */
    private JsonNode executeWithRetry(Request request) throws MingdaoApiException {
        IOException lastException = null;
        for (int attempt = 1; attempt <= properties.getMaxRetries(); attempt++) {
            try {
                return executeRequest(request);
            } catch (IOException e) {
                lastException = e;
                log.warn("请求失败 (第 {}/{} 次): {} - {}", attempt, properties.getMaxRetries(),
                        request.url(), e.getMessage());
                if (attempt < properties.getMaxRetries()) {
                    try {
                        Thread.sleep(1000L * attempt); // 指数退避
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }
        throw new MingdaoApiException(ErrorCode.MINGDAO_API_ERROR,
                "请求重试耗尽: " + request.url() + " - " + (lastException != null ? lastException.getMessage() : ""), lastException);
    }

    private JsonNode executeRequest(Request request) throws IOException {
        try (Response response = httpClient.newCall(request).execute()) {
            String body = response.body() != null ? response.body().string() : "";
            if (!response.isSuccessful()) {
                throw new MingdaoApiException(
                        ErrorCode.MINGDAO_API_ERROR,
                        "HTTP " + response.code() + ": " + body,
                        response.code(), body
                );
            }
            JsonNode jsonNode = objectMapper.readTree(body);
            // 检查明道云 API 业务错误码 - 使用 success 字段
            if (jsonNode.has("success") && !jsonNode.get("success").asBoolean()) {
                String msg = jsonNode.has("error_msg") ? jsonNode.get("error_msg").asText() : "Unknown API error";
                throw new MingdaoApiException(ErrorCode.MINGDAO_API_ERROR, msg, response.code(), body);
            }
            return jsonNode;
        }
    }
}
