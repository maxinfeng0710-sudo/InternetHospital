package com.zeroy.huamei.hospital.api.yiLian.controller;

import com.zeroy.huamei.hospital.api.common.aop.annotation.Limit;
import com.zeroy.huamei.hospital.api.common.aop.annotation.RpcLog;
import com.zeroy.huamei.hospital.api.common.aop.annotation.SecurityParameter;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.resp.ApiJDResult;
import com.zeroy.huamei.hospital.codex.service.ICodexJingDongWzService;
import com.zeroy.huamei.hospital.codex.service.ICodexYuanLiService;
import io.swagger.annotations.Api;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * @author qyw
 */
@Api(tags = "原力API接口")
@RestController
@AllArgsConstructor
@RequestMapping("/api/yuanli")
@Slf4j
public class YuanLiController {

    private final ICodexJingDongWzService iCodexJingDongWzService;
    private final ICodexYuanLiService codexYuanLiService;



    /**
     * 原力问诊数据同步
     */
    @RpcLog("原力问诊数据同步")
    @PostMapping("/theForceinterviewData")
    @Limit(key = "theForceinterviewData", permitsPerSecond = 10, timeout = 1000 , msg = "当前排队人数较多，请稍后再试！")
    public ApiJDResult theForceinterviewData(@RequestBody String data) throws Exception {
        log.info("原力问诊数据同步-------------------------");
        log.info("theForceinterviewData：{}", data);
        return iCodexJingDongWzService.theForceinterviewData(data);
    }

    /**
     * 商品上下架同步
     */
    @SecurityParameter
    @RpcLog("商品上下架同步")
    @PostMapping("/upAndDownYiLianShelves")
    public ApiJDResult upAndDownYiLianShelves(@RequestBody String data) {
        codexYuanLiService.upAndDownYiLianShelves(data);
        return ApiJDResult.success(null);
    }
}
