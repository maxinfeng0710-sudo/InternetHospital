package com.zeroy.huamei.hospital.rpc.webao.dto.sub;

import com.zeroy.huamei.hospital.address.entity.PersonAddress;
import com.zeroy.huamei.shop.entity.OrderAddress;
import lombok.Data;

@Data
public class DeliveryAddressDTO {
    // 收件人姓名
    private String consigneeName;

    // 收件人手机
    private String consigneePhone;

    // 收件地址
    private String shippingAddress;

    // 经度
    private String longitude;

    // 纬度
    private String latitude;

    public DeliveryAddressDTO(){}

    public DeliveryAddressDTO(PersonAddress address){
        this.consigneeName = address.getRecipient();
        this.consigneePhone = address.getPhone();
        this.shippingAddress = address.fullAddress();
        this.latitude = address.getLat();
        this.longitude = address.getLng();
    }

    public DeliveryAddressDTO(OrderAddress address){
        this.consigneeName = address.getName();
        this.consigneePhone = address.getPhone();
        this.shippingAddress = address.getAddress();
        this.latitude = address.getLat();
        this.longitude = address.getLng();
    }

}
