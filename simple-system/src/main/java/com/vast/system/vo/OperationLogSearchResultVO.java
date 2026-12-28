package com.vast.system.vo;

import com.vast.common.web.audit.OperationLogRecord;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * Elasticsearch 全文检索结果，包含命中高亮片段与相关度得分。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OperationLogSearchResultVO extends OperationLogRecord implements Serializable {

    /** 字段名 -> 高亮片段列表（如 params: ["<em>删除用户</em>"]） */
    private Map<String, List<String>> highlights;

    /** 相关度得分 */
    private Float score;
}
