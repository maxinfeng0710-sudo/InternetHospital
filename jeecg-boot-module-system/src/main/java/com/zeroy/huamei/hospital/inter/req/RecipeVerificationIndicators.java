package com.zeroy.huamei.hospital.inter.req;

import lombok.Data;

import java.util.Date;

@Data
public class RecipeVerificationIndicators {

    // 机构相关字段
    private String unitID;         // 监管平台机构ID
    private String organID;        // 机构唯一号
    private String organName;      // 机构名称
    // 业务ID相关
    private String bussID;         // 问诊记录ID
    private String recipeUniqueID; // 处方唯一标识
    private String recipeID;       // 处方ID
    // 配送及核销信息
    private String deliveryType;   // 配送类型
    private Date verificationTime; // 核销时间
    private String deliveryFirm;   // 配送企业名称
    private String isPay;          // 是否支付（1：是，0：否）
    private double totalFee;       // 总费用
    // 上传时间
    private Date UploadTime;       // 数据更新时间
    private String deliveryPeople;

}
