package com.vast.system.elasticsearch;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vast.common.web.audit.OperationLogRecord;
import com.vast.system.vo.OperationLogSearchResultVO;
import com.vast.system.vo.OperationLogSearchVO;

import java.util.Date;

/**
 * 操作审计日志 Elasticsearch 全文检索服务。
 */
public interface OperationLogSearchService {

    /** 同步单条审计日志到索引（失败仅告警，不影响 MySQL 落库） */
    void index(OperationLogRecord record);

    /** 按主键删除索引文档 */
    void deleteById(String id);

    /** 删除指定时间之前的索引文档，与数据库过期清理保持一致 */
    void deleteBefore(Date cutoff);

    /** 关键词全文检索 + 结构化条件筛选 + 高亮分页 */
    Page<OperationLogSearchResultVO> search(OperationLogSearchVO query);

    /** 将 MySQL 中的历史审计日志批量同步到索引，返回同步条数 */
    int syncFromDatabase(int days);
}
