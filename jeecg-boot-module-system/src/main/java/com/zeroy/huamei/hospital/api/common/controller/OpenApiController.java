package com.zeroy.huamei.hospital.api.common.controller;

import com.zeroy.huamei.hospital.api.common.aop.annotation.RpcLog;
import com.zeroy.huamei.hospital.api.common.aop.annotation.SecurityParameter;
import com.zeroy.huamei.hospital.api.common.dto.OpenApiResult;
import com.zeroy.huamei.hospital.api.common.dto.yanxiaoyi.MedicalReport;
import com.zeroy.huamei.hospital.api.common.dto.yanxiaoyi.exam.SelectedExam;
import com.zeroy.huamei.hospital.api.common.service.impl.OpenApiServiceImpl;
import com.zeroy.huamei.hospital.api.common.dto.OpenApiResultWithData;
import com.zeroy.huamei.hospital.api.common.dto.drugstore.DrugsDTO;
import com.zeroy.huamei.hospital.api.common.dto.wechatPay.OpenApiPayRequestDTO;
import com.zeroy.huamei.hospital.api.qianbs.service.QianbsService;
import io.swagger.annotations.Api;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Api(tags = "openApi")
@RestController
@RequestMapping("/openApi")
@Slf4j
@RequiredArgsConstructor
public class OpenApiController {

    private final QianbsService qianbsService;
    private final OpenApiServiceImpl openApiService;

    /**
     * 药房药品信息变更通知
     */
    @SecurityParameter
    @RpcLog("药房药品信息变更通知")
    @PostMapping(value = "/drugSync")
    public OpenApiResult drugSync(@RequestBody DrugsDTO drugs) {
        log.info(drugs.toString());
        qianbsService.t();
        return OpenApiResult.success();
    }


    @SecurityParameter
    @RpcLog("眼小医数据接收")
    @PostMapping("/receiveData")
    public OpenApiResult yanxiaoyiUser(@RequestBody MedicalReport data){
        log.info("眼小医接口数据:{}",data.toString());
        return openApiService.yanXiaoYiReceiveData(data);
    }


    /**
     * 三方支付到浩瀚众康
     */
    @SecurityParameter
    @RpcLog("三方支付到浩瀚众康")
    @PostMapping(value = "/wechatPay")
    public OpenApiResult wechatPay(@RequestBody OpenApiPayRequestDTO payRequest) {
        log.info(payRequest.toString());

        return OpenApiResultWithData.success("123");
    }

}
