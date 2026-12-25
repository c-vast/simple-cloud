package com.vast.system.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.vast.system.converter.SuccessConverter;
import lombok.Data;

import java.util.Date;

/**
 * 操作审计日志 Excel 导出模型。
 */
@Data
@ExcelIgnoreUnannotated
@ColumnWidth(20)
@HeadRowHeight(24)
public class OperationLogExcelVO {

    @ExcelProperty(value = "操作时间", index = 0)
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @ExcelProperty(value = "操作人ID", index = 1)
    private Long operatorId;

    @ExcelProperty(value = "操作人账号", index = 2)
    private String operator;

    @ExcelProperty(value = "操作模块", index = 3)
    private String module;

    @ExcelProperty(value = "操作动作", index = 4)
    private String action;

    @ExcelProperty(value = "请求方法", index = 5)
    private String method;

    @ExcelProperty(value = "请求URI", index = 6)
    private String uri;

    @ExcelProperty(value = "客户端IP", index = 7)
    private String ip;

    @ExcelProperty(value = "请求参数（脱敏）", index = 8)
    @ColumnWidth(40)
    private String params;

    @ExcelProperty(value = "是否成功", index = 9, converter = SuccessConverter.class)
    private Boolean success;

    @ExcelProperty(value = "失败原因", index = 10)
    @ColumnWidth(40)
    private String error;

    @ExcelProperty(value = "耗时(ms)", index = 11)
    private Long costMs;
}
