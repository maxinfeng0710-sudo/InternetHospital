package com.zeroy.huamei.hospital.quartz;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.hospital.inter.service.HealthCommissionBusinessService;
import com.zeroy.huamei.hospital.inter.service.HealthCommissionCommonService;
import com.zeroy.huamei.hospital.inter.util.RegulatoryPlatformClient;
import com.zeroy.huamei.hospital.medicalRecord.entity.MedicalRecord;
import com.zeroy.huamei.hospital.medicalRecord.service.IMedicalRecordService;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.prescription.service.IPrescriptionService;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
import com.zeroy.huamei.hospital.rpc.prescriptionCenter.PrescriptionCenterClient;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.ZeroyDoctor;
import com.zeroy.huamei.hospital.zeroyDoctor.service.IDoctorService;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.util.SpringContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 签名定时任务
 *
 * @author lty
 */
@Slf4j
@Component("hcPdfUploadJob")
@AllArgsConstructor
public class HcPdfUploadJob {

    private final IPrescriptionService prescriptionService;
    private final IMedicalRecordService medicalRecordsService;
    private final HealthCommissionCommonService commonService;
    private final HealthCommissionBusinessService businessService;
    private final PrescriptionCenterClient prescriptionCenterClient;
    private final IDoctorService doctorService;
    private final IZeroyUserinfoService userinfoService;
    private final IQuoteInterrogationService quoteInterrogationService;
    @Autowired
    private RegulatoryPlatformClient regulatoryClient;

    /**
     * 药师签名后，定时任务上传监管接口，每天凌晨1点
     */
    @Scheduled(cron = "0 0 1 * * ? ")
    public void caPdfUploadToHc() {
        log.info("caPdfUploadToHc开始执行");

        List<Prescription> list = prescriptionService.list(
                new LambdaQueryWrapper<Prescription>()
                        .eq(Prescription::getHcStatus, ConstantUtil.PRESCRIPTION_HC_STATUS_NOT_UPLOAD)
                        .eq(Prescription::getStatus, ConstantUtil.PRESCRIPTION_STATUS_FINISH)
        );

        for (Prescription prescription : list) {
            // 上传到监管接口返回文件id
            String fileHcId = commonService.uploadFile(prescription.getPdfPath());
            //新平台
            String fileId = regulatoryClient.uploadFile(prescription.getPdfPath());
            // 病历ID
            MedicalRecord medicalFileId;
            try {
                medicalFileId = medicalRecordsService.getMedicalFileId(prescription.getInterrogationId());
            } catch (Exception e) {
                log.error(e.getMessage(), e);
                continue;
            }
            if (StrUtil.isBlank(fileHcId) || StrUtil.isBlank(medicalFileId.getCaFlowId())
                || StrUtil.isBlank(fileId) || StrUtil.isBlank(medicalFileId.getCaFlowNewId())) {
                continue;
            }
            log.info("pdf上传监管:" + prescription.getCaPdfFileUrl() + "/" + fileHcId);
            boolean back = businessService.uploadRecipeIndicators(prescription, fileHcId, medicalFileId.getCaFlowId(),fileId, medicalFileId.getCaFlowNewId());
            if (!back) {
                log.info("卫健委接口调用异常");
                continue;
            }
            // 数据上报处方中心 只有生产环境进行上报
            try {
                String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
                if (activeProfiles.equals("prod")) {
                    prescriptionCenterClient.upload(prescription);
                }
            }catch (Exception e){
                log.info("监管数据异常：{}",prescription.getId());
                continue;
            }
            prescription.setPdfFileHcNewId(fileId);
            prescription.setPdfFileHcId(fileHcId);
            prescription.setMedicalFileHcId(medicalFileId.getCaFlowId());
            prescription.setMedicalFileHcNewId(medicalFileId.getCaFlowNewId());
            //判断此处方医生是否备案
            QuoteInterrogation quoteInterrogation = quoteInterrogationService.getById(prescription.getInterrogationId());
            ZeroyDoctor doctor = doctorService.getById(quoteInterrogation.getDoctorId());
            ZeroyUserinfo userinfo = userinfoService.getById(doctor.getUserId());
            if(!userinfo.getIsBackUp()){
                log.info("该医师处方备案信息无需备案：" + quoteInterrogation.getDoctorId());
                prescription.setStatus(ConstantUtil.PRESCRIPTION_STATUS_WAIT);
            }else {
                prescription.setHcStatus(ConstantUtil.PRESCRIPTION_HC_STATUS_UPLOAD);
            }
        }
        prescriptionService.updateBatchById(list);
    }

}
