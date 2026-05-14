package com.mingdao.agent.core.field;

import java.util.Map;

/**
 * Definition of a single Mingdao field type.
 */
public record FieldType(
        int id,
        String name,
        FieldTypeCategory category,
        String description,
        Map<String, Object> defaultProperties
) {

    public enum FieldTypeCategory {
        TEXT,
        NUMBER,
        DATE,
        SELECT,
        RELATION,
        ATTACHMENT,
        FORMULA,
        SYSTEM,
        OTHER
    }
}
