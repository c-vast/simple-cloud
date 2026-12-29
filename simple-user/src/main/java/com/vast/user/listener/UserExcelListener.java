package com.vast.user.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.vast.common.web.exception.BusinessException;
import com.vast.common.web.util.I18nUtils;
import com.vast.user.service.UserService;
import com.vast.user.vo.UserExcelVO;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * 用户 Excel 导入监听器，逐条入库，单行失败不影响其他行。
 */
@Slf4j
public class UserExcelListener extends AnalysisEventListener<UserExcelVO> {

    private final UserService userService;
    private final List<String> errors = new ArrayList<>();
    private int successCount;

    public UserExcelListener(UserService userService) {
        this.userService = userService;
    }

    @Override
    public void invoke(UserExcelVO data, AnalysisContext context) {
        int rowNum = context.readRowHolder().getRowIndex() + 1;
        try {
            userService.importOne(data);
            successCount++;
        } catch (BusinessException e) {
            errors.add(I18nUtils.msg("user.excel.row.error", rowNum, e.getMessage()));
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        log.info("用户导入完成，成功 {} 条，失败 {} 条", successCount, errors.size());
    }

    /**
     * 导入是否有校验失败的数据。
     */
    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    /**
     * 获取错误信息列表。
     */
    public List<String> getErrors() {
        return errors;
    }

    /**
     * 获取成功导入的条数。
     */
    public int getSuccessCount() {
        return successCount;
    }
}
