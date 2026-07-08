package com.zeroy.huamei.shop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import java.io.Serializable;

/**
 * @Description: 订单发票
 * @Date:   2024-11-22
 */
@Slf4j
@Data
@TableName("invoice_information")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="invoice_information对象", description="订单发票")
public class InvoiceInformation implements Serializable {
    private static final long serialVersionUID = 1L;

	@TableId(type = IdType.AUTO)
    private Integer id;

    // 税号
    private String taxId;

    // 抬头
    private String title;

    // 邮箱 (若填写了邮箱地址, 系统不会自动发送电子发票至邮箱, 而是由运营人员手工发送) (非必填)
    private String email;

    //订单表Id
    private String huameiOrderId;

    //来源 1、商城 2、处方
    private String type;

    //来源 1、企业 2、个人
    private String source;

    /**发送状态 1、发送 2、未发送**/
    private Integer sendStatue;

    /**是否需要发票 1、需要 2、不需要**/
    private String statue;

    /**发票信息 URL**/
    private String invoiceUrl;

    public static final String TYPE_STATUE_1 = "1";
    public static final String TYPE_STATUE_2 = "2";

    public static final String INVOICEINFORMATION_STATUE_1 = "1";
    public static final String INVOICEINFORMATION_STATUE_2 = "2";
}
