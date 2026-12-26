package com.vast.user.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.vast.user.converter.EnableConverter;
import lombok.Data;

import java.util.Date;

/**
 * 用户 Excel 导入导出模型。
 *
 * <p>出于安全考虑，密码不参与导出；导入时未填写密码则使用默认密码。
 */
@Data
@ExcelIgnoreUnannotated
@ColumnWidth(20)
@HeadRowHeight(24)
public class UserExcelVO {

    @ExcelProperty(value = "用户名", index = 0)
    private String username;

    @ExcelProperty(value = "昵称", index = 1)
    private String nickname;

    @ExcelProperty(value = "邮箱", index = 2)
    private String email;

    @ExcelProperty(value = "手机号", index = 3)
    private String mobile;

    @ExcelProperty(value = "状态", index = 4, converter = EnableConverter.class)
    private Integer enable;

    @ExcelProperty(value = "创建时间", index = 5)
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 导入时的密码，不导出 */
    @ExcelProperty(value = "密码（导入时可填，留空使用默认密码）", index = 6)
    private String password;

    @ExcelProperty(value = "部门ID", index = 7)
    private Long deptId;
}
