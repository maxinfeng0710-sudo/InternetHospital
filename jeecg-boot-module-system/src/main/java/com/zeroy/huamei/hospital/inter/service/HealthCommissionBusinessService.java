package com.zeroy.huamei.hospital.inter.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdcardUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ngari.common.mode.HisResponseTO;
import com.ngari.platform.sync.mode.*;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.hospital.codex.entity.*;
import com.zeroy.huamei.hospital.codex.mapper.CodexJingDongWzMapper;
import com.zeroy.huamei.hospital.codex.service.*;
import com.zeroy.huamei.hospital.common.HospitalConfig;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import com.zeroy.huamei.hospital.familyfiles.service.IFamilyfilesService;
import com.zeroy.huamei.hospital.inter.req.RecipeDetailIndicators;
import com.zeroy.huamei.hospital.inter.req.RecipeIndicators;
import com.zeroy.huamei.hospital.inter.req.RecipeVerificationIndicators;
import com.zeroy.huamei.hospital.inter.req.ZiXunIndicators;
import com.zeroy.huamei.hospital.inter.util.RegulatoryPlatformClient;
import com.zeroy.huamei.hospital.medicalRecord.entity.MedicalRecord;
import com.zeroy.huamei.hospital.medicalRecord.service.IMedicalRecordService;
import com.zeroy.huamei.hospital.pharmacy.entity.Pharmacy;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyService;
import com.zeroy.huamei.hospital.prescription.entity.ChinesePrescriptionInstruction;
import com.zeroy.huamei.hospital.prescription.entity.ChinesePrescriptionItem;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.prescription.entity.WesternPrescriptionItem;
import com.zeroy.huamei.hospital.prescription.service.IChinesePrescriptionInstructionService;
import com.zeroy.huamei.hospital.prescription.service.IChinesePrescriptionItemService;
import com.zeroy.huamei.hospital.prescription.service.IWesternPrescriptionItemService;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
import com.zeroy.huamei.hospital.thirdParty.Channel;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.ZeroyDoctor;
import com.zeroy.huamei.hospital.zeroyDoctor.service.IDoctorService;
import com.zeroy.huamei.hospital.zeroyOrganization.entity.ZeroyOrganization;
import com.zeroy.huamei.hospital.zeroyOrganization.service.IZeroyOrganizationService;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import ngari.openapi.updateInterface.ProvinceIndicatorsDateUpdateServiceImpl;
import org.apache.commons.lang.StringUtils;
import org.jeecg.common.util.SpringContextHolder;
import org.jeecg.common.util.encryption.AesEncryptUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Random;

/**
* @Description: 卫健委接口 - 业务监管接口
* @Author: zeroy-cloud
* @Date:   2022-07-04
* @Version: V1.0
*/
@Service
@DS("hmService")
@Slf4j
public class HealthCommissionBusinessService {

    public static final String ORGANID= "91640100MA7LT3F86J";

	@Autowired
	private HealthCommissionCommonService commonService;
	@Autowired
	private IMedicalRecordService medicalRecordService;//问诊诊断病例
	@Autowired
	private IQuoteInterrogationService quoteInterrogationService;//问诊信息
	@Autowired
	private IWesternPrescriptionItemService westernPrescriptionItemService;
	@Autowired
	private IChinesePrescriptionItemService chinesePrescriptionItemService;
	@Autowired
	private IChinesePrescriptionInstructionService chinesePrescriptionInstructionService;
	@Autowired
	private ICodexJiuztService codexJiuztService;
	@Autowired
	private ICodexQianbsService codexQianbsService;
    @Autowired
    private ICodexYaoFangWangService codexYaoFangWangService;
	@Autowired
	private ICodexDingDangService codexDingDangService;
	@Autowired
	private ICodexYuanLiService codexYuanLiService;
	@Autowired
	private ICodexQiChengXingService codexQiChengXingService;
	@Autowired
	private ICodexFusxService codexFusxService;
	@Autowired
	private ICodexRenzService codexRenzService;
	@Autowired
	private ICodexMukService codexMukService;
	@Autowired
	private ICodexHfqcService codexHfqcService;
	@Autowired
	private ICodexYfService codexYfService;
	@Autowired
	private IDoctorService doctorService;
	@Autowired
	private IZeroyOrganizationService zeroyOrganizationService;
	@Autowired
	private IZeroyUserinfoService zeroyUserinfoService;
	@Autowired
	private IFamilyfilesService familyfilesService;
	@Autowired
	private ICodexWeibaoService codexWeibaoService;
	@Autowired
	private CodexJingDongWzMapper codexJingDongWzMapper;
    @Autowired
    private RegulatoryPlatformClient regulatoryClient;
    @Autowired
    private IPharmacyService pharmacyService;


	@Value("${imUrl}")
	private String imUrl;

	/**
	 * 2.3.1.2.	在线咨询信息推送接口<br/>
	 * 各互联网医院，在每天实时向平台推送已经结束的的咨询数据。
	 * @param quoteInterrogation
	 * @return
	 */
	public boolean uploadConsultIndicators(QuoteInterrogation quoteInterrogation) {
		String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
		if (activeProfiles.equals("dev") ) {
			return true;
		}

		JSONObject params = HospitalConfig.getHealthCommissionCommonParams();

		ProvinceIndicatorsDateUpdateServiceImpl service = new ProvinceIndicatorsDateUpdateServiceImpl();

		List<ZiXunIndicatorsReq> reqs = new ArrayList<>();
        List<ZiXunIndicators> reqsNew = new ArrayList<>();
		//通用参数
		params.put("organID", commonService.getHcOrganID());
		params.put("unitID", commonService.getHcUnitID());
		params.put("organName", commonService.getHcOrganName());
		ZiXunIndicatorsReq req = new ZiXunIndicatorsReq();
        ZiXunIndicators reqNew = new ZiXunIndicators();
		req.setUnitID(commonService.getHcUnitID());
		req.setOrganID(commonService.getHcOrganID());
		req.setOrganName(commonService.getHcOrganName());
        reqNew.setUnitID(commonService.getHcUnitID());
        reqNew.setOrganID(commonService.getHcOrganID());
        reqNew.setOrganName(commonService.getHcOrganName());
		//接口参数
		//判断此处方医生是否备案
		ZeroyDoctor doctor = doctorService.getById(quoteInterrogation.getDoctorId());
		ZeroyUserinfo zeroyUserinfo = zeroyUserinfoService.getById(doctor.getUserId());
		if(!zeroyUserinfo.getIsBackUp()){
			log.info("该医师处方备案信息无需备案：" + quoteInterrogation.getDoctorId());
			return true;
		}
		boolean result = wenzhen(quoteInterrogation, params, 0);
		if(!result) {
			return false;
		}

		req.setBussID(params.getString("bussID"));
		req.setSubjectCode(params.getString("subjectCode"));
		req.setSubjectName(params.getString("subjectname"));
		req.setDeptID(params.getString("deptID"));
		req.setDeptName(params.getString("deptName"));
		req.setDoctorId(params.getString("doctorId"));
		req.setDoctorCertID(params.getString("doctorCertID"));
		req.setDoctorName(params.getString("doctorName"));
		req.setPatientCertType(params.getString("patientCertType"));
		req.setPatientCertID(params.getString("patientCertID"));
		req.setPatientName(params.getString("patientName"));
		req.setAge(params.getInteger("age"));
		req.setSex(params.getString("sex"));
		req.setMobile(params.getString("mobile"));
		req.setConsultationType(params.getString("consultationType"));
		req.setOnsultationAttribute("1");
		req.setApplyDate(params.getDate("applyDate"));
		req.setConsultationPrice(params.getDouble("consultationPrice"));
		req.setContent(params.getString("content"));
		req.setAnswerFlag(params.getString("answerFlag"));
		req.setProcessDataURL(params.getString("processDataURL"));
		req.setUpdateTime(new Date());

		reqs.add(req);
		log.info("answerFlag:"+reqs);

		HisResponseTO back2 = service.uploadConsultIndicators(reqs);

        try {
            reqNew.setBussID(params.getString("bussID"));
            reqNew.setSubjectCode(params.getString("subjectCode"));
            reqNew.setSubjectName(params.getString("subjectname"));
            reqNew.setDeptID(params.getString("deptID"));
            reqNew.setDeptName(params.getString("deptName"));
            reqNew.setDoctorId(params.getString("doctorId"));
            reqNew.setDoctorCertID(params.getString("doctorCertID"));
            reqNew.setDoctorName(params.getString("doctorName"));
            reqNew.setPatientCertType(params.getString("patientCertType"));
            reqNew.setPatientCertID(params.getString("patientCertID"));
            reqNew.setPatientName(params.getString("patientName"));
            reqNew.setAge(params.getInteger("age"));
            reqNew.setSex(params.getString("sex"));
            reqNew.setMobile(params.getString("mobile"));
            reqNew.setConsultationType(params.getString("consultationType"));
            reqNew.setOnsultationAttribute("1");
            reqNew.setApplyDate(params.getDate("applyDate"));
            reqNew.setConsultationPrice(params.getDouble("consultationPrice"));
            reqNew.setContent(params.getString("content"));
            reqNew.setAnswerFlag(params.getString("answerFlag"));
            reqNew.setProcessDataURL(params.getString("processDataURL"));
            reqNew.setUpdateTime(new Date());
            reqNew.setBirthday(params.getString("birthday"));
            String orgId = params.getString("deptID");
            String shortOrgId = orgId.length() >= 8 ? orgId.substring(0, 8) : orgId;
            reqNew.setDeptID(shortOrgId);
            reqNew.setOrganID(ORGANID);
            reqsNew.add(reqNew);
            String response = regulatoryClient.sendRequest(
                    "his.provinceDataUploadService",  // 服务ID
                    "uploadConsultIndicators",               // 方法名
                    reqsNew              // 请求体
            );
            log.info("新平台上传：{}", response);
            commonService.reqInterfaceNew("his.provinceDataUploadService", "uploadConsultIndicators-new",params.toJSONString(), response);
        } catch (Exception e) {
            log.info("上传错误");
        }
		return commonService.reqInterface("his.provinceDataUploadService", "uploadConsultIndicators", params, back2);
	}

	/**
	 * 公共参数处理
	 * @param quoteInterrogation	问诊记录
	 * @param params
	 * @param type	0 在线咨询 1 在线复诊
	 * @return
	 */
	private boolean wenzhen(QuoteInterrogation quoteInterrogation, JSONObject params, int type) {

		//获取患者信息
		Familyfiles familyFile =  familyfilesService.getById(quoteInterrogation.getFamilyfilesId());
		ZeroyDoctor doctor = doctorService.getById(quoteInterrogation.getDoctorId());
		ZeroyUserinfo zeroyUserinfo = zeroyUserinfoService.getById(doctor.getUserId());

		if(StrUtil.isBlank(zeroyUserinfo.getIdCardDesEncrypt()) || !IdcardUtil.isValidCard(zeroyUserinfo.getIdCardDesEncrypt())) {
			log.error("卫健委接口异常 - 该医师身份证信息不存在：" + doctor.getName());
			return false;
		}

		//获取医生科室信息
		ZeroyOrganization organization =  zeroyOrganizationService.getById(zeroyUserinfo.getOrganizationId());


		params.put("bussID", quoteInterrogation.getId());
		params.put(type==0 ? "subjectCode" : "SubjectCode", organization.getOrganizationCode());
		String codeName = HospitalConfig.medicalDepartmentCode.getString(organization.getOrganizationCode());
		if(StrUtil.isBlank(codeName)) {
			log.error("卫健委接口异常 - 医疗科目代码错误："+organization.getOrganizationCode());
			return false;
		}

		params.put(type==0 ? "subjectname" : "Subjectname", codeName);//医疗科目名称
		params.put("deptID", organization.getId());
		params.put("deptName", organization.getOrganizationName());
		params.put("doctorId", quoteInterrogation.getDoctorId());
		params.put("doctorCertID", zeroyUserinfo.getIdCardDesEncrypt());
		params.put("doctorName", doctor.getName());

		params.put("patientCertType", familyFile.getIdCardType()); //默认身份证
		params.put("patientCertID", AesEncryptUtil.desEncrypt(familyFile.getIdCard()));
		params.put("patientName", familyFile.getName());
		Integer age = familyFile.obtainAge();
		params.put("age", age);
        if (type == 1 && age != null && age < 6) {
            params.put("guardianCertID", familyFile.getSupervisionIdCard()); //监护人 身份证 姓名 手机号
            params.put("guardianName", familyFile.getSupervisionName());
            params.put("guardianMobile", familyFile.getSupervisionPhone());
        }
        params.put("sex", familyFile.obtainSexStr());
        String birthdayStr = familyFile.getBirthday() != null
                ? new SimpleDateFormat("yyyy-MM-dd").format(familyFile.getBirthday())
                : "";
		params.put("birthday", birthdayStr);
		if(Channel.JING_DONG_WZ.equals(quoteInterrogation.getSource()) || Channel.JING_DONG_WZ_XIAN_XIA.equals(quoteInterrogation.getSource())){
			if(StringUtil.isBlank(familyFile.getPatientTelephone())){
				//虚拟号段
				String xuni= generateVirtualPhone();
				familyFile.setPatientTelephone(xuni);
				familyfilesService.updateById(familyFile);
				params.put("mobile", xuni);
			} else {
				params.put("mobile", familyFile.getPatientTelephone());
			}
		} else if(Channel.YUAN_LI_WZ.equals(quoteInterrogation.getSource())){
            params.put("mobile", familyFile.getPatientTelephone());
        } else if(Channel.QI_CHENG_XING.equals(quoteInterrogation.getSource())){
            params.put("mobile", familyFile.getPatientTelephone());
        } else {
			params.put("mobile", AesEncryptUtil.desEncrypt(familyFile.getTelephone()));
		}

		if(quoteInterrogation.getInterrogationType() == ConstantUtil.QUOTE_INTERROGATION_TYPE_VIDEO) {
			params.put(type==0 ? "consultationType" : "returnVisitType", 3);//视频咨询
		}else if(quoteInterrogation.getInterrogationType() ==ConstantUtil.QUOTE_INTERROGATION_TYPE_TELEPHONE) {
			params.put(type==0 ? "consultationType" : "returnVisitType", 2);//电话咨询
		}else {
			params.put(type==0 ? "consultationType" : "returnVisitType", 1);//图文咨询
		}
		params.put("onsultationAttribute", "1");//1诊疗咨询
		params.put("applyDate", quoteInterrogation.getCreateTime().getTime());
		params.put(type==0 ? "consultationPrice":"returnVisitPrice", quoteInterrogation.getInterrogationPrice());
		params.put("content", quoteInterrogation.getInterrogationQuestion());
		params.put("answerFlag", null != quoteInterrogation.getIsReply() ? (quoteInterrogation.getIsReply() ? "1" : "0") : "0");//咨询是否回复  0未回复 1已回复

		String url = imUrl + "?id=" + quoteInterrogation.getId();
		params.put("processDataURL", url);//包括文字、语音、视频查询播放地址

		params.put(type==0 ? "updateTime" : "UploadTime", new Date().getTime());
		return true;
	}

	/**
	 * 2.3.2.2.	在线复诊信息推送接口<br/> updatePatientMedicalRecords 时调用
	 * 各互联网医院，在每天实时向平台推送已经结束的的在线复诊数据。
	 * @param quoteinterrogation
	 * @return
	 */
	public boolean uploadReferralIndicators(QuoteInterrogation quoteinterrogation) {
		String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
		if (activeProfiles.equals("dev") ) {
			return true;
		}

		ProvinceIndicatorsDateUpdateServiceImpl service = new ProvinceIndicatorsDateUpdateServiceImpl();
		List<FuzhenIndicatorsReq> reqs = new ArrayList<>();
        List<FuzhenIndicatorsReq> reqsNew = new ArrayList<>();
		//通用参数
		FuzhenIndicatorsReq req = new FuzhenIndicatorsReq();
		req.setUnitID(commonService.getHcUnitID());
		req.setOrganID(commonService.getHcOrganID());
		req.setOrganName(commonService.getHcOrganName());
		//接口参数
		JSONObject params = HospitalConfig.getHealthCommissionCommonParams();
		//判断此处方医生是否备案
		ZeroyDoctor doctor = doctorService.getById(quoteinterrogation.getDoctorId());
		ZeroyUserinfo zeroyUserinfo = zeroyUserinfoService.getById(doctor.getUserId());
		if(!zeroyUserinfo.getIsBackUp()){
			log.info("该医师处方备案信息无需备案：" + quoteinterrogation.getDoctorId());
			return true;
		}
		boolean back = wenzhen(quoteinterrogation, params, 1);
		if (!back) {
			return false;
		}

		MedicalRecord medicalRecord =  medicalRecordService.getOne(
                new LambdaQueryWrapper<MedicalRecord>()
                        .eq(MedicalRecord::getInterrogationId,quoteinterrogation.getId())
        );

		params.put("diseasesHistory", medicalRecord.getMainStatement()); //患者简要病史描述
		params.put("thisDiagnosis", medicalRecord.getDiagnosis()); //本次复诊诊断
		req.setDiseasesHistory(medicalRecord.getMainStatement());
		req.setThisDiagnosis(medicalRecord.getDiagnosis());

		req.setBussID(params.getString("bussID"));
		req.setSubjectCode(params.getString("SubjectCode"));
		req.setSubjectName(params.getString("Subjectname"));
		req.setDeptID(params.getString("deptID"));
		req.setDeptName(params.getString("deptName"));
		req.setDoctorId(params.getString("doctorId"));
		req.setDoctorCertID(params.getString("doctorCertID"));
		req.setDoctorName(params.getString("doctorName"));
		req.setPatientCertType(params.getString("patientCertType"));
		req.setPatientCertID(params.getString("patientCertID"));
		req.setPatientName(params.getString("patientName"));
		req.setAge(params.getInteger("age"));
        req.setGuardianCertID(params.getString("guardianCertID"));
        req.setGuardianName(params.getString("guardianName"));
        req.setGuardianMobile(params.getString("guardianMobile"));
		req.setSex(params.getString("sex"));
		req.setMobile(params.getString("mobile"));
		req.setReturnVisitType(params.getString("returnVisitType"));
		req.setApplyDate(params.getDate("applyDate"));
		req.setReturnVisitPrice(params.getDouble("returnVisitPrice"));

		req.setAnswerFlag(params.getString("answerFlag"));
		req.setProcessDataURL(params.getString("processDataURL"));
		req.setUpdateTime(new Date());

		reqs.add(req);
		HisResponseTO back2 = service.uploadReferralIndicators(reqs);

        try {
            String orgId = params.getString("deptID");
            String shortOrgId = orgId.length() >= 8 ? orgId.substring(0, 8) : orgId;
            req.setDeptID(shortOrgId);
            req.setOrganID(ORGANID);
            reqsNew.add(req);
            String response = regulatoryClient.sendRequest(
                    "his.provinceDataUploadService",  // 服务ID
                    "uploadReferralIndicators",               // 方法名
                    reqsNew                   // 请求体
            );
            log.info("新平台上传：{}", response);
            commonService.reqInterfaceNew("his.provinceDataUploadService", "uploadReferralIndicators-new",params.toJSONString(), response);
        } catch (Exception e) {
            log.info("上传错误");
        }
		return commonService.reqInterface("his.provinceDataUploadService", "uploadReferralIndicators", params, back2);
	}

	/**
	 * 2.3.3.2.	在线处方信息推送接口<br/>
	 * 各互联网医院，在每天实时向平台推送已经开具的在线处方数据。
	 * @param prescription	西药处方
	 * @return
	 */
	public boolean uploadRecipeIndicators(Prescription prescription, String fileHcId, String medicalFileId, String fileHcNewId, String medicalFileNewId) {
		String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
		if (activeProfiles.equals("dev") ) {
			return true;
		}

		QuoteInterrogation quoteInterrogation = quoteInterrogationService.getById(prescription.getInterrogationId());
		//健康咨询详情
		if(null == quoteInterrogation) {
			log.error("卫健委接口异常 - 问诊的病例数据不存在："+ prescription.getInterrogationId());
			return false;
		}

		int cfyxq = 1; //处方有效期当天有效

		BigDecimal allPrice = new BigDecimal("0");; //处方总金额

		JSONObject params = HospitalConfig.getHealthCommissionCommonParams();

		List<JSONObject> orderList = new ArrayList<>(); //处方药品明细
		List<RecipeDetailIndicatorsReq> orderListReq = new ArrayList<>();

        List<RecipeDetailIndicators> orderListReqNew = new ArrayList<>();

		ProvinceIndicatorsDateUpdateServiceImpl service = new ProvinceIndicatorsDateUpdateServiceImpl();
		List<RecipeIndicatorsReq> reqs = new ArrayList<>();
        List<RecipeIndicators> reqsNew = new ArrayList<>();
		//通用参数
		RecipeIndicatorsReq req = new RecipeIndicatorsReq();
		req.setUnitID(commonService.getHcUnitID());
		req.setOrganID(commonService.getHcOrganID());
		req.setOrganName(commonService.getHcOrganName());
		//接口参数

        RecipeIndicators reqNew = new RecipeIndicators();
        reqNew.setUnitID(commonService.getHcUnitID());
        reqNew.setOrganID(ORGANID);
        reqNew.setOrganName(commonService.getHcOrganName());

		if (prescription.getRecipeType() == null || prescription.getRecipeType() == Prescription.RECIPE_TYPE_WESTERN) {
			allPrice = calcWesternPrice(prescription, orderList, orderListReq,orderListReqNew);
		} else if (prescription.getRecipeType() == Prescription.RECIPE_TYPE_CHINESE) {
			allPrice = calcChinesePrice(prescription, orderList, orderListReq);
		}

		//根据问诊ID查询问诊诊断及病例
		MedicalRecord medicalRecord =  medicalRecordService.getOne(
				new LambdaQueryWrapper<MedicalRecord>()
						.eq(MedicalRecord::getOutpatientNo, quoteInterrogation.getOutpatientNo())
		);
		if (null == medicalRecord) {
			log.error("卫健委接口异常 - 问诊的病例数据不存在："+quoteInterrogation.getOutpatientNo());
			return false;
		}

		//获取医生基本信息
		ZeroyDoctor openDoctor = doctorService.getById(quoteInterrogation.getDoctorId());
		if(null == openDoctor) {
			log.error("卫健委接口异常 - 该医师信息不存在：" + quoteInterrogation.getDoctorId());
			return false;
		}
		ZeroyUserinfo userinfo = zeroyUserinfoService.getById(openDoctor.getUserId());
		//判断此处方医生是否备案
		if(!userinfo.getIsBackUp()){
			log.info("该医师处方备案信息无需备案：" + quoteInterrogation.getDoctorId());
			return true;
		}
		//获取医生科室信息
		ZeroyOrganization organization = zeroyOrganizationService.getById(userinfo.getOrganizationId());
		if (null == organization) {
			log.error("卫健委接口异常 - 该医师的所属科室信息不存在：" + quoteInterrogation.getDoctorId());
			return false;
		}

		params.put("bussID", prescription.getId());
		params.put("originalDiagnosis", medicalRecord.getDiagnosis());
		params.put("SubjectCode", organization.getOrganizationCode());

		req.setBussID(prescription.getId().toString());
		req.setOriginalDiagnosis(medicalRecord.getDiagnosis());
		req.setSubjectCode(organization.getOrganizationCode());

        reqNew.setBussID(prescription.getId().toString());
        reqNew.setOriginalDiagnosis(medicalRecord.getDiagnosis());
        reqNew.setSubjectCode(organization.getOrganizationCode());

		String codeName = HospitalConfig.medicalDepartmentCode.getString(organization.getOrganizationCode());
		if (StrUtil.isBlank(codeName)) {
			log.error("卫健委接口异常 - 医疗科目代码错误：" + organization.getOrganizationCode());
			return false;
		}

		params.put("Subjectname", codeName);//医疗科目名称
		params.put("deptID", organization.getId());
		params.put("deptName", organization.getOrganizationName());
		params.put("doctorId", quoteInterrogation.getDoctorId());
		params.put("doctorCertID", userinfo.getIdCardDesEncrypt());
		params.put("doctorName", openDoctor.getName());

		req.setSubjectName(codeName);
		req.setDeptID(organization.getId().toString());
		req.setDeptName(organization.getOrganizationName());
		req.setDoctorId(quoteInterrogation.getDoctorId().toString());
		req.setDoctorName(openDoctor.getName());
		req.setDoctorCertID(userinfo.getIdCardDesEncrypt());

        reqNew.setSubjectName(codeName);
        String orgId = organization.getId().toString();
        String shortOrgId = orgId.length() >= 8 ? orgId.substring(0, 8) : orgId;
        reqNew.setDeptID(shortOrgId);
        reqNew.setDeptName(organization.getOrganizationName());
        reqNew.setDoctorId(quoteInterrogation.getDoctorId().toString());
        reqNew.setDoctorName(openDoctor.getName());
        reqNew.setDoctorCertID(userinfo.getIdCardDesEncrypt());

		//获取审方医生基本信息
		ZeroyDoctor examineDoctor = doctorService.getById(prescription.getExamineDoctorId());
		if(null == examineDoctor) {
			log.error("卫健委接口异常 - 该医师信息不存在：" + quoteInterrogation.getDoctorId());
			return false;
		}
		ZeroyUserinfo examineUserinfo = zeroyUserinfoService.getById(examineDoctor.getUserId());
		//判断此处方医生是否备案
		if(!examineUserinfo.getIsBackUp()){
			log.info("该医师处方备案信息无需备案：" + quoteInterrogation.getDoctorId());
			return true;
		}
		params.put("auditDoctorId", examineDoctor.getId());
		params.put("auditDoctorCertID", examineUserinfo.getIdCardDesEncrypt());
		params.put("auditDoctor", examineDoctor.getName());
		params.put("checkDate", prescription.getExamineTime()); //审方时间

		req.setAuditDoctorId(examineDoctor.getId().toString());
		req.setAuditDoctorCertID(examineUserinfo.getIdCardDesEncrypt());
		req.setAuditDoctor(examineDoctor.getName());
		req.setCheckDate(prescription.getExamineTime());

        reqNew.setAuditDoctorId(examineDoctor.getId().toString());
        reqNew.setAuditDoctorCertID(examineUserinfo.getIdCardDesEncrypt());
        reqNew.setAuditDoctor(examineDoctor.getName());
        reqNew.setCheckDate(prescription.getExamineTime());

		//获取患者信息
		Familyfiles familyfiles =  familyfilesService.getById(quoteInterrogation.getFamilyfilesId());
		if(null==familyfiles) {
			log.error("卫健委接口异常 - 问诊的患者数据不存在：" + quoteInterrogation.getFamilyfilesId());
			return false;
		}

		params.put("patientCardType", "1"); //默认身份证
		params.put("patientCertID", AesEncryptUtil.desEncrypt(familyfiles.getIdCard()));
		params.put("patientName", familyfiles.getName());
		params.put("age", familyfiles.obtainAge());
		params.put("sex", familyfiles.obtainSexStr());
		if(prescription.getMedicalSource() == CodexBase.SOURCE_JINGDONG){
			if(StringUtil.isBlank(familyfiles.getPatientTelephone())){
				//虚拟号段
				String xuni= generateVirtualPhone();
				familyfiles.setPatientTelephone(xuni);
				familyfilesService.updateById(familyfiles);
				params.put("mobile", xuni);
			} else {
				params.put("mobile", familyfiles.getPatientTelephone());
			}
		} else if(prescription.getMedicalSource() == CodexBase.SOURCE_YUANLI){
            params.put("mobile", familyfiles.getPatientTelephone());
        } else if(prescription.getMedicalSource() == CodexBase.SOURCE_QICHENGXING){
            params.put("mobile", familyfiles.getPatientTelephone());
        } else {
			params.put("mobile", AesEncryptUtil.desEncrypt(familyfiles.getTelephone()));
		}

		req.setPatientCardType("1");
		req.setPatientCertID(params.getString("patientCertID"));
		req.setPatientName(params.getString("patientName"));
		req.setAge(params.getInteger("age"));
		req.setSex(params.getString("sex"));
		req.setMobile(params.getString("mobile"));

        reqNew.setPatientCardType("1");
        reqNew.setPatientCertID(params.getString("patientCertID"));
        reqNew.setPatientName(params.getString("patientName"));
        reqNew.setAge(params.getInteger("age"));
        String sexCode = params.getString("sex");
        String sexDesc;
        if ("男".equals(sexCode)) {
            sexDesc = "1";
        } else if ("女".equals(sexCode)) {
            sexDesc = "2";
        }else {
            // 处理无效值（可选，如默认未知或抛异常）
            sexDesc = "未知";
        }
        reqNew.setSex(sexDesc);
        reqNew.setMobile(params.getString("mobile"));

		// 复诊患者<6岁 需要填写监护人信息
		if(params.get("age") != null && params.getIntValue("age") < 6) {
			params.put("guardianCertID", familyfiles.getSupervisionIdCard()); //监护人 身份证 姓名 手机号
			params.put("guardianName", familyfiles.getSupervisionName());
			params.put("guardianMobile", familyfiles.getSupervisionPhone());

			req.setGuardianCertID(familyfiles.getSupervisionIdCard());
			req.setGuardianName(familyfiles.getSupervisionName());
			req.setGuardianMobile(familyfiles.getSupervisionPhone());

            reqNew.setGuardianCertID(familyfiles.getSupervisionIdCard());
            reqNew.setGuardianName(familyfiles.getSupervisionName());
            reqNew.setGuardianMobile(familyfiles.getSupervisionPhone());
		}


		params.put("diseasesHistory", medicalRecord.getMainStatement()); //患者简要病史描述
		params.put("recipeUniqueID", prescription.getId()); //互联网医院处方唯一号 一定位数的随机数，用于对外备查和核销查询
		params.put("recipeID", prescription.getId()); //互联网医院处方号

		params.put("rationalFlag", "0");

		//params.put("medicalFileId", grade);//患者病历文件id 文件上传后返回的文件id（支持浏览器打开）
		params.put("icdCode", medicalRecord.getDiagnosticCode());//诊断ICD码 ,多个诊断，以”|”分隔

		req.setDiseasesHistory(medicalRecord.getMainStatement());
		req.setRecipeUniqueID(prescription.getId().toString());
		req.setRecipeID(prescription.getId().toString());
		req.setRationalFlag("0");
		req.setIcdCode(medicalRecord.getDiagnosticCode());

        reqNew.setDiseasesHistory(medicalRecord.getMainStatement());
        reqNew.setRecipeUniqueID(prescription.getId().toString());
        reqNew.setRecipeID(prescription.getId().toString());
        reqNew.setRationalFlag("0");
        reqNew.setIcdCode(medicalRecord.getDiagnosticCode());

		String ICDCodeName= medicalRecord.getDiagnosis();

		params.put("icdName", ICDCodeName);//初步诊断名称,多个诊断，以”|”分隔
		params.put("recipeType", prescription.getRecipeType());//处方类型
		params.put("datein", prescription.getOpeningDate());//开方时间
		params.put("effectivePeriod", cfyxq);//处方效期
		params.put("startDate", DateUtil.format(prescription.getOpeningDate(), "yyyy-MM-dd"));//处方效期
		params.put("endDate", DateUtil.format(DateUtil.offsetDay(prescription.getOpeningDate(), 1), "yyyy-MM-dd"));//处方效期
		params.put("totalFee", allPrice);//处方金额
		params.put("isPay", prescription.getOrderStatus());//处方是否支付  0 未支付 1 已支付
		params.put("updateTime", new Date());
		params.put("birthDay", DateUtil.format(IdcardUtil.getBirthDate(AesEncryptUtil.desEncrypt(familyfiles.getIdCard())),"yyyy-MM-dd"));
		params.put("orderList", orderList);
		params.put("CAInfo", fileHcId);
		params.put("recipeFileId", fileHcId);
		params.put("medicalFileId",medicalFileId);

		req.setIcdName(ICDCodeName);
		req.setRecipeType(prescription.getRecipeType() == null? "1" : prescription.getRecipeType().toString());
		req.setDatein(prescription.getOpeningDate());
		req.setEffectivePeriod(cfyxq);
		req.setStartDate(prescription.getOpeningDate());
		req.setEndDate(DateUtil.offsetDay(prescription.getOpeningDate(), 1));
		req.setTotalFee(allPrice.doubleValue());
		req.setIsPay(prescription.getOrderStatus().toString());

		req.setOrderList(orderListReq);
		req.setUpdateTime(new Date());
		req.setCAInfo(fileHcId);
		req.setRecipeFileId(fileHcId);
		req.setMedicalFileId(medicalFileId);


        reqNew.setIcdName(ICDCodeName);
        reqNew.setRecipeType(prescription.getRecipeType() == null? "1" : prescription.getRecipeType().toString());
        reqNew.setDatein(prescription.getOpeningDate());
        reqNew.setEffectivePeriod(cfyxq);
        reqNew.setStartDate(prescription.getOpeningDate());
        reqNew.setEndDate(DateUtil.offsetDay(prescription.getOpeningDate(), 1));
        reqNew.setTotalFee(allPrice.doubleValue());
        String orderStatus = "9".equals(prescription.getOrderStatus().toString()) ? "0" : prescription.getOrderStatus().toString();
        reqNew.setIsPay(orderStatus);
        reqNew.setOrderList(orderListReqNew);
        reqNew.setUpdateTime(new Date());
        reqNew.setCAInfo(fileHcId);
        reqNew.setRecipeFileId(fileHcId);
        reqNew.setMedicalFileId(medicalFileId);
        reqNew.setCAInfo(fileHcNewId);
        reqNew.setRecipeFileId(fileHcNewId);
        reqNew.setMedicalFileId(medicalFileNewId);

		reqs.add(req);
		HisResponseTO back2 = service.uploadRecipeIndicators(reqs);

        try {
            reqsNew.add(reqNew);
            String response = regulatoryClient.sendRequest(
                    "his.provinceDataUploadService",  // 服务ID
                    "uploadRecipeIndicators",               // 方法名
                    reqsNew             // 请求体
            );
            log.info("新平台上传：{}", response);
            commonService.reqInterfaceNew("his.provinceDataUploadService", "uploadRecipeIndicators-new",params.toJSONString(), response);
        } catch (Exception e) {
            log.info("上传错误");
        }
		return commonService.reqInterface("his.provinceDataUploadService", "uploadRecipeIndicators", params, back2);
	}

	public static String generateVirtualPhone() {
		String[] VIRTUAL_PREFIXES = {
				"161", "163", "164", "142", "143"
		};
		Random random = new Random();
		String prefix = VIRTUAL_PREFIXES[random.nextInt(VIRTUAL_PREFIXES.length)];
		int remainingLength = 11 - prefix.length();
		StringBuilder sb = new StringBuilder(prefix);
		for (int i = 0; i < remainingLength; i++) {
			sb.append(random.nextInt(10));
		}
		return sb.toString();
	}

	private BigDecimal calcChinesePrice(Prescription prescription, List<JSONObject> orderList, List<RecipeDetailIndicatorsReq> orderListReq) {
		BigDecimal allPrice = new BigDecimal("0");
		List<ChinesePrescriptionItem> items = chinesePrescriptionItemService.listByPrescriptionId(prescription.getId());
		ChinesePrescriptionInstruction instruction = chinesePrescriptionInstructionService.getByPrescriptionId(prescription.getId());

		for (ChinesePrescriptionItem item : items) {
			if (prescription.getMedicalSource() == CodexBase.SOURCE_RENZ) {
				CodexRenz mds = codexRenzService.getAllInfoById(item.getCodexId());
				allPrice = allPrice.add(item.getTotalPrice());
				allPrice = allPrice.setScale(2, RoundingMode.HALF_UP);//保留两位小数
				JSONObject medical = new JSONObject();
				medical.put("drcode", item.getCodexId()); //药品代码
				medical.put("drname", mds.getGeneralName());
				medical.put("drmodel", mds.getSpec());
				medical.put("packUnit", mds.getPackingUnit());
				medical.put("drugManf", mds.getProductArea());
				medical.put("admission", instruction.getWayTo());
				medical.put("frequency", instruction.getUseFrequency() + "," + instruction.getDoseFrequency());
				medical.put("dosage", instruction.getEachDose());
				medical.put("drunit", instruction.getEachDoseUnit());
				medical.put("licenseNumber", mds.getApprovalNumber());
				medical.put("dosageTotal", instruction.getTotalDose());
				medical.put("useDays", instruction.getDays());
				medical.put("remark", prescription.getSuggest());
				orderList.add(medical);

				RecipeDetailIndicatorsReq medicalReq = new RecipeDetailIndicatorsReq();
				medicalReq.setDrcode(item.getCodexId().toString());
				medicalReq.setDrname(mds.getGeneralName());
				medicalReq.setDrmodel(mds.getSpec());
				medicalReq.setPackUnit(mds.getPackingUnit());
				medicalReq.setDrugManf(mds.getProductArea());
				medicalReq.setAdmission(instruction.getWayTo()); // 药物剂型
				medicalReq.setFrequency(instruction.getUseFrequency() + "," + instruction.getDoseFrequency());
				medicalReq.setDosage(instruction.getEachDose().toString());
				medicalReq.setDrunit(instruction.getEachDoseUnit());
				medicalReq.setLicenseNumber(mds.getApprovalNumber());
				medicalReq.setDosageTotal(instruction.getTotalDose().toString());
				medicalReq.setUseDays(Integer.parseInt(instruction.getDays()));
				medicalReq.setRemark(prescription.getSuggest());
				orderListReq.add(medicalReq);
			} else if (prescription.getMedicalSource() == CodexBase.SOURCE_MUK) {
				CodexMuk mk = codexMukService.getAllInfoById(item.getCodexId());
				allPrice = allPrice.add(item.getTotalPrice());
				allPrice = allPrice.setScale(2, RoundingMode.HALF_UP);//保留两位小数
				JSONObject medical = new JSONObject();
				medical.put("drcode", item.getCodexId()); //药品代码
				medical.put("drname", mk.getGeneralName());
				medical.put("drmodel", mk.getSpec());
				medical.put("packUnit", mk.getPackingUnit());
				medical.put("drugManf", mk.getProductArea());
				medical.put("admission", instruction.getWayTo());
				medical.put("frequency", instruction.getUseFrequency() + "," + instruction.getDoseFrequency());
				medical.put("dosage", instruction.getEachDose());
				medical.put("drunit", instruction.getEachDoseUnit());
				medical.put("licenseNumber", mk.getApprovalNumber());
				medical.put("dosageTotal", instruction.getTotalDose());
				medical.put("useDays", instruction.getDays());
				medical.put("remark", prescription.getSuggest());
				orderList.add(medical);

				RecipeDetailIndicatorsReq medicalReq = new RecipeDetailIndicatorsReq();
				medicalReq.setDrcode(item.getCodexId().toString());
				medicalReq.setDrname(mk.getGeneralName());
				medicalReq.setDrmodel(mk.getSpec());
				medicalReq.setPackUnit(mk.getPackingUnit());
				medicalReq.setDrugManf(mk.getProductArea());
				medicalReq.setAdmission(instruction.getWayTo()); // 药物剂型
				medicalReq.setFrequency(instruction.getUseFrequency() + "," + instruction.getDoseFrequency());
				medicalReq.setDosage(instruction.getEachDose().toString());
				medicalReq.setDrunit(instruction.getEachDoseUnit());
				medicalReq.setLicenseNumber(mk.getApprovalNumber());
				medicalReq.setDosageTotal(instruction.getTotalDose().toString());
				medicalReq.setUseDays(Integer.parseInt(instruction.getDays()));
				medicalReq.setRemark(prescription.getSuggest());
				orderListReq.add(medicalReq);
			}else if (prescription.getMedicalSource() == CodexBase.SOURCE_HFQC) {
				CodexHfqc hfqc = codexHfqcService.getAllInfoById(item.getCodexId());
				allPrice = allPrice.add(item.getTotalPrice());
				allPrice = allPrice.setScale(2, RoundingMode.HALF_UP);//保留两位小数
				JSONObject medical = new JSONObject();
				medical.put("drcode", item.getCodexId()); //药品代码
				medical.put("drname", hfqc.getGeneralName());
				medical.put("drmodel", hfqc.getSpec());
				medical.put("packUnit", hfqc.getPackingUnit());
				medical.put("drugManf", hfqc.getProductArea());
				medical.put("admission", instruction.getWayTo());
				medical.put("frequency", instruction.getUseFrequency() + "," + instruction.getDoseFrequency());
				medical.put("dosage", instruction.getEachDose());
				medical.put("drunit", instruction.getEachDoseUnit());
				medical.put("licenseNumber", hfqc.getApprovalNumber());
				medical.put("dosageTotal", instruction.getTotalDose());
				medical.put("useDays", instruction.getDays());
				medical.put("remark", prescription.getSuggest());
				orderList.add(medical);

				RecipeDetailIndicatorsReq medicalReq = new RecipeDetailIndicatorsReq();
				medicalReq.setDrcode(item.getCodexId().toString());
				medicalReq.setDrname(hfqc.getGeneralName());
				medicalReq.setDrmodel(hfqc.getSpec());
				medicalReq.setPackUnit(hfqc.getPackingUnit());
				medicalReq.setDrugManf(hfqc.getProductArea());
				medicalReq.setAdmission(instruction.getWayTo()); // 药物剂型
				medicalReq.setFrequency(instruction.getUseFrequency() + "," + instruction.getDoseFrequency());
				medicalReq.setDosage(instruction.getEachDose().toString());
				medicalReq.setDrunit(instruction.getEachDoseUnit());
				medicalReq.setLicenseNumber(hfqc.getApprovalNumber());
				medicalReq.setDosageTotal(instruction.getTotalDose().toString());
				medicalReq.setUseDays(Integer.parseInt(instruction.getDays()));
				medicalReq.setRemark(prescription.getSuggest());
				orderListReq.add(medicalReq);
			}
		}
		return allPrice;
	}

	private BigDecimal calcWesternPrice(Prescription prescription, List<JSONObject> orderList,
                                        List<RecipeDetailIndicatorsReq> orderListReq,
                                        List<RecipeDetailIndicators> detailIndicators) {
		BigDecimal allPrice = new BigDecimal("0");
		List<WesternPrescriptionItem> items = westernPrescriptionItemService.list(
				new LambdaQueryWrapper<WesternPrescriptionItem>()
				.eq(WesternPrescriptionItem::getPrescriptionId, prescription.getId())
		);

		for(WesternPrescriptionItem cc : items) {
			if (prescription.getMedicalSource() == CodexBase.SOURCE_QIANBS) {
				CodexQianbs mds = codexQianbsService.getAllInfoById(cc.getCodexId());
				allPrice = allPrice.add(mds.getPrice().multiply(cc.getTotalDose()));
				allPrice = allPrice.setScale(2, RoundingMode.HALF_UP);//保留两位小数
				JSONObject medical = new JSONObject();
				medical.put("drcode", cc.getCodexId()); //药品代码
				medical.put("drname", mds.getGeneralName());
				medical.put("drmodel", mds.getSpec());
				medical.put("pack", mds.getConsumptionUnit());
				medical.put("packUnit", mds.getPackingUnit());
				medical.put("drugManf", mds.getProductArea());
				medical.put("admission", null);
				medical.put("frequency", cc.getUseFrequency());
				medical.put("dosage", cc.getSecondaryDose());
				medical.put("drunit", cc.getDoseUnit());
				medical.put("licenseNumber", mds.getApprovalNumber());
				medical.put("dosageTotal", cc.getTotalDose());
				medical.put("doseUnit", cc.getDoseUnit());
				medical.put("useDays", cc.getDays());
				medical.put("remark", prescription.getSuggest());
				orderList.add(medical);

				RecipeDetailIndicatorsReq medicalReq = new RecipeDetailIndicatorsReq();
				medicalReq.setDrcode(cc.getCodexId().toString());
				medicalReq.setDrname(mds.getGeneralName());
				medicalReq.setDrmodel(mds.getSpec());
				medicalReq.setPackUnit(mds.getPackingUnit());
				medicalReq.setDrugManf(mds.getProductArea());
				medicalReq.setAdmission(null); // 药物剂型
				medicalReq.setFrequency(cc.getUseFrequency());
				medicalReq.setDosage(cc.getSecondaryDose().toString());
				medicalReq.setDrunit(cc.getDoseUnit());
				medicalReq.setLicenseNumber(mds.getApprovalNumber());
				medicalReq.setDosageTotal(cc.getTotalDose().toString());
				medicalReq.setUseDays(cc.getDays());
				medicalReq.setRemark(prescription.getSuggest());
				orderListReq.add(medicalReq);

                RecipeDetailIndicators detailIndicators1 = new RecipeDetailIndicators();

                detailIndicators1.setDrcode(cc.getCodexId().toString());
                detailIndicators1.setDrname(mds.getGeneralName());
                detailIndicators1.setDrmodel(mds.getSpec());
                detailIndicators1.setPackUnit(mds.getPackingUnit());
                detailIndicators1.setDrugManf(mds.getProductArea());
                detailIndicators1.setAdmission(cc.getWayTo()); // 药物剂型

                String original = cc.getUseFrequency();
                original = StringUtils.isNotBlank(original) ? original.substring(0, Math.min(original.length(), 10)) : "";
                detailIndicators1.setFrequency(original);
                detailIndicators1.setDosage(cc.getSecondaryDose().toString());
                detailIndicators1.setDrunit(cc.getDoseUnit());
                detailIndicators1.setLicenseNumber(mds.getApprovalNumber());
                detailIndicators1.setDosageTotal(cc.getTotalDose().toString());
                detailIndicators1.setUseDays(cc.getDays());
                detailIndicators1.setRemark(prescription.getSuggest());
                //OTC标志不能为空
                String isPrescriptionStr = mds.getIsPrescription() != null
                        ? (mds.getIsPrescription() ? "1" : "0")
                        : "0";
                detailIndicators1.setOtcFlag(isPrescriptionStr);
                //总药量单位
                detailIndicators1.setDoseUnit(cc.getDoseUnit());
                detailIndicators.add(detailIndicators1);
			} else if (prescription.getMedicalSource() == CodexBase.SOURCE_YUANLI) {
				CodexYuanLi mds = codexYuanLiService.getAllInfoById(cc.getCodexId());
				allPrice = allPrice.setScale(2, RoundingMode.HALF_UP);//保留两位小数
				JSONObject medical = new JSONObject();
				medical.put("drcode", cc.getCodexId()); //药品代码
				medical.put("drname", mds.getGeneralName());
				medical.put("drmodel", mds.getSpec());
				medical.put("pack", mds.getConsumptionUnit());
				medical.put("packUnit", mds.getPackingUnit());
				medical.put("drugManf", mds.getProductArea());
				medical.put("admission", null);
				medical.put("frequency", cc.getUseFrequency());
				medical.put("dosage", cc.getSecondaryDose());
				medical.put("drunit", cc.getDoseUnit());
				medical.put("licenseNumber", mds.getApprovalNumber());
				medical.put("dosageTotal", cc.getTotalDose());
				medical.put("doseUnit", cc.getDoseUnit());
				medical.put("useDays", cc.getDays());
				medical.put("remark", prescription.getSuggest());
				orderList.add(medical);

				RecipeDetailIndicatorsReq medicalReq = new RecipeDetailIndicatorsReq();
				medicalReq.setDrcode(cc.getCodexId().toString());

				medicalReq.setDrname(mds.getGeneralName());
				medicalReq.setDrmodel(mds.getSpec());
				medicalReq.setPackUnit(mds.getPackingUnit());
				medicalReq.setDrugManf(mds.getProductArea());
				medicalReq.setAdmission(null); // 药物剂型
				medicalReq.setFrequency(cc.getUseFrequency());
				medicalReq.setDosage(cc.getSecondaryDose().toString());
				medicalReq.setDrunit(cc.getDoseUnit());
				medicalReq.setLicenseNumber(mds.getApprovalNumber());
				medicalReq.setDosageTotal(cc.getTotalDose().toString());
				medicalReq.setUseDays(cc.getDays());
				medicalReq.setRemark(prescription.getSuggest());
				orderListReq.add(medicalReq);


                RecipeDetailIndicators detailIndicators1 = new RecipeDetailIndicators();
                detailIndicators1.setDrcode(cc.getCodexId().toString());
                detailIndicators1.setDrname(mds.getGeneralName());
                detailIndicators1.setDrmodel(mds.getSpec());
                detailIndicators1.setPackUnit(mds.getPackingUnit());
                detailIndicators1.setDrugManf(mds.getProductArea());
                detailIndicators1.setAdmission(cc.getWayTo()); // 药物剂型

                String original = cc.getUseFrequency();
                original = StringUtils.isNotBlank(original) ? original.substring(0, Math.min(original.length(), 10)) : "";
                detailIndicators1.setFrequency(original);
                detailIndicators1.setDosage(cc.getSecondaryDose().toString());
                detailIndicators1.setDrunit(cc.getDoseUnit());
                detailIndicators1.setLicenseNumber(mds.getApprovalNumber());
                detailIndicators1.setDosageTotal(cc.getTotalDose().toString());
                detailIndicators1.setUseDays(cc.getDays());
                detailIndicators1.setRemark(prescription.getSuggest());
                //OTC标志不能为空
                String isPrescriptionStr = mds.getIsPrescription() != null
                        ? (mds.getIsPrescription() ? "1" : "0")
                        : "0";
                detailIndicators1.setOtcFlag(isPrescriptionStr);
                //总药量单位
                detailIndicators1.setDoseUnit(cc.getDoseUnit());
                detailIndicators.add(detailIndicators1);
			} else if (prescription.getMedicalSource() == CodexBase.SOURCE_QICHENGXING) {
				CodexQiChengXing mds = codexQiChengXingService.getAllInfoById(cc.getCodexId());
				allPrice = allPrice.setScale(2, RoundingMode.HALF_UP);//保留两位小数
				JSONObject medical = new JSONObject();
				medical.put("drcode", cc.getCodexId()); //药品代码
				medical.put("drname", mds.getGeneralName());
				medical.put("drmodel", mds.getSpec());
				medical.put("pack", mds.getConsumptionUnit());
				medical.put("packUnit", mds.getPackingUnit());
				medical.put("drugManf", mds.getProductArea());
				medical.put("admission", null);
				medical.put("frequency", cc.getUseFrequency());
				medical.put("dosage", cc.getSecondaryDose());
				medical.put("drunit", cc.getDoseUnit());
				medical.put("licenseNumber", mds.getApprovalNumber());
				medical.put("dosageTotal", cc.getTotalDose());
				medical.put("doseUnit", cc.getDoseUnit());
				medical.put("useDays", cc.getDays());
				medical.put("remark", prescription.getSuggest());
				orderList.add(medical);

				RecipeDetailIndicatorsReq medicalReq = new RecipeDetailIndicatorsReq();
				medicalReq.setDrcode(cc.getCodexId().toString());

				medicalReq.setDrname(mds.getGeneralName());
				medicalReq.setDrmodel(mds.getSpec());
				medicalReq.setPackUnit(mds.getPackingUnit());
				medicalReq.setDrugManf(mds.getProductArea());
				medicalReq.setAdmission(null); // 药物剂型
				medicalReq.setFrequency(cc.getUseFrequency());
				medicalReq.setDosage(cc.getSecondaryDose().toString());
				medicalReq.setDrunit(cc.getDoseUnit());
				medicalReq.setLicenseNumber(mds.getApprovalNumber());
				medicalReq.setDosageTotal(cc.getTotalDose().toString());
				medicalReq.setUseDays(cc.getDays());
				medicalReq.setRemark(prescription.getSuggest());
				orderListReq.add(medicalReq);

                RecipeDetailIndicators detailIndicators1 = new RecipeDetailIndicators();
                detailIndicators1.setDrcode(cc.getCodexId().toString());
                detailIndicators1.setDrname(mds.getGeneralName());
                detailIndicators1.setDrmodel(mds.getSpec());
                detailIndicators1.setPackUnit(mds.getPackingUnit());
                detailIndicators1.setDrugManf(mds.getProductArea());
                detailIndicators1.setAdmission(cc.getWayTo()); // 药物剂型

                String original = cc.getUseFrequency();
                original = StringUtils.isNotBlank(original) ? original.substring(0, Math.min(original.length(), 10)) : "";
                detailIndicators1.setFrequency(original);
                detailIndicators1.setDosage(cc.getSecondaryDose().toString());
                detailIndicators1.setDrunit(cc.getDoseUnit());
                detailIndicators1.setLicenseNumber(mds.getApprovalNumber());
                detailIndicators1.setDosageTotal(cc.getTotalDose().toString());
                detailIndicators1.setUseDays(cc.getDays());
                detailIndicators1.setRemark(prescription.getSuggest());
                //OTC标志不能为空
                String isPrescriptionStr = mds.getIsPrescription() != null
                        ? (mds.getIsPrescription() ? "1" : "0")
                        : "0";
                detailIndicators1.setOtcFlag(isPrescriptionStr);
                //总药量单位
                detailIndicators1.setDoseUnit(cc.getDoseUnit());
                detailIndicators.add(detailIndicators1);
			} else if (prescription.getMedicalSource() == CodexBase.SOURCE_WEIBAO) {
				CodexWeibao mds = codexWeibaoService.getAllInfoById(cc.getCodexId());
				allPrice = allPrice.add(mds.getPrice().multiply(cc.getTotalDose()));
				allPrice = allPrice.setScale(2, RoundingMode.HALF_UP);//保留两位小数
				JSONObject medical = new JSONObject();
				medical.put("drcode", cc.getCodexId()); //药品代码
				medical.put("drname", mds.getGeneralName());
				medical.put("drmodel", mds.getSpec());
				medical.put("pack", mds.getConsumptionUnit());
				medical.put("packUnit", mds.getPackingUnit());
				medical.put("drugManf", mds.getProductArea());
				medical.put("admission", null);
				medical.put("frequency", cc.getUseFrequency());
				medical.put("dosage", cc.getSecondaryDose());
				medical.put("drunit", cc.getDoseUnit());
				medical.put("licenseNumber", mds.getApprovalNumber());
				medical.put("dosageTotal", cc.getTotalDose());
				medical.put("doseUnit", cc.getDoseUnit());
				medical.put("useDays", cc.getDays());
				medical.put("remark", prescription.getSuggest());
				orderList.add(medical);

				RecipeDetailIndicatorsReq medicalReq = new RecipeDetailIndicatorsReq();
				medicalReq.setDrcode(cc.getCodexId().toString());

				medicalReq.setDrname(mds.getGeneralName());
				medicalReq.setDrmodel(mds.getSpec());
				medicalReq.setPackUnit(mds.getPackingUnit());
				medicalReq.setDrugManf(mds.getProductArea());
				medicalReq.setAdmission(null); // 药物剂型
				medicalReq.setFrequency(cc.getUseFrequency());
				medicalReq.setDosage(cc.getSecondaryDose().toString());
				medicalReq.setDrunit(cc.getDoseUnit());
				medicalReq.setLicenseNumber(mds.getApprovalNumber());
				medicalReq.setDosageTotal(cc.getTotalDose().toString());
				medicalReq.setUseDays(cc.getDays());
				medicalReq.setRemark(prescription.getSuggest());
				orderListReq.add(medicalReq);

                RecipeDetailIndicators detailIndicators1 = new RecipeDetailIndicators();
                detailIndicators1.setDrcode(cc.getCodexId().toString());
                detailIndicators1.setDrname(mds.getGeneralName());
                detailIndicators1.setDrmodel(mds.getSpec());
                detailIndicators1.setPackUnit(mds.getPackingUnit());
                detailIndicators1.setDrugManf(mds.getProductArea());
                detailIndicators1.setAdmission(cc.getWayTo()); // 药物剂型

                String original = cc.getUseFrequency();
                original = StringUtils.isNotBlank(original) ? original.substring(0, Math.min(original.length(), 10)) : "";
                detailIndicators1.setFrequency(original);
                detailIndicators1.setDosage(cc.getSecondaryDose().toString());
                detailIndicators1.setDrunit(cc.getDoseUnit());
                detailIndicators1.setLicenseNumber(mds.getApprovalNumber());
                detailIndicators1.setDosageTotal(cc.getTotalDose().toString());
                detailIndicators1.setUseDays(cc.getDays());
                detailIndicators1.setRemark(prescription.getSuggest());
                //OTC标志不能为空
                String isPrescriptionStr = mds.getIsPrescription() != null
                        ? (mds.getIsPrescription() ? "1" : "0")
                        : "0";
                detailIndicators1.setOtcFlag(isPrescriptionStr);
                //总药量单位
                detailIndicators1.setDoseUnit(cc.getDoseUnit());
                detailIndicators.add(detailIndicators1);
			} else if (prescription.getMedicalSource() == CodexBase.SOURCE_YF) {
				CodexYf mds = codexYfService.getAllInfoById(cc.getCodexId());
				allPrice = cc.getOriginalPriceNonScribed().setScale(2, RoundingMode.HALF_UP);//保留两位小数
				JSONObject medical = new JSONObject();
				medical.put("drcode", cc.getCodexId()); //药品代码
				medical.put("drname", mds.getGeneralName());
				medical.put("drmodel", mds.getSpec());
				medical.put("pack", mds.getConsumptionUnit());
				medical.put("packUnit", mds.getPackingUnit());
				medical.put("drugManf", mds.getProductArea());
				medical.put("admission", null);
				medical.put("frequency", cc.getUseFrequency());
				medical.put("dosage", cc.getSecondaryDose());
				medical.put("drunit", cc.getDoseUnit());
				medical.put("licenseNumber", mds.getApprovalNumber());
				medical.put("dosageTotal", cc.getTotalDose());
				medical.put("doseUnit", cc.getDoseUnit());
				medical.put("useDays", cc.getDays());
				medical.put("remark", prescription.getSuggest());
				orderList.add(medical);

				RecipeDetailIndicatorsReq medicalReq = new RecipeDetailIndicatorsReq();
				medicalReq.setDrcode(cc.getCodexId().toString());

				medicalReq.setDrname(mds.getGeneralName());
				medicalReq.setDrmodel(mds.getSpec());
				medicalReq.setPackUnit(mds.getPackingUnit());
				medicalReq.setDrugManf(mds.getProductArea());
				medicalReq.setAdmission(null); // 药物剂型
				medicalReq.setFrequency(cc.getUseFrequency());
				medicalReq.setDosage(cc.getSecondaryDose().toString());
				medicalReq.setDrunit(cc.getDoseUnit());
				medicalReq.setLicenseNumber(mds.getApprovalNumber());
				medicalReq.setDosageTotal(cc.getTotalDose().toString());
				medicalReq.setUseDays(cc.getDays());
				medicalReq.setRemark(prescription.getSuggest());
				orderListReq.add(medicalReq);

                RecipeDetailIndicators detailIndicators1 = new RecipeDetailIndicators();
                detailIndicators1.setDrcode(cc.getCodexId().toString());
                detailIndicators1.setDrname(mds.getGeneralName());
                detailIndicators1.setDrmodel(mds.getSpec());
                detailIndicators1.setPackUnit(mds.getPackingUnit());
                detailIndicators1.setDrugManf(mds.getProductArea());
                detailIndicators1.setAdmission(cc.getWayTo()); // 药物剂型

                String original = cc.getUseFrequency();
                original = StringUtils.isNotBlank(original) ? original.substring(0, Math.min(original.length(), 10)) : "";
                detailIndicators1.setFrequency(original);
                detailIndicators1.setDosage(cc.getSecondaryDose().toString());
                detailIndicators1.setDrunit(cc.getDoseUnit());
                detailIndicators1.setLicenseNumber(mds.getApprovalNumber());
                detailIndicators1.setDosageTotal(cc.getTotalDose().toString());
                detailIndicators1.setUseDays(cc.getDays());
                detailIndicators1.setRemark(prescription.getSuggest());
                //OTC标志不能为空
                String isPrescriptionStr = mds.getIsPrescription() != null
                        ? (mds.getIsPrescription() ? "1" : "0")
                        : "0";
                detailIndicators1.setOtcFlag(isPrescriptionStr);
                //总药量单位
                detailIndicators1.setDoseUnit(cc.getDoseUnit());
                detailIndicators.add(detailIndicators1);
			} else if (prescription.getMedicalSource() == CodexBase.SOURCE_JINGDONG) {
				CodexJingDongWz mds = codexJingDongWzMapper.getAllInfoById(cc.getCodexId());
				allPrice = allPrice.setScale(2, RoundingMode.HALF_UP);//保留两位小数
				JSONObject medical = new JSONObject();
				medical.put("drcode", cc.getCodexId()); //药品代码
				medical.put("drname", mds.getGeneralName());
				medical.put("drmodel", mds.getSpec());
				medical.put("pack", cc.getDoseUnit());//未知
				medical.put("packUnit", mds.getPackingUnit());
				medical.put("drugManf", mds.getProductArea());
				medical.put("admission", null);
				medical.put("frequency", cc.getUseFrequency());
				medical.put("dosage", cc.getSecondaryDose());
				medical.put("drunit", cc.getDoseUnit());
				medical.put("licenseNumber", mds.getApprovalNumber());
				medical.put("dosageTotal", cc.getTotalDose());
				medical.put("doseUnit", cc.getDoseUnit());
				medical.put("useDays", cc.getDays());
				medical.put("remark", prescription.getSuggest());
				orderList.add(medical);

				RecipeDetailIndicatorsReq medicalReq = new RecipeDetailIndicatorsReq();
				medicalReq.setDrcode(cc.getCodexId().toString());

				medicalReq.setDrname(mds.getGeneralName());
				medicalReq.setDrmodel(mds.getSpec());
				medicalReq.setPackUnit(mds.getPackingUnit());
				medicalReq.setDrugManf(mds.getProductArea());
				medicalReq.setAdmission(null); // 药物剂型
				medicalReq.setFrequency(cc.getUseFrequency());
				medicalReq.setDosage(cc.getSecondaryDose().toString());
				medicalReq.setDrunit(cc.getDoseUnit());
				medicalReq.setLicenseNumber(mds.getApprovalNumber());
				medicalReq.setDosageTotal(cc.getTotalDose().toString());
				medicalReq.setUseDays(cc.getDays());
				medicalReq.setRemark(prescription.getSuggest());
				orderListReq.add(medicalReq);

                RecipeDetailIndicators detailIndicators1 = new RecipeDetailIndicators();
                detailIndicators1.setDrcode(cc.getCodexId().toString());
                detailIndicators1.setDrname(mds.getGeneralName());
                detailIndicators1.setDrmodel(mds.getSpec());
                detailIndicators1.setPackUnit(mds.getPackingUnit());
                detailIndicators1.setDrugManf(mds.getProductArea());
                detailIndicators1.setAdmission(cc.getWayTo()); // 药物剂型

                String original = cc.getUseFrequency();
                original = StringUtils.isNotBlank(original) ? original.substring(0, Math.min(original.length(), 10)) : "";
                detailIndicators1.setFrequency(original);
                detailIndicators1.setDosage(cc.getSecondaryDose().toString());
                detailIndicators1.setDrunit(cc.getDoseUnit());
                detailIndicators1.setLicenseNumber(mds.getApprovalNumber());
                detailIndicators1.setDosageTotal(cc.getTotalDose().toString());
                detailIndicators1.setUseDays(cc.getDays());
                detailIndicators1.setRemark(prescription.getSuggest());
                //OTC标志不能为空
                String isPrescriptionStr = mds.getIsPrescription() != null
                        ? (mds.getIsPrescription() ? "1" : "0")
                        : "0";
                detailIndicators1.setOtcFlag(isPrescriptionStr);
                //总药量单位
                detailIndicators1.setDoseUnit(cc.getDoseUnit());
                detailIndicators.add(detailIndicators1);
			}else if (prescription.getMedicalSource() == CodexBase.SOURCE_YAOFANGWANG) {
                CodexYaoFangWang yfw = codexYaoFangWangService.getAllInfoById(cc.getCodexId());
                allPrice = allPrice.add(yfw.getPrice().multiply(cc.getTotalDose()));
                allPrice = allPrice.setScale(2, RoundingMode.HALF_UP);//保留两位小数
                JSONObject medical = new JSONObject();
                medical.put("drcode", cc.getCodexId()); //药品代码
                medical.put("drname", yfw.getGeneralName());
                medical.put("drmodel", yfw.getSpec());
                medical.put("pack", yfw.getConsumptionUnit());
                medical.put("packUnit", yfw.getPackingUnit());
                medical.put("drugManf", yfw.getProductArea());
                medical.put("admission", null);
                medical.put("frequency", cc.getUseFrequency());
                medical.put("dosage", cc.getSecondaryDose());
                medical.put("drunit", cc.getDoseUnit());
                medical.put("licenseNumber", yfw.getApprovalNumber());
                medical.put("dosageTotal", cc.getTotalDose());
                medical.put("doseUnit", cc.getDoseUnit());
                medical.put("useDays", cc.getDays());
                medical.put("remark", prescription.getSuggest());
                orderList.add(medical);

                RecipeDetailIndicatorsReq medicalReq = new RecipeDetailIndicatorsReq();
                medicalReq.setDrcode(cc.getCodexId().toString());
                medicalReq.setDrname(yfw.getGeneralName());
                medicalReq.setDrmodel(yfw.getSpec());
                medicalReq.setPackUnit(yfw.getPackingUnit());
                medicalReq.setDrugManf(yfw.getProductArea());
                medicalReq.setAdmission(null); // 药物剂型
                medicalReq.setFrequency(cc.getUseFrequency());
                medicalReq.setDosage(cc.getSecondaryDose().toString());
                medicalReq.setDrunit(cc.getDoseUnit());
                medicalReq.setLicenseNumber(yfw.getApprovalNumber());
                medicalReq.setDosageTotal(cc.getTotalDose().toString());
                medicalReq.setUseDays(cc.getDays());
                medicalReq.setRemark(prescription.getSuggest());
                orderListReq.add(medicalReq);

                RecipeDetailIndicators detailIndicators1 = new RecipeDetailIndicators();

                detailIndicators1.setDrcode(cc.getCodexId().toString());
                detailIndicators1.setDrname(yfw.getGeneralName());
                detailIndicators1.setDrmodel(yfw.getSpec());
                detailIndicators1.setPackUnit(yfw.getPackingUnit());
                detailIndicators1.setDrugManf(yfw.getProductArea());
                detailIndicators1.setAdmission(cc.getWayTo()); // 药物剂型

                String original = cc.getUseFrequency();
                original = StringUtils.isNotBlank(original) ? original.substring(0, Math.min(original.length(), 10)) : "";
                detailIndicators1.setFrequency(original);
                detailIndicators1.setDosage(cc.getSecondaryDose().toString());
                detailIndicators1.setDrunit(cc.getDoseUnit());
                detailIndicators1.setLicenseNumber(yfw.getApprovalNumber());
                detailIndicators1.setDosageTotal(cc.getTotalDose().toString());
                detailIndicators1.setUseDays(cc.getDays());
                detailIndicators1.setRemark(prescription.getSuggest());
                //OTC标志不能为空
                String isPrescriptionStr = yfw.getIsPrescription() != null
                        ? (yfw.getIsPrescription() ? "1" : "0")
                        : "0";
                detailIndicators1.setOtcFlag(isPrescriptionStr);
                //总药量单位
                detailIndicators1.setDoseUnit(cc.getDoseUnit());
                detailIndicators.add(detailIndicators1);
            } else if (prescription.getMedicalSource() == CodexBase.SOURCE_DINGDANG) {
				CodexDingDang dingDang = codexDingDangService.getAllInfoById(cc.getCodexId());
				allPrice = allPrice.add(cc.getTotalPrice().multiply(cc.getTotalDose()));
				allPrice = allPrice.setScale(2, RoundingMode.HALF_UP);//保留两位小数
				JSONObject medical = new JSONObject();
				medical.put("drcode", cc.getCodexId()); //药品代码
				medical.put("drname", dingDang.getGeneralName());
				medical.put("drmodel", dingDang.getSpec());
				medical.put("pack", dingDang.getConsumptionUnit());
				medical.put("packUnit", dingDang.getPackingUnit());
				medical.put("drugManf", dingDang.getProductArea());
				medical.put("admission", null);
				medical.put("frequency", cc.getUseFrequency());
				medical.put("dosage", cc.getSecondaryDose());
				medical.put("drunit", cc.getDoseUnit());
				medical.put("licenseNumber", dingDang.getApprovalNumber());
				medical.put("dosageTotal", cc.getTotalDose());
				medical.put("doseUnit", cc.getDoseUnit());
				medical.put("useDays", cc.getDays());
				medical.put("remark", prescription.getSuggest());
				orderList.add(medical);

				RecipeDetailIndicatorsReq medicalReq = new RecipeDetailIndicatorsReq();
				medicalReq.setDrcode(cc.getCodexId().toString());
				medicalReq.setDrname(dingDang.getGeneralName());
				medicalReq.setDrmodel(dingDang.getSpec());
				medicalReq.setPackUnit(dingDang.getPackingUnit());
				medicalReq.setDrugManf(dingDang.getProductArea());
				medicalReq.setAdmission(null); // 药物剂型
				medicalReq.setFrequency(cc.getUseFrequency());
				medicalReq.setDosage(cc.getSecondaryDose().toString());
				medicalReq.setDrunit(cc.getDoseUnit());
				medicalReq.setLicenseNumber(dingDang.getApprovalNumber());
				medicalReq.setDosageTotal(cc.getTotalDose().toString());
				medicalReq.setUseDays(cc.getDays());
				medicalReq.setRemark(prescription.getSuggest());
				orderListReq.add(medicalReq);

				RecipeDetailIndicators detailIndicators1 = new RecipeDetailIndicators();

				detailIndicators1.setDrcode(cc.getCodexId().toString());
				detailIndicators1.setDrname(dingDang.getGeneralName());
				detailIndicators1.setDrmodel(dingDang.getSpec());
				detailIndicators1.setPackUnit(dingDang.getPackingUnit());
				detailIndicators1.setDrugManf(dingDang.getProductArea());
				detailIndicators1.setAdmission(cc.getWayTo()); // 药物剂型

				String original = cc.getUseFrequency();
				original = StringUtils.isNotBlank(original) ? original.substring(0, Math.min(original.length(), 10)) : "";
				detailIndicators1.setFrequency(original);
				detailIndicators1.setDosage(cc.getSecondaryDose().toString());
				detailIndicators1.setDrunit(cc.getDoseUnit());
				detailIndicators1.setLicenseNumber(dingDang.getApprovalNumber());
				detailIndicators1.setDosageTotal(cc.getTotalDose().toString());
				detailIndicators1.setUseDays(cc.getDays());
				detailIndicators1.setRemark(prescription.getSuggest());
				//OTC标志不能为空
				String isPrescriptionStr = dingDang.getIsPrescription() != null
						? (dingDang.getIsPrescription() ? "1" : "0")
						: "0";
				detailIndicators1.setOtcFlag(isPrescriptionStr);
				//总药量单位
				detailIndicators1.setDoseUnit(cc.getDoseUnit());
				detailIndicators.add(detailIndicators1);
			}
        }
		return allPrice;
	}

	/**
	 * 2.3.4.	在线处方核销（配送、发药、购药）信息
	 * @param prescription
	 * @return
	 */
	public boolean uploadRecipeVerificationIndicators(Prescription prescription, String deliveryType) {
		String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
		if (activeProfiles.equals("dev") ) {
			return true;
		}

		log.info("uploadRecipeVerificationIndicators:" + prescription);

		QuoteInterrogation interrogation = quoteInterrogationService.getById(prescription.getInterrogationId());
		//获取审方医生基本信息
		ZeroyDoctor examineDoctor = doctorService.getById(prescription.getExamineDoctorId());
		if(null == examineDoctor) {
			log.error("卫健委接口异常 - 该医师信息不存在：" + interrogation.getDoctorId());
			return false;
		}
		ZeroyUserinfo examineUserinfo = zeroyUserinfoService.getById(examineDoctor.getUserId());
		//判断此处方医生是否备案
		if(!examineUserinfo.getIsBackUp()){
			log.info("该医师处方备案信息无需备案：" + interrogation.getDoctorId());
			return true;
		}

		JSONObject params = HospitalConfig.getHealthCommissionCommonParams();
		Date verificationTime = new Date(); //处方核销时间 物流配送、医院药房发药或药店自购时间、自动失效时间

		params.put("bussID", interrogation.getId());
		params.put("recipeUniqueID", prescription.getId()); //互联网医院处方唯一号 一定位数的随机数，用于对外备查和核销查询
		params.put("recipeID", prescription.getId()); //互联网医院处方号

		params.put("deliveryType", deliveryType);//处方核销方式（配送方式或自动失效）
		params.put("VerificationTime", verificationTime);//处方核销时间
		if (!ConstantUtil.PRESCRIPTION_DELIVERY_TYPE_EXPIRED.equals(deliveryType)){
			if (prescription.getMedicalSource() == CodexBase.SOURCE_JIUZT) {
				params.put("deliveryFirm", "九州通健康科技集团有限公司");//处方核销单位 配送药企或药店、医院药房名称、药店名称，自动失效可以为空
			} else if (prescription.getMedicalSource() == CodexBase.SOURCE_QIANBS){
				params.put("deliveryFirm", "北京仟佰岁医药有限公司");//处方核销单位 配送药企或药店、医院药房名称、药店名称，自动失效可以为空
			} else if (prescription.getMedicalSource() == CodexBase.SOURCE_YAOFANGWANG){
                params.put("deliveryFirm", "药房网商城");//处方核销单位 配送药企或药店、医院药房名称、药店名称，自动失效可以为空
            } else if (prescription.getMedicalSource() == CodexBase.SOURCE_FUSX){
				params.put("deliveryFirm", "重庆福寿享大药房");//处方核销单位 配送药企或药店、医院药房名称、药店名称，自动失效可以为空
			} else if (prescription.getMedicalSource() == CodexBase.SOURCE_YF){
                params.put("deliveryFirm", "益丰大药房");//处方核销单位 配送药企或药店、医院药房名称、药店名称，自动失效可以为空
            } else if (prescription.getMedicalSource() == CodexBase.SOURCE_JINGDONG){
                params.put("deliveryFirm", "京东大药房");//处方核销单位 配送药企或药店、医院药房名称、药店名称，自动失效可以为空
            } else if (prescription.getMedicalSource() == CodexBase.SOURCE_HFQC){
                params.put("deliveryFirm", "汇方千草药房");//处方核销单位 配送药企或药店、医院药房名称、药店名称，自动失效可以为空
            } else if (prescription.getMedicalSource() == CodexBase.SOURCE_DINGDANG){
                params.put("deliveryFirm", "叮当药房");//处方核销单位 配送药企或药店、医院药房名称、药店名称，自动失效可以为空
            }
		}
		params.put("totalFee", prescription.getTotalPrice());//处方是否支付  0 未支付 1 已支付
		params.put("updateTime", new Date());

		ProvinceIndicatorsDateUpdateServiceImpl service = new ProvinceIndicatorsDateUpdateServiceImpl();
		List<RecipeVerificationIndicatorsReq> reqs = new ArrayList<>();
		//通用参数
		RecipeVerificationIndicatorsReq req = new RecipeVerificationIndicatorsReq();
		req.setUnitID(commonService.getHcUnitID());
		req.setOrganID(commonService.getHcOrganID());
		req.setOrganName(commonService.getHcOrganName());
		req.setBussID(interrogation.getId().toString());
		req.setRecipeUniqueID(prescription.getId().toString());
		req.setRecipeID(prescription.getId().toString());

		req.setDeliveryType(deliveryType);
		req.setVerificationTime(verificationTime);
		if (!ConstantUtil.PRESCRIPTION_DELIVERY_TYPE_EXPIRED.equals(deliveryType)){
			if (prescription.getMedicalSource() == CodexBase.SOURCE_JIUZT) {
				req.setDeliveryFirm("九州通健康科技集团有限公司");
			} else if (prescription.getMedicalSource() == CodexBase.SOURCE_QIANBS){
				req.setDeliveryFirm("北京仟佰岁医药有限公司");
			} else if (prescription.getMedicalSource() == CodexBase.SOURCE_YAOFANGWANG){
                req.setDeliveryFirm("药房网商城");
            } else if (prescription.getMedicalSource() == CodexBase.SOURCE_FUSX){
				req.setDeliveryFirm("重庆福寿享大药房");
			} else if (prescription.getMedicalSource() == CodexBase.SOURCE_YF){
                req.setDeliveryFirm("益丰大药房");
            } else if (prescription.getMedicalSource() == CodexBase.SOURCE_JINGDONG){
                req.setDeliveryFirm("京东大药房");
            } else if (prescription.getMedicalSource() == CodexBase.SOURCE_HFQC){
                req.setDeliveryFirm("汇方千草药房");
            } else if (prescription.getMedicalSource() == CodexBase.SOURCE_YUANLI){
                req.setDeliveryFirm("原力药房");
            }else if (prescription.getMedicalSource() == CodexBase.SOURCE_QICHENGXING){
                req.setDeliveryFirm("启程星药房");
            } else if (prescription.getMedicalSource() == CodexBase.SOURCE_DINGDANG){
                req.setDeliveryFirm("叮当药房");
            }
			req.setIsPay("1");
		} else {
			req.setIsPay("0");
		}
		req.setTotalFee(prescription.getTotalPrice().doubleValue());

		req.setUpdateTime(new Date());
		reqs.add(req);

        List<RecipeVerificationIndicators> reqsNew = new ArrayList<>();
        //通用参数
        RecipeVerificationIndicators reqNew = new RecipeVerificationIndicators();
        reqNew.setUnitID(commonService.getHcUnitID());
        reqNew.setOrganID(ORGANID);
        reqNew.setOrganName(commonService.getHcOrganName());
        reqNew.setBussID(interrogation.getId().toString());
        reqNew.setRecipeUniqueID(prescription.getId().toString());
        reqNew.setRecipeID(prescription.getId().toString());

        reqNew.setDeliveryType(deliveryType);
        reqNew.setVerificationTime(verificationTime);
        if (!ConstantUtil.PRESCRIPTION_DELIVERY_TYPE_EXPIRED.equals(deliveryType)){
            List<Pharmacy> pharmacys = pharmacyService.list(new LambdaQueryWrapper<Pharmacy>()
                    .eq(Pharmacy::getSource, prescription.getMedicalSource())
                    .ne(Pharmacy::getContactsName, "")
                    .isNotNull(Pharmacy::getContactsName)
            );
            if(pharmacys.size()>0){
                Pharmacy pharmacy =pharmacys.get(0);
                reqNew.setDeliveryPeople(pharmacy.getContactsName());
            }
            if (prescription.getMedicalSource() == CodexBase.SOURCE_JIUZT) {
                reqNew.setDeliveryFirm("九州通健康科技集团有限公司");
            } else if (prescription.getMedicalSource() == CodexBase.SOURCE_QIANBS){
                reqNew.setDeliveryFirm("北京仟佰岁医药有限公司");
            } else if (prescription.getMedicalSource() == CodexBase.SOURCE_YAOFANGWANG){
                reqNew.setDeliveryFirm("药房网商城");
            } else if (prescription.getMedicalSource() == CodexBase.SOURCE_FUSX){
                reqNew.setDeliveryFirm("重庆福寿享大药房");
            } else if (prescription.getMedicalSource() == CodexBase.SOURCE_YF){
                reqNew.setDeliveryFirm("益丰大药房");
            } else if (prescription.getMedicalSource() == CodexBase.SOURCE_JINGDONG){
                reqNew.setDeliveryFirm("京东大药房");
            } else if (prescription.getMedicalSource() == CodexBase.SOURCE_HFQC){
                reqNew.setDeliveryFirm("汇方千草药房");
            } else if (prescription.getMedicalSource() == CodexBase.SOURCE_YUANLI){
                reqNew.setDeliveryFirm("原力药房");
            }else if (prescription.getMedicalSource() == CodexBase.SOURCE_QICHENGXING){
                reqNew.setDeliveryFirm("启程星药房");
            }else if (prescription.getMedicalSource() == CodexBase.SOURCE_DINGDANG){
                reqNew.setDeliveryFirm("叮当药房");
            }
            reqNew.setIsPay("1");
        } else {
            reqNew.setIsPay("0");
        }
        reqNew.setTotalFee(prescription.getTotalPrice().doubleValue());
        reqNew.setUploadTime(new Date());
        reqsNew.add(reqNew);


		HisResponseTO back = service.uploadRecipeVerificationIndicators(reqs);

        try {
            String response = regulatoryClient.sendRequest(
                    "his.provinceDataUploadService",  // 服务ID
                    "uploadRecipeVerificationIndicators",               // 方法名
                    reqNew                    // 请求体
            );
            log.info("新平台上传：{}", response);
            commonService.reqInterfaceNew("his.provinceDataUploadService", "uploadRecipeVerificationIndicators-new",params.toJSONString(), response);
        } catch (Exception e) {
            log.info("上传错误");
        }
		return commonService.reqInterface("his.provinceDataUploadService", "uploadRecipeVerificationIndicators", params, back);
    }
}
