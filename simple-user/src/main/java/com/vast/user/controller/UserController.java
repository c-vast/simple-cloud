package com.vast.user.controller;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vast.common.annotation.valid.InsertValid;
import com.vast.common.web.result.Result;
import com.vast.common.web.result.ResultWrapper;
import com.vast.common.web.util.I18nUtils;
import com.vast.user.dto.UserDTO;
import com.vast.user.entity.UserDO;
import com.vast.user.listener.UserExcelListener;
import com.vast.user.service.UserService;
import com.vast.user.vo.UserExcel;
import com.vast.user.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

@Slf4j
@Tag(name = "用户管理")
@RestController
@RequestMapping("/user")
public class UserController {

    private static final String CONTENT_TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    @Autowired
    private UserService userService;

    @Operation(summary = "注册")
    @PostMapping("/register")
    public Result<Void> register(@RequestBody @Validated(InsertValid.class) UserVO userVO) {
        userService.register(userVO);
        return ResultWrapper.success(I18nUtils.msg("registered.successfully"));
    }

    @Operation(summary = "根据用户名查询用户")
    @GetMapping("/getUser")
    public UserDTO getUser(String username) {
        return userService.getUserByUsername(username);
    }

    @Operation(summary = "分页查询所有用户")
    @GetMapping("/getPageUsers")
    public Page<UserDO> getPageUsers(@RequestParam Integer page, @RequestParam Integer size) {
        return userService.getPageUsers(page, size);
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

    @Operation(summary = "导入用户")
    @PostMapping("/import")
    public Result<Void> importUsers(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }
        UserExcelListener listener = new UserExcelListener(userService);
        try {
            EasyExcel.read(file.getInputStream(), UserExcel.class, listener)
                    .sheet()
                    .doRead();
        } catch (IOException e) {
            log.error("读取用户导入文件失败", e);
            throw new IllegalArgumentException("读取文件失败");
        }
        if (listener.hasErrors()) {
            return ResultWrapper.failure(1006, "部分数据导入失败：" + String.join("；", listener.getErrors()));
        }
        return ResultWrapper.success("成功导入 " + listener.getSuccessCount() + " 条用户");
    }

    @Operation(summary = "导出用户")
    @GetMapping("/export")
    public void exportUsers(HttpServletResponse response) throws IOException {
        List<UserExcel> users = userService.exportUsers();
        setExcelResponse(response, "用户数据");
        EasyExcel.write(response.getOutputStream(), UserExcel.class)
                .sheet("用户数据")
                .doWrite(users);
    }

    @Operation(summary = "下载用户导入模板")
    @GetMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) throws IOException {
        setExcelResponse(response, "用户导入模板");
        EasyExcel.write(response.getOutputStream(), UserExcel.class)
                .sheet("用户数据")
                .doWrite(Collections.emptyList());
    }

    private void setExcelResponse(HttpServletResponse response, String fileName) throws IOException {
        response.setContentType(CONTENT_TYPE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8.name()).replaceAll("\\+", "%20");
        response.setHeader("Content-Disposition", "attachment;filename*=utf-8''" + encodedFileName + ".xlsx");
    }
}
