package com.zeroy.huamei.hospital.optometry.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zeroy.huamei.common.HttpUtil;
import com.zeroy.huamei.hospital.rpc.business.entity.BusinessSystemRpcLog;
import com.zeroy.huamei.hospital.rpc.business.service.IBusinessSystemRpcLogService;
import com.zeroy.huamei.hospital.optometry.dto.OptometryImportUserDTO;
import com.zeroy.huamei.hospital.optometry.entity.Optometry;
import com.zeroy.huamei.hospital.optometry.service.OptometryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author MXF
 * @date 2023/12/21
 */
@RestController
@RequestMapping("/optometry")
@RequiredArgsConstructor
@Slf4j
public class OptometryController {
    private final OptometryService optometryService;


    private final IBusinessSystemRpcLogService businessSystemRpcLogService;
    @Value("${optometry.cardTypeId}")
    private String OPTOMETRY_CARD_TYPE_ID;
    @Value("${business-system.url.optometry}")
    private String BUSINESS_URL_OPTOMETRY_URL;
    @GetMapping("/{wxId}")
    public Result<?> findWxIdOptometry(@PathVariable String wxId){
        log.info("获取眼科用户的卡号卡密");
       return Result.OK(optometryService.list(new LambdaQueryWrapper<Optometry>()
                .eq(Optometry::getWxId,wxId)
                .orderByDesc(Optometry::getPurchaseTime)));
    }


    @GetMapping
    public Result<?> getCard(){
        OptometryImportUserDTO dto = new OptometryImportUserDTO();
        dto.setCardTypeId(Integer.valueOf(OPTOMETRY_CARD_TYPE_ID));
        JSONObject response = HttpUtil.post(BUSINESS_URL_OPTOMETRY_URL, dto.toJSONString());
        BusinessSystemRpcLog log = BusinessSystemRpcLog.buildAddPatientLog(BUSINESS_URL_OPTOMETRY_URL, dto.toJSONString(), response);
        businessSystemRpcLogService.save(log);
        return Result.OK(response);
    }

}
