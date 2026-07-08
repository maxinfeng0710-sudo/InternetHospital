package com.zeroy.huamei.hospital.pharmacy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.hospital.pharmacy.dto.PharmacyDeliveryConfigDTO;
import io.swagger.annotations.ApiModel;
import lombok.Data;

/**
 * @Description: 药房配送范围配置表
 * @Author: lty
 * @Date: 2024-11-05
 */
@Data
@TableName("pharmacy_delivery_config")
@ApiModel(value = "pharmacy_delivery_config对象", description = "药房配送范围配置表")
public class PharmacyDeliveryConfig {

    @TableId(type = IdType.AUTO)
    private Integer id;
    // 药房ID
    @JsonSerialize(using = ToStringSerializer.class)
    private Long pharmacyId;
    // 1-全国可配送；2-限制可配送城市；3-限制不可配送城市
    private Integer deliveryType;

    public PharmacyDeliveryConfig() {}

    public PharmacyDeliveryConfig(Long pharmacyId) {
        this.pharmacyId = pharmacyId;
        this.deliveryType = 1;
    }

    public PharmacyDeliveryConfig(PharmacyDeliveryConfigDTO dto) {
        this.id = dto.getId();
        this.pharmacyId = dto.getPharmacyId();
        this.deliveryType = dto.getDeliveryType();
    }

}
