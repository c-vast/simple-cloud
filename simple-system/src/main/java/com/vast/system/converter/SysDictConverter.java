package com.vast.system.converter;

import com.vast.system.dto.SysDictDTO;
import com.vast.system.entity.SysDictDO;
import com.vast.system.vo.SysDictVO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * 字典对象映射：DO 审计字段由 MyBatis-Plus 自动填充。
 */
@Mapper(config = MapStructConfig.class)
public interface SysDictConverter {

    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    SysDictDO toDO(SysDictVO vo);

    SysDictDTO toDTO(SysDictDO dictDO);
}
