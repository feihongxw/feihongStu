package com.rj.stu.stuManagement.easyExcel;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.ReadCellData;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;

public class CustomStringConverter implements Converter<String> {

    /**
     * 支持的类型：声明这个转换器能处理所有类型的单元格数据
     */
    @Override
    public Class<?> supportJavaTypeKey() {
        return String.class;
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return CellDataTypeEnum.STRING; // 标记为处理STRING类型（但实际会处理所有类型）
    }

    /**
     * 将Excel单元格数据转换为Java对象（读取时）
     */
    @Override
    public String convertToJavaData(ReadCellData<?> cellData,
                                    ExcelContentProperty contentProperty,
                                    GlobalConfiguration globalConfiguration) {
        // 统一转为字符串
        return cellData.getStringValue(); // 无论原始格式是什么都调用getStringValue()

        // 如果需要更严格的空值处理：
        // return cellData.getType() == CellDataTypeEnum.EMPTY ? null : cellData.getStringValue();
    }

    /**
     * 将Java对象转换为Excel单元格数据（写入时）
     */
    @Override
    public WriteCellData<?> convertToExcelData(String value,
                                               ExcelContentProperty contentProperty,
                                               GlobalConfiguration globalConfiguration) {
        return new WriteCellData<>(value);
    }
}

