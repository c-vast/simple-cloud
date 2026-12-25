package com.vast.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vast.common.redis.component.RedisOperator;
import com.vast.common.web.exception.BusinessException;
import com.vast.system.dto.SysDictDTO;
import com.vast.system.entity.SysDictDO;
import com.vast.system.mapper.SysDictMapper;
import com.vast.system.service.SysDictService;
import com.vast.system.vo.SysDictVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SysDictServiceImpl implements SysDictService {

    private static final int STATUS_NORMAL = 1;
    private static final int INSERT_SUCCESS = 1;
    private static final String DICT_KEY_PREFIX = "sys:dict:";
    /** 字典缓存过期时间（秒） */
    private static final long DICT_CACHE_SECONDS = 3600L;
    /** 空字典类型哨兵值，防止缓存穿透 */
    private static final String EMPTY_MARKER = "__EMPTY__";
    /** 空字典类型哨兵值对应的缓存值 */
    private static final String EMPTY_MARKER_VALUE = "1";

    @Autowired
    private SysDictMapper sysDictMapper;

    @Autowired
    private RedisOperator redisOperator;

    @Override
    public String translate(String dictType, String code) {
        if (code == null || dictType == null) {
            return code;
        }
        return getDictMap(dictType).getOrDefault(code, code);
    }

    @Override
    public SysDictDTO getById(Long id) {
        return convert(sysDictMapper.selectById(id));
    }

    @Override
    public List<SysDictDTO> listAll() {
        List<SysDictDO> dictDOList = sysDictMapper.selectList(
                new LambdaQueryWrapper<SysDictDO>().orderByAsc(SysDictDO::getDictType, SysDictDO::getSortNo));
        return dictDOList.stream().map(this::convert).collect(Collectors.toList());
    }

    @Override
    public List<SysDictDTO> listByType(String dictType) {
        List<SysDictDO> dictDOList = sysDictMapper.selectList(
                new LambdaQueryWrapper<SysDictDO>()
                        .eq(SysDictDO::getDictType, dictType)
                        .orderByAsc(SysDictDO::getSortNo));
        return dictDOList.stream().map(this::convert).collect(Collectors.toList());
    }

    @Override
    public Map<String, List<SysDictDTO>> listGroupByType() {
        List<SysDictDTO> all = listAll();
        Map<String, List<SysDictDTO>> result = new LinkedHashMap<>();
        for (SysDictDTO dict : all) {
            result.computeIfAbsent(dict.getDictType(), k -> new ArrayList<>()).add(dict);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(SysDictVO dictVO) {
        checkCodeUnique(dictVO.getDictType(), dictVO.getDictCode(), null);
        SysDictDO dictDO = new SysDictDO();
        BeanUtils.copyProperties(dictVO, dictDO);
        if (dictDO.getStatus() == null) {
            dictDO.setStatus(STATUS_NORMAL);
        }
        if (sysDictMapper.insert(dictDO) != INSERT_SUCCESS) {
            throw new BusinessException("新增字典失败");
        }
        refreshDict(dictVO.getDictType());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(SysDictVO dictVO) {
        if (dictVO.getId() == null) {
            throw new BusinessException("字典ID不能为空");
        }
        SysDictDO old = sysDictMapper.selectById(dictVO.getId());
        if (old == null) {
            throw new BusinessException("字典不存在");
        }
        checkCodeUnique(dictVO.getDictType(), dictVO.getDictCode(), dictVO.getId());
        SysDictDO dictDO = new SysDictDO();
        BeanUtils.copyProperties(dictVO, dictDO);
        if (sysDictMapper.updateById(dictDO) != INSERT_SUCCESS) {
            throw new BusinessException("更新字典失败");
        }
        refreshDict(old.getDictType());
        if (!Objects.equals(old.getDictType(), dictVO.getDictType())) {
            refreshDict(dictVO.getDictType());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(Long id) {
        SysDictDO dict = sysDictMapper.selectById(id);
        if (dict == null) {
            return;
        }
        sysDictMapper.deleteById(id);
        refreshDict(dict.getDictType());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchSave(List<SysDictVO> dictVOList) {
        if (CollectionUtils.isEmpty(dictVOList)) {
            return;
        }
        Set<String> affectedTypes = new HashSet<>(dictVOList.size());
        for (SysDictVO dictVO : dictVOList) {
            checkCodeUnique(dictVO.getDictType(), dictVO.getDictCode(), null);
            SysDictDO dictDO = new SysDictDO();
            BeanUtils.copyProperties(dictVO, dictDO);
            if (dictDO.getStatus() == null) {
                dictDO.setStatus(STATUS_NORMAL);
            }
            if (sysDictMapper.insert(dictDO) != INSERT_SUCCESS) {
                throw new BusinessException("批量新增字典失败");
            }
            affectedTypes.add(dictVO.getDictType());
        }
        affectedTypes.forEach(this::refreshDict);
    }

    @Override
    public void refreshCache(String dictType) {
        refreshDict(dictType);
    }

    @Override
    public void refreshAllCache() {
        Set<String> keys = redisOperator.scan(DICT_KEY_PREFIX + "*");
        keys.forEach(redisOperator::del);
    }

    /**
     * 获取某字典类型的 code -> name 映射（仅启用状态）。
     * 优先读 Redis Hash，未命中查库回填，空结果写入哨兵防止缓存穿透。
     */
    private Map<String, String> getDictMap(String dictType) {
        String key = DICT_KEY_PREFIX + dictType;
        Map<Object, Object> entries = redisOperator.hashGetAll(key);

        Map<String, String> result = new LinkedHashMap<>();
        if (entries != null && !entries.isEmpty()) {
            entries.forEach((k, v) -> {
                if (!EMPTY_MARKER.equals(String.valueOf(k))) {
                    result.put(String.valueOf(k), String.valueOf(v));
                }
            });
            return result;
        }

        List<SysDictDO> list = sysDictMapper.selectList(
                new LambdaQueryWrapper<SysDictDO>()
                        .eq(SysDictDO::getDictType, dictType)
                        .eq(SysDictDO::getStatus, STATUS_NORMAL)
                        .orderByAsc(SysDictDO::getSortNo));

        Map<Object, Object> dictMap = new LinkedHashMap<>();
        if (CollectionUtils.isEmpty(list)) {
            dictMap.put(EMPTY_MARKER, EMPTY_MARKER_VALUE);
        } else {
            for (SysDictDO dict : list) {
                dictMap.put(dict.getDictCode(), dict.getDictName());
            }
        }
        redisOperator.hashSetAll(key, dictMap);
        redisOperator.expire(key, DICT_CACHE_SECONDS);

        dictMap.forEach((k, v) -> {
            if (!EMPTY_MARKER.equals(String.valueOf(k))) {
                result.put(String.valueOf(k), String.valueOf(v));
            }
        });
        return result;
    }

    private void checkCodeUnique(String dictType, String dictCode, Long excludeId) {
        LambdaQueryWrapper<SysDictDO> wrapper = new LambdaQueryWrapper<SysDictDO>()
                .eq(SysDictDO::getDictType, dictType)
                .eq(SysDictDO::getDictCode, dictCode)
                .ne(excludeId != null, SysDictDO::getId, excludeId);
        if (sysDictMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("该字典类型下字典编码已存在");
        }
    }

    private void refreshDict(String dictType) {
        if (dictType == null) {
            return;
        }
        String key = DICT_KEY_PREFIX + dictType;
        redisOperator.del(key);
        getDictMap(dictType);
    }

    private SysDictDTO convert(SysDictDO dictDO) {
        if (dictDO == null) {
            return null;
        }
        SysDictDTO dto = new SysDictDTO();
        BeanUtils.copyProperties(dictDO, dto);
        return dto;
    }
}
