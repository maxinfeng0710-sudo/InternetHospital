package com.zeroy.huamei.hospital.pharmacy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import lombok.Data;

/**
 * @Description: 药房配送范围表
 * @Author: lty
 * @Date: 2024-11-05
 */
@Data
@TableName("pharmacy_delivery_area")
@ApiModel(value = "pharmacy_delivery_area对象", description = "药房配送范围配置表")
public class PharmacyDeliveryArea {

    @TableId(type = IdType.AUTO)
    private Integer id;
    // 配置ID
    private Integer pharmacyDeliveryConfigId;
    // 可配送/不可配送省份
    private String province;
    // 可配送/不可配送城市
    private String city;
}
