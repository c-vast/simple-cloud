package com.vast.system.converter;

import com.vast.system.dto.SysMenuDTO;
import com.vast.system.entity.SysMenuDO;
import com.vast.system.vo.SysMenuVO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * 菜单对象映射：DTO 的 children 树形结构由 MenuTreeUtils 构建，不从 DO 映射。
 */
@Mapper(config = MapStructConfig.class)
public interface SysMenuConverter {

    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    SysMenuDO toDO(SysMenuVO vo);

    @Mapping(target = "children", ignore = true)
    SysMenuDTO toDTO(SysMenuDO menuDO);
}
