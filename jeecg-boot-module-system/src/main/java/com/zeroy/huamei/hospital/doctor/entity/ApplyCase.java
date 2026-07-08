package com.zeroy.huamei.hospital.doctor.entity;

import lombok.Data;

/**
 * 处方审核
 * @author DELL
 *
 */
@Data
public class ApplyCase {

	private Integer status;//1：通过；2：拒绝
	private Long prescriptionId;
	private String suggest;
	private Long interrogationId;//问诊ID

	public static final int STATUS_APPLY = 1;
	public static final int STATUS_REFUSE = 2;
	
}
