package com.vast.system.converter;

import com.vast.system.dto.SysRoleDTO;
import com.vast.system.entity.SysRoleDO;
import com.vast.system.vo.SysRoleVO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * 角色对象映射：VO 与 DO 同名同类型字段直接映射，DO 审计字段由 MyBatis-Plus 自动填充。
 */
@Mapper(config = MapStructConfig.class)
public interface SysRoleConverter {

    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    SysRoleDO toDO(SysRoleVO vo);

    SysRoleDTO toDTO(SysRoleDO roleDO);
}
