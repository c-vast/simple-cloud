package com.vast.notice.enums;

import java.util.Arrays;

/**
 * 公告发布范围类型。
 */
public enum NoticeScopeType {

    /** 全员 */
    ALL("ALL", "全员"),
    /** 指定用户 */
    USER("USER", "指定用户"),
    /** 指定角色分组 */
    ROLE("ROLE", "角色分组"),
    /** 指定部门分组 */
    DEPT("DEPT", "部门分组");

    private final String code;
    private final String label;

    NoticeScopeType(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    public static boolean contains(String code) {
        return Arrays.stream(values()).anyMatch(scope -> scope.code.equals(code));
    }
}
