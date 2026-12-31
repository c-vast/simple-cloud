package com.vast.notice.vo;

import com.vast.common.annotation.valid.InsertValid;
import com.vast.common.annotation.valid.UpdateValid;
import com.vast.common.base.vo.BaseVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Date;
import java.util.List;

/**
 * 公告新增/编辑请求。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class NoticeSaveVO extends BaseVO<Long> {

    @NotBlank(message = "{validation.notice.title.not.blank}", groups = {InsertValid.class, UpdateValid.class})
    @Size(max = 128, message = "{validation.notice.title.too.long}", groups = {InsertValid.class, UpdateValid.class})
    private String title;

    @NotBlank(message = "{validation.notice.content.not.blank}", groups = {InsertValid.class, UpdateValid.class})
    private String content;

    @NotBlank(message = "{validation.notice.category.not.blank}", groups = {InsertValid.class, UpdateValid.class})
    private String category;

    @NotNull(message = "{validation.notice.priority.not.null}", groups = {InsertValid.class, UpdateValid.class})
    private Integer priority;

    @NotBlank(message = "{validation.notice.scope.type.not.blank}", groups = {InsertValid.class, UpdateValid.class})
    private String scopeType;

    /** scopeType != ALL 时必填，为目标用户ID/角色ID/部门ID列表 */
    private List<Long> scopeTargets;

    @NotEmpty(message = "{validation.notice.channels.not.empty}", groups = {InsertValid.class, UpdateValid.class})
    private List<String> channels;

    private Integer pinned;

    /** 生效开始时间；为空表示发布后立即生效 */
    private Date effectiveStart;

    /** 生效结束时间；为空表示长期有效 */
    private Date effectiveEnd;
}
