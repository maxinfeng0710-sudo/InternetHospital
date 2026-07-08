package com.zeroy.huamei.hospital.pharmacy.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyDeliveryConfig;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class PharmacyDeliveryConfigDTO {

    @TableId(type = IdType.AUTO)
    private Integer id;
    // 药房ID
    @JsonSerialize(using = ToStringSerializer.class)
    private Long pharmacyId;
    // 1-全国可配送；2-限制可配送城市；3-限制不可配送城市
    private Integer deliveryType;
    // 可配送/不可配送城市
    private List<List<String>> area;

    public PharmacyDeliveryConfigDTO() {}

    public PharmacyDeliveryConfigDTO(PharmacyDeliveryConfig pharmacyDeliveryConfig) {
        this.id = pharmacyDeliveryConfig.getId();
        this.pharmacyId = pharmacyDeliveryConfig.getPharmacyId();
        this.deliveryType = pharmacyDeliveryConfig.getDeliveryType();
        this.area = new ArrayList<>();
    }
}
