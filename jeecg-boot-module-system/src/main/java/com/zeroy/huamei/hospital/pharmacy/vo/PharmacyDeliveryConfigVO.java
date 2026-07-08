package com.zeroy.huamei.hospital.pharmacy.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.common.AddressUtil;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyDeliveryConfig;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class PharmacyDeliveryConfigVO {

    @TableId(type = IdType.AUTO)
    private Integer id;
    // 药房ID
    @JsonSerialize(using = ToStringSerializer.class)
    private Long pharmacyId;
    // 1-全国可配送；2-限制可配送城市；3-限制不可配送城市
    private Integer deliveryType;
    // 可配送/不可配送城市
    private List<List<String>> area;
    //资质文件
    private String qualification;

    public PharmacyDeliveryConfigVO() {}

    public PharmacyDeliveryConfigVO(PharmacyDeliveryConfig pharmacyDeliveryConfig) {
        this.id = pharmacyDeliveryConfig.getId();
        this.pharmacyId = pharmacyDeliveryConfig.getPharmacyId();
        this.deliveryType = pharmacyDeliveryConfig.getDeliveryType();
        this.area = new ArrayList<>();
    }

    public boolean canBeDelivered(String location) {
        if (deliveryType == 1) {
            return true;
        }
        if (deliveryType == 2) {
            for (List<String> strings : area) {
                if (strings.size() == 1 && strings.get(0).equals(AddressUtil.province(location))) {
                    return true;
                }
                if (strings.size() == 2 && strings.get(1).equals(AddressUtil.city(location))) {
                    return true;
                }
            }
            return false;
        }
        if (deliveryType == 3) {
            for (List<String> strings : area) {
                if (strings.size() == 1 && strings.get(0).equals(AddressUtil.province(location))) {
                    return false;
                }
                if (strings.size() == 2 && strings.get(1).equals(AddressUtil.city(location))) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }
}
