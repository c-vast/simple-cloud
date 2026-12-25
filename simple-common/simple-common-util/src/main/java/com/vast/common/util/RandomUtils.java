package com.vast.common.util;

import java.text.DecimalFormat;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 随机数工具类
 */
public final class RandomUtils {

    /** 混合模式：字母+数字的组合 */
    public static final int MODE_MIXED = 0;
    /** 数字模式 */
    public static final int MODE_NUMBER = 1;
    /** 字母模式 */
    public static final int MODE_CHAR = 2;

    private static final int RADIX = 10;
    private static final int ALPHABET_SIZE = 26;
    private static final int UPPER_CASE_OFFSET = 65;
    private static final int LOWER_CASE_OFFSET = 97;
    private static final int MAX_DIGIT = 9;

    private RandomUtils() {
    }

    /**
     * 随机字符串
     *
     * @param length 字符串长度
     * @param model  随机模式，取值见 {@link RandomUtils#MODE_CHAR}、{@link RandomUtils#MODE_MIXED}、{@link RandomUtils#MODE_NUMBER}
     * @return 随机字符串
     */
    public static String randomString(int length, int model) {
        if (model == MODE_MIXED) {
            StringBuilder stringBuilder = new StringBuilder();
            for (int i = 0; i < length; i++) {
                if (ThreadLocalRandom.current().nextBoolean()) {
                    stringBuilder.append(randomChar());
                } else {
                    stringBuilder.append(ThreadLocalRandom.current().nextInt(MAX_DIGIT));
                }
            }
            return stringBuilder.toString();
        } else if (model == MODE_NUMBER) {
            int max = (int) Math.pow(RADIX, length) - 1;
            int r = ThreadLocalRandom.current().nextInt(max);
            return String.format("%0".concat(String.valueOf(length)).concat("d"), r);
        } else if (model == MODE_CHAR) {
            StringBuilder stringBuilder = new StringBuilder();
            for (int i = 0; i < length; i++) {
                stringBuilder.append(randomChar());
            }
            return stringBuilder.toString();
        } else {
            throw new IllegalArgumentException("未知随机数生成模式: " + model);
        }
    }

    private static char randomChar() {
        int num = ThreadLocalRandom.current().nextInt(ALPHABET_SIZE);
        if (ThreadLocalRandom.current().nextBoolean()) {
            num += UPPER_CASE_OFFSET;
        } else {
            num += LOWER_CASE_OFFSET;
        }
        return (char) num;
    }

    /**
     * 获取指定长度的随机数字串
     *
     * @param len 长度，范围 1-9
     * @return 随机数字串
     */
    public static String getRandomStr(int len) {
        if (len < 1 || len > MAX_DIGIT) {
            throw new IllegalArgumentException("长度不正确，应为 1-9: " + len);
        }
        String maxRange = String.format("%0" + len + "d", MAX_DIGIT).replace("0", String.valueOf(MAX_DIGIT));
        int randomNumber = ThreadLocalRandom.current().nextInt(Integer.parseInt(maxRange)) + 1;
        String randomNumberStr = String.valueOf(randomNumber);
        if (randomNumberStr.length() < len) {
            String paddingPattern = String.format("%0" + len + "d", 0);
            DecimalFormat decimalFormat = new DecimalFormat(paddingPattern);
            randomNumberStr = decimalFormat.format(randomNumber);
        }
        return randomNumberStr;
    }
}
