package com.mingdao.agent.core.credential;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 凭证管理器实现 — 使用 H2 持久化，AES-GCM 加密存储
 */
@Slf4j
@Component
public class CredentialManagerImpl implements CredentialManager {

    private final JdbcTemplate jdbcTemplate;
    private final CredentialEncryptor encryptor;

    private static final RowMapper<Credential> ROW_MAPPER = (rs, rowNum) -> {
        Credential c = new Credential();
        c.setId(rs.getString("id"));
        c.setName(rs.getString("name"));
        c.setType(rs.getString("type"));
        c.setProperties(rs.getString("properties"));
        c.setCreatedAt(rs.getTimestamp("created_at") != null
                ? rs.getTimestamp("created_at").toLocalDateTime() : null);
        c.setUpdatedAt(rs.getTimestamp("updated_at") != null
                ? rs.getTimestamp("updated_at").toLocalDateTime() : null);
        return c;
    };

    @Autowired
    public CredentialManagerImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.encryptor = new CredentialEncryptor();
    }

    @Override
    public Credential save(Credential credential) {
        if (credential.getId() == null) {
            credential.setId(UUID.randomUUID().toString());
        }
        // 加密敏感属性
        String encryptedProps = encryptor.encrypt(credential.getProperties());
        credential.setProperties(encryptedProps);

        int updated = jdbcTemplate.update(
                "UPDATE credential SET name=?, type=?, properties=?, updated_at=CURRENT_TIMESTAMP WHERE id=?",
                credential.getName(), credential.getType(), encryptedProps, credential.getId()
        );
        if (updated == 0) {
            jdbcTemplate.update(
                    "INSERT INTO credential (id, name, type, properties) VALUES (?, ?, ?, ?)",
                    credential.getId(), credential.getName(), credential.getType(), encryptedProps
            );
        }
        return credential;
    }

    @Override
    public Optional<Credential> findById(String id) {
        List<Credential> results = jdbcTemplate.query(
                "SELECT * FROM credential WHERE id = ?", ROW_MAPPER, id
        );
        return results.stream().findFirst();
    }

    @Override
    public List<Credential> findAll() {
        return jdbcTemplate.query("SELECT * FROM credential ORDER BY created_at DESC", ROW_MAPPER);
    }

    @Override
    public List<Credential> findByType(String type) {
        return jdbcTemplate.query(
                "SELECT * FROM credential WHERE type = ? ORDER BY created_at DESC", ROW_MAPPER, type
        );
    }

    @Override
    public void delete(String id) {
        jdbcTemplate.update("DELETE FROM credential WHERE id = ?", id);
    }

    @Override
    public Map<String, String> resolveCredential(String id) {
        Credential credential = findById(id)
                .orElseThrow(() -> new IllegalArgumentException("凭证不存在: " + id));
        String decryptedProps = encryptor.decrypt(credential.getProperties());
        return com.mingdao.agent.common.util.JsonUtil.fromJson(
                decryptedProps,
                new com.fasterxml.jackson.core.type.TypeReference<Map<String, String>>() {}
        );
    }

    /**
     * AES-GCM 加密/解密工具类
     */
    static class CredentialEncryptor {
        private static final String ALGORITHM = "AES/GCM/NoPadding";
        private static final int GCM_IV_LENGTH = 12;
        private static final int GCM_TAG_LENGTH = 128;
        private static final String ENCRYPTION_KEY = "MingdaoAgentSecretKey2024!"; // 实际部署时应从配置读取

        private final SecretKey secretKey;

        public CredentialEncryptor() {
            byte[] keyBytes = ENCRYPTION_KEY.getBytes(StandardCharsets.UTF_8);
            // 使用 SHA-256 哈希确保密钥长度正确
            try {
                java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
                keyBytes = digest.digest(keyBytes);
            } catch (Exception e) {
                throw new RuntimeException("密钥初始化失败", e);
            }
            this.secretKey = new SecretKeySpec(keyBytes, "AES");
        }

        public String encrypt(String plainText) {
            if (plainText == null || plainText.isBlank()) return plainText;
            try {
                byte[] iv = new byte[GCM_IV_LENGTH];
                new SecureRandom().nextBytes(iv);

                Cipher cipher = Cipher.getInstance(ALGORITHM);
                cipher.init(Cipher.ENCRYPT_MODE, secretKey, new GCMParameterSpec(GCM_TAG_LENGTH, iv));
                byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

                // iv + 密文 拼接后 Base64
                byte[] combined = new byte[iv.length + encrypted.length];
                System.arraycopy(iv, 0, combined, 0, iv.length);
                System.arraycopy(encrypted, 0, combined, iv.length, encrypted.length);
                return Base64.getEncoder().encodeToString(combined);
            } catch (Exception e) {
                throw new RuntimeException("加密失败", e);
            }
        }

        public String decrypt(String cipherText) {
            if (cipherText == null || cipherText.isBlank()) return cipherText;
            try {
                byte[] combined = Base64.getDecoder().decode(cipherText);
                byte[] iv = Arrays.copyOfRange(combined, 0, GCM_IV_LENGTH);
                byte[] encrypted = Arrays.copyOfRange(combined, GCM_IV_LENGTH, combined.length);

                Cipher cipher = Cipher.getInstance(ALGORITHM);
                cipher.init(Cipher.DECRYPT_MODE, secretKey, new GCMParameterSpec(GCM_TAG_LENGTH, iv));
                byte[] decrypted = cipher.doFinal(encrypted);
                return new String(decrypted, StandardCharsets.UTF_8);
            } catch (Exception e) {
                throw new RuntimeException("解密失败", e);
            }
        }
    }
}
