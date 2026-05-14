package com.mingdao.agent.core.spi;

import com.mingdao.agent.core.credential.CredentialManager;

/**
 * Runtime context passed to plugins and MCP tools.
 */
public interface PluginContext {

    /** Resolve a credential by ID, decrypting its properties */
    java.util.Map<String, String> resolveCredential(String credentialId);

    /** Get the credential manager */
    CredentialManager getCredentialManager();

    /** Get a configuration property value */
    String getProperty(String key);

    /** Get a configuration property with default */
    String getProperty(String key, String defaultValue);
}
