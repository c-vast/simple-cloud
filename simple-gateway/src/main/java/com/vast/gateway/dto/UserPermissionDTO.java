package com.vast.gateway.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 用户权限数据（网关侧接收，字段与 simple-system 的 UserPermissionDTO 对齐）。
 */
@Data
public class UserPermissionDTO {

    private Long userId;
    private List<String> roleCodes = new ArrayList<>();
    private List<String> permissions = new ArrayList<>();
}
