package com.mingdao.agent.capability.dto;

import lombok.Data;

import java.util.List;

/**
 * 字段信息 DTO
 */
@Data
public class FieldDto {
    private String fieldId;
    private String name;
    private Integer type;
    private String typeName;
    private Boolean required;
    private Boolean isPrivate;
    private Integer controlType;
    private List<FieldOptionDto> options;
    private Object advancedSetting;
    private Object parameters;
}
