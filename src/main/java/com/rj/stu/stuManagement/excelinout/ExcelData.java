package com.rj.stu.stuManagement.excelinout;

import com.alibaba.excel.annotation.ExcelProperty;
import com.rj.stu.stuManagement.easyExcel.CustomStringConverter;
import lombok.Data;
import javax.persistence.*;

@Data
@Entity
@Table(name = "excel_data")
public class ExcelData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name")
    @ExcelProperty(value = "name", converter = CustomStringConverter.class)
    private String name;

    @Column(name = "data_id")
    @ExcelProperty(value = "data_id", converter = CustomStringConverter.class)
    private String dataId;

    @Column(name = "address")
    @ExcelProperty(value = "address", converter = CustomStringConverter.class)
    private String address;

    @Column(name = "insetFlag")
    @ExcelProperty(value = "insetFlag", converter = CustomStringConverter.class)
    private String insetFlag;
}
