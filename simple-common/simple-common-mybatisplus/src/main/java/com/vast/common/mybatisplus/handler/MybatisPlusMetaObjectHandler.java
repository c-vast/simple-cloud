package com.vast.common.mybatisplus.handler;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * MyBatis-Plus 公共字段自动填充处理器。
 *
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
@Component
public class MybatisPlusMetaObjectHandler implements MetaObjectHandler {

    private static final String CREATE_TIME = "createTime";
    private static final String UPDATE_TIME = "updateTime";
    private static final String DELETED = "deleted";
    private static final int NOT_DELETED = 0;

    @Override
    public void insertFill(MetaObject metaObject) {
        if (metaObject.hasSetter(DELETED)) {
            Object deleted = getFieldValByName(DELETED, metaObject);
            if (deleted == null) {
                this.strictInsertFill(metaObject, DELETED, Integer.class, NOT_DELETED);
            }
        }
        if (metaObject.hasSetter(CREATE_TIME)) {
            Object createTime = getFieldValByName(CREATE_TIME, metaObject);
            if (createTime == null) {
                strictInsertFill(metaObject, CREATE_TIME, Date.class, new Date());
            }
        }
        if (metaObject.hasSetter(UPDATE_TIME)) {
            Object updateTime = getFieldValByName(UPDATE_TIME, metaObject);
            if (updateTime == null) {
                strictInsertFill(metaObject, UPDATE_TIME, Date.class, new Date());
            }
        }
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        if (metaObject.hasSetter(UPDATE_TIME)) {
            Object updateTime = getFieldValByName(UPDATE_TIME, metaObject);
            if (updateTime == null) {
                strictUpdateFill(metaObject, UPDATE_TIME, Date.class, new Date());
            }
        }
    }
}
