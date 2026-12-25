package com.vast.common.util;

import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.symmetric.AES;

/**
 * 对称加密解密帮助类，基于 Hutool 封装。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
public final class AesUtils {

    private AesUtils() {
    }

    /**
     * 使用 AES 加密内容并返回十六进制字符串。
     *
     * @param content 待加密明文
     * @param key     密钥
     * @return 加密后的十六进制字符串
     */
    public static String encrypt(String content, String key) {
        AES aes = createAES(key);
        return aes.encryptHex(content);
    }

    /**
     * 使用 AES 解密十六进制字符串。
     *
     * @param content 待解密的十六进制字符串
     * @param key     密钥
     * @return 解密后的明文
     */
    public static String decrypt(String content, String key) {
        AES aes = createAES(key);
        return aes.decryptStr(content);
    }

    private static AES createAES(String key) {
        return SecureUtil.aes(key.getBytes());
    }
}
