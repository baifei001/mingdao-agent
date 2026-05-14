package com.mingdao.agent.core.credential;

import java.time.LocalDateTime;

/**
 * Credential entity — stores encrypted API credentials for Mingdao connections.
 */
public class Credential {

    private String id;
    private String name;
    private String type;
    private String properties; // JSON, encrypted
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Credential() {}

    public Credential(String id, String name, String type, String properties) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.properties = properties;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getProperties() { return properties; }
    public void setProperties(String properties) { this.properties = properties; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
