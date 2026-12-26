package com.vast.system.service;

import com.vast.system.dto.SysDeptDTO;
import com.vast.system.vo.SysDeptVO;

import java.util.List;

/**
 * 部门管理服务接口。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
public interface SysDeptService {

    /**
     * 新增部门。
     *
     * @param deptVO 部门信息
     */
    void save(SysDeptVO deptVO);

    /**
     * 更新部门。
     *
     * @param deptVO 部门信息
     */
    void update(SysDeptVO deptVO);

    /**
     * 删除部门。
     *
     * @param id 部门 ID
     */
    void remove(Long id);

    /**
     * 根据 ID 查询部门。
     *
     * @param id 部门 ID
     * @return 部门信息
     */
    SysDeptDTO getById(Long id);

    /**
     * 查询全部部门并构建树形结构。
     *
     * @return 部门树
     */
    List<SysDeptDTO> listTree();

    /**
     * 查询指定ID列表中实际存在的部门ID（供其他服务校验用户所属部门）。
     *
     * @param ids 部门ID列表
     * @return 存在的部门ID列表
     */
    List<Long> listExistingIds(List<Long> ids);
}
