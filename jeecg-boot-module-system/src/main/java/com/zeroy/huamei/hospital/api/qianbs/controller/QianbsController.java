package com.zeroy.huamei.hospital.api.qianbs.controller;

import com.zeroy.huamei.hospital.api.common.aop.annotation.RpcLog;
import com.zeroy.huamei.hospital.api.common.dto.ApiResult;
import com.zeroy.huamei.hospital.api.jiuzt.dto.ProductSyncParam;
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
@Api(tags = "仟佰岁API接口")
@RestController
@AllArgsConstructor
@RequestMapping("/api")
@Slf4j
public class QianbsController {

    /**
     * 1.标品更新消息订阅
     *
     * @param param
     * @return
     */
     @PostMapping("/medical")
     @RpcLog(value = "标品更新消息订阅")
     public ApiResult syncMedicine(@RequestBody ProductSyncParam param){

         return ApiResult.success();
     }

}
