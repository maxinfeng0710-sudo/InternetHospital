package com.zeroy.huamei.hospital.common.service;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.ZeroyDoctor;
import com.zeroy.huamei.hospital.zeroyDoctor.service.IDoctorService;
import com.zeroy.huamei.hospital.zeroyHospital.entity.ZeroyHospital;
import com.zeroy.huamei.hospital.zeroyHospital.service.IZeroyHospitalService;
import com.zeroy.huamei.hospital.zeroyOrganization.entity.ZeroyOrganization;
import com.zeroy.huamei.hospital.zeroyOrganization.service.IZeroyOrganizationService;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@DS("hmService")
public class HospitalCommonService {

	@Autowired
	private IZeroyOrganizationService zeroyOrganizationService;
	@Autowired
	private IDoctorService zeroyDoctorService;
	@Autowired
	private IZeroyHospitalService zeroyHospitalService;

	/**
	 * 获取自己医院
	 * @return
	 */
	public ZeroyHospital getMyZeroyHospital() {
		LoginUser sysUser = (LoginUser)SecurityUtils.getSubject().getPrincipal();
		String sysOrgCode = sysUser.getOrgCode();
		
		QueryWrapper<ZeroyHospital> queryWrapper =  new QueryWrapper<ZeroyHospital>();
		queryWrapper.eq("sys_org_code", "A01A03");
		List<ZeroyHospital> list = zeroyHospitalService.list(queryWrapper);
		if(list.size()>=0) {
			return list.get(0);
		}
		return null;
	}
	/**
	 * 获取自己医院下所有科室
	 * @return
	 */
	public List<ZeroyOrganization> getMyOrganizationList() {
		LoginUser sysUser = (LoginUser)SecurityUtils.getSubject().getPrincipal();
		String sysOrgCode = sysUser.getOrgCode();
		
		QueryWrapper<ZeroyOrganization> queryWrapper =  new QueryWrapper<>();
		queryWrapper.likeRight("sys_org_code", sysOrgCode).select("id","organization_name");
		return zeroyOrganizationService.list(queryWrapper);
	}
	
	/**
	 * 获取我的医院内所有医生
	 * @param isAll
	 * @return
	 */
	public List<ZeroyDoctor> getMyDoctorList(boolean isAll) {
		LoginUser sysUser = (LoginUser)SecurityUtils.getSubject().getPrincipal();
		String sysOrgCode = sysUser.getOrgCode();
		
		QueryWrapper<ZeroyDoctor> queryWrapper =  new QueryWrapper<ZeroyDoctor>();
		if(!isAll) {
			queryWrapper.eq("state", 0);//只获取非停用的数据
		}
		queryWrapper.likeRight("sys_org_code", sysOrgCode).select("department_id","doctor_id","doctor_name");
		return zeroyDoctorService.list(queryWrapper);
	}
	
	/**
	 * 获取指定科室内所有医生
	 * @param isAll
	 * @return
	 */
	public List<ZeroyDoctor> getDoctorListByOrg(String orgId) {
		LoginUser sysUser = (LoginUser)SecurityUtils.getSubject().getPrincipal();
		String sysOrgCode = sysUser.getOrgCode();
		
		QueryWrapper<ZeroyDoctor> queryWrapper =  new QueryWrapper<ZeroyDoctor>();
		queryWrapper.eq("state", 0);//只获取非停用的数据
		queryWrapper.eq("department_id", orgId);
		
		queryWrapper.likeRight("sys_org_code", sysOrgCode).select("department_id","doctor_id","doctor_name");
		return zeroyDoctorService.list(queryWrapper);
	}
}
