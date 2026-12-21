package com.vast.system.service;

import com.vast.system.dto.SysDeptDTO;
import com.vast.system.vo.SysDeptVO;

import java.util.List;

public interface SysDeptService {

    void save(SysDeptVO deptVO);

    void update(SysDeptVO deptVO);

    void remove(Long id);

    SysDeptDTO getById(Long id);

    /** 查询全部部门并构建树形结构 */
    List<SysDeptDTO> listTree();
}
