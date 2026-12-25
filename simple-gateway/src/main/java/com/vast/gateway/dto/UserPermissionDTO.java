package com.vast.gateway.dto;

import lombok.Data;

import java.util.List;

/**
 * 用户权限数据（网关侧接收，字段与 simple-system 的 UserPermissionDTO 对齐）。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
@Data
public class UserPermissionDTO {

    private Long userId;
    private List<String> roleCodes;
    private List<String> permissions;
}
