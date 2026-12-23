package com.vast.common.util;

import cn.hutool.crypto.digest.BCrypt;

/**
 * 密码加密与校验工具，基于 BCrypt 单向哈希（自带随机盐，不可逆）。
 */
public class PasswordUtils {

    private static final String[] BCRYPT_PREFIXES = {"$2a$", "$2b$", "$2y$"};

    private PasswordUtils() {
    }

    /**
     * 对明文密码进行 BCrypt 加密。
     *
     * @param rawPassword 明文密码
     * @return BCrypt 哈希串
     */
    public static String encode(String rawPassword) {
        return BCrypt.hashpw(rawPassword);
    }

    /**
     * 校验明文密码与存储密码是否匹配。
     * 兼容存量明文密码：若存储的不是 BCrypt 哈希，则退化为明文比对，
     * 避免改造后已有账号无法登录；待用户重新设置密码后自动转为加密存储。
     *
     * @param rawPassword    明文密码
     * @param storedPassword 数据库/缓存中存储的密码
     * @return 是否匹配
     */
    public static boolean matches(String rawPassword, String storedPassword) {
        if (rawPassword == null || storedPassword == null) {
            return false;
        }
        if (isEncoded(storedPassword)) {
            return BCrypt.checkpw(rawPassword, storedPassword);
        }
        return rawPassword.equals(storedPassword);
    }

    /**
     * 判断密码是否已为 BCrypt 哈希。
     */
    public static boolean isEncoded(String password) {
        if (password == null) {
            return false;
        }
        for (String prefix : BCRYPT_PREFIXES) {
            if (password.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }
}
