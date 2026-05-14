package com.mingdao.agent.web.controller;

import com.mingdao.agent.common.dto.ApiResponse;
import com.mingdao.agent.common.enums.ErrorCode;
import com.mingdao.agent.common.exception.MingdaoApiException;
import com.mingdao.agent.core.api.endpoint.AppApi;
import com.mingdao.agent.core.credential.Credential;
import com.mingdao.agent.core.credential.CredentialManager;
import com.mingdao.agent.core.config.MingdaoAgentProperties;
import com.mingdao.agent.core.field.FieldTypeRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 系统初始化引导控制器
 */
@RestController
@RequestMapping("/api/v1/setup")
public class SetupController {

    @Autowired
    private CredentialManager credentialManager;

    @Autowired
    private AppApi appApi;

    @Autowired
    private FieldTypeRegistry fieldTypeRegistry;

    /**
     * 检测系统是否已完成初始配置
     */
    @GetMapping("/status")
    public ApiResponse<Map<String, Object>> getStatus() {
        List<Credential> credentials = credentialManager.findByType("mingdao_token");
        boolean configured = !credentials.isEmpty();
        return ApiResponse.ok(Map.of(
                "configured", configured,
                "credentialCount", credentials.size()
        ));
    }

    /**
     * 保存初始配置（创建凭证）
     */
    @PostMapping("/save")
    public ApiResponse<Credential> saveSetup(@RequestBody Map<String, String> request) {
        String name = request.getOrDefault("name", "默认连接");
        String baseUrl = request.get("baseUrl");
        String apiToken = request.get("apiToken");

        if (baseUrl == null || baseUrl.isBlank()) {
            return ApiResponse.error("实例 URL 不能为空");
        }
        if (apiToken == null || apiToken.isBlank()) {
            return ApiResponse.error("API Token 不能为空");
        }

        // 组装凭证属性 JSON
        String properties = String.format("{\"api_token\":\"%s\",\"base_url\":\"%s\"}",
                apiToken.replaceAll("\"", "\\\""),
                baseUrl.replaceAll("\"", "\\\""));

        Credential credential = new Credential();
        credential.setName(name);
        credential.setType("mingdao_token");
        credential.setProperties(properties);

        Credential saved = credentialManager.save(credential);
        return ApiResponse.ok(saved);
    }

    /**
     * 测试明道云连接
     */
    @PostMapping("/test")
    public ApiResponse<Map<String, Object>> testConnection(@RequestBody Map<String, String> request) {
        String baseUrl = request.get("baseUrl");
        String apiToken = request.get("apiToken");

        if (baseUrl == null || baseUrl.isBlank() || apiToken == null || apiToken.isBlank()) {
            return ApiResponse.error("URL 和 Token 不能为空");
        }

        try {
            // 临时创建凭证用于测试
            String properties = String.format("{\"api_token\":\"%s\",\"base_url\":\"%s\"}",
                    apiToken.replaceAll("\"", "\\\""),
                    baseUrl.replaceAll("\"", "\\\""));
            Credential testCred = new Credential("test", "测试", "mingdao_token", properties);
            credentialManager.save(testCred);

            // 尝试调用 API
            com.fasterxml.jackson.databind.JsonNode result = appApi.listApps();
            int appCount = result.has("data") && result.get("data").isArray()
                    ? result.get("data").size() : 0;

            // 清理测试凭证
            credentialManager.delete("test");

            return ApiResponse.ok(Map.of(
                    "success", true,
                    "message", "连接成功",
                    "appCount", appCount,
                    "fieldTypeCount", fieldTypeRegistry.getAll().size()
            ));
        } catch (Exception e) {
            // 清理测试凭证
            try { credentialManager.delete("test"); } catch (Exception ignored) {}
            return ApiResponse.ok(Map.of(
                    "success", false,
                    "message", "连接失败: " + e.getMessage()
            ));
        }
    }
}
