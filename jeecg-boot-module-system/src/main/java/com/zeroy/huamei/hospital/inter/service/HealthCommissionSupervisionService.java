package com.zeroy.huamei.hospital.inter.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.dynamic.datasource.annotation.DS;


/**
* @Description: 卫健委接口 - 监管平台接口
* @Author: zeroy-cloud
* @Date:   2022-07-04
* @Version: V1.0
*/
@Service
@DS("hmService")
public class HealthCommissionSupervisionService {

	@Autowired
	private HealthCommissionCommonService commonService;
	
}
