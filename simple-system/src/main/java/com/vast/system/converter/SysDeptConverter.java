package com.vast.system.converter;

import com.vast.system.dto.SysDeptDTO;
import com.vast.system.entity.SysDeptDO;
import com.vast.system.vo.SysDeptVO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * 部门对象映射：DO 继承 BaseLogicDO，审计与逻辑删除字段由框架填充；
 * DTO 的 children 树形结构由 SysDeptServiceImpl 构建。
 */
@Mapper(config = MapStructConfig.class)
public interface SysDeptConverter {

    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    SysDeptDO toDO(SysDeptVO vo);

    @Mapping(target = "children", ignore = true)
    SysDeptDTO toDTO(SysDeptDO deptDO);
}
