package com.mingdao.agent.capability.dto;

import lombok.Data;

/**
 * 应用信息 DTO
 */
@Data
public class AppDto {
    private String appId;
    private String name;
    private String alias;
    private String icon;
    private Integer type;
    private Long createTime;
    private Long updateTime;
}
