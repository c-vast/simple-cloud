package com.vast.system.vo;

import com.vast.common.web.audit.OperationLogQueryVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 操作审计日志全文检索条件：在普通筛选条件上增加关键词。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OperationLogSearchVO extends OperationLogQueryVO implements Serializable {

    /** 全文检索关键词，匹配操作人、模块、动作、URI、脱敏参数、错误原因、IP、HTTP 方法 */
    private String keyword;

    /** 排序方式：time=按操作时间倒序（默认），score=按相关度倒序 */
    private String sortBy;
}
