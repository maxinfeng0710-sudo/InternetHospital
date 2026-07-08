package com.zeroy.huamei.hospital.api.qiChengXing.controller;

import com.zeroy.huamei.hospital.api.common.aop.annotation.Limit;
import com.zeroy.huamei.hospital.api.common.aop.annotation.RpcLog;
import com.zeroy.huamei.hospital.api.common.aop.annotation.SecurityParameter;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.resp.ApiJDResult;
import com.zeroy.huamei.hospital.codex.service.ICodexJingDongWzService;
import com.zeroy.huamei.hospital.codex.service.ICodexQiChengXingService;
import com.zeroy.huamei.hospital.codex.service.ICodexYuanLiService;
import io.swagger.annotations.Api;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author qyw
 */
@Api(tags = "原力API接口")
@RestController
@AllArgsConstructor
@RequestMapping("/api/qichengxing")
@Slf4j
public class QiChengXingController {

    private final ICodexJingDongWzService iCodexJingDongWzService;
    private final ICodexQiChengXingService codexQiChengXingService;



    /**
     * 启程星问诊数据同步
     */
    @RpcLog("启程星问诊数据同步")
    @PostMapping("/theForceinterviewData")
    @Limit(key = "theForceinterviewData", permitsPerSecond = 10, timeout = 1000 , msg = "当前排队人数较多，请稍后再试！")
    public ApiJDResult theForceinterviewData(@RequestBody String data) throws Exception {
        log.info("启程星问诊数据同步-------------------------");
        log.info("theForceinterviewData：{}", data);
        return iCodexJingDongWzService.qcxTheForceinterviewData(data);
    }

    /**
     * 商品上下架同步
     */
    @SecurityParameter
    @RpcLog("商品上下架同步")
    @PostMapping("/upAndDownYiLianShelves")
    public ApiJDResult upAndDownYiLianShelves(@RequestBody String data) {
        codexQiChengXingService.upAndDownYiLianShelves(data);
        return ApiJDResult.success(null);
    }
}
