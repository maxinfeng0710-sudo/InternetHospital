package com.zeroy.huamei.hospital.jdXianXia.vo;

import lombok.Data;


@Data
public class JdXianXiaVO {

	//导入时间
	private String diagId;

	//导入时间
	private String createTime;

	//导入量
	private String totalCount;

	//推送量
	private String sendStatue;

	//完成量
	private String successCount;
}
