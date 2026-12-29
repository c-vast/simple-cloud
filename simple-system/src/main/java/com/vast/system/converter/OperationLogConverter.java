package com.vast.system.converter;

import com.vast.common.web.audit.OperationLogRecord;
import com.vast.system.entity.SysOperationLogDO;
import com.vast.system.vo.OperationLogExcelVO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * 操作审计日志对象映射。
 *
 * <p>特殊转换说明：
 * <ul>
 *     <li>{@code record.operatorId(String) -> logDO.operatorId(Long)}：
 *         原 BeanUtils.copyProperties 因类型不兼容跳过该字段，随后由 SysOperationLogServiceImpl
 *         手工解析并在非法值时记录 warn 日志；此处保持一致，显式忽略并由服务层解析。</li>
 *     <li>{@code logDO.operatorId(Long) -> record.operatorId(String)}：
 *         MapStruct 内置 Number -&gt; String 转换，null 保持 null，与 String.valueOf 语义一致。</li>
 *     <li>{@code createTime(Date)}：Date 按引用直接拷贝，与 BeanUtils 行为一致。</li>
 * </ul>
 */
@Mapper(config = MapStructConfig.class)
public interface OperationLogConverter {

    @Mapping(target = "operatorId", ignore = true)
    SysOperationLogDO toDO(OperationLogRecord record);

    /** 复制一份独立记录供 ES 索引使用，避免修改原始入参。 */
    OperationLogRecord copy(OperationLogRecord record);

    OperationLogExcelVO toExcelVO(SysOperationLogDO logDO);

    OperationLogRecord toRecord(SysOperationLogDO logDO);
}
