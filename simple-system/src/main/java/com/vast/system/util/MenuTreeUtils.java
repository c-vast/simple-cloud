package com.vast.system.util;

import com.vast.system.dto.SysMenuDTO;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 菜单树构建工具类。
 */
public final class MenuTreeUtils {

    private static final long ROOT_PARENT_ID = 0L;

    private MenuTreeUtils() {
    }

    /**
     * 将菜单列表构建为树形结构。父级不在集合中的节点（如仅授权了子节点）作为根节点处理，避免数据丢失。
     */
    public static List<SysMenuDTO> buildTree(List<SysMenuDTO> all) {
        if (CollectionUtils.isEmpty(all)) {
            return new ArrayList<>();
        }
        Set<Long> idSet = all.stream().map(SysMenuDTO::getId).collect(Collectors.toSet());
        Map<Long, List<SysMenuDTO>> childrenMap = all.stream().collect(
                Collectors.groupingBy(menu -> isValidParent(menu, idSet) ? menu.getParentId() : ROOT_PARENT_ID));
        List<SysMenuDTO> roots = childrenMap.getOrDefault(ROOT_PARENT_ID, new ArrayList<>());
        fillChildren(roots, childrenMap);
        return roots;
    }

    private static boolean isValidParent(SysMenuDTO menu, Set<Long> idSet) {
        return menu.getParentId() != null
                && menu.getParentId() != ROOT_PARENT_ID
                && idSet.contains(menu.getParentId());
    }

    private static void fillChildren(List<SysMenuDTO> parents, Map<Long, List<SysMenuDTO>> childrenMap) {
        for (SysMenuDTO parent : parents) {
            List<SysMenuDTO> children = childrenMap.get(parent.getId());
            if (CollectionUtils.isEmpty(children)) {
                parent.setChildren(Collections.emptyList());
            } else {
                parent.setChildren(children);
                fillChildren(children, childrenMap);
            }
        }
    }
}
