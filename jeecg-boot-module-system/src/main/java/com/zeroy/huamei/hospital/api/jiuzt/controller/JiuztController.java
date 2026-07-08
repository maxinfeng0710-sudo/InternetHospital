package com.zeroy.huamei.hospital.api.jiuzt.controller;

import com.zeroy.huamei.hospital.api.common.aop.annotation.RpcLog;
import com.zeroy.huamei.hospital.api.common.dto.ApiResult;
import com.zeroy.huamei.hospital.api.jiuzt.dto.DeliverySyncParam;
import com.zeroy.huamei.hospital.api.jiuzt.dto.ProductSyncParam;
import com.zeroy.huamei.hospital.api.jiuzt.service.IJiuztService;
import io.swagger.annotations.Api;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author lty
 */
@Api(tags = "九州通API接口")
@RestController
@AllArgsConstructor
@RequestMapping("/api")
@Slf4j
public class JiuztController {

    private final IJiuztService service;

    /**
     * 1.标品更新消息订阅
     *
     * @param param
     * @return
     */
     @PostMapping("/item/standardProductSync")
     @RpcLog(value = "标品更新消息订阅")
     public ApiResult syncMedicine(@RequestBody ProductSyncParam param){
         ApiResult.CodeEnum code = service.syncMedicine(param);
         if (code == ApiResult.CodeEnum.SUCCESS) {
             return ApiResult.success();
         } else {
             return ApiResult.fail(code);
         }
     }

    /**
     * 2.订单发货信息同步
     *
     * @param param
     * @return
     */
    @PostMapping("/order/orderDeliverySync")
    @RpcLog(value = "非加急送订单快递信息同步")
    public ApiResult syncLogistics(@RequestBody DeliverySyncParam param){
        ApiResult.CodeEnum code = service.syncLogistics(param);
        if (code == ApiResult.CodeEnum.SUCCESS) {
            return ApiResult.success();
        } else {
            return ApiResult.fail(code);
        }
    }
}
