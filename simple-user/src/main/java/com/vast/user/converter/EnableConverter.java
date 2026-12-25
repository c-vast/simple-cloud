package com.vast.user.converter;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.ReadCellData;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;

/**
 * 用户状态转换器：Excel 中的“启用/禁用”与数据库中的 1/0 相互转换。
 */
public class EnableConverter implements Converter<Integer> {

    private static final String ENABLED = "启用";
    private static final String DISABLED = "禁用";
    private static final int ENABLED_CODE = 1;
    private static final int DISABLED_CODE = 0;

    @Override
    public Class<?> supportJavaTypeKey() {
        return Integer.class;
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return CellDataTypeEnum.STRING;
    }

    @Override
    public Integer convertToJavaData(ReadCellData<?> cellData, ExcelContentProperty contentProperty,
                                     GlobalConfiguration globalConfiguration) {
        String value = cellData.getStringValue();
        if (value != null && ENABLED.equals(value.trim())) {
            return ENABLED_CODE;
        }
        return DISABLED_CODE;
    }

    @Override
    public WriteCellData<String> convertToExcelData(Integer value, ExcelContentProperty contentProperty,
                                                    GlobalConfiguration globalConfiguration) {
        if (Integer.valueOf(ENABLED_CODE).equals(value)) {
            return new WriteCellData<>(ENABLED);
        }
        return new WriteCellData<>(DISABLED);
    }
}
