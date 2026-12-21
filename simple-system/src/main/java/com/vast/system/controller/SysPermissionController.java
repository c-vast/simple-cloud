package com.vast.system.controller;

import cn.hutool.json.JSONUtil;
import com.vast.system.dto.UserPermissionDTO;
import com.vast.system.service.SysPermissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Tag(name = "权限查询")
@RestController
@RequestMapping("/sysPermission")
public class SysPermissionController {

    @Autowired
    private SysPermissionService permissionService;

    @Operation(summary = "查询用户权限（角色+菜单树+按钮权限）")
    @GetMapping("/getUserPermissions")
    public UserPermissionDTO getUserPermissions(@RequestParam Long userId) {
        UserPermissionDTO userPermissions = permissionService.getUserPermissions(userId);
        log.info("用户权限：{}", JSONUtil.toJsonStr(userPermissions));
        return userPermissions;
    }
}
