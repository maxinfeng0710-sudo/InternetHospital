package com.zeroy.huamei.shop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zeroy.huamei.hospital.address.entity.PersonAddress;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;

/**
 * @Description: 订单地址
 * @Date:   2023-08-09
 */
@Data
@TableName("order_address")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="order_address对象", description="订单地址")
public class OrderAddress implements Serializable {
    private static final long serialVersionUID = 1L;

	@TableId(type = IdType.AUTO)
    private Integer id;

    // 地址
    private String address;

    // 姓名
    private String name;

    // 手机号
    private String phone;

    // 订单id
    private Integer orderId;
    // 经度
    private String lng;
    // 纬度
    private String lat;

    //地区code
    private String districtCode;

    public OrderAddress(){}

    public OrderAddress(PersonAddress address, Integer orderId){
        this.address = address.fullAddress();
        this.name = address.getRecipient();
        this.phone = address.getPhone();
        this.lng = address.getLng();
        this.lat = address.getLat();
        this.districtCode = address.getDistrictCode();
        this.orderId = orderId;

    }

}
