package com.vast.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vast.common.web.audit.OperationLogQueryVO;
import com.vast.common.web.audit.OperationLogRecord;
import com.vast.system.elasticsearch.OperationLogSearchService;
import com.vast.system.entity.SysOperationLogDO;
import com.vast.system.mapper.SysOperationLogMapper;
import com.vast.system.service.SysOperationLogService;
import com.vast.system.vo.OperationLogExcelVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 操作审计日志服务实现。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
@Slf4j
@Service
public class SysOperationLogServiceImpl implements SysOperationLogService {

    /** 单次导出上限，防止一次性加载过多数据导致 OOM */
    private static final int MAX_EXPORT_SIZE = 10000;
    private static final int DEFAULT_PAGE_NO = 1;
    private static final int DEFAULT_PAGE_SIZE = 10;

    @Autowired
    private SysOperationLogMapper operationLogMapper;

    /** Elasticsearch 全文检索服务；关闭 ES 或未启用时为空，仅保留数据库查询能力 */
    @Autowired(required = false)
    private OperationLogSearchService operationLogSearchService;

    @Override
    public void save(OperationLogRecord record) {
        if (record == null) {
            return;
        }
        SysOperationLogDO logDO = new SysOperationLogDO();
        BeanUtils.copyProperties(record, logDO);
        if (record.getOperatorId() != null) {
            try {
                logDO.setOperatorId(Long.valueOf(record.getOperatorId()));
            } catch (NumberFormatException e) {
                log.warn("非法操作人ID, operatorId={}", record.getOperatorId(), e);
                logDO.setOperatorId(null);
            }
        }
        operationLogMapper.insert(logDO);
        if (operationLogSearchService != null && logDO.getId() != null) {
            OperationLogRecord indexRecord = new OperationLogRecord();
            BeanUtils.copyProperties(record, indexRecord);
            indexRecord.setId(logDO.getId());
            indexRecord.setOperatorId(logDO.getOperatorId() == null ? null : String.valueOf(logDO.getOperatorId()));
            operationLogSearchService.index(indexRecord);
        }
    }

    @Override
    public Page<OperationLogRecord> listOperationLogs(OperationLogQueryVO queryVO) {
        if (queryVO == null) {
            queryVO = new OperationLogQueryVO();
        }
        int page = queryVO.getPage() == null || queryVO.getPage() < DEFAULT_PAGE_NO ? DEFAULT_PAGE_NO : queryVO.getPage();
        int size = queryVO.getSize() == null || queryVO.getSize() < 1 ? DEFAULT_PAGE_SIZE : queryVO.getSize();
        Page<SysOperationLogDO> doPage = operationLogMapper.selectPage(new Page<>(page, size), buildWrapper(queryVO));
        Page<OperationLogRecord> result = new Page<>(doPage.getCurrent(), doPage.getSize(), doPage.getTotal());
        result.setRecords(doPage.getRecords().stream().map(this::toRecord).collect(Collectors.toList()));
        return result;
    }

    @Override
    public List<OperationLogExcelVO> exportOperationLogs(OperationLogQueryVO queryVO) {
        LambdaQueryWrapper<SysOperationLogDO> wrapper = buildWrapper(queryVO).last("LIMIT " + MAX_EXPORT_SIZE);
        List<SysOperationLogDO> list = operationLogMapper.selectList(wrapper);
        if (list == null || list.isEmpty()) {
            return new ArrayList<>();
        }
        return list.stream().map(logDO -> {
            OperationLogExcelVO excel = new OperationLogExcelVO();
            BeanUtils.copyProperties(logDO, excel);
            return excel;
        }).collect(Collectors.toList());
    }

    private LambdaQueryWrapper<SysOperationLogDO> buildWrapper(OperationLogQueryVO queryVO) {
        if (queryVO == null) {
            queryVO = new OperationLogQueryVO();
        }
        return new LambdaQueryWrapper<SysOperationLogDO>()
                .eq(queryVO.getOperatorId() != null, SysOperationLogDO::getOperatorId, queryVO.getOperatorId())
                .like(StringUtils.hasText(queryVO.getOperator()), SysOperationLogDO::getOperator, queryVO.getOperator())
                .eq(StringUtils.hasText(queryVO.getModule()), SysOperationLogDO::getModule, queryVO.getModule())
                .eq(StringUtils.hasText(queryVO.getAction()), SysOperationLogDO::getAction, queryVO.getAction())
                .like(StringUtils.hasText(queryVO.getUri()), SysOperationLogDO::getUri, queryVO.getUri())
                .eq(StringUtils.hasText(queryVO.getIp()), SysOperationLogDO::getIp, queryVO.getIp())
                .eq(queryVO.getSuccess() != null, SysOperationLogDO::getSuccess, queryVO.getSuccess())
                .ge(queryVO.getStartTime() != null, SysOperationLogDO::getCreateTime, queryVO.getStartTime())
                .le(queryVO.getEndTime() != null, SysOperationLogDO::getCreateTime, queryVO.getEndTime())
                .orderByDesc(SysOperationLogDO::getCreateTime);
    }

    private OperationLogRecord toRecord(SysOperationLogDO logDO) {
        OperationLogRecord record = new OperationLogRecord();
        BeanUtils.copyProperties(logDO, record);
        record.setOperatorId(logDO.getOperatorId() == null ? null : String.valueOf(logDO.getOperatorId()));
        return record;
    }

    @Override
    public int cleanExpired(int retentionDays) {
        if (retentionDays <= 0) {
            return 0;
        }
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, -retentionDays);
        Date cutoff = calendar.getTime();
        int deleted = operationLogMapper.delete(new QueryWrapper<SysOperationLogDO>()
                .lt("create_time", cutoff));
        if (operationLogSearchService != null) {
            operationLogSearchService.deleteBefore(cutoff);
        }
        return deleted;
    }
}
