package com.vast.system.elasticsearch;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.IndexOperations;
import org.springframework.data.elasticsearch.core.document.Document;
import org.springframework.data.elasticsearch.core.mapping.IndexCoordinates;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * 操作审计日志索引初始化配置。
 *
 * <p>使用自定义分词器 {@value #ANALYZER_NAME}：默认 tokenizer 为 {@code standard}，
 * 安装 IK 插件（elasticsearch-analysis-ik-7.17.15）后将 {@code audit.log.elasticsearch.analyzer}
 * 配置为 {@code ik_max_word} 即可启用中文分词全文检索。
 */
@Slf4j
@Configuration
@ConditionalOnProperty(prefix = "audit.log.elasticsearch", name = "enabled", havingValue = "true", matchIfMissing = true)
public class OperationLogIndexConfiguration {

    /** 文档文本字段使用的自定义分析器名称 */
    public static final String ANALYZER_NAME = "operation_log_analyzer";

    @Value("${audit.log.elasticsearch.index:simple_sys_operation_log}")
    private String indexName;

    @Value("${audit.log.elasticsearch.shards:1}")
    private int shards;

    @Value("${audit.log.elasticsearch.replicas:0}")
    private int replicas;

    @Value("${audit.log.elasticsearch.analyzer:standard}")
    private String analyzer;

    /**
     * 启动时创建索引（ES 未就绪时仅告警，不阻断业务启动，可通过同步接口重试）。
     */
    @Bean
    public ApplicationRunner operationLogIndexInitializer(ElasticsearchOperations elasticsearchOperations) {
        return args -> {
            try {
                ensureIndex(elasticsearchOperations);
            } catch (Exception e) {
                log.warn("初始化 Elasticsearch 操作日志索引失败，稍后可通过 /sysOperationLog/sync 重试, index={}",
                        indexName, e);
            }
        };
    }

    /**
     * 幂等创建索引与字段映射。
     */
    public boolean ensureIndex(ElasticsearchOperations elasticsearchOperations) {
        IndexCoordinates coordinates = IndexCoordinates.of(indexName);
        IndexOperations indexOps = elasticsearchOperations.indexOps(coordinates);
        if (indexOps.exists()) {
            return true;
        }
        Document mapping = elasticsearchOperations.indexOps(OperationLogDocument.class).createMapping();
        boolean created = indexOps.create(buildSettings(), mapping);
        if (created) {
            log.info("已创建 Elasticsearch 操作日志索引, index={}, analyzer={}", indexName, analyzer);
        }
        return created;
    }

    public String getIndexName() {
        return indexName;
    }

    public IndexCoordinates getIndexCoordinates() {
        return IndexCoordinates.of(indexName);
    }

    private Map<String, Object> buildSettings() {
        Map<String, Object> settings = new HashMap<>();
        settings.put("number_of_shards", shards);
        settings.put("number_of_replicas", replicas);

        Map<String, Object> customAnalyzer = new HashMap<>();
        customAnalyzer.put("type", "custom");
        customAnalyzer.put("tokenizer", analyzer);
        customAnalyzer.put("filter", Collections.singletonList("lowercase"));

        Map<String, Object> analyzers = new HashMap<>();
        analyzers.put(ANALYZER_NAME, customAnalyzer);
        Map<String, Object> analysis = new HashMap<>();
        analysis.put("analyzer", analyzers);
        settings.put("analysis", analysis);
        return settings;
    }
}
