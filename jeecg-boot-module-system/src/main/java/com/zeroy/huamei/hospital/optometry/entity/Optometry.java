package com.zeroy.huamei.hospital.optometry.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @author MXF
 * @date 2023/12/21
 */
@Data
@TableName("optometry")
public class Optometry implements Serializable {

    private static final long serialVersionUID = 1L;
    /**
     * 主键
     */
    @Excel(name = "ID", width = 15)
    @ApiModelProperty(value = "ID")
    @TableId(type = IdType.AUTO)
    private Integer id;
    /**
     * 微信id
     */
    @Excel(name = "微信id", width = 15)
    @ApiModelProperty(value = "微信id")
    private String wxId;
    /**
     * 会员卡号
     */
    @Excel(name = "会员卡号", width = 15)
    @ApiModelProperty(value = "会员卡号")
    private String cardNumber;
    /**
     * 会员卡密
     */
    @Excel(name = "会员卡密", width = 15)
    @ApiModelProperty(value = "会员卡密")
    private String cardNumberPwd;
    /**
     * 购买时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "购买时间")
    private Date purchaseTime;

    /**
     * 会员卡密
     */
    @Excel(name = "会员卡密", width = 15)
    @ApiModelProperty(value = "会员卡密")
    private String orderId;

    /**
     * 创建时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 修改时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "修改时间")
    private Date updateTime;
}
