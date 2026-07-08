package com.zeroy.huamei.hospital.afterSaleRecord.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

/**
 * <p>
 * 售后记录信息
 * </p>
 *
 * @Author qyw
 * @since 2025-11-14
 */
@Data
@TableName("after_sale_record")
public class AfterSaleRecord  implements Serializable {
    private static final long serialVersionUID = 1L;


    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 售后类型（商家主动退款、用户主动取消等）
     */
    private String type;

    /**
     * 退款原因
     */
    private String refundReason;


    /**
     * 退款渠道说明（线下退款、线上退款等）
     */
    private String refundChannel;


    /**
     * 退款金额
     */
    private BigDecimal amount;

    /**
     * 报销额度退回金额
     */
    private BigDecimal reimbursementAmount;


    /**
     * 退款时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date refundTime;

    /**
     * 操作人
     */
    private String operator;

    /**
     * 业务ID
     */
    private String businessId;

}