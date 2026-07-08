package com.zeroy.huamei.hospital.doctor.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 药品处方详情
 * @author zeroy
 *
 */
@Data
public class Recipe {
	// 药品ID
	private Long id;
	// codexBase表ID
	private Long baseId;
	// 处方ID
	private Long prescriptionId;
	// 问诊ID
	private Long interrogationId;

	// 用药方式
	private String wayTo;
	// 用药频次
	private String useFrequency;
	// 每次剂量
	private BigDecimal secondaryDose;
	// 每次剂量单位
	private String doseUnit;
	// 用药天数
	private Integer days;
	// 药品数量
	private BigDecimal totalDose;

	//药房ID
	private String merchantId;

	//药房类型
	private Integer source;

    //药品价格
    private BigDecimal price;


    //医生端展示价格
    private BigDecimal displayPrice;
}
