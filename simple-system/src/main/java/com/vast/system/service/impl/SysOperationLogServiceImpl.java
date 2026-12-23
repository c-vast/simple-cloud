package com.vast.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vast.common.web.audit.OperationLogQueryVO;
import com.vast.common.web.audit.OperationLogRecord;
import com.vast.system.entity.SysOperationLogDO;
import com.vast.system.mapper.SysOperationLogMapper;
import com.vast.system.service.SysOperationLogService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Calendar;
import java.util.Date;

@Service
public class SysOperationLogServiceImpl implements SysOperationLogService {

    @Autowired
    private SysOperationLogMapper operationLogMapper;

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
            } catch (NumberFormatException ignored) {
                logDO.setOperatorId(null);
            }
        }
        operationLogMapper.insert(logDO);
    }

    @Override
    public Page<OperationLogRecord> listOperationLogs(OperationLogQueryVO queryVO) {
        int page = queryVO.getPage() == null || queryVO.getPage() < 1 ? 1 : queryVO.getPage();
        int size = queryVO.getSize() == null || queryVO.getSize() < 1 ? 10 : queryVO.getSize();
        LambdaQueryWrapper<SysOperationLogDO> wrapper = new LambdaQueryWrapper<SysOperationLogDO>()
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
        Page<SysOperationLogDO> doPage = operationLogMapper.selectPage(new Page<>(page, size), wrapper);
        Page<OperationLogRecord> result = new Page<>(doPage.getCurrent(), doPage.getSize(), doPage.getTotal());
        result.setRecords(doPage.getRecords().stream().map(logDO -> {
            OperationLogRecord record = new OperationLogRecord();
            BeanUtils.copyProperties(logDO, record);
            record.setOperatorId(logDO.getOperatorId() == null ? null : String.valueOf(logDO.getOperatorId()));
            return record;
        }).collect(java.util.stream.Collectors.toList()));
        return result;
    }

    @Override
    public int cleanExpired(int retentionDays) {
        if (retentionDays <= 0) {
            return 0;
        }
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, -retentionDays);
        return operationLogMapper.delete(new QueryWrapper<SysOperationLogDO>()
                .lt("create_time", calendar.getTime()));
    }
}
