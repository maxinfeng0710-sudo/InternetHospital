package com.zeroy.huamei.hospital.common;

import cn.hutool.core.io.resource.ResourceUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

/**
 * 系统参数配置
 * @author zeroy
 *
 */
public class HospitalConfig {

	/**
	 * 问诊条数
	 */
	public static final int wenZhenNum = 99;
	/**
	 * 视频时长 秒
	 */
	public static final int videoTimes = 1800;

	/**
	 * 诊疗科目字典
	 */
	public static final JSONObject medicalDepartmentCode = JSON.parseObject(ResourceUtil.readUtf8Str("json/medicalDepartmentCode.json"));


	/**
	 * 医生职称字典
	 */
	public static final JSONObject doctorTitleCode = JSON.parseObject(ResourceUtil.readUtf8Str("json/doctorTitleCode.json"));


	/**
	 * 诊断icd
	 */
	public static final JSONObject icdCode = JSON.parseObject(ResourceUtil.readUtf8Str("json/icdCode.json"));


	/**
	 * 诊断
	 */
	public static final JSONObject syndromeCode = JSON.parseObject(ResourceUtil.readUtf8Str("json/syndrome.json"));

	/**
	 * 卫健委接口通用参数
	 * organID 全国统一的组织机构代码
	 * unitID 监管平台机构ID
	 * organName 机构名称
	 * @return
	 */
	public static JSONObject getHealthCommissionCommonParams() {
		return JSONObject.parseObject("{\"organID\":\"\",\"unitID\":\"\",\"organName\":\"\"}");

	}

}
