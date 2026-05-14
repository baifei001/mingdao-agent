package com.mingdao.agent.core.field;

import java.util.List;
import java.util.Optional;

/**
 * Registry of all 38 Mingdao field types.
 */
public interface FieldTypeRegistry {

    void register(FieldType fieldType);

    Optional<FieldType> findById(int id);

    Optional<FieldType> findByName(String name);

    List<FieldType> getAll();

    /** Convert a field definition (not value) from source type to target type representation */
    Object convertDefinition(Object sourceDef, int sourceTypeId, int targetTypeId);

    /** Check if two field types are compatible (can be mapped to each other) */
    boolean isCompatible(int sourceTypeId, int targetTypeId);
}
