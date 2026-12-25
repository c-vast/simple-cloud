package com.vast.common.util;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * ID 生成工具。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
public final class IdUtils {

    private static final int WORKER_ID = 1;
    private static final int DATA_CENTER_ID = 1;
    private static final Snowflake SNOWFLAKE = IdUtil.createSnowflake(WORKER_ID, DATA_CENTER_ID);

    private IdUtils() {
    }

    /**
     * 生成雪花算法 ID。
     *
     * @return 全局唯一的长整型 ID
     */
    public static long getSnowflakeId() {
        return SNOWFLAKE.nextId();
    }

    /**
     * 生成不含连字符的 UUID 字符串。
     *
     * @return UUID 字符串
     */
    public static String getUUID() {
        return IdUtil.simpleUUID();
    }

    private static String getRandomId() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
        String randomId = dateFormat.format(new Date());
        return RandomUtils.getRandomStr(3) + randomId + RandomUtils.getRandomStr(3);
    }
}
