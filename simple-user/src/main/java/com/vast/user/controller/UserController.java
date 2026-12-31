package com.vast.user.controller;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vast.common.annotation.valid.InsertValid;
import com.vast.common.annotation.valid.UpdateValid;
import com.vast.common.web.audit.OperationLogQueryVO;
import com.vast.common.web.audit.OperationLogRecord;
import com.vast.common.web.annotation.DisableOperationLog;
import com.vast.common.web.annotation.DisableRequestLog;
import com.vast.common.web.annotation.OperationLog;
import com.vast.common.web.annotation.RequirePermission;
import com.vast.common.web.enums.ResultCode;
import com.vast.common.web.result.Result;
import com.vast.common.web.result.ResultWrapper;
import com.vast.common.web.util.I18nUtils;
import com.vast.user.dto.NoticeUserDTO;
import com.vast.user.dto.UserDTO;
import com.vast.user.dto.UserDetailDTO;
import com.vast.user.entity.UserDO;
import com.vast.user.listener.UserExcelListener;
import com.vast.user.service.UserService;
import com.vast.user.vo.ChangePasswordVO;
import com.vast.user.vo.ResetPasswordVO;
import com.vast.user.vo.UserAddVO;
import com.vast.user.vo.UserExcelVO;
import com.vast.user.vo.UserQueryVO;
import com.vast.user.vo.UserUpdateVO;
import com.vast.user.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * 用户管理接口控制器。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
@Slf4j
@Tag(name = "用户管理")
@RestController
@RequestMapping("/user")
public class UserController {

    private static final String CONTENT_TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    private static final String EXCEL_SUFFIX = ".xlsx";
    private static final long MAX_IMPORT_FILE_SIZE = 10L * 1024 * 1024;

    @Autowired
    private UserService userService;

    @Operation(summary = "注册")
    @OperationLog(module = "用户管理", action = "注册用户")
    @PostMapping("/register")
    public Result<Void> register(@RequestBody @Validated(InsertValid.class) UserVO userVO) {
        userService.register(userVO);
        return ResultWrapper.success(I18nUtils.msg("registered.successfully"));
    }

    @Operation(summary = "添加用户（含用户-部门、用户-角色及角色-部门关联）")
    @RequirePermission("system:user:save")
    @OperationLog(module = "用户管理", action = "添加用户")
    @PostMapping({"/add", "/save"})
    public Result<Void> addUser(@RequestBody @Validated(InsertValid.class) UserAddVO userAddVO) {
        userService.addUser(userAddVO);
        return ResultWrapper.success(I18nUtils.msg("added.successfully"));
    }

    @Operation(summary = "根据用户名查询用户（内部服务调用，含密码密文）")
    @GetMapping("/getUser")
    public UserDTO getUser(String username) {
        return userService.getUserByUsername(username);
    }

    @Operation(summary = "分页查询所有用户")
    @GetMapping("/getPageUsers")
    public Page<UserDO> getPageUsers(@RequestParam Integer page, @RequestParam Integer size) {
        return userService.getPageUsers(page, size);
    }

    @Operation(summary = "用户列表（条件分页查询）")
    @RequirePermission("system:user:list")
    @GetMapping("/listUsers")
    public Page<UserDetailDTO> listUsers(UserQueryVO queryVO) {
        return userService.listUsers(queryVO);
    }

    @Operation(summary = "用户详情")
    @RequirePermission("system:user:list")
    @GetMapping("/detail")
    public UserDetailDTO detail(@RequestParam Long id) {
        return userService.getUserDetail(id);
    }

    @Operation(summary = "操作审计日志列表（转发至 simple-system 统一查询）")
    @RequirePermission("system:operationLog:list")
    @GetMapping("/operationLogs")
    public Page<OperationLogRecord> operationLogs(OperationLogQueryVO queryVO) {
        return userService.listOperationLogs(queryVO);
    }

    @Operation(summary = "修改当前登录用户密码")
    @OperationLog(module = "用户管理", action = "修改密码")
    @PostMapping("/changePassword")
    public Result<Void> changePassword(@RequestBody @Validated(UpdateValid.class) ChangePasswordVO changePasswordVO) {
        userService.changePassword(changePasswordVO);
        return ResultWrapper.success();
    }

    @Operation(summary = "管理员重置用户密码")
    @RequirePermission("system:user:resetPassword")
    @OperationLog(module = "用户管理", action = "重置密码")
    @PostMapping("/resetPassword")
    public Result<Void> resetPassword(@RequestBody @Validated(UpdateValid.class) ResetPasswordVO resetPasswordVO) {
        userService.resetPassword(resetPasswordVO);
        return ResultWrapper.success();
    }

    @Operation(summary = "修改用户信息")
    @RequirePermission("system:user:update")
    @OperationLog(module = "用户管理", action = "修改用户信息")
    @PostMapping("/update")
    public Result<Void> update(@RequestBody @Validated(UpdateValid.class) UserUpdateVO userUpdateVO) {
        userService.updateUser(userUpdateVO);
        return ResultWrapper.success();
    }

    @Operation(summary = "启用/禁用用户")
    @RequirePermission("system:user:update")
    @OperationLog(module = "用户管理", action = "启用/禁用用户")
    @PostMapping("/updateEnable")
    public Result<Void> updateEnable(@RequestParam Long id, @RequestParam Integer enable) {
        userService.updateEnable(id, enable);
        return ResultWrapper.success();
    }

    @Operation(summary = "批量启用/禁用用户")
    @RequirePermission("system:user:update")
    @OperationLog(module = "用户管理", action = "批量启用/禁用用户")
    @PostMapping("/batchUpdateEnable")
    public Result<Void> batchUpdateEnable(@RequestParam List<Long> ids, @RequestParam Integer enable) {
        userService.batchUpdateEnable(ids, enable);
        return ResultWrapper.success();
    }

    @Operation(summary = "删除用户")
    @RequirePermission("system:user:remove")
    @OperationLog(module = "用户管理", action = "删除用户")
    @DeleteMapping("/remove")
    public Result<Void> remove(@RequestParam Long id) {
        userService.remove(id);
        return ResultWrapper.success();
    }

    @Operation(summary = "批量删除用户")
    @RequirePermission("system:user:remove")
    @OperationLog(module = "用户管理", action = "批量删除用户")
    @DeleteMapping("/batchRemove")
    public Result<Void> batchRemove(@RequestParam List<Long> ids) {
        userService.batchRemove(ids);
        return ResultWrapper.success();
    }

    @Operation(summary = "根据用户ID查询用户（内部服务调用）")
    @GetMapping("/getUserById")
    public UserDTO getUserById(@RequestParam Long id) {
        return userService.getUserDTOById(id);
    }

    @Operation(summary = "批量查询用户（内部服务调用）")
    @GetMapping("/listUsersByIds")
    public List<UserDTO> listUsersByIds(@RequestParam List<Long> ids) {
        return userService.listUsersByIds(ids);
    }

    @Operation(summary = "查询全部启用用户联系人（通知公告推送内部调用，不脱敏）")
    @DisableOperationLog
    @GetMapping("/listNoticeUsers")
    public List<NoticeUserDTO> listNoticeUsers() {
        return userService.listNoticeUsers();
    }

    @Operation(summary = "导入用户")
    @RequirePermission("system:user:import")
    @OperationLog(module = "用户管理", action = "导入用户")
    @PostMapping("/import")
    public Result<Void> importUsers(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException(I18nUtils.msg("user.upload.file.empty"));
        }
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase(Locale.ROOT).endsWith(EXCEL_SUFFIX)) {
            throw new IllegalArgumentException(I18nUtils.msg("user.upload.file.type"));
        }
        if (file.getSize() > MAX_IMPORT_FILE_SIZE) {
            throw new IllegalArgumentException(I18nUtils.msg("user.upload.file.too.large"));
        }
        UserExcelListener listener = new UserExcelListener(userService);
        try {
            EasyExcel.read(file.getInputStream(), UserExcelVO.class, listener)
                    .sheet()
                    .doRead();
        } catch (IOException e) {
            log.error("读取用户导入文件失败, filename={}", originalFilename, e);
            throw new IllegalArgumentException(I18nUtils.msg("user.upload.file.read.failed"), e);
        }
        if (listener.hasErrors()) {
            return ResultWrapper.failure(ResultCode.PARAM_ERROR.getCode(),
                    I18nUtils.msg("user.import.partial.failed",
                            String.join(I18nUtils.msg("common.list.separator"), listener.getErrors())));
        }
        return ResultWrapper.success(I18nUtils.msg("user.import.success", listener.getSuccessCount()));
    }

    @Operation(summary = "导出用户（与用户列表一致的查询条件）")
    @RequirePermission("system:user:export")
    @OperationLog(module = "用户管理", action = "导出用户")
    @GetMapping("/export")
    public void exportUsers(UserQueryVO queryVO, HttpServletResponse response) throws IOException {
        List<UserExcelVO> users = userService.exportUsers(queryVO);
        setExcelResponse(response, I18nUtils.msg("user.export.file.name"));
        EasyExcel.write(response.getOutputStream(), UserExcelVO.class)
                .sheet(I18nUtils.msg("user.excel.sheet.name"))
                .doWrite(users);
    }

    @Operation(summary = "上传当前登录用户头像（保存至 simple-file）")
    @OperationLog(module = "用户管理", action = "上传头像")
    @PostMapping("/avatar")
    public Result<UserDetailDTO> uploadAvatar(@RequestParam("file") MultipartFile file) {
        return ResultWrapper.success(userService.uploadAvatar(file));
    }

    @Operation(summary = "查询用户头像图片")
    @DisableOperationLog
    @DisableRequestLog
    @GetMapping("/avatar/{userId}")
    public ResponseEntity<byte[]> getAvatar(@PathVariable Long userId) {
        return userService.getAvatar(userId);
    }

    @Operation(summary = "删除当前登录用户头像")
    @OperationLog(module = "用户管理", action = "删除头像")
    @DeleteMapping("/avatar")
    public Result<Void> deleteAvatar() {
        userService.deleteAvatar();
        return ResultWrapper.success();
    }

    @Operation(summary = "清理指定部门的用户归属关联（内部服务调用）")
    @DisableOperationLog
    @PostMapping("/clearDept")
    public Result<Void> clearDept(@RequestParam Long deptId) {
        userService.clearDeptId(deptId);
        return ResultWrapper.success();
    }

    @Operation(summary = "下载用户导入模板")
    @GetMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException {
        setExcelResponse(response, I18nUtils.msg("user.import.template.file.name"));
        EasyExcel.write(response.getOutputStream(), UserExcelVO.class)
                .sheet(I18nUtils.msg("user.excel.sheet.name"))
                .doWrite(Collections.emptyList());
    }

    private void setExcelResponse(HttpServletResponse response, String fileName) throws IOException {
        response.setContentType(CONTENT_TYPE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8.name()).replaceAll("\\+", "%20");
        response.setHeader("Content-Disposition", "attachment;filename*=utf-8''" + encodedFileName + ".xlsx");
    }
}
