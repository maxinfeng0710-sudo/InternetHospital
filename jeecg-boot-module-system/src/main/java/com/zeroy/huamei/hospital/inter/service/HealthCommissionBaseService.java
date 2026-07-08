package com.zeroy.huamei.hospital.inter.service;

import cn.hutool.core.util.IdcardUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.ngari.common.mode.HisResponseTO;
import com.ngari.platform.sync.mode.*;
import com.zeroy.huamei.hospital.appAgreement.entity.ZeroyAppAgreement;
import com.zeroy.huamei.hospital.codex.entity.*;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseService;
import com.zeroy.huamei.hospital.common.HospitalConfig;
import com.zeroy.huamei.hospital.inter.req.DoctorIndicators;
import com.zeroy.huamei.hospital.inter.req.DrugCategory;
import com.zeroy.huamei.hospital.inter.util.RegulatoryPlatformClient;
import com.zeroy.huamei.hospital.pharmacy.entity.Pharmacy;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacySub;
import com.zeroy.huamei.hospital.zeroyAdverseEvent.entity.ZeroyAdverseEvent;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.ZeroyDoctor;
import com.zeroy.huamei.hospital.zeroyHospital.entity.ZeroyHospital;
import com.zeroy.huamei.hospital.zeroyHospital.service.IZeroyHospitalService;
import com.zeroy.huamei.hospital.zeroyOrganization.entity.ZeroyOrganization;
import com.zeroy.huamei.hospital.zeroyOrganization.service.IZeroyOrganizationService;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ngari.openapi.updateInterface.ProvinceIndicatorsDateUpdateServiceImpl;
import org.jeecg.common.util.SpringContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @Description: 卫健委接口 - 基础监管数据
 * @Author: zeroy-cloud
 * @Date: 2022-07-04
 * @Version: V1.0
 */
@Service
@DS("hmService")
@Slf4j
@RequiredArgsConstructor
public class HealthCommissionBaseService {

    public static final String ENABLED = "1";
    public static final String DISABLED = "2";

    public static final String ORGANID= "91640100MA7LT3F86J";

    private final HealthCommissionCommonService commonService;
    private final IZeroyOrganizationService zeroyOrganizationService;
    private final IZeroyHospitalService zeroyHospitalService;
    private final HealthCommissionRecordService healthCommissionRecordService;
    @Autowired
    private RegulatoryPlatformClient regulatoryClient;
    private final ICodexBaseService codexBaseService;

    /**
     * 2.2.1.2.	机构信息推送接口<br/>
     * 机构数据首次上传后，后续存在机构信息修改操作，需要及时上传。
     */
    public boolean uploadUnitIndicators(ZeroyHospital zeroyHospital) {
        String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
        if (activeProfiles.equals("dev") ) {
            return true;
        }

        ProvinceIndicatorsDateUpdateServiceImpl service = new ProvinceIndicatorsDateUpdateServiceImpl();
        //通用参数
        UnitIndicatorsReq req = new UnitIndicatorsReq();
        req.setUnitID(commonService.getHcUnitID());
        req.setOrganID(commonService.getHcOrganID());
        req.setOrganName(commonService.getHcOrganName());
        //接口参数
        req.setInternetPermit("1");
        req.setRegisterNumber(zeroyHospital.getRegisterNumber());
        req.setLevelId(zeroyHospital.getLevel().toString());
        req.setLegalRepresentative(zeroyHospital.getLegalPerson());
        req.setChargeRepresentative(zeroyHospital.getChargePerson());
        req.setAddress(zeroyHospital.getAddress());
        req.setAreaCode(zeroyHospital.getArea());
        req.setAreaName(zeroyHospital.getAreaName());
        req.setGrade(zeroyHospital.getGrade().toString());
        req.setUpdateTime(new Date());
        req.setBeginDate(zeroyHospital.getApproveBeginDate());
        req.setEndDate(zeroyHospital.getApproveEndDate());
        req.setCategoryId(zeroyHospital.getCategory());
        req.setPassDate(zeroyHospital.getApproveDate());

        HisResponseTO back = service.uploadUnitIndicators(req);
        try {
            req.setOrganID(ORGANID);
            String response = regulatoryClient.sendRequest(
                    "his.provinceDataUploadService",  // 服务ID
                    "uploadUnitIndicators",               // 方法名
                    req                       // 请求体
            );
            log.info("新平台上传：{}", response);
            commonService.reqInterfaceNew("his.provinceDataUploadService", "uploadUnitIndicators-new", JSON.toJSONString(req), response);
        } catch (Exception e) {
            log.info("上传错误");
        }

        return commonService.reqInterface("his.provinceDataUploadService", "uploadUnitIndicators", JSON.toJSONString(req), back);
    }


    /**
     * 2.2.2.2.	诊疗科室信息推送接口
     * 诊疗科室数据首次上传后，后续存在科室信息增加、修改操作后，需要及时上传。
     *
     * @param organization
     * @return
     */
    public boolean uploadDeptIndicators(ZeroyOrganization organization) {
        String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
        if (activeProfiles.equals("dev") ) {
            return true;
        }

        ProvinceIndicatorsDateUpdateServiceImpl service = new ProvinceIndicatorsDateUpdateServiceImpl();
        List<DeptIndicatorsReq> reqs = new ArrayList<>();
        //通用参数
        DeptIndicatorsReq req = new DeptIndicatorsReq();
        req.setUnitID(commonService.getHcUnitID());
        req.setOrganID(commonService.getHcOrganID());
        req.setOrganName(commonService.getHcOrganName());
        //接口参数
        req.setDeptType("1");
        req.setSubjectCode(organization.getOrganizationCode());

        List<DeptIndicatorsReq> reqsNew = new ArrayList<>();
        //通用参数
        DeptIndicatorsReq reqNew = new DeptIndicatorsReq();
        reqNew.setUnitID(commonService.getHcUnitID());
        reqNew.setOrganID(ORGANID);
        reqNew.setOrganName(commonService.getHcOrganName());
        //接口参数
        reqNew.setDeptType("1");
        reqNew.setSubjectCode(organization.getOrganizationCode());

        JSONObject params = HospitalConfig.getHealthCommissionCommonParams();
        params.put("deptType", "1");
        params.put("subjectCode", organization.getOrganizationCode());
        String codeName = HospitalConfig.medicalDepartmentCode.getString(organization.getOrganizationCode());
        if (StringUtils.isBlank(codeName)) {
            log.error("卫健委接口异常 -  医疗科目代码错误：" + organization.getOrganizationCode());
            return false;
        }

        params.put("subjectname", codeName);
        params.put("deptID", organization.getId());
        params.put("deptName", organization.getOrganizationName());
        params.put("updateTime", new Date());
        params.put("principalDoctorCertID", organization.getPrincipalDoctorCertId());//正高级医师身份证号码
        params.put("principalDoctorName", organization.getPrincipalDoctorName());//正高级医师姓名
        params.put("deputyDoctorCertID", organization.getDeputyDoctorCertId());//副高级医师身份证号码
        params.put("deputyDoctorName", organization.getDeputyDoctorName());//副高级医师姓名

        req.setSubjectName(codeName);
        req.setDeptID(organization.getId().toString());
        req.setDeptName(organization.getOrganizationName());
        req.setUpdateTime(new Date());
        req.setPrincipalDoctorCertID(organization.getPrincipalDoctorCertId());
        req.setPrincipalDoctorName(organization.getPrincipalDoctorName());
        req.setDeputyDoctorCertID(organization.getDeputyDoctorCertId());
        req.setDeputyDoctorName(organization.getDeputyDoctorName());
        reqs.add(req);

        reqNew.setSubjectName(codeName);
        String orgId = organization.getId().toString();
        String shortOrgId = orgId.length() >= 8 ? orgId.substring(0, 8) : orgId;
        reqNew.setDeptID(shortOrgId);
        reqNew.setDeptName(organization.getOrganizationName());
        reqNew.setUpdateTime(new Date());
        reqNew.setPrincipalDoctorCertID(organization.getPrincipalDoctorCertId());
        reqNew.setPrincipalDoctorName(organization.getPrincipalDoctorName());
        reqNew.setDeputyDoctorCertID(organization.getDeputyDoctorCertId());
        reqNew.setDeputyDoctorName(organization.getDeputyDoctorName());
        reqsNew.add(reqNew);


        HisResponseTO back = service.uploadDeptIndicators(reqs);

        try {
            String response = regulatoryClient.sendRequest(
                    "his.provinceDataUploadService",  // 服务ID
                    "uploadDeptIndicators",               // 方法名
                    reqsNew                // 请求体
            );
            log.info("新平台上传诊疗科室信息：{}", response);
            commonService.reqInterfaceNew("his.provinceDataUploadService", "uploadDeptIndicators-new", JSON.toJSONString(req), response);
        } catch (Exception e) {
            log.info("上传错误");
        }

        return commonService.reqInterface("his.provinceDataUploadService", "uploadDeptIndicators", params, back);
    }

    /**
     * 2.2.3.2.	医疗人员信息推送接口<br>
     * 机构数据首次上传后，后续存在医疗人员信息增加、修改操作后，需要及时上传。
     */
    public boolean uploadDoctorIndicators(ZeroyDoctor doctor, ZeroyUserinfo user) {
        String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
        if (activeProfiles.equals("dev") ) {
            return true;
        }

        ProvinceIndicatorsDateUpdateServiceImpl service = new ProvinceIndicatorsDateUpdateServiceImpl();
        List<DoctorIndicatorsReq> reqs = new ArrayList<>();
        //通用参数
        DoctorIndicatorsReq req = new DoctorIndicatorsReq();
        req.setUnitID(commonService.getHcUnitID());
        req.setOrganID(commonService.getHcOrganID());
        req.setOrganName(commonService.getHcOrganName());
        //接口参数
        List<DoctorIndicators> reqsNew = new ArrayList<>();
        DoctorIndicators reqNew = new DoctorIndicators();
        reqNew.setUnitID(commonService.getHcUnitID());
        reqNew.setOrganID(ORGANID);
        reqNew.setOrganName(commonService.getHcOrganName());


        ZeroyOrganization organization = zeroyOrganizationService.getOne(
                new LambdaQueryWrapper<ZeroyOrganization>()
                        .eq(ZeroyOrganization::getId, user.getOrganizationId())
        );
        if (null == organization) {
            log.error("卫健委接口异常 -  该医师的所属科室信息不存在：" + doctor.getId());
            return false;
        }
        ZeroyHospital hospital = zeroyHospitalService.getById(organization.getInstitutionId());

        JSONObject params = HospitalConfig.getHealthCommissionCommonParams();
        params.put("doctorID", doctor.getId());
        params.put("doctorName", doctor.getName());
        params.put("doctorCertID", user.getIdCardDesEncrypt());
        params.put("sex", IdcardUtil.getGenderByIdCard(user.getIdCardDesEncrypt()) == 1 ? "1" : "2");
        params.put("birthday", user.birthdayStr());
        params.put("subjectCode", organization.getOrganizationCode());

        req.setDoctorID(doctor.getId().toString());
        req.setDoctorName(doctor.getName());
        req.setDoctorCertID(user.getIdCardDesEncrypt());
        req.setSex(IdcardUtil.getGenderByIdCard(user.getIdCardDesEncrypt()) == 1 ? "1" : "2");
        req.setBirthday(IdcardUtil.getBirthDate(user.getIdCardDesEncrypt()));
        req.setSubjectCode(organization.getOrganizationCode());

        reqNew.setDoctorID(doctor.getId().toString());
        reqNew.setDoctorName(doctor.getName());
        reqNew.setDoctorCertID(user.getIdCardDesEncrypt());
        reqNew.setSex(IdcardUtil.getGenderByIdCard(user.getIdCardDesEncrypt()) == 1 ? "1" : "2");
        reqNew.setBirthday(IdcardUtil.getBirthDate(user.getIdCardDesEncrypt()));
        reqNew.setSubjectCode(organization.getOrganizationCode());

        String codeName = HospitalConfig.medicalDepartmentCode.getString(organization.getOrganizationCode());
        if (StringUtils.isBlank(codeName)) {
            log.error("卫健委接口异常 -  医疗科目代码错误：" + organization.getOrganizationCode());
            return false;
        }

        String titleCode = HospitalConfig.doctorTitleCode.getString(doctor.getProfessionalTitle());
        if (StringUtils.isBlank(titleCode)) {
            log.error("卫健委接口异常 -  医生职称代码错误：" + organization.getOrganizationCode());
            return false;
        }

        params.put("subjectname", codeName);
        params.put("deptID", organization.getId());
        params.put("deptName", organization.getOrganizationName());
        // 华美：1-西医医师；2-中医医师；3-药师
        // 监管：1-医生；2-护士；3-药师
        params.put("doctorWorkType", user.getUserType() == 2 ? 1 : user.getUserType()); //执业类别 1 医生 2 护士 3  药师
        params.put("doctorCertCode", doctor.getCertNumber()); //资格证书编码 人员为医生、药师时需要
        if (1 == user.getUserType() || 2 == user.getUserType()) {
            params.put("doctorWorkCode", doctor.getWorkNumber()); //执业证书编码 人员为医生、护士时需要
            req.setDoctorWorkCode(doctor.getWorkNumber());
        }
        if (1 == user.getUserType() || 2 == user.getUserType()) {
            params.put("doctorWorkCode", doctor.getWorkNumber()); //执业证书编码 人员为医生、护士时需要
            reqNew.setDoctorWorkCode(doctor.getWorkNumber());
        }
        params.put("firstWorkUnitId", hospital.getId()); //第一执业机构ID
        params.put("firstUnitName", hospital.getName()); //第一执业机构名称
        params.put("secondWorkUnitId", hospital.getId()); //第二执业机构ID
        params.put("secondWordName", hospital.getName()); //第二执业机构名称
        params.put("doctorUnitName", organization.getOrganizationName()); //医生所在机构名称
        params.put("doctorWorkDate", doctor.getOperatingTime()); //发证日期 执业证书发证日期（药师、护士为资格证书）
        params.put("mobile", user.getTelephoneDesEncrypt());//移动电话
        params.put("doctorTileID", titleCode);//人员职称ID
        params.put("doctorTile", doctor.getProfessionalTitle());//人员职称
        params.put("policyNo", doctor.getPolicyNo());//互联网医疗人员医疗责任险凭证 保单号
        params.put("policyStartDate", doctor.getPolicyStartDate());//医疗责任险生效日期
        params.put("policyEndDate", doctor.getPolicyEndDate());//医疗责任险到期日期
        params.put("updateTime", new Date());

        req.setSubjectName(codeName);
        req.setDeptID(organization.getId().toString());
        req.setDeptName(organization.getOrganizationName());
        req.setDoctorWorkType(user.getUserType() == 2 ? "1" : "3");
        req.setDoctorCertCode(doctor.getCertNumber());
        req.setFirstWorkUnitId(commonService.getHcUnitID());
        req.setFirstUnitName(hospital.getName());
        req.setSecondWorkUnitId(commonService.getHcUnitID());
        req.setSecondWordName(hospital.getName());
        req.setDoctorUnitName(hospital.getName());
        req.setDoctorWorkDate(doctor.getOperatingTime());
        req.setMobile(user.getTelephoneDesEncrypt());
        req.setDoctorTileID(titleCode);
        req.setDoctorTile(doctor.getProfessionalTitle());
        req.setPolicyNo(doctor.getPolicyNo());
        req.setPolicyStartDate(doctor.getPolicyStartDate());
        req.setPolicyEndDate(doctor.getPolicyEndDate());
        req.setFirstAreaName(hospital.getAddress());
        req.setUpdateTime(new Date());
        reqs.add(req);

        reqNew.setSubjectName(codeName);
        String orgId = organization.getId().toString();
        String shortOrgId = orgId.length() >= 8 ? orgId.substring(0, 8) : orgId;
        reqNew.setDeptID(shortOrgId);
        reqNew.setDeptName(organization.getOrganizationName());
        reqNew.setDoctorWorkType(user.getUserType() == 2 ? "1" : user.getUserType().toString());
        reqNew.setDoctorCertCode(doctor.getCertNumber());
        reqNew.setFirstWorkUnitId(commonService.getHcUnitID());
        reqNew.setFirstUnitName(hospital.getName());
        reqNew.setSecondWorkUnitId(commonService.getHcUnitID());
        reqNew.setSecondWordName(hospital.getName());
        reqNew.setDoctorUnitName(hospital.getName());
        reqNew.setDoctorWorkDate(doctor.getOperatingTime());
        reqNew.setMobile(user.getTelephoneDesEncrypt());
        reqNew.setDoctorTileID(titleCode);
        reqNew.setDoctorTile(doctor.getProfessionalTitle());
        reqNew.setPolicyNo(doctor.getPolicyNo());
        reqNew.setPolicyStartDate(doctor.getPolicyStartDate());
        reqNew.setPolicyEndDate(doctor.getPolicyEndDate());
        reqNew.setFirstAreaName(hospital.getAddress());
        reqNew.setUpdateTime(new Date());
        reqNew.setCardType("1");
        reqsNew.add(reqNew);
        HisResponseTO back = service.uploadDoctorIndicators(reqs);

        try {
            String response = regulatoryClient.sendRequest(
                    "his.provinceDataUploadService",  // 服务ID
                    "uploadDoctorIndicators",               // 方法名
                    reqsNew                // 请求体
            );
            log.info("新平台上传：{}", response);
            commonService.reqInterfaceNew("his.provinceDataUploadService", "uploadDoctorIndicators-new", JSON.toJSONString(req), response);
        } catch (Exception e) {
            log.info("上传错误");
        }

        return commonService.reqInterface("his.provinceDataUploadService", "uploadDoctorIndicators", params, back);
    }

    /**
     * 2.2.4.2.	互联网医院用户协议推送接口<br>
     * 各互联网医院，患者端、医生端协议备案上传，上传的文件必须是PDF文件。医院协议修订后重新发布需及时上传。
     * 通过sdk的FileAuth进行文件上传得到fileId，再调用此接口进行数据上传,上传成功后可在协议监管菜单查看。
     * 文件上传FileAuth的AccessKey用 openapi的appid Secret 用 openapi的appSecret。
     *
     * @return
     */
    public boolean pushUserAgreement(ZeroyAppAgreement zeroyAppAgreement) {
        String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
        if (activeProfiles.equals("dev") ) {
            return true;
        }

        if (StringUtils.isBlank(zeroyAppAgreement.getFilePath())) {
            return false;
        }

        String fileId = commonService.uploadFile(zeroyAppAgreement.getFilePath());
        if (StringUtils.isBlank(fileId)) {
            return false;
        }
        JSONObject params = HospitalConfig.getHealthCommissionCommonParams();
        params.put("protocolType", zeroyAppAgreement.getAppType() + "");
        params.put("fileId", fileId);
        params.put("action", "协议编辑");
        params.put("status", "1");
        params.put("releaseDate ", new Date());
        params.put("updateTime", new Date());

        ProvinceIndicatorsDateUpdateServiceImpl service = new ProvinceIndicatorsDateUpdateServiceImpl();
        //通用参数
        OrganProtocolReq req = new OrganProtocolReq();
        req.setUnitID(commonService.getHcUnitID());
        req.setOrganID(commonService.getHcOrganID());
        req.setOrganName(commonService.getHcOrganName());
        //接口参数
        req.setProtocolType(zeroyAppAgreement.getAppType() + "");
        req.setFileId(fileId);
        req.setAction("协议编辑");
        req.setStatus("1");
        req.setReleaseDate(new Date());
        req.setUpdateTime(new Date());
        HisResponseTO back = service.pushUserAgreement(req);


        try {
            req.setOrganID(ORGANID);
            String fileIdNew = regulatoryClient.uploadFile(zeroyAppAgreement.getFilePath());
            req.setFileId(fileIdNew);
            String response = regulatoryClient.sendRequest(
                    "his.provinceDataUploadService",  // 服务ID
                    "pushUserAgreement",               // 方法名
                    req                // 请求体
            );
            log.info("新平台上传：{}", response);
            commonService.reqInterfaceNew("his.provinceDataUploadService", "pushUserAgreement-new", JSON.toJSONString(req), response);
        } catch (Exception e) {
            log.info("上传错误");
        }

        return commonService.reqInterface("his.provinceDataUploadService", "pushUserAgreement", params, back);
    }

    /**
     * @Author: qyw
     * @Date: 2026-03-16
     * 2.2.5.2.	互联网医院药品目录推送接口<br/>
     * 各互联网医院，根据省监管平台提供的药品目录，在省监管平台允许线上开单的药品目录范围内，确定本院的在线处方药品目录，并与省平台目录进行对照上传。如果医院有新的目录增加，需要及时补充上传。
     */
    public boolean uploadDrugCatalogueYaoFangWang(List<CodexYaoFangWang> list) {
        String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
        if (activeProfiles.equals("dev") ) {
            return true;
        }

        List<DrugCategoryReq> reqs = new ArrayList<>();
        List<DrugCategory> drugCategories = new ArrayList<>();

        JSONArray params = new JSONArray();
        for (CodexYaoFangWang codexYaoFangWang : list) {
            JSONObject param = HospitalConfig.getHealthCommissionCommonParams();
            //监管平台药品分类Code
            param.put("drugClass", codexYaoFangWang.getCustomNo());
            //监管平台药品ID
            param.put("platDrugcode", codexYaoFangWang.getId());
            //监管平台药品通用名
            param.put("platDrugName", codexYaoFangWang.getGeneralName());
            //医院药品ID
            param.put("hospDrcode", codexYaoFangWang.getId());
            //医院药品通用名
            param.put("hospDrugName ", codexYaoFangWang.getGeneralName());
            //医院药品包装规格
            param.put("hospDrugPacking ", codexYaoFangWang.getSpec());
            //医院药品产地名称
            param.put("hospDrugManuf ", codexYaoFangWang.getProductArea());
            //医院药品有效标志 1有效 2取消
            param.put("useFlag ", codexYaoFangWang.getIsEnabled()?ENABLED:DISABLED);
            param.put("updateTime", new Date());
            params.add(param);
            //通用参数
            DrugCategoryReq req = new DrugCategoryReq();
            req.setUnitID(commonService.getHcUnitID());
            req.setOrganID(commonService.getHcOrganID());
            req.setOrganName(commonService.getHcOrganName());
            //接口参数
            req.setDrugClass(codexYaoFangWang.getCustomNo());
            req.setPlatDrugCode(codexYaoFangWang.getId().toString());
            req.setPlatDrugName(codexYaoFangWang.getGeneralName());
            req.setHospDrugCode(codexYaoFangWang.getId().toString());
            req.setHospDrugName(codexYaoFangWang.getGeneralName());
            req.setHospDrugPacking(codexYaoFangWang.getSpec());
            req.setHospDrugManuf(codexYaoFangWang.getProductArea());
            req.setUseFlag(codexYaoFangWang.getIsEnabled()?ENABLED:DISABLED);
            req.setUpdateTime(new Date());
            reqs.add(req);
            DrugCategory drugCategory = new DrugCategory();
            drugCategory.setUnitID(commonService.getHcUnitID());
            drugCategory.setOrganID(ORGANID);
            drugCategory.setOrganName(commonService.getHcOrganName());
            //接口参数
            drugCategory.setDrugClass("1801");
            drugCategory.setPlatDrugCode(codexYaoFangWang.getId().toString());
            drugCategory.setPlatDrugName(codexYaoFangWang.getGeneralName());
            drugCategory.setHospDrugCode(codexYaoFangWang.getId().toString());
            drugCategory.setHospDrugName(codexYaoFangWang.getGeneralName());
            drugCategory.setHospDrugPacking(codexYaoFangWang.getSpec());
            drugCategory.setHospDrugManuf(codexYaoFangWang.getProductArea());
            drugCategory.setUseFlag(codexYaoFangWang.getIsEnabled()?ENABLED:DISABLED);
            CodexBase codexBase = codexBaseService.getById(codexYaoFangWang.getBaseId());
            if(StringUtils.isBlank(codexBase.getApprovalNumber())){
                continue;
            }
            drugCategory.setApprovalNumber(codexBase.getApprovalNumber());
            drugCategory.setUploadTime(new Date());
            drugCategories.add(drugCategory);
        }

        ProvinceIndicatorsDateUpdateServiceImpl service = new ProvinceIndicatorsDateUpdateServiceImpl();
        HisResponseTO back = service.uploadDrugCatalogue(reqs);
        try {
            String response = regulatoryClient.sendRequest(
                    "his.provinceDataUploadService",  // 服务ID
                    "uploadDrugCatalogue",               // 方法名
                    drugCategories                 // 请求体
            );
            log.info("新平台上传：{}", response);
            commonService.reqInterfaceNew("his.provinceDataUploadService", "uploadDrugCatalogue-new",params.toJSONString(), response);
        } catch (Exception e) {
            log.info("上传错误");
        }
        return commonService.reqInterface("his.provinceDataUploadService", "uploadDrugCatalogue", params.toJSONString(), back);
    }

    /**
     * @Author: lty
     * @Date: 2023-03-31
     * 2.2.5.2.	互联网医院药品目录推送接口<br/>
     * 各互联网医院，根据省监管平台提供的药品目录，在省监管平台允许线上开单的药品目录范围内，确定本院的在线处方药品目录，并与省平台目录进行对照上传。如果医院有新的目录增加，需要及时补充上传。
     */
    public boolean uploadDrugCatalogueQianbs(List<CodexQianbs> list) {
        String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
        if (activeProfiles.equals("dev") ) {
            return true;
        }

        List<DrugCategoryReq> reqs = new ArrayList<>();
        List<DrugCategory> drugCategories = new ArrayList<>();

        JSONArray params = new JSONArray();
        for (CodexQianbs codexQianbs : list) {
            JSONObject param = HospitalConfig.getHealthCommissionCommonParams();
            //监管平台药品分类Code
            param.put("drugClass", codexQianbs.getCustomNo());
            //监管平台药品ID
            param.put("platDrugcode", codexQianbs.getId());
            //监管平台药品通用名
            param.put("platDrugName", codexQianbs.getGeneralName());
            //医院药品ID
            param.put("hospDrcode", codexQianbs.getId());
            //医院药品通用名
            param.put("hospDrugName ", codexQianbs.getGeneralName());
            //医院药品包装规格
            param.put("hospDrugPacking ", codexQianbs.getSpec());
            //医院药品产地名称
            param.put("hospDrugManuf ", codexQianbs.getProductArea());
            //医院药品有效标志 1有效 2取消
            param.put("useFlag ", codexQianbs.getIsEnabled()?ENABLED:DISABLED);
            param.put("updateTime", new Date());
            params.add(param);
            //通用参数
            DrugCategoryReq req = new DrugCategoryReq();
            req.setUnitID(commonService.getHcUnitID());
            req.setOrganID(commonService.getHcOrganID());
            req.setOrganName(commonService.getHcOrganName());
            //接口参数
            req.setDrugClass(codexQianbs.getCustomNo());
            req.setPlatDrugCode(codexQianbs.getId().toString());
            req.setPlatDrugName(codexQianbs.getGeneralName());
            req.setHospDrugCode(codexQianbs.getId().toString());
            req.setHospDrugName(codexQianbs.getGeneralName());
            req.setHospDrugPacking(codexQianbs.getSpec());
            req.setHospDrugManuf(codexQianbs.getProductArea());
            req.setUseFlag(codexQianbs.getIsEnabled()?ENABLED:DISABLED);
            req.setUpdateTime(new Date());
            reqs.add(req);
            DrugCategory drugCategory = new DrugCategory();
            drugCategory.setUnitID(commonService.getHcUnitID());
            drugCategory.setOrganID(ORGANID);
            drugCategory.setOrganName(commonService.getHcOrganName());
            //接口参数
            drugCategory.setDrugClass("1801");
            drugCategory.setPlatDrugCode(codexQianbs.getId().toString());
            drugCategory.setPlatDrugName(codexQianbs.getGeneralName());
            drugCategory.setHospDrugCode(codexQianbs.getId().toString());
            drugCategory.setHospDrugName(codexQianbs.getGeneralName());
            drugCategory.setHospDrugPacking(codexQianbs.getSpec());
            drugCategory.setHospDrugManuf(codexQianbs.getProductArea());
            drugCategory.setUseFlag(codexQianbs.getIsEnabled()?ENABLED:DISABLED);
            CodexBase codexBase = codexBaseService.getById(codexQianbs.getBaseId());
            if(StringUtils.isBlank(codexBase.getApprovalNumber())){
                continue;
            }
            drugCategory.setApprovalNumber(codexBase.getApprovalNumber());
            drugCategory.setUploadTime(new Date());
            drugCategories.add(drugCategory);
        }

        ProvinceIndicatorsDateUpdateServiceImpl service = new ProvinceIndicatorsDateUpdateServiceImpl();
        HisResponseTO back = service.uploadDrugCatalogue(reqs);
        try {
            String response = regulatoryClient.sendRequest(
                    "his.provinceDataUploadService",  // 服务ID
                    "uploadDrugCatalogue",               // 方法名
                    drugCategories                 // 请求体
            );
            log.info("新平台上传：{}", response);
            commonService.reqInterfaceNew("his.provinceDataUploadService", "uploadDrugCatalogue-new",params.toJSONString(), response);
        } catch (Exception e) {
            log.info("上传错误");
        }
        return commonService.reqInterface("his.provinceDataUploadService", "uploadDrugCatalogue", params.toJSONString(), back);
    }

    /**
     * @Author: qyw
     * @Date: 2024-03-21
     * 2.2.5.2.	互联网医院药品目录推送接口<br/>
     * 各互联网医院，根据省监管平台提供的药品目录，在省监管平台允许线上开单的药品目录范围内，确定本院的在线处方药品目录，并与省平台目录进行对照上传。如果医院有新的目录增加，需要及时补充上传。
     */
    public boolean uploadDrugCatalogueYf(List<CodexYf> list) {
        String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
        if (activeProfiles.equals("dev") ) {
            return true;
        }
        List<DrugCategoryReq> reqs = new ArrayList<>();
        List<DrugCategory> drugCategories = new ArrayList<>();
        JSONArray params = new JSONArray();
        for (CodexYf codexYf : list) {
            JSONObject param = HospitalConfig.getHealthCommissionCommonParams();
            //监管平台药品分类Code
            param.put("drugClass", codexYf.getCustomNo());
            //监管平台药品ID
            param.put("platDrugcode", codexYf.getId());
            //监管平台药品通用名
            param.put("platDrugName", codexYf.getGeneralName());
            //医院药品ID
            param.put("hospDrcode", codexYf.getId());
            //医院药品通用名
            param.put("hospDrugName ", codexYf.getGeneralName());
            //医院药品包装规格
            param.put("hospDrugPacking ", codexYf.getSpec());
            //医院药品产地名称
            param.put("hospDrugManuf ", codexYf.getProductArea());
            //医院药品有效标志 1有效 2取消
            param.put("useFlag ", codexYf.getIsEnabled()?ENABLED:DISABLED);
            param.put("updateTime", new Date());
            params.add(param);
            //通用参数
            DrugCategoryReq req = new DrugCategoryReq();
            req.setUnitID(commonService.getHcUnitID());
            req.setOrganID(commonService.getHcOrganID());
            req.setOrganName(commonService.getHcOrganName());
            //接口参数
            req.setDrugClass(codexYf.getCustomNo());
            req.setPlatDrugCode(codexYf.getId().toString());
            req.setPlatDrugName(codexYf.getGeneralName());
            req.setHospDrugCode(codexYf.getId().toString());
            req.setHospDrugName(codexYf.getGeneralName());
            req.setHospDrugPacking(codexYf.getSpec());
            req.setHospDrugManuf(codexYf.getProductArea());
            req.setUseFlag(codexYf.getIsEnabled()?ENABLED:DISABLED);
            req.setUpdateTime(new Date());
            reqs.add(req);

            DrugCategory drugCategory = new DrugCategory();
            drugCategory.setUnitID(commonService.getHcUnitID());
            drugCategory.setOrganID(ORGANID);
            drugCategory.setOrganName(commonService.getHcOrganName());
            //接口参数
            drugCategory.setDrugClass("1801");
            drugCategory.setPlatDrugCode(codexYf.getId().toString());
            drugCategory.setPlatDrugName(codexYf.getGeneralName());
            drugCategory.setHospDrugCode(codexYf.getId().toString());
            drugCategory.setHospDrugName(codexYf.getGeneralName());
            drugCategory.setHospDrugPacking(codexYf.getSpec());
            drugCategory.setHospDrugManuf(codexYf.getProductArea());
            drugCategory.setUseFlag(codexYf.getIsEnabled()?ENABLED:DISABLED);
            CodexBase codexBase = codexBaseService.getById(codexYf.getBaseId());
            if(StringUtils.isBlank(codexBase.getApprovalNumber())){
                continue;
            }
            drugCategory.setApprovalNumber(codexBase.getApprovalNumber());
            drugCategory.setUploadTime(new Date());
            drugCategories.add(drugCategory);
        }
        ProvinceIndicatorsDateUpdateServiceImpl service = new ProvinceIndicatorsDateUpdateServiceImpl();
        HisResponseTO back = service.uploadDrugCatalogue(reqs);

        try {
            String response = regulatoryClient.sendRequest(
                    "his.provinceDataUploadService",  // 服务ID
                    "uploadDrugCatalogue",               // 方法名
                    drugCategories          // 请求体
            );
            log.info("新平台上传：{}", response);
            commonService.reqInterfaceNew("his.provinceDataUploadService", "uploadDrugCatalogue-new",params.toJSONString(), response);
        } catch (Exception e) {
            log.info("上传错误");
        }
        return commonService.reqInterface("his.provinceDataUploadService", "uploadDrugCatalogue", params.toJSONString(), back);
    }

    /**
     * @Author: qyw
     * @Date: 2024-03-21
     * 2.2.5.2.	互联网医院药品目录推送接口<br/>
     * 各互联网医院，根据省监管平台提供的药品目录，在省监管平台允许线上开单的药品目录范围内，确定本院的在线处方药品目录，并与省平台目录进行对照上传。如果医院有新的目录增加，需要及时补充上传。
     */
    public boolean uploadDrugCatalogueDingDang(List<CodexDingDang> list) {
        String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
        if (activeProfiles.equals("dev") ) {
            return true;
        }
        List<DrugCategoryReq> reqs = new ArrayList<>();
        List<DrugCategory> drugCategories = new ArrayList<>();
        JSONArray params = new JSONArray();
        for (CodexDingDang codexYf : list) {
            JSONObject param = HospitalConfig.getHealthCommissionCommonParams();
            //监管平台药品分类Code
            param.put("drugClass", codexYf.getCustomNo());
            //监管平台药品ID
            param.put("platDrugcode", codexYf.getId());
            //监管平台药品通用名
            param.put("platDrugName", codexYf.getGeneralName());
            //医院药品ID
            param.put("hospDrcode", codexYf.getId());
            //医院药品通用名
            param.put("hospDrugName ", codexYf.getGeneralName());
            //医院药品包装规格
            param.put("hospDrugPacking ", codexYf.getSpec());
            //医院药品产地名称
            param.put("hospDrugManuf ", codexYf.getProductArea());
            //医院药品有效标志 1有效 2取消
            param.put("useFlag ", codexYf.getIsEnabled()?ENABLED:DISABLED);
            param.put("updateTime", new Date());
            params.add(param);
            //通用参数
            DrugCategoryReq req = new DrugCategoryReq();
            req.setUnitID(commonService.getHcUnitID());
            req.setOrganID(commonService.getHcOrganID());
            req.setOrganName(commonService.getHcOrganName());
            //接口参数
            req.setDrugClass(codexYf.getCustomNo());
            req.setPlatDrugCode(codexYf.getId().toString());
            req.setPlatDrugName(codexYf.getGeneralName());
            req.setHospDrugCode(codexYf.getId().toString());
            req.setHospDrugName(codexYf.getGeneralName());
            req.setHospDrugPacking(codexYf.getSpec());
            req.setHospDrugManuf(codexYf.getProductArea());
            req.setUseFlag(codexYf.getIsEnabled()?ENABLED:DISABLED);
            req.setUpdateTime(new Date());
            reqs.add(req);

            DrugCategory drugCategory = new DrugCategory();
            drugCategory.setUnitID(commonService.getHcUnitID());
            drugCategory.setOrganID(ORGANID);
            drugCategory.setOrganName(commonService.getHcOrganName());
            //接口参数
            drugCategory.setDrugClass("1801");
            drugCategory.setPlatDrugCode(codexYf.getId().toString());
            drugCategory.setPlatDrugName(codexYf.getGeneralName());
            drugCategory.setHospDrugCode(codexYf.getId().toString());
            drugCategory.setHospDrugName(codexYf.getGeneralName());
            drugCategory.setHospDrugPacking(codexYf.getSpec());
            drugCategory.setHospDrugManuf(codexYf.getProductArea());
            drugCategory.setUseFlag(codexYf.getIsEnabled()?ENABLED:DISABLED);
            CodexBase codexBase = codexBaseService.getById(codexYf.getBaseId());
            if(StringUtils.isBlank(codexBase.getApprovalNumber())){
                continue;
            }
            drugCategory.setApprovalNumber(codexBase.getApprovalNumber());
            drugCategory.setUploadTime(new Date());
            drugCategories.add(drugCategory);
        }
        ProvinceIndicatorsDateUpdateServiceImpl service = new ProvinceIndicatorsDateUpdateServiceImpl();
        HisResponseTO back = service.uploadDrugCatalogue(reqs);

        try {
            String response = regulatoryClient.sendRequest(
                    "his.provinceDataUploadService",  // 服务ID
                    "uploadDrugCatalogue",               // 方法名
                    drugCategories          // 请求体
            );
            log.info("新平台上传：{}", response);
            commonService.reqInterfaceNew("his.provinceDataUploadService", "uploadDrugCatalogue-new",params.toJSONString(), response);
        } catch (Exception e) {
            log.info("上传错误");
        }
        return commonService.reqInterface("his.provinceDataUploadService", "uploadDrugCatalogue", params.toJSONString(), back);
    }

    /**
     * @Author: qyw
     * @Date: 2025-04-16
     * 2.2.5.2.	互联网医院药品目录推送接口<br/>
     * 各互联网医院，根据省监管平台提供的药品目录，在省监管平台允许线上开单的药品目录范围内，确定本院的在线处方药品目录，并与省平台目录进行对照上传。如果医院有新的目录增加，需要及时补充上传。
     */
    public boolean uploadDrugCatalogueJingDongWz(List<CodexJingDongWz> list) {
        String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
        if (activeProfiles.equals("dev") ) {
            return true;
        }
        List<DrugCategoryReq> reqs = new ArrayList<>();
        List<DrugCategory> drugCategories = new ArrayList<>();
        JSONArray params = new JSONArray();
        for (CodexJingDongWz codexJingDongWz : list) {
            JSONObject param = HospitalConfig.getHealthCommissionCommonParams();
            //监管平台药品分类Code
            param.put("drugClass", codexJingDongWz.getCustomNo());
            //监管平台药品ID
            param.put("platDrugcode", codexJingDongWz.getId());
            //监管平台药品通用名
            param.put("platDrugName", codexJingDongWz.getGeneralName());
            //医院药品ID
            param.put("hospDrcode", codexJingDongWz.getId());
            //医院药品通用名
            param.put("hospDrugName ", codexJingDongWz.getGeneralName());
            //医院药品包装规格
            param.put("hospDrugPacking ", codexJingDongWz.getSpec());
            //医院药品产地名称
            param.put("hospDrugManuf ", codexJingDongWz.getProductArea());
            //医院药品有效标志 1有效 2取消
            param.put("useFlag ", codexJingDongWz.getIsEnabled()?ENABLED:DISABLED);
            param.put("updateTime", new Date());
            params.add(param);
            //通用参数
            DrugCategoryReq req = new DrugCategoryReq();
            req.setUnitID(commonService.getHcUnitID());
            req.setOrganID(commonService.getHcOrganID());
            req.setOrganName(commonService.getHcOrganName());
            //接口参数
            req.setDrugClass(codexJingDongWz.getCustomNo());
            req.setPlatDrugCode(codexJingDongWz.getId().toString());
            req.setPlatDrugName(codexJingDongWz.getGeneralName());
            req.setHospDrugCode(codexJingDongWz.getId().toString());
            req.setHospDrugName(codexJingDongWz.getGeneralName());
            req.setHospDrugPacking(codexJingDongWz.getSpec());
            req.setHospDrugManuf(codexJingDongWz.getProductArea());
            req.setUseFlag(codexJingDongWz.getIsEnabled()?ENABLED:DISABLED);
            req.setUpdateTime(new Date());
            reqs.add(req);

            DrugCategory drugCategory = new DrugCategory();
            drugCategory.setUnitID(commonService.getHcUnitID());
            drugCategory.setOrganID(ORGANID);
            drugCategory.setOrganName(commonService.getHcOrganName());
            //接口参数
            drugCategory.setDrugClass("1801");
            drugCategory.setPlatDrugCode(codexJingDongWz.getId().toString());
            drugCategory.setPlatDrugName(codexJingDongWz.getGeneralName());
            drugCategory.setHospDrugCode(codexJingDongWz.getId().toString());
            drugCategory.setHospDrugName(codexJingDongWz.getGeneralName());
            drugCategory.setHospDrugPacking(codexJingDongWz.getSpec());
            drugCategory.setHospDrugManuf(codexJingDongWz.getProductArea());
            String productArea = codexJingDongWz.getProductArea();
            productArea = (productArea == null) ? "" :
                    (productArea.length() <= 10) ? productArea :
                            productArea.substring(0, 10);

            drugCategory.setHospDrugManuf(productArea);
            drugCategory.setUseFlag(codexJingDongWz.getIsEnabled()?ENABLED:DISABLED);
            CodexBase codexBase = codexBaseService.getById(codexJingDongWz.getBaseId());
            if(StringUtils.isBlank(codexBase.getApprovalNumber())){
                continue;
            }
            String approvalNumber = codexJingDongWz.getApprovalNumber();
            approvalNumber = (approvalNumber == null) ? "" :
                    (approvalNumber.length() <= 12) ? approvalNumber :
                            approvalNumber.substring(0, 12);


            String generalName = codexJingDongWz.getGeneralName();
            generalName = (generalName == null) ? "" :
                    (generalName.length() <= 12) ? generalName :
                            generalName.substring(0, 12);
            String spec = codexJingDongWz.getSpec();
            spec = (spec == null) ? "" :
                    (spec.length() <= 12) ? spec :
                            spec.substring(0, 12);
            drugCategory.setPlatDrugName(generalName);
            drugCategory.setHospDrugName(generalName);
            drugCategory.setHospDrugPacking(spec);

            drugCategory.setHospDrugManuf(productArea);
            drugCategory.setApprovalNumber(approvalNumber);
            drugCategory.setUploadTime(new Date());
            drugCategories.add(drugCategory);
        }
        ProvinceIndicatorsDateUpdateServiceImpl service = new ProvinceIndicatorsDateUpdateServiceImpl();
        HisResponseTO back = service.uploadDrugCatalogue(reqs);

        try {
            String response = regulatoryClient.sendRequest(
                    "his.provinceDataUploadService",  // 服务ID
                    "uploadDrugCatalogue",               // 方法名
                    drugCategories          // 请求体
            );
            log.info("新平台上传：{}", response);
            commonService.reqInterfaceNew("his.provinceDataUploadService", "uploadDrugCatalogue-new",params.toJSONString(), response);
        } catch (Exception e) {
            log.info("上传错误");
        }

        return commonService.reqInterface("his.provinceDataUploadService", "uploadDrugCatalogue", params.toJSONString(), back);
    }


    /**
     * @Author: lty
     * @Date: 2024-01-22
     * 2.2.5.2.	互联网医院药品目录推送接口<br/>
     * 各互联网医院，根据省监管平台提供的药品目录，在省监管平台允许线上开单的药品目录范围内，确定本院的在线处方药品目录，并与省平台目录进行对照上传。如果医院有新的目录增加，需要及时补充上传。
     */
    public boolean uploadDrugCatalogueWeibao(List<CodexWeibao> list) {
        String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
        if (activeProfiles.equals("dev") ) {
            return true;
        }

        List<DrugCategoryReq> reqs = new ArrayList<>();
        List<DrugCategory> drugCategories = new ArrayList<>();

        JSONArray params = new JSONArray();
        for (CodexWeibao codexWeibao : list) {
            JSONObject param = HospitalConfig.getHealthCommissionCommonParams();
            //监管平台药品分类Code
            param.put("drugClass", codexWeibao.getCustomNo());
            //监管平台药品ID
            param.put("platDrugcode", codexWeibao.getId());
            //监管平台药品通用名
            param.put("platDrugName", codexWeibao.getGeneralName());
            //医院药品ID
            param.put("hospDrcode", codexWeibao.getId());
            //医院药品通用名
            param.put("hospDrugName ", codexWeibao.getGeneralName());
            //医院药品包装规格
            param.put("hospDrugPacking ", codexWeibao.getSpec());
            //医院药品产地名称
            param.put("hospDrugManuf ", codexWeibao.getProductArea());
            //医院药品有效标志 1有效 2取消
            param.put("useFlag ", codexWeibao.getIsEnabled()?ENABLED:DISABLED);
            param.put("updateTime", new Date());
            params.add(param);
            //通用参数
            DrugCategoryReq req = new DrugCategoryReq();
            req.setUnitID(commonService.getHcUnitID());
            req.setOrganID(commonService.getHcOrganID());
            req.setOrganName(commonService.getHcOrganName());
            //接口参数
            req.setDrugClass(codexWeibao.getCustomNo());
            req.setPlatDrugCode(codexWeibao.getId().toString());
            req.setPlatDrugName(codexWeibao.getGeneralName());
            req.setHospDrugCode(codexWeibao.getId().toString());
            req.setHospDrugName(codexWeibao.getGeneralName());
            req.setHospDrugPacking(codexWeibao.getSpec());
            req.setHospDrugManuf(codexWeibao.getProductArea());
            req.setUseFlag(codexWeibao.getIsEnabled()?ENABLED:DISABLED);
            req.setUpdateTime(new Date());
            reqs.add(req);

            DrugCategory drugCategory = new DrugCategory();
            drugCategory.setUnitID(commonService.getHcUnitID());
            drugCategory.setOrganID(ORGANID);
            drugCategory.setOrganName(commonService.getHcOrganName());
            //接口参数
            drugCategory.setDrugClass("1801");
            drugCategory.setPlatDrugCode(codexWeibao.getId().toString());
            drugCategory.setPlatDrugName(codexWeibao.getGeneralName());
            drugCategory.setHospDrugCode(codexWeibao.getId().toString());
            drugCategory.setHospDrugName(codexWeibao.getGeneralName());
            drugCategory.setHospDrugPacking(codexWeibao.getSpec());
            drugCategory.setHospDrugManuf(codexWeibao.getProductArea());
            String productArea = codexWeibao.getProductArea();
            productArea = (productArea == null) ? "" :
                    (productArea.length() <= 10) ? productArea :
                            productArea.substring(0, 10);

            drugCategory.setHospDrugManuf(productArea);
            drugCategory.setUseFlag(codexWeibao.getIsEnabled()?ENABLED:DISABLED);
            CodexBase codexBase = codexBaseService.getById(codexWeibao.getBaseId());
            if(StringUtils.isBlank(codexBase.getApprovalNumber())){
                continue;
            }

            String approvalNumber = codexWeibao.getApprovalNumber();
            approvalNumber = (approvalNumber == null) ? "" :
                    (approvalNumber.length() <= 12) ? approvalNumber :
                            approvalNumber.substring(0, 12);


            String generalName = codexWeibao.getGeneralName();
            generalName = (generalName == null) ? "" :
                    (generalName.length() <= 12) ? generalName :
                            generalName.substring(0, 12);
            String spec = codexWeibao.getSpec();
            spec = (spec == null) ? "" :
                    (spec.length() <= 12) ? spec :
                            spec.substring(0, 12);
            drugCategory.setPlatDrugName(generalName);
            drugCategory.setHospDrugName(generalName);
            drugCategory.setHospDrugPacking(spec);

            drugCategory.setHospDrugManuf(productArea);
            drugCategory.setApprovalNumber(approvalNumber);
            drugCategory.setUploadTime(new Date());
            if(StringUtils.isBlank(codexWeibao.getGeneralName())
                    || StringUtils.isBlank(codexWeibao.getProductArea())
                    || StringUtils.isBlank(codexBase.getApprovalNumber())
                    || StringUtils.isBlank(codexBase.getSpec())){
                continue;
            }
            drugCategories.add(drugCategory);
        }

        ProvinceIndicatorsDateUpdateServiceImpl service = new ProvinceIndicatorsDateUpdateServiceImpl();
        HisResponseTO back = service.uploadDrugCatalogue(reqs);

        try {
            String response = regulatoryClient.sendRequest(
                    "his.provinceDataUploadService",  // 服务ID
                    "uploadDrugCatalogue",               // 方法名
                    drugCategories  // 请求体
            );
            log.info("新平台上传：{}", response);
            commonService.reqInterfaceNew("his.provinceDataUploadService", "uploadDrugCatalogue-new",params.toJSONString(), response);
        } catch (Exception e) {
            log.info("上传错误");
        }

        return commonService.reqInterface("his.provinceDataUploadService", "uploadDrugCatalogue", params.toJSONString(), back);
    }

    /**
     * 2.2.6.2.	互联网医院处方配送药企（店）推送接口<br/>
     * 各互联网医院，线上处方配送药企（店）信息进行推送上传。
     *
     * @return
     */
    public boolean uploadDistributionEnterprises(Pharmacy pharmacy) {
        String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
        if (activeProfiles.equals("dev") ) {
            return true;
        }

        JSONObject params = HospitalConfig.getHealthCommissionCommonParams();
        params.put("pharmEnterprisesCode", pharmacy.getId());
        params.put("pharmEnterprisesName", pharmacy.getName());
        params.put("isOwnLogistics", 0); // 是否为药企（店）自有物流  1 是 0 否
        params.put("logisticsName", "京东物流");//第三方物流名称
        params.put("validFlag", pharmacy.getIsEnabled() ? 1 : 0);

        params.put("updateTime", new Date());

        ProvinceIndicatorsDateUpdateServiceImpl service = new ProvinceIndicatorsDateUpdateServiceImpl();
        List<DistributionEnterprisesReq> reqs = new ArrayList<DistributionEnterprisesReq>();
        List<DistributionEnterprisesReq> reqsNew = new ArrayList<>();
        //通用参数
        DistributionEnterprisesReq req = new DistributionEnterprisesReq();
        req.setUnitID(commonService.getHcUnitID());
        req.setOrganID(commonService.getHcOrganID());
        req.setOrganName(commonService.getHcOrganName());
        //接口参数
        req.setPharmEnterprisesCode(pharmacy.getId().toString());
        req.setPharmEnterprisesName(pharmacy.getName());
        req.setIsOwnLogistics(0);
        req.setLogisticsName("京东物流");
        req.setValidFlag(pharmacy.getIsEnabled() ? "1" : "0");

        req.setUploadTime(new Date());
        reqs.add(req);

        HisResponseTO back = service.uploadDistributionEnterprises(reqs);


        try {
            req.setOrganID(ORGANID);
            reqsNew.add(req);
            String response = regulatoryClient.sendRequest(
                    "his.provinceDataUploadService",  // 服务ID
                    "uploadDistributionEnterprises",               // 方法名
                    reqsNew              // 请求体
            );
            log.info("新平台上传：{}", response);
            commonService.reqInterfaceNew("his.provinceDataUploadService", "uploadDistributionEnterprises-new",params.toJSONString(), response);
        } catch (Exception e) {
            log.info("上传错误");
        }

        return commonService.reqInterface("his.provinceDataUploadService", "uploadDistributionEnterprises", params, back);
    }

    /**
     * 2.2.6.2.	互联网医院处方配送药企（店）推送接口<br/>
     * 各互联网医院，线上处方配送药企（店）信息进行推送上传。
     *
     * @return
     */
    public boolean uploadDistributionEnterprises(PharmacySub pharmacy) {
        String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
        if (activeProfiles.equals("dev") ) {
            return true;
        }

        JSONObject params = HospitalConfig.getHealthCommissionCommonParams();
        params.put("pharmEnterprisesCode", pharmacy.getId());
        params.put("pharmEnterprisesName", pharmacy.getName());
        params.put("isOwnLogistics", 0); // 是否为药企（店）自有物流  1 是 0 否
        params.put("logisticsName", "京东物流");//第三方物流名称
        params.put("validFlag", pharmacy.getIsEnabled() ? 1 : 0);

        params.put("updateTime", new Date());

        ProvinceIndicatorsDateUpdateServiceImpl service = new ProvinceIndicatorsDateUpdateServiceImpl();
        List<DistributionEnterprisesReq> reqs = new ArrayList<DistributionEnterprisesReq>();
        List<DistributionEnterprisesReq> reqsNew = new ArrayList<DistributionEnterprisesReq>();
        //通用参数
        DistributionEnterprisesReq req = new DistributionEnterprisesReq();
        req.setUnitID(commonService.getHcUnitID());
        req.setOrganID(commonService.getHcOrganID());
        req.setOrganName(commonService.getHcOrganName());
        //接口参数
        req.setPharmEnterprisesCode(pharmacy.getId().toString());
        req.setPharmEnterprisesName(pharmacy.getName());
        req.setIsOwnLogistics(0);
        req.setLogisticsName("京东物流");
        req.setValidFlag(pharmacy.getIsEnabled() ? "1" : "0");

        req.setUploadTime(new Date());
        reqs.add(req);

        HisResponseTO back = service.uploadDistributionEnterprises(reqs);

        try {
            req.setOrganID(ORGANID);
            reqsNew.add(req);
            String response = regulatoryClient.sendRequest(
                    "his.provinceDataUploadService",  // 服务ID
                    "uploadDistributionEnterprises",               // 方法名
                    reqsNew               // 请求体
            );
            log.info("新平台上传：{}", response);
            commonService.reqInterfaceNew("his.provinceDataUploadService", "uploadDistributionEnterprises-new",params.toJSONString(), response);
        } catch (Exception e) {
            log.info("上传错误");
        }

        return commonService.reqInterface("his.provinceDataUploadService", "uploadDistributionEnterprises", params, back);
    }

    /**
     * 医生备案及信息上传统一方法
     *
     * @param zeroyDoctor
     * @return
     */
    @Transactional
    public boolean doctorAll(ZeroyDoctor zeroyDoctor, ZeroyUserinfo user, boolean isNew) {
        String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
        if (activeProfiles.equals("dev") ) {
            return true;
        }
        if(!user.getIsBackUp()){
            log.info("该医师处方备案信息无需备案：" + user.getDoctorId());
            return true;
        }
        String doctorWorkType = "";
        //备案
        if (null != user.getUserType()) {
            if (isNew) { //新增时才开通数据
                boolean back = false;
                if (user.izDoctor()) { //医师
                    doctorWorkType = "1";
                    back = healthCommissionRecordService.openDoctorBusiness(doctorWorkType, zeroyDoctor.getId(), zeroyDoctor.getName(), user.getIdCardDesEncrypt(), "1");
                    if (!back) {
                        return false;
                    }
                    back = healthCommissionRecordService.openDoctorBusiness(doctorWorkType, zeroyDoctor.getId(), zeroyDoctor.getName(), user.getIdCardDesEncrypt(), "2");
                    if (!back) {
                        return false;
                    }
                    back = healthCommissionRecordService.openDoctorBusiness(doctorWorkType, zeroyDoctor.getId(), zeroyDoctor.getName(), user.getIdCardDesEncrypt(), "3");
                    if (!back) {
                        return false;
                    }
                    back = healthCommissionRecordService.openDoctorBusiness(doctorWorkType, zeroyDoctor.getId(), zeroyDoctor.getName(), user.getIdCardDesEncrypt(), "4");
                    if (!back) {
                        return false;
                    }
                    back = healthCommissionRecordService.openDoctorBusiness(doctorWorkType, zeroyDoctor.getId(), zeroyDoctor.getName(), user.getIdCardDesEncrypt(), "5");
                    if (!back) {
                        return false;
                    }
                } else if (user.izPharmacist()) {  //药师
                    doctorWorkType = "3";
                    back = healthCommissionRecordService.openDoctorBusiness(doctorWorkType, zeroyDoctor.getId(), zeroyDoctor.getName(), user.getIdCardDesEncrypt(), "15");
                    if (!back) {
                        return false;
                    }
                    back = healthCommissionRecordService.openPharmacistBusiness(zeroyDoctor.getId(), zeroyDoctor.getName(), user.getIdCardDesEncrypt(), "15");
                    if (!back) {
                        return false;
                    }
                }

            }

            //监管数据
            return uploadDoctorIndicators(zeroyDoctor, user);
        }
        return false;
    }

    /**
     * 2.5.2.2.	医疗争议（不良事件）记录推送接口<br/>
     * 医疗争议（不良事件）记录推送接口。
     *
     * @return
     */
    public boolean pushMedicalDispute(ZeroyAdverseEvent zeroyAdverseEvent) {
        String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
        if (activeProfiles.equals("dev") || activeProfiles.equals("test")) {
            return true;
        }
        JSONObject params = HospitalConfig.getHealthCommissionCommonParams();
        params.put("eventID", zeroyAdverseEvent.getId()); //事件记录号
        params.put("businessType", zeroyAdverseEvent.getBusinessType()); //上报事件业务类型
        params.put("patientName", zeroyAdverseEvent.getPatientName()); //患者姓名
        params.put("mobile", zeroyAdverseEvent.getMobile()); //患者电话
        params.put("eventDescription", zeroyAdverseEvent.getEventDescription()); //事件描述
        params.put("eventDate", zeroyAdverseEvent.getEventDate()); //事件发生时间
        params.put("eventReason", zeroyAdverseEvent.getEventReason()); //发生的主要原因
        params.put("takeSteps",zeroyAdverseEvent.getTakeSteps()); //采取的措施
        params.put("damageDegree", zeroyAdverseEvent.getDamageDegree()); //患者的损害程度描述
        params.put("improvements", zeroyAdverseEvent.getImprovements()); //后续改进措施
        params.put("reportDept", zeroyAdverseEvent.getReportDept()); //上报科室
        params.put("reportPerson", zeroyAdverseEvent.getReportPerson()); //上报人
        params.put("reportDate", zeroyAdverseEvent.getReportDate()); //事件上报时间
        params.put("uploadTime", zeroyAdverseEvent.getUploadTime()); //数据上传时间
        ProvinceIndicatorsDateUpdateServiceImpl service = new ProvinceIndicatorsDateUpdateServiceImpl();
        List<MedicalDisputeReq> reqs = new ArrayList<>();
        List<MedicalDisputeReq> reqsNew = new ArrayList<>();
        //通用参数
        MedicalDisputeReq req = new MedicalDisputeReq();
        req.setUnitID(commonService.getHcUnitID());
        req.setOrganID(commonService.getHcOrganID());
        req.setOrganName(commonService.getHcOrganName());
        //接口参数
        req.setEventID(zeroyAdverseEvent.getId().toString());
        req.setBusinessType(zeroyAdverseEvent.getBusinessType());
        req.setPatientName(zeroyAdverseEvent.getPatientName());
        req.setMobile(zeroyAdverseEvent.getMobile());
        req.setEventDescription(zeroyAdverseEvent.getEventDescription());
        req.setEventDate(zeroyAdverseEvent.getEventDate());
        req.setEventReason(zeroyAdverseEvent.getEventReason());
        req.setTakeSteps(zeroyAdverseEvent.getTakeSteps());
        req.setDamageDegree(zeroyAdverseEvent.getDamageDegree());
        req.setImprovements(zeroyAdverseEvent.getImprovements());
        req.setReportDept(zeroyAdverseEvent.getReportDept());
        req.setReportPerson(zeroyAdverseEvent.getReportPerson());
        req.setReportDate(zeroyAdverseEvent.getReportDate());
        req.setUploadTime(zeroyAdverseEvent.getUploadTime());
        reqs.add(req);
        HisResponseTO back = service.pushMedicalDispute(reqs);

        try {
            req.setOrganID(ORGANID);
            reqsNew.add(req);
            String response = regulatoryClient.sendRequest(
                    "his.provinceDataUploadService",  // 服务ID
                    "pushMedicalDispute",               // 方法名
                    reqsNew             // 请求体
            );
            log.info("新平台上传：{}", response);
            commonService.reqInterfaceNew("his.provinceDataUploadService", "pushMedicalDispute-new",params.toJSONString(), response);
        } catch (Exception e) {
            log.info("上传错误");
        }
        return commonService.reqInterface("his.provinceDataUploadService", "pushMedicalDispute", params, back);
    }


    /**
     * @Author: qyw
     * @Date: 2025-04-14
     * 2.2.5.2.	互联网医院药品目录推送接口<br/>
     * 各互联网医院，根据省监管平台提供的药品目录，在省监管平台允许线上开单的药品目录范围内，确定本院的在线处方药品目录，并与省平台目录进行对照上传。如果医院有新的目录增加，需要及时补充上传。
     */
    public boolean uploadDrugCatalogueYuanLi(List<CodexYuanLi> list) {
        String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
        if (activeProfiles.equals("dev") ) {
            return true;
        }

        List<DrugCategoryReq> reqs = new ArrayList<>();
        List<DrugCategory> drugCategories = new ArrayList<>();

        JSONArray params = new JSONArray();
        for (CodexYuanLi codexYuanLi : list) {
            JSONObject param = HospitalConfig.getHealthCommissionCommonParams();
            //监管平台药品分类Code
            param.put("drugClass", codexYuanLi.getCustomNo());
            //监管平台药品ID
            param.put("platDrugcode", codexYuanLi.getId());
            //监管平台药品通用名
            param.put("platDrugName", codexYuanLi.getGeneralName());
            //医院药品ID
            param.put("hospDrcode", codexYuanLi.getId());
            //医院药品通用名
            param.put("hospDrugName ", codexYuanLi.getGeneralName());
            //医院药品包装规格
            param.put("hospDrugPacking ", codexYuanLi.getSpec());
            //医院药品产地名称
            param.put("hospDrugManuf ", codexYuanLi.getProductArea());
            //医院药品有效标志 1有效 2取消
            param.put("useFlag ", codexYuanLi.getIsEnabled()?ENABLED:DISABLED);
            param.put("updateTime", new Date());
            params.add(param);
            //通用参数
            DrugCategoryReq req = new DrugCategoryReq();
            req.setUnitID(commonService.getHcUnitID());
            req.setOrganID(commonService.getHcOrganID());
            req.setOrganName(commonService.getHcOrganName());
            //接口参数
            req.setDrugClass(codexYuanLi.getCustomNo());
            req.setPlatDrugCode(codexYuanLi.getId().toString());
            req.setPlatDrugName(codexYuanLi.getGeneralName());
            req.setHospDrugCode(codexYuanLi.getId().toString());
            req.setHospDrugName(codexYuanLi.getGeneralName());
            req.setHospDrugPacking(codexYuanLi.getSpec());
            req.setHospDrugManuf(codexYuanLi.getProductArea());
            req.setUseFlag(codexYuanLi.getIsEnabled()?ENABLED:DISABLED);
            req.setUpdateTime(new Date());
            reqs.add(req);

            DrugCategory drugCategory = new DrugCategory();
            drugCategory.setUnitID(commonService.getHcUnitID());
            drugCategory.setOrganID(ORGANID);
            drugCategory.setOrganName(commonService.getHcOrganName());
            //接口参数
            drugCategory.setDrugClass("1801");
            drugCategory.setPlatDrugCode(codexYuanLi.getId().toString());
            drugCategory.setPlatDrugName(codexYuanLi.getGeneralName());
            drugCategory.setHospDrugCode(codexYuanLi.getId().toString());
            drugCategory.setHospDrugName(codexYuanLi.getGeneralName());
            drugCategory.setHospDrugPacking(codexYuanLi.getSpec());
            drugCategory.setHospDrugManuf(codexYuanLi.getProductArea());
            drugCategory.setUseFlag(codexYuanLi.getIsEnabled()?ENABLED:DISABLED);
            CodexBase codexBase = codexBaseService.getById(codexYuanLi.getBaseId());
            drugCategory.setApprovalNumber(codexBase.getApprovalNumber());
            drugCategory.setUploadTime(new Date());
            drugCategories.add(drugCategory);
        }

        ProvinceIndicatorsDateUpdateServiceImpl service = new ProvinceIndicatorsDateUpdateServiceImpl();
        HisResponseTO back = service.uploadDrugCatalogue(reqs);

        try {
            String response = regulatoryClient.sendRequest(
                    "his.provinceDataUploadService",  // 服务ID
                    "uploadDrugCatalogue",               // 方法名
                    drugCategories                 // 请求体
            );
            log.info("新平台上传：{}", response);
            commonService.reqInterfaceNew("his.provinceDataUploadService", "uploadDrugCatalogue-new",params.toJSONString(), response);
        } catch (Exception e) {
            log.info("上传错误");
        }

        return commonService.reqInterface("his.provinceDataUploadService", "uploadDrugCatalogue", params.toJSONString(), back);
    }



    /**
     * @Author: mxf
     * @Date: 2025-11-24
     * 2.2.5.2.	互联网医院药品目录推送接口<br/>
     * 各互联网医院，根据省监管平台提供的药品目录，在省监管平台允许线上开单的药品目录范围内，确定本院的在线处方药品目录，并与省平台目录进行对照上传。如果医院有新的目录增加，需要及时补充上传。
     */
    public boolean uploadDrugCatalogueShuWeiKang(List<CodexShuWeiKang> list) {
        String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
        if (activeProfiles.equals("dev") ) {
            return true;
        }

        List<DrugCategoryReq> reqs = new ArrayList<>();
        List<DrugCategory> drugCategories = new ArrayList<>();

        JSONArray params = new JSONArray();
        for (CodexShuWeiKang codexShuWeiKang : list) {
            JSONObject param = HospitalConfig.getHealthCommissionCommonParams();
            //监管平台药品分类Code
            param.put("drugClass", codexShuWeiKang.getCustomNo());
            //监管平台药品ID
            param.put("platDrugcode", codexShuWeiKang.getId());
            //监管平台药品通用名
            param.put("platDrugName", codexShuWeiKang.getGeneralName());
            //医院药品ID
            param.put("hospDrcode", codexShuWeiKang.getId());
            //医院药品通用名
            param.put("hospDrugName ", codexShuWeiKang.getGeneralName());
            //医院药品包装规格
            param.put("hospDrugPacking ", codexShuWeiKang.getSpec());
            //医院药品产地名称
            param.put("hospDrugManuf ", codexShuWeiKang.getProductArea());
            //医院药品有效标志 1有效 2取消
            param.put("useFlag ", codexShuWeiKang.getIsEnabled()?ENABLED:DISABLED);
            param.put("updateTime", new Date());
            params.add(param);
            //通用参数
            DrugCategoryReq req = new DrugCategoryReq();
            req.setUnitID(commonService.getHcUnitID());
            req.setOrganID(commonService.getHcOrganID());
            req.setOrganName(commonService.getHcOrganName());
            //接口参数
            req.setDrugClass(codexShuWeiKang.getCustomNo());
            req.setPlatDrugCode(codexShuWeiKang.getId().toString());
            req.setPlatDrugName(codexShuWeiKang.getGeneralName());
            req.setHospDrugCode(codexShuWeiKang.getId().toString());
            req.setHospDrugName(codexShuWeiKang.getGeneralName());
            req.setHospDrugPacking(codexShuWeiKang.getSpec());
            req.setHospDrugManuf(codexShuWeiKang.getProductArea());
            req.setUseFlag(codexShuWeiKang.getIsEnabled()?ENABLED:DISABLED);
            req.setUpdateTime(new Date());
            reqs.add(req);

            DrugCategory drugCategory = new DrugCategory();
            drugCategory.setUnitID(commonService.getHcUnitID());
            drugCategory.setOrganID(ORGANID);
            drugCategory.setOrganName(commonService.getHcOrganName());
            //接口参数
            drugCategory.setDrugClass("1801");
            drugCategory.setPlatDrugCode(codexShuWeiKang.getId().toString());
            drugCategory.setPlatDrugName(codexShuWeiKang.getGeneralName());
            drugCategory.setHospDrugCode(codexShuWeiKang.getId().toString());
            drugCategory.setHospDrugName(codexShuWeiKang.getGeneralName());
            drugCategory.setHospDrugPacking(codexShuWeiKang.getSpec());
            drugCategory.setHospDrugManuf(codexShuWeiKang.getProductArea());
            drugCategory.setUseFlag(codexShuWeiKang.getIsEnabled()?ENABLED:DISABLED);
            CodexBase codexBase = codexBaseService.getById(codexShuWeiKang.getBaseId());
            drugCategory.setApprovalNumber(codexBase.getApprovalNumber());
            drugCategory.setUploadTime(new Date());
            drugCategories.add(drugCategory);
        }

        ProvinceIndicatorsDateUpdateServiceImpl service = new ProvinceIndicatorsDateUpdateServiceImpl();
        HisResponseTO back = service.uploadDrugCatalogue(reqs);

        try {
            String response = regulatoryClient.sendRequest(
                    "his.provinceDataUploadService",  // 服务ID
                    "uploadDrugCatalogue",               // 方法名
                    drugCategories                 // 请求体
            );
            log.info("新平台上传：{}", response);
            commonService.reqInterfaceNew("his.provinceDataUploadService", "uploadDrugCatalogue-new",params.toJSONString(), response);
        } catch (Exception e) {
            log.info("上传错误");
        }

        return commonService.reqInterface("his.provinceDataUploadService", "uploadDrugCatalogue", params.toJSONString(), back);
    }
    /**
     * @Author: mxf
     * @Date: 2026年1月9日
     * 2.2.5.2.	互联网医院药品目录推送接口<br/>
     * 各互联网医院，根据省监管平台提供的药品目录，在省监管平台允许线上开单的药品目录范围内，确定本院的在线处方药品目录，并与省平台目录进行对照上传。如果医院有新的目录增加，需要及时补充上传。
     */
    public boolean uploadDrugCatalogueQiChengXing(List<CodexQiChengXing> list) {
        String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
        if (activeProfiles.equals("dev")) {
            return true;
        }

        List<DrugCategoryReq> reqs = new ArrayList<>();
        List<DrugCategory> drugCategories = new ArrayList<>();

        JSONArray params = new JSONArray();
        for (CodexQiChengXing codexQiChengXing : list) {
            JSONObject param = HospitalConfig.getHealthCommissionCommonParams();
            //监管平台药品分类Code
            param.put("drugClass", codexQiChengXing.getCustomNo());
            //监管平台药品ID
            param.put("platDrugcode", codexQiChengXing.getId());
            //监管平台药品通用名
            param.put("platDrugName", codexQiChengXing.getGeneralName());
            //医院药品ID
            param.put("hospDrcode", codexQiChengXing.getId());
            //医院药品通用名
            param.put("hospDrugName ", codexQiChengXing.getGeneralName());
            //医院药品包装规格
            param.put("hospDrugPacking ", codexQiChengXing.getSpec());
            //医院药品产地名称
            param.put("hospDrugManuf ", codexQiChengXing.getProductArea());
            //医院药品有效标志 1有效 2取消
            param.put("useFlag ", codexQiChengXing.getIsEnabled() ? ENABLED : DISABLED);
            param.put("updateTime", new Date());
            params.add(param);
            //通用参数
            DrugCategoryReq req = new DrugCategoryReq();
            req.setUnitID(commonService.getHcUnitID());
            req.setOrganID(commonService.getHcOrganID());
            req.setOrganName(commonService.getHcOrganName());
            //接口参数
            req.setDrugClass(codexQiChengXing.getCustomNo());
            req.setPlatDrugCode(codexQiChengXing.getId().toString());
            req.setPlatDrugName(codexQiChengXing.getGeneralName());
            req.setHospDrugCode(codexQiChengXing.getId().toString());
            req.setHospDrugName(codexQiChengXing.getGeneralName());
            req.setHospDrugPacking(codexQiChengXing.getSpec());
            req.setHospDrugManuf(codexQiChengXing.getProductArea());
            req.setUseFlag(codexQiChengXing.getIsEnabled() ? ENABLED : DISABLED);
            req.setUpdateTime(new Date());
            reqs.add(req);

            DrugCategory drugCategory = new DrugCategory();
            drugCategory.setUnitID(commonService.getHcUnitID());
            drugCategory.setOrganID(ORGANID);
            drugCategory.setOrganName(commonService.getHcOrganName());
            //接口参数
            drugCategory.setDrugClass("1801");
            drugCategory.setPlatDrugCode(codexQiChengXing.getId().toString());
            drugCategory.setPlatDrugName(codexQiChengXing.getGeneralName());
            drugCategory.setHospDrugCode(codexQiChengXing.getId().toString());
            drugCategory.setHospDrugName(codexQiChengXing.getGeneralName());
            drugCategory.setHospDrugPacking(codexQiChengXing.getSpec());
            drugCategory.setHospDrugManuf(codexQiChengXing.getProductArea());
            drugCategory.setUseFlag(codexQiChengXing.getIsEnabled() ? ENABLED : DISABLED);
            CodexBase codexBase = codexBaseService.getById(codexQiChengXing.getBaseId());
            drugCategory.setApprovalNumber(codexBase.getApprovalNumber());
            drugCategory.setUploadTime(new Date());
            drugCategories.add(drugCategory);
        }

        ProvinceIndicatorsDateUpdateServiceImpl service = new ProvinceIndicatorsDateUpdateServiceImpl();
        HisResponseTO back = service.uploadDrugCatalogue(reqs);

        try {
            String response = regulatoryClient.sendRequest(
                    "his.provinceDataUploadService",  // 服务ID
                    "uploadDrugCatalogue",               // 方法名
                    drugCategories                 // 请求体
            );
            log.info("新平台上传：{}", response);
            commonService.reqInterfaceNew("his.provinceDataUploadService", "uploadDrugCatalogue-new", params.toJSONString(), response);
        } catch (Exception e) {
            log.info("上传错误");
        }
        return commonService.reqInterface("his.provinceDataUploadService", "uploadDrugCatalogue", params.toJSONString(), back);
    }
}
