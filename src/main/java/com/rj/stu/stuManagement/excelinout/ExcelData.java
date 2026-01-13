package com.rj.stu.stuManagement.excelinout;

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
    private String name;

    @Column(name = "data_id")
    private String dataId;

    @Column(name = "address")
    private String address;
}
