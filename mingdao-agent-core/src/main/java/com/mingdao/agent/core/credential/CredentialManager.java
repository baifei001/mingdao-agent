package com.mingdao.agent.core.credential;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Credential manager interface — CRUD and resolution for API credentials.
 */
public interface CredentialManager {

    Credential save(Credential credential);

    Optional<Credential> findById(String id);

    List<Credential> findAll();

    List<Credential> findByType(String type);

    void delete(String id);

    /** Decrypt and return the full credential properties for API calls */
    Map<String, String> resolveCredential(String id);
}
