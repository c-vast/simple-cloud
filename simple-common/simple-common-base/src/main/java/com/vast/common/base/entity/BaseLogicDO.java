package com.vast.common.base.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.io.Serializable;

/**
 * 支持逻辑删除的基础实体类。
 *
 * @param <PK> 主键类型
 * @param <T>  实体类型
 * @author hechenghao1998@foxmail.com
 * @since 1.0.0
 */
@Data
public abstract class BaseLogicDO<PK extends Serializable, T extends Model<T>> extends BaseDO<PK, T> {

    /** 逻辑删除标记：0 未删除，1 已删除 */
    @TableLogic
    @TableField(fill = FieldFill.INSERT)
    private Integer deleted;
}
