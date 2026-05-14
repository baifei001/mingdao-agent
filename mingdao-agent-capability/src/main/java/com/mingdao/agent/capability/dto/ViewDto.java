package com.mingdao.agent.capability.dto;

import lombok.Data;

import java.util.Map;

/**
 * 视图信息 DTO
 */
@Data
public class ViewDto {
    private String viewId;
    private String name;
    private String worksheetId;
    private Integer type;
    private Map<String, Object> config;
    private Long createTime;
}
