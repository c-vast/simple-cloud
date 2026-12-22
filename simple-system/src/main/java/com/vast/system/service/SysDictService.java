package com.vast.system.service;

import com.vast.system.dto.SysDictDTO;
import com.vast.system.vo.SysDictVO;

import java.util.List;
import java.util.Map;

public interface SysDictService {

    /**
     * 翻译字典编码为名称。
     */
    String translate(String dictType, String code);

    /**
     * 按 ID 查询字典项。
     */
    SysDictDTO getById(Long id);

    /**
     * 查询全部字典项。
     */
    List<SysDictDTO> listAll();

    /**
     * 按字典类型查询字典项。
     */
    List<SysDictDTO> listByType(String dictType);

    /**
     * 查询全部字典项并按类型分组。
     */
    Map<String, List<SysDictDTO>> listGroupByType();

    /**
     * 新增字典项。
     */
    void save(SysDictVO dictVO);

    /**
     * 更新字典项。
     */
    void update(SysDictVO dictVO);

    /**
     * 删除字典项。
     */
    void remove(Long id);

    /**
     * 批量新增字典项。
     */
    void batchSave(List<SysDictVO> dictVOList);

    /**
     * 刷新指定字典类型的缓存。
     */
    void refreshCache(String dictType);

    /**
     * 刷新全部字典缓存。
     */
    void refreshAllCache();
}
