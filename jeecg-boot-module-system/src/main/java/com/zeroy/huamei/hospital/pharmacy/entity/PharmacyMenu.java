package com.zeroy.huamei.hospital.pharmacy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import lombok.Data;

/**
 * @Description: 药房目录
 * @Author: lty
 * @Date: 2024-01-03
 */
@Data
@TableName("pharmacy_menu")
@ApiModel(value = "pharmacy_name对象", description = "药房目录表")
public class PharmacyMenu {

    @TableId(type = IdType.AUTO)
    private Integer id;
    // 药房ID
    @JsonSerialize(using = ToStringSerializer.class)
    private Long pharmacyId;
    // 目录名
    private String name;
    // 折扣
    private Integer discount;
    // 是否默认
    private Boolean isDefault;

    public PharmacyMenu(){}

    public PharmacyMenu(Pharmacy pharmacy){
        this.pharmacyId = pharmacy.getId();
        this.name = pharmacy.getName() + "原价";
        this.discount = 100;
        this.isDefault = true;
    }
}
