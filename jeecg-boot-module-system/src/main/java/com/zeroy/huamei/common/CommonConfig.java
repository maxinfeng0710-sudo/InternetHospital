package com.zeroy.huamei.common;

import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;


/**
 * 系统参数及公共方法
 * @author zeroy
 *
 */
public class CommonConfig {
	
	/**
	 * 超级用户标识
	 */
	public static final Long SYSTEM_ADMIN = -1L;
	/**
	 * 超级用户ID
	 */
	public static final String SYSTEM_ADMIN_ID = "e9ca23d68d884d4ebb19d07889727dae";
	

	/**
	 * 当前账号是否为超级管理员
	 * @return
	 * @throws Exception
	 */
	public static boolean isSystemAdminUser() {
		LoginUser sysUser = (LoginUser)SecurityUtils.getSubject().getPrincipal();
		if(CommonConfig.SYSTEM_ADMIN_ID.equals(sysUser.getId())) { //超级管理员
			return true;
		}
		return false;
	}

	/**
	 * 当前账号是否为医院管理员
	 * @return
	 * @throws Exception
	 */
	public static boolean isHospitalAdminUser() {
		LoginUser sysUser = (LoginUser)SecurityUtils.getSubject().getPrincipal();
		if(CommonConfig.SYSTEM_ADMIN_ID.equals(sysUser.getId())) { //超级管理员
			return true;
		}
		return false;
	}
	
	
}
