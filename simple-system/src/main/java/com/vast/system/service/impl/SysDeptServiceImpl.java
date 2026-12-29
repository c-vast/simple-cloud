package com.vast.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vast.common.web.enums.ResultCode;
import com.vast.common.web.exception.BusinessException;
import com.vast.common.web.result.Result;
import com.vast.common.web.util.I18nUtils;
import com.vast.system.converter.SysDeptConverter;
import com.vast.system.dto.SysDeptDTO;
import com.vast.system.entity.SysDeptDO;
import com.vast.system.entity.SysRoleDeptDO;
import com.vast.system.feign.UserFeignClient;
import com.vast.system.mapper.SysDeptMapper;
import com.vast.system.mapper.SysRoleDeptMapper;
import com.vast.system.service.SysDeptService;
import com.vast.system.vo.SysDeptVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class SysDeptServiceImpl implements SysDeptService {

    private static final int STATUS_NORMAL = 1;
    private static final int INSERT_SUCCESS = 1;
    private static final long ROOT_PARENT_ID = 0L;

    @Autowired
    private SysDeptMapper deptMapper;
    @Autowired
    private SysRoleDeptMapper roleDeptMapper;
    @Autowired
    private UserFeignClient userFeignClient;
    @Autowired
    private SysDeptConverter deptConverter;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(SysDeptVO deptVO) {
        SysDeptDO deptDO = deptConverter.toDO(deptVO);
        if (deptDO.getStatus() == null) {
            deptDO.setStatus(STATUS_NORMAL);
        }
        if (deptMapper.insert(deptDO) != INSERT_SUCCESS) {
            throw new BusinessException(I18nUtils.msg("system.dept.insert.failed"));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(SysDeptVO deptVO) {
        if (deptVO.getId() == null) {
            throw new BusinessException(I18nUtils.msg("system.dept.id.blank"));
        }
        if (deptVO.getParentId() != null && deptVO.getParentId().equals(deptVO.getId())) {
            throw new BusinessException(I18nUtils.msg("system.dept.parent.self"));
        }
        SysDeptDO deptDO = deptConverter.toDO(deptVO);
        if (deptMapper.updateById(deptDO) != INSERT_SUCCESS) {
            throw new BusinessException(I18nUtils.msg("system.dept.update.failed"));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(Long id) {
        long childCount = deptMapper.selectCount(
                new LambdaQueryWrapper<SysDeptDO>().eq(SysDeptDO::getParentId, id));
        if (childCount > 0) {
            throw new BusinessException(I18nUtils.msg("system.dept.has.children"));
        }
        deptMapper.deleteById(id);
        roleDeptMapper.delete(new LambdaQueryWrapper<SysRoleDeptDO>().eq(SysRoleDeptDO::getDeptId, id));
        // 同步清理用户-部门关联，避免用户归属已删除部门
        Result<Void> result = userFeignClient.clearDept(id);
        if (result == null || !Boolean.TRUE.equals(result.getSuccess())) {
            String detail = result == null || result.getMessage() == null
                    ? "" : I18nUtils.msg("common.message.separator") + result.getMessage();
            throw new BusinessException(ResultCode.REMOTE_CALL_FAILED.getCode(),
                    I18nUtils.msg("user.dept.link.clear.failed") + detail);
        }
    }

    @Override
    public SysDeptDTO getById(Long id) {
        SysDeptDO deptDO = deptMapper.selectById(id);
        return deptConverter.toDTO(deptDO);
    }

    @Override
    public List<SysDeptDTO> listTree() {
        List<SysDeptDO> deptDOList = deptMapper.selectList(
                new LambdaQueryWrapper<SysDeptDO>().orderByAsc(SysDeptDO::getSortNo));
        List<SysDeptDTO> all = deptDOList.stream().map(deptConverter::toDTO).collect(Collectors.toList());
        return buildTree(all);
    }

    @Override
    public List<Long> listExistingIds(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return Collections.emptyList();
        }
        List<Long> distinctIds = ids.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (distinctIds.isEmpty()) {
            return Collections.emptyList();
        }
        return deptMapper.selectBatchIds(distinctIds).stream()
                .map(SysDeptDO::getId)
                .collect(Collectors.toList());
    }

    private List<SysDeptDTO> buildTree(List<SysDeptDTO> all) {
        Map<Long, List<SysDeptDTO>> childrenMap = all.stream().collect(
                Collectors.groupingBy(dept -> dept.getParentId() == null ? ROOT_PARENT_ID : dept.getParentId()));
        List<SysDeptDTO> roots = childrenMap.getOrDefault(ROOT_PARENT_ID, new ArrayList<>());
        fillChildren(roots, childrenMap);
        return roots;
    }

    private void fillChildren(List<SysDeptDTO> parents, Map<Long, List<SysDeptDTO>> childrenMap) {
        for (SysDeptDTO parent : parents) {
            List<SysDeptDTO> children = childrenMap.get(parent.getId());
            if (CollectionUtils.isEmpty(children)) {
                parent.setChildren(Collections.emptyList());
            } else {
                parent.setChildren(children);
                fillChildren(children, childrenMap);
            }
        }
    }
}
