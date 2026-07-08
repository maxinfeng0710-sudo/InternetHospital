package com.zeroy.huamei.hospital.quartz;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdcardUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.dto.SplJdDataDTO;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.resp.ApiJDDiagResult;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.resp.ApiJDResult;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.util.AesUtil;
import com.zeroy.huamei.hospital.codex.service.*;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import com.zeroy.huamei.hospital.jdXianXia.entity.JdXianXia;
import com.zeroy.huamei.hospital.jdXianXia.service.JdXianXiaService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.modules.system.service.ISysDictService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.util.*;

/**
 * 药品上传监管定时任务
 *
 * @author lty
 */
@Slf4j
@Component("jDOfflineDataJob")
@AllArgsConstructor
public class JDOfflineDataJob {

    private final ICodexJingDongWzService iCodexJingDongWzService;
    private final JdXianXiaService jdXianXiaService;

    public static String key = "4c3fa70c3c112f92ee7ec4fda38fcabf";
    public static String ivStr = "179a6527f6311019";

    private final ISysDictService sysDictService;

    @Value("${jingdongylj.key}")
    public void setCryptKey(String key){
        JDOfflineDataJob.key = key;
    }
    @Value("${jingdongylj.ivStr}")
    public void setIvString(String ivStr){
        JDOfflineDataJob.ivStr = ivStr;
    }

    /**
     * 数据推送策略：数据导入后，09:00:00-21:00:00每30s推送一条数据
     */
    @Scheduled(cron = "*/60 * * * * ?")
    public void offlineDataJob() {
/*        LocalTime now = LocalTime.now();
        LocalTime start = LocalTime.of(9, 0);
        LocalTime end = LocalTime.of(21, 0);
        if (now.isBefore(start) || now.isAfter(end)) {
            return;
        }
        log.info("offlineDataJob开始执行: {}", now);*/
        this.pushNewInquiryData();
    }

    private void pushNewInquiryData(){
        // 推送逻辑
        log.info("推送新问诊数据...");
        int ongoingCountUtmost = 3;
        try {
            List<DictModel> ls = sysDictService.queryDictItemsByCode("ongoing_count");
            if (ls.size() > 0) {
                DictModel dictModel = ls.get(0);
                ongoingCountUtmost = Integer.parseInt(dictModel.getValue());
            }
        }catch (Exception e) {
            log.info("推送新问诊数据自动派单数量");
        }
        //拼接数据逻辑
        QueryWrapper<JdXianXia> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("send_statue", 0).last("LIMIT 12");
        List<JdXianXia> jdXianXiasList = jdXianXiaService.list(queryWrapper);
        jdXianXiasList.forEach(item -> item.setSendStatue("1"));
        jdXianXiaService.updateBatchById(jdXianXiasList);
        int finalOngoingCountUtmost = ongoingCountUtmost;
        new Thread(() -> {
            for(JdXianXia jdXianXias : jdXianXiasList) {
                try {
                    if (jdXianXias != null) {
                        SplJdDataDTO data = new SplJdDataDTO();
                        data.setUserId(jdXianXias.getIdCardNo());
                        data.setChiefComplaint(jdXianXias.getChiefComplaint());
                        data.setBuyUrl(jdXianXias.getBuyUrl());
                        SplJdDataDTO.SplJdPatientInfoDTO splJdPatientInfoDTO = new SplJdDataDTO.SplJdPatientInfoDTO();
                        splJdPatientInfoDTO.setPatientName(AesUtil.encrypt(jdXianXias.getPatientName(), key, ivStr));
                        splJdPatientInfoDTO.setIdCardType(Integer.valueOf(jdXianXias.getIdCardType()));
                        splJdPatientInfoDTO.setIdCardNo(AesUtil.encrypt(jdXianXias.getIdCardNo(), key, ivStr));
                        splJdPatientInfoDTO.setBirthday(jdXianXias.getBirthday().substring(0, 10));
                        splJdPatientInfoDTO.setSex(Integer.valueOf(jdXianXias.getSex()));
                        splJdPatientInfoDTO.setMobile(AesUtil.encrypt(jdXianXias.getMobile(), key, ivStr));
                        data.setPatientInfo(splJdPatientInfoDTO);
                        int age;
                        if (splJdPatientInfoDTO.getIdCardType() == Familyfiles.ID_CARD_TYPE_ID) {
                            age = IdcardUtil.getAgeByIdCard(jdXianXias.getIdCardNo());
                        } else {
                            age = DateUtil.ageOfNow(splJdPatientInfoDTO.getBirthday());
                        }
                        if (age < 6) {
                            SplJdDataDTO.GuardianInfoDTO guardianInfoDTO = new SplJdDataDTO.GuardianInfoDTO();
                            guardianInfoDTO.setGuardianName(AesUtil.encrypt(jdXianXias.getGuardianName(), key, ivStr));
                            guardianInfoDTO.setIdCardType(Integer.valueOf(jdXianXias.getGuardianInfoIdCardType()));
                            guardianInfoDTO.setIdCardNo(AesUtil.encrypt(jdXianXias.getIdCardNo(), key, ivStr));
                            guardianInfoDTO.setSex(Integer.valueOf(jdXianXias.getSex()));
                            data.setGuardianInfo(guardianInfoDTO);
                        }
                        SplJdDataDTO.SplJdSkuInfoDTO splJdSkuInfoDTO = new SplJdDataDTO.SplJdSkuInfoDTO();
                        splJdSkuInfoDTO.setSkuId(jdXianXias.getSkuId());
                        splJdSkuInfoDTO.setSkuName(jdXianXias.getSkuName());
                        splJdSkuInfoDTO.setGenericName(jdXianXias.getGenericName());
                        splJdSkuInfoDTO.setSkuNum(jdXianXias.getSkuNum());
                        splJdSkuInfoDTO.setSpec(jdXianXias.getSpec());
                        splJdSkuInfoDTO.setUnit(jdXianXias.getUnit());
                        splJdSkuInfoDTO.setAuthorizedNo(jdXianXias.getAuthorizedNo());
                        splJdSkuInfoDTO.setManufacturer(jdXianXias.getManufacturer());
                        splJdSkuInfoDTO.setDiseaseName(jdXianXias.getDiseaseName());
                        splJdSkuInfoDTO.setHealthAdvice(jdXianXias.getHealthAdvice());
                        splJdSkuInfoDTO.setSkuType(Integer.valueOf(jdXianXias.getSkuType()));
                        List<SplJdDataDTO.SplJdSkuInfoDTO> skuList = new ArrayList<>();
                        skuList.add(splJdSkuInfoDTO);
                        data.setSkuList(skuList);
                        ApiJDResult apiJDResult = iCodexJingDongWzService.interviewXianXiaData(data, finalOngoingCountUtmost);
                        if (apiJDResult.getCode() == 0) {
                            ApiJDDiagResult apiJDDiagResult = apiJDResult.getData();
                            String wzid = apiJDDiagResult.getDiagId();
                            jdXianXias.setInterrogationId(wzid);
                            jdXianXias.setSendStatue("1");
                            jdXianXiaService.updateById(jdXianXias);
                        } else {
                            jdXianXias.setSendStatue("1");
                            jdXianXias.setInterrogationId(apiJDResult.getMsg());
                            jdXianXiaService.updateById(jdXianXias);
                        }
                    }
                } catch (Exception e) {
                    jdXianXias.setSendStatue("1");
                    jdXianXias.setInterrogationId("数据异常月底排查");
                    jdXianXiaService.updateById(jdXianXias);
                }
            }
        }).start();
    }
}
