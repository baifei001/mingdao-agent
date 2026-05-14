package com.mingdao.agent.web.controller;

import com.mingdao.agent.common.dto.ApiResponse;
import com.mingdao.agent.core.credential.Credential;
import com.mingdao.agent.core.credential.CredentialManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 凭证管理 REST 控制器
 */
@RestController
@RequestMapping("/api/v1/credentials")
public class CredentialController {

    @Autowired
    private CredentialManager credentialManager;

    @GetMapping
    public ApiResponse<List<Credential>> list() {
        return ApiResponse.ok(credentialManager.findAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<Credential> getById(@PathVariable String id) {
        return credentialManager.findById(id)
                .map(ApiResponse::ok)
                .orElse(ApiResponse.error("凭证不存在: " + id));
    }

    @PostMapping
    public ApiResponse<Credential> create(@RequestBody Credential credential) {
        return ApiResponse.ok(credentialManager.save(credential));
    }

    @PutMapping("/{id}")
    public ApiResponse<Credential> update(@PathVariable String id, @RequestBody Credential credential) {
        credential.setId(id);
        return ApiResponse.ok(credentialManager.save(credential));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable String id) {
        credentialManager.delete(id);
        return ApiResponse.ok();
    }
}
