package com.zeroy.huamei.hospital.inter.service;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;

import lombok.extern.slf4j.Slf4j;
import ngari.openapi.updateInterface.PostUtil;

/**
 * 卫健委监管接口参数初始化
 * @author Zeroy
 *
 */
@Slf4j
@Component
public class HealthServiceRunner implements ApplicationRunner{

	@Value("${hcAppKey}")
	String hcAppKey;
	@Value("${hcAppSecret}")
	String hcAppSecret;
	@Value("${hcEncodingAesKey}")
	String hcEncodingAesKey;
	
	@Value("${hcInterfaceUrl}")
	String hcInterfaceUrl;
	
	@Override
	public void run(ApplicationArguments args) throws Exception {
		// TODO Auto-generated method stub
		log.info("init health params");

    	PostUtil.setAppKey(hcAppKey);
    	PostUtil.setAppSecret(hcAppSecret);
    	PostUtil.setEncodingAesKey(hcEncodingAesKey);

    	PostUtil.setApiUrl(hcInterfaceUrl);
    	
	}

}
