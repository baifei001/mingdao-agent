package com.mingdao.agent.capability.dto;

import lombok.Data;

import java.util.List;

/**
 * 工作表信息 DTO
 */
@Data
public class WorksheetDto {
    private String worksheetId;
    private String name;
    private String appId;
    private String alias;
    private Integer type;
    private Long createTime;
    private Long updateTime;
    private List<FieldDto> fields;
}
