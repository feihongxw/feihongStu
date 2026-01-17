package com.rj.stu.stuManagement.easyExcel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.converters.ReadConverterContext;
import com.alibaba.excel.converters.WriteConverterContext;
import com.alibaba.excel.metadata.data.WriteCellData;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ExcelConfig {

    public static class TrimStringConverter implements Converter<String> {
        @Override
        public String convertToJavaData(ReadConverterContext<?> context) {
            return context.getReadCellData().getStringValue().trim();
        }

        @Override
        public WriteCellData<?> convertToExcelData(WriteConverterContext<String> context) {
            return new WriteCellData<>(context.getValue().trim());
        }
    }
}
