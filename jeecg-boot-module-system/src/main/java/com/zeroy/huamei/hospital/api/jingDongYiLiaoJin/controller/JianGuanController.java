package com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zeroy.huamei.hospital.appAgreement.entity.ZeroyAppAgreement;
import com.zeroy.huamei.hospital.appAgreement.service.IZeroyAppAgreementService;
import com.zeroy.huamei.hospital.common.HospitalConfig;
import com.zeroy.huamei.hospital.evaluation.service.IZeroyEvaluationService;
import com.zeroy.huamei.hospital.inter.service.HealthCommissionBaseService;
import com.zeroy.huamei.hospital.inter.service.HealthCommissionBusinessService;
import com.zeroy.huamei.hospital.inter.service.HealthCommissionMassService;
import com.zeroy.huamei.hospital.inter.service.HealthCommissionRecordService;
import com.zeroy.huamei.hospital.pharmacy.entity.Pharmacy;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacySub;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyService;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacySubService;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.ZeroyDoctor;
import com.zeroy.huamei.hospital.zeroyDoctor.service.IDoctorService;
import com.zeroy.huamei.hospital.zeroyHospital.entity.ZeroyHospital;
import com.zeroy.huamei.hospital.zeroyHospital.service.IZeroyHospitalService;
import com.zeroy.huamei.hospital.zeroyOrganization.entity.ZeroyOrganization;
import com.zeroy.huamei.hospital.zeroyOrganization.service.IZeroyOrganizationService;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import io.swagger.annotations.Api;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author qyw
 */
@Api(tags = "监管")
@RestController
@AllArgsConstructor
@RequestMapping("/api/jianGuan")
@Slf4j
public class JianGuanController {

    private final HealthCommissionBaseService healthCommissionBaseService;
    private final IZeroyHospitalService ZeroyHospitalService;
    @Autowired
    private HealthCommissionRecordService healthCommissionRecordService;
    @Autowired
    private IZeroyOrganizationService zeroyOrganizationService;
    @Autowired
    private IDoctorService zeroyDoctorService;
    @Autowired
    private IZeroyUserinfoService zeroyUserinfoService;
    @Autowired
    private IZeroyAppAgreementService zeroyAppAgreementService;
    private final IPharmacyService pharmacyService;
    private final IPharmacySubService pharmacySubService;


    @GetMapping("/regulatoryCl")
    public void regulatoryCl() throws Exception {
        //医院管理
        List<ZeroyHospital> zeroyHospitals = ZeroyHospitalService.list(
                new LambdaQueryWrapper<ZeroyHospital>()
                        .eq(ZeroyHospital::getIsInternetHospital, true)
                        .eq(ZeroyHospital::getIsEnabled, true));
        for(ZeroyHospital zeroyHospital:zeroyHospitals) {
            healthCommissionBaseService.uploadUnitIndicators(zeroyHospital);
        }
        //科室
        List<ZeroyOrganization> zeroyOrganizations= zeroyOrganizationService.list(
                new LambdaQueryWrapper<ZeroyOrganization>()
                        .eq(ZeroyOrganization::getIsEnabled, true));
        for(ZeroyOrganization zeroyOrganization :zeroyOrganizations) {
            String codeName = HospitalConfig.medicalDepartmentCode.getString(zeroyOrganization.getOrganizationCode());
            boolean a = healthCommissionRecordService.openOrganSubject(zeroyOrganization.getOrganizationCode(), codeName);
            System.out.println("aaaaaaaaaaaaa" + a);
            boolean b = healthCommissionBaseService.uploadDeptIndicators(zeroyOrganization);
            System.out.println("bbbbbbbbbbbbb" + b);
        }
        //医生管理
        List<ZeroyDoctor> zeroyDoctors =  zeroyDoctorService.list();
        for(ZeroyDoctor zeroyDoctor : zeroyDoctors) {
            ZeroyUserinfo user = zeroyUserinfoService.getById(zeroyDoctor.getUserId());
            if(user == null){
                continue;
            }
            healthCommissionBaseService.doctorAll(zeroyDoctor, user, false);
        }
        //协议
        List<ZeroyAppAgreement> zeroyOrganizationss =zeroyAppAgreementService.list();
        for(ZeroyAppAgreement zeroyAppAgreement:zeroyOrganizationss) {
            boolean back = healthCommissionBaseService.pushUserAgreement(zeroyAppAgreement);
        }
        //互联网医院处方配送药企
        List<PharmacySub> list = pharmacySubService.list(
        );
        for (PharmacySub pharmacySub : list) {
            boolean back = healthCommissionBaseService.uploadDistributionEnterprises(pharmacySub);
        }
        //互联网医院处方配送药企
        List<Pharmacy> pharmacy= pharmacyService.list();
        for(Pharmacy z:pharmacy) {
            boolean back = healthCommissionBaseService.uploadDistributionEnterprises(z);
        }

    }


}
