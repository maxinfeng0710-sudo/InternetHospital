package com.zeroy.huamei.hospital.quartz;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zeroy.huamei.hospital.inter.service.HealthCommissionCommonService;
import com.zeroy.huamei.hospital.inter.util.RegulatoryPlatformClient;
import com.zeroy.huamei.hospital.medicalRecord.entity.MedicalRecord;
import com.zeroy.huamei.hospital.medicalRecord.service.IMedicalRecordService;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.util.SpringContextHolder;
import org.jeecg.modules.system.entity.SysDepart;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 签名定时任务
 *
 * @author qyw
 */
@Slf4j
@Component("nonPharmaceuticalPdfUploadJob")
@AllArgsConstructor
public class NonPharmaceuticalPdfUploadJob {

    private final HealthCommissionCommonService commonService;
    private final IMedicalRecordService iMedicalRecordService;
    private final IQuoteInterrogationService quoteInterrogationService;
    @Autowired
    private RegulatoryPlatformClient regulatoryClient;

    /**
     * 京东药师签名后，定时任务上传监管接口，每天凌晨2点
     */
    @Scheduled(cron = "0 0 2 * * ? ")
    public void caPdfUploadToHc() {
        log.info("nonPharmaceuticalPdfUploadJob开始执行");
        String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
        if (activeProfiles.equals("dev") ) {
            return;
        }
        List<QuoteInterrogation> quoteInterrogations = quoteInterrogationService.list(
                new LambdaQueryWrapper<QuoteInterrogation>().eq(QuoteInterrogation::getSource,"124")
        );
        for(QuoteInterrogation quoteInterrogation:quoteInterrogations) {
            MedicalRecord medicalRecord = iMedicalRecordService.getOne(
                    new LambdaQueryWrapper<MedicalRecord>()
                            .and(wrapper -> wrapper
                                    .isNull(MedicalRecord::getCaFlowId)
                                    .or()
                                    .isNull(MedicalRecord::getCaFlowNewId)
                            )
                            // 原有的条件：关联的问诊ID匹配
                            .eq(MedicalRecord::getInterrogationId, quoteInterrogation.getId())
            );
            if(medicalRecord == null){
                continue;
            }
            String fileHcId = commonService.uploadFile(medicalRecord.getCaPdfFilePath());
            medicalRecord.setCaFlowId(fileHcId);
            //新平台
            String fileId = regulatoryClient.uploadFile(medicalRecord.getCaPdfFilePath());
            medicalRecord.setCaFlowNewId(fileId);
            iMedicalRecordService.updateById(medicalRecord);
        }
    }

}
