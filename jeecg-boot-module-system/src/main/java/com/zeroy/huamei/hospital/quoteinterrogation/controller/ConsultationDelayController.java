package com.zeroy.huamei.hospital.quoteinterrogation.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zeroy.huamei.hospital.quoteinterrogation.bo.ConsultationDelayBO;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.ConsultationDelay;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IConsultationDelayService;
import com.zeroy.huamei.hospital.quoteinterrogation.vo.ConsultationDelayVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * @Description: 患者咨询延期
 * @Author: jeecg-boot
 * @Date:   2024-10-22
 * @Version: V1.0
 */
@Api(tags = "患者咨询延期")
@RestController
@RequestMapping("/consultationDelay")
@Slf4j
public class ConsultationDelayController {
    @Autowired
    private IConsultationDelayService iConsultationDelayService;

    /**
     * 分页列表查询
     *
     * @param consultationDelay
     * @return
     */
    @AutoLog(value = "患者咨询延期查询")
    @ApiOperation(value="患者咨询延期查询", notes="患者咨询延期查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(ConsultationDelayVO consultationDelay) {
        ConsultationDelayBO consultationDelayBO = new ConsultationDelayBO();
        List<ConsultationDelay> consultationDelayList =iConsultationDelayService.list(new LambdaQueryWrapper<ConsultationDelay>().eq(ConsultationDelay::getQuoteInterrogationId, consultationDelay.getQuoteInterrogationId()));
        if(consultationDelayList.size() > 0){
            consultationDelayBO.setDurationCount(2 - consultationDelayList.size());
        } else {
            consultationDelayBO.setDurationCount(2);
        }
        return Result.OK(consultationDelayBO);
    }


    /**
     *   添加
     *
     * @param consultationDelay
     * @return
     */
    @AutoLog(value = "患者咨询延期-添加")
    @ApiOperation(value="患者咨询延期-添加", notes="患者咨询延期-添加")
    @PostMapping(value = "/add")
    public Result<?> add(@RequestBody ConsultationDelay consultationDelay) {
    	try {
            List<ConsultationDelay> consultationDelayList =iConsultationDelayService.list(new LambdaQueryWrapper<ConsultationDelay>().eq(ConsultationDelay::getQuoteInterrogationId, consultationDelay.getQuoteInterrogationId()));
            if(consultationDelayList.size() > 2){
                return Result.error("问诊延期已达到最大值");
            }
            iConsultationDelayService.save(consultationDelay);
    	} catch (Exception e) {
    		e.printStackTrace();
    		return Result.error(e.getMessage());
    	}
    	return Result.OK("添加成功！");
    }


}
