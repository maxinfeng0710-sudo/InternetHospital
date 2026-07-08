package com.zeroy.huamei.hospital.api.yaoFangWang.dto;

import lombok.Data;

/**
 * 地址信息实体（多个接口通用）
 */
@Data
public class AddressInfoDTO {
    /**
     * 省
     */
    private String province;
    /**
     * 市
     */
    private String city;
    /**
     * 区
     */
    private String area;
    /**
     * 详细收货地址（下单接口必填，其他接口可选）
     */
    private String address_name;
    /**
     * 收货人姓名（下单接口必填）
     */
    private String real_name;
    /**
     * 收货人电话（下单接口必填）
     */
    private String mobile;
}
