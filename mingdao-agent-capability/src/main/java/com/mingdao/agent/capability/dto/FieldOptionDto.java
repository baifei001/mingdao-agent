package com.mingdao.agent.capability.dto;

import lombok.Data;

/**
 * 字段选项 DTO（用于单选、多选等字段类型）
 */
@Data
public class FieldOptionDto {
    private String key;
    private String value;
    private Boolean isDefault;
}
