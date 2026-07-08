package com.zeroy.huamei.hospital.inter.controller;

import javax.servlet.http.HttpServletRequest;

import org.jeecg.common.api.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zeroy.huamei.hospital.inter.service.HealthCommissionRecordService;

import lombok.extern.slf4j.Slf4j;

/**
* @Description: 卫健委接口前端接口
* @Author: zeroy-cloud
* @Date:   2022-07-04
* @Version: V1.0
*/
@RestController
@RequestMapping("/hcApi")
@Slf4j
public class HealthCommissionController {

	@Autowired
	private HealthCommissionRecordService service;
	
	/**
	 * 医院服务项开通备案
	 * @param businessType
	 * @param req
	 * @return
	 */
	@GetMapping(value = "/openOrganBusiness")
	public Result<?> openOrganBusiness(String businessType, HttpServletRequest req) {
		try {
			boolean openOrganBusiness = service.openOrganBusiness(businessType);
			return openOrganBusiness ? Result.OK(openOrganBusiness) : Result.error("开通失败");
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return Result.error("数据异常");
	}
	
}
