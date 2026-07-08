package com.zeroy.huamei.hospital.inter.service;

import com.alibaba.fastjson.JSON;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.ngari.common.mode.HisResponseTO;
import com.ngari.platform.sync.mode.BussAfterInfoReq;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.hospital.evaluation.entity.ZeroyEvaluation;
import com.zeroy.huamei.hospital.inter.util.RegulatoryPlatformClient;
import com.zeroy.huamei.hospital.person.entity.Person;
import com.zeroy.huamei.hospital.person.service.IPersonService;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.ZeroyDoctor;
import com.zeroy.huamei.hospital.zeroyDoctor.service.IDoctorService;
import com.zeroy.huamei.hospital.zeroyOrganization.entity.ZeroyOrganization;
import com.zeroy.huamei.hospital.zeroyOrganization.service.IZeroyOrganizationService;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ngari.openapi.updateInterface.ProvinceIndicatorsDateUpdateServiceImpl;
import org.jeecg.common.util.SpringContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;


/**
 * @Description: 卫健委接口 - 质量监管接口
 * @Author: lty
 * @Date: 2023-02-17
 */
@Service
@DS("hmService")
@Slf4j
@RequiredArgsConstructor
public class HealthCommissionMassService {

    public static final String ORGANID= "91640100MA7LT3F86J";

    private final HealthCommissionCommonService commonService;
    private final IPersonService personService;
    private final IDoctorService doctorService;
    private final IZeroyUserinfoService userinfoService;
    private final IZeroyOrganizationService organizationService;

    @Autowired
    private RegulatoryPlatformClient regulatoryClient;


    /**
     * 2.5.1.	评价信息<br/>
     * 在推送该数据前，需要先完成相应的业务数据推送，否则会被拒绝接收。
     */
    public boolean uploadBusinessInfoAfter(QuoteInterrogation quo, ZeroyEvaluation evaluation) {
        String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
        if (activeProfiles.equals("dev") ) {
            return true;
        }

        ProvinceIndicatorsDateUpdateServiceImpl service = new ProvinceIndicatorsDateUpdateServiceImpl();
        //通用参数
        List<BussAfterInfoReq> reqs = new ArrayList<>();
        List<BussAfterInfoReq> reqsNew = new ArrayList<>();
        BussAfterInfoReq req = new BussAfterInfoReq();
        req.setOrganID(commonService.getHcOrganID());
        req.setUnitID(commonService.getHcUnitID());
        req.setOrganName(commonService.getHcOrganName());
        //接口参数
        req.setEvaluateID(evaluation.getId().toString());
        req.setBussID(quo.getId().toString());
        if (quo.getInterrogationType() == ConstantUtil.QUOTE_INTERROGATION_TYPE_PICTURE) {
            req.setBusinessType("1");
        } else if (quo.getInterrogationType() == ConstantUtil.QUOTE_INTERROGATION_TYPE_VIDEO) {
            req.setBusinessType("3");
        } else if (quo.getInterrogationType() == ConstantUtil.QUOTE_INTERROGATION_TYPE_TELEPHONE) {
            req.setBusinessType("2");
        }

        Person person = personService.getById(evaluation.getPersonId());
        ZeroyDoctor doctor = doctorService.getById(quo.getDoctorId());
        ZeroyUserinfo userinfo = userinfoService.getById(doctor.getUserId());
        ZeroyOrganization organization = organizationService.getById(userinfo.getOrganizationId());

        req.setDeptName(organization.getOrganizationName());
        req.setDoctorId(doctor.getId().toString());
        req.setDoctorCertID(userinfo.getIdCardDesEncrypt());
        req.setDoctorName(userinfo.getUserName());
        req.setSatisfaction(evaluation.getSatisfaction());
        req.setScoring((double) (evaluation.getSatisfaction() == null ? 0 : evaluation.getSatisfaction() * 2));
        req.setEvaluation(evaluation.getEvaluation());
        req.setEvaluationPeople(person.getName());
        req.setEvaluationTime(new Date());
        req.setUpdateTime(new Date());

        reqs.add(req);
        HisResponseTO back = service.uploadBusinessInfoAfter(reqs);

        try {
            req.setOrganID(ORGANID);
            reqsNew.add(req);
            String response = regulatoryClient.sendRequest(
                    "his.provinceDataUploadService",  // 服务ID
                    "uploadBusinessInfoAfter",               // 方法名
                    reqsNew            // 请求体
            );
            log.info("新平台上传：{}", response);
            commonService.reqInterfaceNew("his.provinceDataUploadService", "uploadBusinessInfoAfter-new",JSON.toJSONString(reqs), response);
        } catch (Exception e) {
            log.info("上传错误");
        }

        return commonService.reqInterface("his.provinceDataUploadService", "uploadBusinessInfoAfter", JSON.toJSONString(reqs), back);
    }

}
