package com.zeroy.huamei.hospital.zeroyDoctor.vo;

import lombok.Data;


@Data
public class DoctorExportXlsVO {

	//导入时间
	private String diagId;

	//导入时间
	private String createTime;

	//导入量
	private String totalCount;

	//成功
	private String chenggong;

	//失败
	private String shibai;

	//是否触发（1发送 0未发送）
	private String sendStatue;
}
