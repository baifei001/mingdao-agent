package com.mingdao.agent.web.controller;

import com.mingdao.agent.common.dto.ApiResponse;
import com.mingdao.agent.core.credential.Credential;
import com.mingdao.agent.core.credential.CredentialManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 凭证管理 REST 控制器
 */
@RestController
@RequestMapping("/api/v1/credentials")
public class CredentialController {

    @Autowired
    private CredentialManager credentialManager;

    @GetMapping
    public ApiResponse<List<Map<String, Object>>> list() {
        List<Credential> credentials = credentialManager.findAll();
        // 解密properties字段以便前端显示
        List<Map<String, Object>> result = credentials.stream().map(cred -> {
            Map<String, Object> map = new java.util.HashMap<>();
            map.put("id", cred.getId());
            map.put("name", cred.getName());
            map.put("type", cred.getType());
            map.put("createdAt", cred.getCreatedAt());
            map.put("updatedAt", cred.getUpdatedAt());
            // 解密properties
            try {
                Map<String, String> props = credentialManager.resolveCredential(cred.getId());
                map.put("properties", props);
            } catch (Exception e) {
                map.put("properties", "{}");
            }
            return map;
        }).collect(Collectors.toList());
        return ApiResponse.ok(result);
    }

    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> getById(@PathVariable("id") String id) {
        return credentialManager.findById(id)
                .map(cred -> {
                    Map<String, Object> map = new java.util.HashMap<>();
                    map.put("id", cred.getId());
                    map.put("name", cred.getName());
                    map.put("type", cred.getType());
                    map.put("createdAt", cred.getCreatedAt());
                    map.put("updatedAt", cred.getUpdatedAt());
                    // 解密properties
                    try {
                        Map<String, String> props = credentialManager.resolveCredential(cred.getId());
                        map.put("properties", props);
                    } catch (Exception e) {
                        map.put("properties", "{}");
                    }
                    return ApiResponse.ok(map);
                })
                .orElse(ApiResponse.error("凭证不存在: " + id));
    }

    @PostMapping
    public ApiResponse<Credential> create(@RequestBody Credential credential) {
        return ApiResponse.ok(credentialManager.save(credential));
    }

    @PutMapping("/{id}")
    public ApiResponse<Credential> update(@PathVariable("id") String id, @RequestBody Credential credential) {
        credential.setId(id);
        return ApiResponse.ok(credentialManager.save(credential));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable("id") String id) {
        credentialManager.delete(id);
        return ApiResponse.ok();
    }
}
