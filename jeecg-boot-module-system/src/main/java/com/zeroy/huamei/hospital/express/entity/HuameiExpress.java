package com.zeroy.huamei.hospital.express.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

@Data
@TableName("huamei_express")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="huamei_express对象", description="华美物流信息")
public class HuameiExpress implements Serializable {
    private static final long serialVersionUID = 1L;

	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    // 订单ID
    private String orderId;

    // 物流公司名
    private String delivery;

    // 京东物流订单号
    private String deliveryOrderCode;

    // 物流运单号
    private String deliveryWaybillCode;

    // 收件人
    private String receiver;

    // 收件人手机号（防止地址修改导致源数据丢失
    private String receiverMobile;

    // 收件人地址（防止地址修改导致源数据丢失
    private String receiverAddress;

    /**
     * o2o 配送员轨迹地址
     */
    private String deliverLocationUrl;

    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    // 物流来源  1-处方订单；2-仟佰岁商城订单
    private Integer source;

    public static final int SOURCE_PRESCRIPTION = 1;
    public static final int SOURCE_SHOP_QIANBS = 2;

}
