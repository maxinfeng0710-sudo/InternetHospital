package com.zeroy.huamei.hospital.inter.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.ngari.common.mode.HisResponseTO;
import com.ngari.platform.sync.mode.DoctorBussReq;
import com.ngari.platform.sync.mode.OrganBusinessReq;
import com.ngari.platform.sync.mode.OrganBussReq;
import com.zeroy.huamei.hospital.common.HospitalConfig;
import com.zeroy.huamei.hospital.inter.req.DoctorBuss;
import com.zeroy.huamei.hospital.inter.req.OrganBuss;
import com.zeroy.huamei.hospital.inter.util.RegulatoryPlatformClient;
import lombok.extern.slf4j.Slf4j;
import ngari.openapi.updateInterface.ProvinceIndicatorsDateUpdateServiceImpl;
import org.jeecg.common.util.SpringContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;


/**
* @Description: 卫健委接口 - 业务备案接口
* @Author: zeroy-cloud
* @Date:   2022-07-04
* @Version: V1.0
*/
@Slf4j
@Service
@DS("hmService")
public class HealthCommissionRecordService {

    public static final String ORGANID= "91640100MA7LT3F86J";
	
	@Autowired
	private HealthCommissionCommonService commonService;

    @Autowired
    private RegulatoryPlatformClient regulatoryClient;
	
	/**
	 * 2.1.1.2.	机构诊疗业务备案接口
	 * @param businessType	拟开通的业务类型 <br/>
	 * 1图文咨询 2电话咨询 3视频咨询 4在线复诊 5在线处方 6在线签约7检查预约 8远程门诊9远程会诊 10住院预约 11远程影像 12远程心电 13远程病理 14远程转诊 15药师审方 16 在线预约 99其他
	 * @return
	 */
	public boolean openOrganBusiness(String businessType) {
		String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
		if (activeProfiles.equals("dev") ) {
			return true;
		}
		
		JSONObject params = HospitalConfig.getHealthCommissionCommonParams();
		params.put("businessType", businessType);
		params.put("applyDate", new Date());
		
		ProvinceIndicatorsDateUpdateServiceImpl service = new ProvinceIndicatorsDateUpdateServiceImpl();
		//通用参数
		OrganBusinessReq req = new OrganBusinessReq();
		req.setUnitID(commonService.getHcUnitID());
		req.setOrganID(commonService.getHcOrganID());
		req.setOrganName(commonService.getHcOrganName());
		//接口参数
		req.setBusinessType(businessType);
		req.setApplyDate(new Date());
		HisResponseTO back = service.openOrganBusiness(req);

        try {
            req.setOrganID(ORGANID);
            String response = regulatoryClient.sendRequest(
                    "his.provinceDataUploadService",  // 服务ID
                    "openOrganBusiness",               // 方法名
                    req                  // 请求体
            );
            log.info("新平台上传：{}", response);
            commonService.reqInterfaceNew("his.provinceDataUploadService", "openOrganBusiness-new",params.toJSONString(), response);
        } catch (Exception e) {
            log.info("上传错误");
        }

		return commonService.reqInterface("his.provinceDataUploadService", "openOrganBusiness", params, back);
	}
	
	/**
	 * 2.1.2.2.	医师诊疗业务开通接口<br/>
	 * 在已完成机构诊疗业务备案的范围内，医师对拟开展的互联网诊疗类业务申请备案，备案成功后自动完成医生备案并开通医师相应的互联网诊疗业务资格。
	 * @param doctorWorkType	执业类别 1医生，2护士，3药师
	 * @param doctorID	待开通业务的医师ID
	 * @param doctorName	待开通业务的医师姓名
	 * @param doctorCertID	待开通的医师身份证号码
	 * @param businessType	拟开通的业务类型	1图文咨询 2电话咨询 3视频咨询 4在线复诊 5在线处方 6在线签约7检查预约 8远程门诊9远程会诊 10住院预约 11远程影像 12远程心电 13远程病理 14远程转诊 15药师审方  16 在线预约 99其他
	 * @return
	 */
	public boolean openDoctorBusiness(String doctorWorkType, Long doctorID, String doctorName, String doctorCertID, String businessType) {
		String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
		if (activeProfiles.equals("dev") ) {
			return true;
		}
		
		JSONObject params = HospitalConfig.getHealthCommissionCommonParams();
		params.put("doctorWorkType", doctorWorkType);
		params.put("doctorID", doctorID);
		params.put("doctorName", doctorName);
		params.put("doctorCertID", doctorCertID);
		params.put("businessType", businessType);
		params.put("applyDate", new Date());
		

		ProvinceIndicatorsDateUpdateServiceImpl service = new ProvinceIndicatorsDateUpdateServiceImpl();
		//通用参数
		DoctorBussReq req = new DoctorBussReq();
		req.setUnitID(commonService.getHcUnitID());
		req.setOrganID(commonService.getHcOrganID());
		req.setOrganName(commonService.getHcOrganName());
		//接口参数
		req.setDoctorWorkType(doctorWorkType);
		req.setDoctorID(doctorID.toString());
		req.setDoctorName(doctorName);
		req.setDoctorCertID(doctorCertID);
		req.setBusinessType(businessType);
		req.setApplyDate(new Date());

        DoctorBuss doctorBuss = new DoctorBuss();
        doctorBuss.setUnitID(commonService.getHcUnitID());
        doctorBuss.setOrganID(ORGANID);
        doctorBuss.setOrganName(commonService.getHcOrganName());
        //接口参数
        doctorBuss.setDoctorWorkType(doctorWorkType);
        doctorBuss.setDoctorID(doctorID.toString());
        doctorBuss.setDoctorName(doctorName);
        doctorBuss.setDoctorCertID(doctorCertID);
        doctorBuss.setBusinessType(businessType);
        doctorBuss.setApplyDate(new Date());
        doctorBuss.setFilingMark(1);

		
		HisResponseTO back = service.openDoctorBusiness(req);


        try {
            String response = regulatoryClient.sendRequest(
                    "his.provinceDataUploadService",  // 服务ID
                    "openDoctorBusiness",               // 方法名
                    doctorBuss                    // 请求体
            );
            log.info("新平台上传：{}", response);
            commonService.reqInterfaceNew("his.provinceDataUploadService", "openDoctorBusiness-new",params.toJSONString(), response);
        } catch (Exception e) {
            log.info("上传错误");
        }

		return commonService.reqInterface("his.provinceDataUploadService", "openDoctorBusiness", params, back);
	}

	/**
	 * 2.1.3.2.	诊疗科目开通备案接口.互联网医院对开展的互联网诊疗科目申请备案开通，调用平台接口进行处理
	 * @param subjectCode	待开通诊疗科目代码
	 * @param subjectName	待开通诊疗科目名称
	 * @return
	 */
	public boolean openOrganSubject(String subjectCode, String subjectName) {
		String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
		if (activeProfiles.equals("dev") ) {
			return true;
		}
		
		JSONObject params = HospitalConfig.getHealthCommissionCommonParams();
		params.put("subjectName", subjectName);
		params.put("subjectCode", subjectCode);
		params.put("applyDate", new Date());


		ProvinceIndicatorsDateUpdateServiceImpl service = new ProvinceIndicatorsDateUpdateServiceImpl();
		//通用参数
		OrganBussReq req = new OrganBussReq();
		req.setUnitID(commonService.getHcUnitID());
		req.setOrganID(commonService.getHcOrganID());
		req.setOrganName(commonService.getHcOrganName());
		//接口参数
		req.setSubjectName(subjectName);
		req.setSubjectCode(subjectCode);
		req.setApplyDate(new Date());

        OrganBuss organBuss = new OrganBuss();
        organBuss.setUnitID(commonService.getHcUnitID());
        organBuss.setOrganID(ORGANID);
        organBuss.setOrganName(commonService.getHcOrganName());
        //接口参数
        organBuss.setSubjectName(subjectName);
        organBuss.setSubjectCode(subjectCode);
        organBuss.setApplyDate(new Date());
        organBuss.setFilingMark(1);
		
		HisResponseTO back = service.openOrganSubject(req);

        try {
            String response = regulatoryClient.sendRequest(
                    "his.provinceDataUploadService",  // 服务ID
                    "openOrganSubject",               // 方法名
                    organBuss                      // 请求体
            );
            log.info("新平台上传：{}", response);
            commonService.reqInterfaceNew("his.provinceDataUploadService", "openOrganSubject-new",params.toJSONString(), response);
        } catch (Exception e) {
            log.info("上传错误");
        }

		return commonService.reqInterface("his.provinceDataUploadService", "openOrganSubject", params, back);
	}
	

	/**
	 * 2.1.5.2.	药师诊疗业务开通接口<br/>
	 * 在已完成机构诊疗业务备案的范围内，药师对拟开展的互联网诊疗类业务申请备案
	 * @param doctorID	待开通业务的医师ID
	 * @param doctorName	待开通业务的医师姓名
	 * @param doctorCertID	待开通的医师身份证号码
	 * @param businessType	拟开通的业务类型	1图文咨询 2电话咨询 3视频咨询  15药师审方
	 * @return
	 */
	public boolean openPharmacistBusiness(Long doctorID, String doctorName, String doctorCertID, String businessType) {
		String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
		if (activeProfiles.equals("dev") ) {
			return true;
		}
		
		JSONObject params = HospitalConfig.getHealthCommissionCommonParams();
		params.put("doctorWorkType", "3");
		params.put("doctorID", doctorID);
		params.put("doctorName", doctorName);
		params.put("doctorCertID", doctorCertID);
		params.put("businessType", businessType);
		params.put("applyDate", new Date());


		ProvinceIndicatorsDateUpdateServiceImpl service = new ProvinceIndicatorsDateUpdateServiceImpl();
		//通用参数
		DoctorBussReq req = new DoctorBussReq();
		req.setUnitID(commonService.getHcUnitID());
		req.setOrganID(commonService.getHcOrganID());
		req.setOrganName(commonService.getHcOrganName());
		//接口参数
		req.setDoctorWorkType("3");
		req.setDoctorID(doctorID.toString());
		req.setDoctorName(doctorName);
		req.setDoctorCertID(doctorCertID);
		req.setBusinessType(businessType);
		req.setApplyDate(new Date());

        DoctorBuss doctorBuss = new DoctorBuss();
        doctorBuss.setUnitID(commonService.getHcUnitID());
        doctorBuss.setOrganID(ORGANID);
        doctorBuss.setOrganName(commonService.getHcOrganName());
        //接口参数
        doctorBuss.setDoctorWorkType("3");
        doctorBuss.setDoctorID(doctorID.toString());
        doctorBuss.setDoctorName(doctorName);
        doctorBuss.setDoctorCertID(doctorCertID);
        doctorBuss.setBusinessType(businessType);
        doctorBuss.setApplyDate(new Date());
        doctorBuss.setFilingMark(1);
		
		HisResponseTO back = service.openPharmacistBusiness(req);


        try {
            String response = regulatoryClient.sendRequest(
                    "his.provinceDataUploadService",  // 服务ID
                    "openPharmacistBusiness",               // 方法名
                    doctorBuss                   // 请求体
            );
            log.info("新平台上传：{}", response);
            commonService.reqInterfaceNew("his.provinceDataUploadService", "openPharmacistBusiness-new",params.toJSONString(), response);
        } catch (Exception e) {
            log.info("上传错误");
        }

		return commonService.reqInterface("his.provinceDataUploadService", "openPharmacistBusiness", params, back);
	}
	
}
