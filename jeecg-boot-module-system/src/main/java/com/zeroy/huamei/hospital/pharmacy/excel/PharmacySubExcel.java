package com.zeroy.huamei.hospital.pharmacy.excel;

import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;

@Data
public class PharmacySubExcel implements Serializable {
    private static final long serialVersionUID = 1L;

    @Excel(name = "药店名称")
    private String name;

    @Excel(name = "是否启用")
    private String isEnabled;
}
