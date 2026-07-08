package com.zeroy.huamei.hospital.pharmacy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.zeroy.huamei.hospital.pharmacy.excel.PharmacySubExcel;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Description: 子药房
 */
@Data
@TableName("pharmacy_sub")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="pharmacy_sub对象", description="子药房")
public class PharmacySub implements Serializable {
    private static final long serialVersionUID = 1L;

	@TableId(type = IdType.AUTO)
    private Integer id;

    // 药房名
    @Excel(name = "药店名称")
    private String name;

    // 药房ID
    private Long pharmacyId;

    // 是否备案
    private Boolean isUpload;

    // 是否启用
    @Excel(name = "是否启用")
    private Boolean isEnabled;

    // 创建时间
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private java.util.Date createTime;

    public PharmacySub(){}

    public PharmacySub(PharmacySubExcel excel, Long pharmacyId){
        this.pharmacyId = pharmacyId;
        this.name = excel.getName();
        this.isEnabled = excel.getIsEnabled().equals("是");
        this.isUpload = false;
        this.createTime = new Date();
    }
}
