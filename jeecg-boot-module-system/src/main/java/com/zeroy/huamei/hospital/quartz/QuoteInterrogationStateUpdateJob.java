package com.zeroy.huamei.hospital.quartz;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.hospital.inter.service.HealthCommissionBusinessService;
import com.zeroy.huamei.hospital.medicalRecord.entity.MedicalRecord;
import com.zeroy.huamei.hospital.medicalRecord.service.IMedicalRecordService;
import com.zeroy.huamei.hospital.patient.service.WeChatPayService;
import com.zeroy.huamei.hospital.person.entity.Person;
import com.zeroy.huamei.hospital.person.service.IPersonService;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.ConsultationDelay;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IConsultationDelayService;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
import com.zeroy.huamei.hospital.thirdParty.Channel;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 问诊状态更新定时任务
 * @author DELL
 *
 */
@Slf4j
@Component
@AllArgsConstructor
public class QuoteInterrogationStateUpdateJob {

    private IQuoteInterrogationService quoteInterrogationService;
    private final WeChatPayService weChatPayService;
    private final IPersonService personService;
    private final IConsultationDelayService iConsultationDelayService;
    private final HealthCommissionBusinessService healthCommissionBusinessService;
    private final IMedicalRecordService medicalRecordService;

    @Scheduled(cron = "0 0/5 * * * ? ")
    public void updateOverTimeEnd() {
        List<QuoteInterrogation> changeList = new ArrayList<>();
        // 接诊中的，最多24小时过期
        List<QuoteInterrogation> ongoing = quoteInterrogationService.listByState(ConstantUtil.QUOTE_INTERROGATION_STATE_ONGOING);
        for (QuoteInterrogation quoteInterrogation : ongoing) {
            List<ConsultationDelay> consultationDelayList =iConsultationDelayService.list(new LambdaQueryWrapper<ConsultationDelay>().eq(ConsultationDelay::getQuoteInterrogationId, quoteInterrogation.getId()));
            // 接诊中的，患者咨询延期数据
            int totalDuration = 0; // 初始化总延期时间
            if(consultationDelayList.size() > 0){
                //延期时间
                totalDuration = consultationDelayList.stream()
                        .mapToInt(ConsultationDelay::getDuration)
                        .sum();
            }
            // 计算最大过期时间（24小时 + 延期时间）
            long expirationTime = 86400 * 1000;
            long maxExpireTime = expirationTime + totalDuration * 3600  * 1000;
            if (quoteInterrogation.getReceiveTime().getTime() < System.currentTimeMillis() - maxExpireTime) {
                if(Channel.JING_DONG_WZ.equals(quoteInterrogation.getSource())) {
                    MedicalRecord medicalRecord = medicalRecordService.getOne(
                            new LambdaQueryWrapper<MedicalRecord>()
                                    .eq(MedicalRecord::getInterrogationId, quoteInterrogation.getId())
                    );
                    if (StrUtil.isBlank(medicalRecord.getCaPdfFilePath())) {
                        quoteInterrogation.setReasonRejection("医生超时未出具医疗文书，自动结束");
                    }
                }
                quoteInterrogation.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_FINISH);
                quoteInterrogation.setUpdateTime(new Date());
                quoteInterrogationService.callBackChannel(quoteInterrogation);
                changeList.add(quoteInterrogation);
            }
            boolean back;
            if (quoteInterrogationService.hasPrescription(quoteInterrogation.getOutpatientNo())) {
                log.info("复诊数据上报：{}",quoteInterrogation.getOutpatientNo());
                back = healthCommissionBusinessService.uploadReferralIndicators(quoteInterrogation);
            } else {
                log.info("在线咨询上报：{}",quoteInterrogation.getOutpatientNo());
                back = healthCommissionBusinessService.uploadConsultIndicators(quoteInterrogation);
            }
            if(!back) {
                log.error("卫健委接口调用异常。问诊自动过期后，上传咨询/复诊信息异常");
            }
        }

        // 待接诊的，24小时取消
        List<QuoteInterrogation> waiting = quoteInterrogationService.listByState(ConstantUtil.QUOTE_INTERROGATION_STATE_WAITING);
        for (QuoteInterrogation quoteInterrogation : waiting) {
            if (quoteInterrogation.getCreateTime().getTime() < System.currentTimeMillis() - 86400 * 1000) {
                quoteInterrogation.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_ACCEPT_OVERDUE);
                quoteInterrogation.setMType(ConstantUtil.QUOTE_INTERROGATION_M_STATUS_REFUND);
                quoteInterrogation.setUpdateTime(new Date());
                if (quoteInterrogation.getInterrogationPrice().compareTo(BigDecimal.ZERO) > 0) {
                    Person person = personService.getById(quoteInterrogation.getPersonId());
                    weChatPayService.refund(quoteInterrogation, person);
                }
                changeList.add(quoteInterrogation);
            }
        }

        // 待支付的，30分钟取消
        List<QuoteInterrogation> unpaid = quoteInterrogationService.listByState(ConstantUtil.QUOTE_INTERROGATION_STATE_UNPAID);
        for (QuoteInterrogation quoteInterrogation : unpaid) {
            if (quoteInterrogation.getCreateTime().getTime() < System.currentTimeMillis() - 60 * 30 * 1000) {
                quoteInterrogation.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_PAY_CANCEL);
                quoteInterrogation.setMType(ConstantUtil.QUOTE_INTERROGATION_M_STATUS_CANCEL);
                quoteInterrogation.setUpdateTime(new Date());
                changeList.add(quoteInterrogation);
            }
        }

        if (changeList.size() > 0) {
            quoteInterrogationService.updateBatchById(changeList);
        }
    }
}
