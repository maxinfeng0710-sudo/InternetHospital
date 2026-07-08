package com.zeroy.huamei.hospital.report.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.report.entity.QuoEntity;
import com.zeroy.huamei.hospital.report.entity.QuoListEntity;

import java.util.List;

public interface IHospitalReportService  extends IService<QuoEntity>{
	/**
	 * 问诊明细统计
	 */
	IPage<QuoEntity>  newPage(Page<QuoEntity> page, QuoEntity quoEntity);
	/**
	 * 科室问诊统计
	 * @param quoListEntity
	 * @return
	 */
	public List<QuoListEntity>  departTotalPage(QuoListEntity quoListEntity);
	/**
	 * 医生问诊统计
	 * @param quoListEntity
	 * @return
	 */
	public List<QuoListEntity>  departDoctorTotalPage(QuoListEntity quoListEntity);
	///**
	// * 处方缴费统计
	// * @param page
	// * @param queryWrapper
	// * @return
	// */
	//IPage<ScriptEntity>  scriptPage(Page<ScriptEntity> page, QueryWrapper<ScriptEntity> queryWrapper);
	
	Integer getQuoAll();//问诊总数
	Integer getQuoWestScriptAll();//西药处方总数
	Integer getQuoOnlineAll();//在线问诊总数
}
