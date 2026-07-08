package com.zeroy.huamei.hospital.patient.entity;


import lombok.Data;

/**
 * 支付相关
 * @author Zeroy_cloud
 *
 */
@Data
public class PayInfo {

	/**
	 * 支付商户号
	 */
	public String outtradeno;
	
	/**
	 * 费用类型
	 */
	public String feetype;
	
	/**
	 * 微信OpenId
	 */
	public String wxopenid;
	/**
	 * 支付费用
	 */
	public Double wxtotal_fee;
	
	/**
	 * 支付方式 0在线支付 1:线下支付
	 */
	public String payment_method;
	/**
	 * 取药方式
	 */
	public Integer qytype;
	/**
	 * 收件人地址
	 */
	public String address;
	/**
	 * 药房ID
	 */
	public String pharmacy_id;

	/**
	 * 支付药房商户号
	 */
	public String mch_id;

	/**
	 * 问诊ID
	 */
	public String interrogationid;
	
	/**
	 * 问诊支付订单ID
	 */
	public String orderId;
	
}
