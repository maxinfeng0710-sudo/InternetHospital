package com.zeroy.huamei.hospital.quartz;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zeroy.huamei.hospital.medicalRecord.dto.JdDataOverviewDTO;
import com.zeroy.huamei.hospital.medicalRecord.req.MedicalQueryReq;
import com.zeroy.huamei.hospital.medicalRecord.service.IMedicalRecordService;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.aspect.annotation.TYSendMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.util.List;

/**
 * @author MXF
 * @date 2025/6/20
 */
@Slf4j
@Component("JdDataStatisticsJob")
@AllArgsConstructor
public class JdDataStatisticsJob {

    @Autowired
    private IQuoteInterrogationService quoteInterrogationService;

    @Autowired
    private IMedicalRecordService medicalRecordService;

    /**
     * 京东数据统计短信  每日18:01统计  昨日18点到今日18点统计数据
     */
    @TYSendMessage(type = "JDTJ")
    @Scheduled(cron = "0 01 18 * * ?")
    public JSONObject dataStatisticsJob() throws ParseException {
//        补方线下数据量
        List<QuoteInterrogation> offlineList = quoteInterrogationService.list(new LambdaQueryWrapper<QuoteInterrogation>()
                .ge(QuoteInterrogation::getCreateTime, DateUtil.yesterday())
                .le(QuoteInterrogation::getCreateTime, new DateTime())
                .eq(QuoteInterrogation::getSource, "141"));
//        京东线上数据量
        List<QuoteInterrogation> onLineList = quoteInterrogationService.list(new LambdaQueryWrapper<QuoteInterrogation>()
                .ge(QuoteInterrogation::getCreateTime, DateUtil.yesterday())
                .le(QuoteInterrogation::getCreateTime, new DateTime())
                .eq(QuoteInterrogation::getSource, "124"));

        MedicalQueryReq medicalQueryReq = new MedicalQueryReq();
        medicalQueryReq.setStartTime(DateUtil.yesterday());
        medicalQueryReq.setEndTime(new DateTime());

//        补方线下数据量
        List<QuoteInterrogation> offlineListAll = quoteInterrogationService.list(new LambdaQueryWrapper<QuoteInterrogation>()
                .eq(QuoteInterrogation::getSource, "141"));
//        京东线上数据量
        List<QuoteInterrogation> onLineListAll = quoteInterrogationService.list(new LambdaQueryWrapper<QuoteInterrogation>()
                .eq(QuoteInterrogation::getSource, "124"));


        int count = offlineList.size() + onLineList.size();
        int countAll = offlineListAll.size() + onLineListAll.size();
        JdDataOverviewDTO dto = medicalRecordService.jdDataOverview(medicalQueryReq);
        String msg = "过去24小时线上与线下问诊量"+count+"条，上线总量"+countAll+"条。" +
                "线上拒单率"+dto.getRefusalRate()+"，线上接诊超时率"+dto.getOutpatientTimeoutTate()+"，线上全流程超时率"+dto.getFullProcessTimeoutRate()+"";
        JSONObject msgJson = new JSONObject();
        msgJson.put("code",200);
        msgJson.put("subMsg",msg);
        return msgJson;
    }
}
