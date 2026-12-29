package com.vast.system.elasticsearch;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.DateFormat;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;
import org.springframework.data.elasticsearch.annotations.InnerField;
import org.springframework.data.elasticsearch.annotations.MultiField;

import java.io.Serializable;
import java.util.Date;

/**
 * 系统操作审计日志 Elasticsearch 文档。
 *
 * <p>索引名由 {@code audit.log.elasticsearch.index} 配置，默认 {@code simple_sys_operation_log}；
 * 索引由 {@link OperationLogIndexConfiguration} 按自定义分词器创建，这里关闭自动建索引。
 */
@Data
@Document(indexName = "simple_sys_operation_log", createIndex = false)
public class OperationLogDocument implements Serializable {

    /** 与 MySQL 主键保持一致，保证增量同步幂等 */
    @Id
    @Field(name = "id", type = FieldType.Keyword)
    private String id;

    @Field(name = "operator_id", type = FieldType.Long)
    private Long operatorId;

    @MultiField(
            mainField = @Field(name = "operator", type = FieldType.Text,
                    analyzer = OperationLogIndexConfiguration.ANALYZER_NAME,
                    searchAnalyzer = OperationLogIndexConfiguration.ANALYZER_NAME),
            otherFields = @InnerField(suffix = "keyword", type = FieldType.Keyword,
                    normalizer = OperationLogIndexConfiguration.LOWERCASE_NORMALIZER, ignoreAbove = 256))
    private String operator;

    @Field(name = "ip", type = FieldType.Keyword)
    private String ip;

    @Field(name = "method", type = FieldType.Keyword)
    private String method;

    @MultiField(
            mainField = @Field(name = "uri", type = FieldType.Text,
                    analyzer = OperationLogIndexConfiguration.ANALYZER_NAME,
                    searchAnalyzer = OperationLogIndexConfiguration.ANALYZER_NAME),
            otherFields = @InnerField(suffix = "keyword", type = FieldType.Keyword, ignoreAbove = 256))
    private String uri;

    @Field(name = "module", type = FieldType.Text, analyzer = OperationLogIndexConfiguration.ANALYZER_NAME,
            searchAnalyzer = OperationLogIndexConfiguration.ANALYZER_NAME)
    private String module;

    @Field(name = "action", type = FieldType.Text, analyzer = OperationLogIndexConfiguration.ANALYZER_NAME,
            searchAnalyzer = OperationLogIndexConfiguration.ANALYZER_NAME)
    private String action;

    @Field(name = "params", type = FieldType.Text, analyzer = OperationLogIndexConfiguration.ANALYZER_NAME,
            searchAnalyzer = OperationLogIndexConfiguration.ANALYZER_NAME)
    private String params;

    @Field(name = "success", type = FieldType.Boolean)
    private Boolean success;

    @Field(name = "error", type = FieldType.Text, analyzer = OperationLogIndexConfiguration.ANALYZER_NAME,
            searchAnalyzer = OperationLogIndexConfiguration.ANALYZER_NAME)
    private String error;

    @Field(name = "cost_ms", type = FieldType.Long)
    private Long costMs;

    @Field(name = "create_time", type = FieldType.Date, format = DateFormat.epoch_millis)
    private Date createTime;
}
