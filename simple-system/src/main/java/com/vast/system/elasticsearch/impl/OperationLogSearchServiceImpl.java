package com.vast.system.elasticsearch.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vast.common.web.audit.OperationLogRecord;
import com.vast.common.web.exception.BusinessException;
import com.vast.common.web.util.I18nUtils;
import com.vast.system.elasticsearch.OperationLogDocument;
import com.vast.system.elasticsearch.OperationLogIndexConfiguration;
import com.vast.system.elasticsearch.OperationLogSearchService;
import com.vast.system.entity.SysOperationLogDO;
import com.vast.system.mapper.SysOperationLogMapper;
import com.vast.system.vo.OperationLogSearchResultVO;
import com.vast.system.vo.OperationLogSearchVO;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.MultiMatchQueryBuilder;
import org.elasticsearch.index.query.Operator;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightBuilder;
import org.elasticsearch.search.sort.SortBuilders;
import org.elasticsearch.search.sort.SortOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.mapping.IndexCoordinates;
import org.springframework.data.elasticsearch.core.query.IndexQuery;
import org.springframework.data.elasticsearch.core.query.IndexQueryBuilder;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 基于 Elasticsearch 7.17.x（High Level REST Client）的操作审计日志全文检索实现。
 */
@Slf4j
@Service
@ConditionalOnProperty(prefix = "audit.log.elasticsearch", name = "enabled", havingValue = "true", matchIfMissing = true)
public class OperationLogSearchServiceImpl implements OperationLogSearchService {

    /** 全文检索覆盖的字段 */
    private static final String[] FULL_TEXT_FIELDS = {
            "operator", "module", "action", "uri", "params", "error", "ip", "method"
    };

    /** 高亮字段 */
    private static final String[] HIGHLIGHT_FIELDS = {
            "operator", "module", "action", "uri", "params", "error"
    };

    /** ES 高亮占位标签：避免使用 html encoder 将 "/" 转义为 &#x2F; */
    private static final String HIGHLIGHT_PRE_TAG = "[[HL_START]]";
    private static final String HIGHLIGHT_POST_TAG = "[[HL_END]]";
    private static final String RESULT_PRE_TAG = "<em>";
    private static final String RESULT_POST_TAG = "</em>";

    private static final int DEFAULT_PAGE_NO = 1;
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 200;
    private static final long MILLIS_PER_DAY = 24L * 60 * 60 * 1000;

    @Autowired
    private ElasticsearchOperations elasticsearchOperations;

    @Autowired
    private OperationLogIndexConfiguration indexConfiguration;

    @Autowired
    private SysOperationLogMapper operationLogMapper;

    @Value("${audit.log.elasticsearch.sync-batch-size:500}")
    private int syncBatchSize;

    /** 索引就绪标记，避免每条日志写入都检查索引是否存在 */
    private volatile boolean indexReady = false;

    @Override
    public void index(OperationLogRecord record) {
        if (record == null || record.getId() == null) {
            return;
        }
        try {
            ensureIndex();
            OperationLogDocument document = toDocument(record);
            IndexQuery indexQuery = new IndexQueryBuilder()
                    .withId(document.getId())
                    .withObject(document)
                    .build();
            elasticsearchOperations.index(indexQuery, indexCoordinates());
        } catch (Exception e) {
            log.warn("同步操作审计日志到 Elasticsearch 失败, id={}", record.getId(), e);
        }
    }

    @Override
    public void deleteById(String id) {
        if (!StringUtils.hasText(id)) {
            return;
        }
        try {
            elasticsearchOperations.delete(id, indexCoordinates());
        } catch (Exception e) {
            log.warn("删除 Elasticsearch 操作审计日志失败, id={}", id, e);
        }
    }

    @Override
    public void deleteBefore(Date cutoff) {
        if (cutoff == null) {
            return;
        }
        try {
            Query deleteQuery = new NativeSearchQueryBuilder()
                    .withQuery(QueryBuilders.rangeQuery("create_time").lt(cutoff.getTime()))
                    .build();
            elasticsearchOperations.delete(deleteQuery, OperationLogDocument.class, indexCoordinates());
        } catch (Exception e) {
            log.warn("清理 Elasticsearch 过期操作审计日志失败, cutoff={}", cutoff, e);
        }
    }

    @Override
    public Page<OperationLogSearchResultVO> search(OperationLogSearchVO query) {
        if (query == null) {
            query = new OperationLogSearchVO();
        }
        int page = query.getPage() == null || query.getPage() < DEFAULT_PAGE_NO ? DEFAULT_PAGE_NO : query.getPage();
        int size = query.getSize() == null || query.getSize() < 1 ? DEFAULT_PAGE_SIZE
                : Math.min(query.getSize(), MAX_PAGE_SIZE);
        PageRequest pageable = PageRequest.of(page - 1, size);

        try {
            ensureIndex();
            String keyword = StringUtils.hasText(query.getKeyword()) ? query.getKeyword().trim() : null;
            BoolQueryBuilder boolQuery = buildQuery(query, keyword);

            NativeSearchQueryBuilder queryBuilder = new NativeSearchQueryBuilder()
                    .withQuery(boolQuery)
                    .withPageable(pageable)
                    .withTrackTotalHits(true)
                    .withHighlightBuilder(buildHighlightBuilder());
            if ("score".equalsIgnoreCase(query.getSortBy()) && keyword != null) {
                queryBuilder.withTrackScores(true)
                        .withSort(SortBuilders.scoreSort().order(SortOrder.DESC))
                        .withSort(SortBuilders.fieldSort("create_time").order(SortOrder.DESC));
            } else {
                queryBuilder.withSort(SortBuilders.fieldSort("create_time").order(SortOrder.DESC));
            }

            SearchHits<OperationLogDocument> hits = elasticsearchOperations.search(
                    queryBuilder.build(), OperationLogDocument.class, indexCoordinates());
            List<OperationLogSearchResultVO> records = new ArrayList<>();
            for (SearchHit<OperationLogDocument> hit : hits.getSearchHits()) {
                records.add(toResult(hit.getContent(), hit.getHighlightFields(), hit.getScore()));
            }
            Page<OperationLogSearchResultVO> result = new Page<>(page, size, hits.getTotalHits());
            result.setRecords(records);
            return result;
        } catch (Exception e) {
            log.error("Elasticsearch 操作审计日志全文检索失败, keyword={}", query.getKeyword(), e);
            throw new BusinessException(I18nUtils.msg("system.es.search.failed", e.getMessage()));
        }
    }

    @Override
    public int syncFromDatabase(int days) {
        try {
            ensureIndex();
        } catch (Exception e) {
            log.error("初始化 Elasticsearch 索引失败，无法同步历史日志", e);
            throw new BusinessException(I18nUtils.msg("system.es.index.unavailable", e.getMessage()));
        }
        Date cutoff = days > 0 ? new Date(System.currentTimeMillis() - days * MILLIS_PER_DAY) : null;
        int batchSize = syncBatchSize > 0 ? Math.min(syncBatchSize, 5000) : 500;
        long lastId = 0L;
        int total = 0;
        while (true) {
            LambdaQueryWrapper<SysOperationLogDO> wrapper = new LambdaQueryWrapper<SysOperationLogDO>()
                    .gt(SysOperationLogDO::getId, lastId)
                    .ge(cutoff != null, SysOperationLogDO::getCreateTime, cutoff)
                    .orderByAsc(SysOperationLogDO::getId)
                    .last("LIMIT " + batchSize);
            List<SysOperationLogDO> batch = operationLogMapper.selectList(wrapper);
            if (batch == null || batch.isEmpty()) {
                break;
            }
            List<IndexQuery> queries = new ArrayList<>(batch.size());
            for (SysOperationLogDO logDO : batch) {
                OperationLogDocument document = toDocument(toRecord(logDO));
                queries.add(new IndexQueryBuilder().withId(document.getId()).withObject(document).build());
            }
            elasticsearchOperations.bulkIndex(queries, indexCoordinates());
            lastId = batch.get(batch.size() - 1).getId();
            total += batch.size();
            if (batch.size() < batchSize) {
                break;
            }
        }
        log.info("同步历史操作审计日志到 Elasticsearch 完成, days={}, total={}", days, total);
        return total;
    }

    private BoolQueryBuilder buildQuery(OperationLogSearchVO query, String keyword) {
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        if (keyword != null) {
            // 文本分词匹配 + URI 原值包含匹配，保证 /user/add 这类带斜杠的路径可精确命中
            boolQuery.must(new BoolQueryBuilder()
                    .should(QueryBuilders.multiMatchQuery(keyword, FULL_TEXT_FIELDS)
                            .type(MultiMatchQueryBuilder.Type.BEST_FIELDS)
                            .operator(Operator.AND))
                    .should(QueryBuilders.wildcardQuery("uri.keyword",
                            "*" + escapeWildcard(keyword) + "*"))
                    .minimumShouldMatch(1));
        }
        if (query.getOperatorId() != null) {
            boolQuery.filter(QueryBuilders.termQuery("operator_id", query.getOperatorId()));
        }
        if (StringUtils.hasText(query.getOperator())) {
            boolQuery.filter(QueryBuilders.wildcardQuery("operator.keyword",
                    "*" + escapeWildcard(query.getOperator().trim().toLowerCase(Locale.ROOT)) + "*"));
        }
        if (StringUtils.hasText(query.getModule())) {
            boolQuery.filter(QueryBuilders.matchPhraseQuery("module", query.getModule().trim()));
        }
        if (StringUtils.hasText(query.getAction())) {
            boolQuery.filter(QueryBuilders.matchPhraseQuery("action", query.getAction().trim()));
        }
        if (StringUtils.hasText(query.getUri())) {
            boolQuery.filter(QueryBuilders.wildcardQuery("uri.keyword",
                    "*" + escapeWildcard(query.getUri().trim()) + "*"));
        }
        if (StringUtils.hasText(query.getIp())) {
            boolQuery.filter(QueryBuilders.termQuery("ip", query.getIp().trim()));
        }
        if (query.getSuccess() != null) {
            boolQuery.filter(QueryBuilders.termQuery("success", query.getSuccess()));
        }
        if (query.getStartTime() != null || query.getEndTime() != null) {
            boolQuery.filter(QueryBuilders.rangeQuery("create_time")
                    .gte(query.getStartTime() == null ? null : query.getStartTime().getTime())
                    .lte(query.getEndTime() == null ? null : query.getEndTime().getTime()));
        }
        // 仅按结构化条件查询时，等价于 match_all
        if (!boolQuery.hasClauses()) {
            boolQuery.must(QueryBuilders.matchAllQuery());
        }
        return boolQuery;
    }

    private HighlightBuilder buildHighlightBuilder() {
        HighlightBuilder highlight = new HighlightBuilder()
                .preTags(HIGHLIGHT_PRE_TAG)
                .postTags(HIGHLIGHT_POST_TAG)
                .fragmentSize(200)
                .numOfFragments(1);
        for (String field : HIGHLIGHT_FIELDS) {
            highlight.field(field);
        }
        return highlight;
    }

    private void ensureIndex() {
        if (indexReady) {
            return;
        }
        indexConfiguration.ensureIndex(elasticsearchOperations);
        indexReady = true;
    }

    private IndexCoordinates indexCoordinates() {
        return indexConfiguration.getIndexCoordinates();
    }

    private String escapeWildcard(String value) {
        return value.replace("\\", "\\\\").replace("*", "\\*").replace("?", "\\?");
    }

    private OperationLogDocument toDocument(OperationLogRecord record) {
        OperationLogDocument document = new OperationLogDocument();
        document.setId(record.getId() == null ? null : String.valueOf(record.getId()));
        document.setOperatorId(parseLong(record.getOperatorId()));
        document.setOperator(record.getOperator());
        document.setIp(record.getIp());
        document.setMethod(record.getMethod());
        document.setUri(record.getUri());
        document.setModule(record.getModule());
        document.setAction(record.getAction());
        document.setParams(record.getParams());
        document.setSuccess(record.getSuccess());
        document.setError(record.getError());
        document.setCostMs(record.getCostMs());
        document.setCreateTime(record.getCreateTime());
        return document;
    }

    private OperationLogRecord toRecord(SysOperationLogDO logDO) {
        OperationLogRecord record = new OperationLogRecord();
        record.setId(logDO.getId());
        record.setOperatorId(logDO.getOperatorId() == null ? null : String.valueOf(logDO.getOperatorId()));
        record.setOperator(logDO.getOperator());
        record.setIp(logDO.getIp());
        record.setMethod(logDO.getMethod());
        record.setUri(logDO.getUri());
        record.setModule(logDO.getModule());
        record.setAction(logDO.getAction());
        record.setParams(logDO.getParams());
        record.setSuccess(logDO.getSuccess());
        record.setError(logDO.getError());
        record.setCostMs(logDO.getCostMs());
        record.setCreateTime(logDO.getCreateTime());
        return record;
    }

    private OperationLogSearchResultVO toResult(OperationLogDocument document,
                                                 Map<String, List<String>> highlightFields, float score) {
        OperationLogSearchResultVO result = new OperationLogSearchResultVO();
        result.setId(parseLong(document.getId()));
        result.setOperatorId(document.getOperatorId() == null ? null : String.valueOf(document.getOperatorId()));
        result.setOperator(document.getOperator());
        result.setIp(document.getIp());
        result.setMethod(document.getMethod());
        result.setUri(document.getUri());
        result.setModule(document.getModule());
        result.setAction(document.getAction());
        result.setParams(document.getParams());
        result.setSuccess(document.getSuccess());
        result.setError(document.getError());
        result.setCostMs(document.getCostMs());
        result.setCreateTime(document.getCreateTime());
        result.setHighlights(sanitizeHighlights(highlightFields));
        result.setScore(score);
        return result;
    }

    private Map<String, List<String>> sanitizeHighlights(Map<String, List<String>> highlightFields) {
        Map<String, List<String>> sanitized = new HashMap<>();
        if (highlightFields == null) {
            return sanitized;
        }
        for (Map.Entry<String, List<String>> entry : highlightFields.entrySet()) {
            List<String> fragments = new ArrayList<>();
            if (entry.getValue() != null) {
                for (String fragment : entry.getValue()) {
                    fragments.add(formatHighlight(fragment));
                }
            }
            sanitized.put(entry.getKey(), fragments);
        }
        return sanitized;
    }

    /** 仅转义 HTML 危险字符（保留 "/"），再把占位标签还原为 <em> */
    private String formatHighlight(String fragment) {
        if (fragment == null) {
            return "";
        }
        return escapeHtml(fragment)
                .replace(HIGHLIGHT_PRE_TAG, RESULT_PRE_TAG)
                .replace(HIGHLIGHT_POST_TAG, RESULT_POST_TAG);
    }

    private String escapeHtml(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private Long parseLong(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            return Long.valueOf(value.trim());
        } catch (NumberFormatException e) {
            log.warn("非法长整型ID, value={}", value);
            return null;
        }
    }
}
