package com.zeroy.huamei.hospital.api.weiBao.controller;

import com.zeroy.huamei.hospital.api.common.aop.annotation.RpcLog;
import com.zeroy.huamei.hospital.api.common.aop.annotation.SecurityParameter;
import com.zeroy.huamei.hospital.api.common.dto.ApiResult;
import com.zeroy.huamei.hospital.api.common.entity.OpenApiChannel;
import com.zeroy.huamei.hospital.api.common.exception.OpenApiException;
import com.zeroy.huamei.hospital.api.common.service.IOpenApiChannelService;
import com.zeroy.huamei.hospital.api.weiBao.dto.DeliverySyncDTO;
import com.zeroy.huamei.hospital.api.weiBao.dto.DeliveryTraceDTO;
import com.zeroy.huamei.hospital.api.weiBao.dto.PayNotifyDTO;
import com.zeroy.huamei.hospital.codex.service.ICodexWeibaoService;
import com.zeroy.huamei.shop.dto.InvoiceDataDTO;
import com.zeroy.huamei.shop.service.IShopOrderService;
import com.zeroy.huamei.shop.service.InvoiceInformationService;
import io.swagger.annotations.Api;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * @author jyc
 */
@Api(tags = "微保API接口")
@RestController
@AllArgsConstructor
@RequestMapping("/api/weiBao")
@Slf4j
public class WeiBaoController {

    private final ICodexWeibaoService codexWeibaoService;
    private final IShopOrderService shopOrderService;
    private final IOpenApiChannelService openApiChannelService;
    private final InvoiceInformationService invoiceDataService;

    ///**
    // * 药品信息变更通知
    // */
    //@SecurityParameter
    //@RpcLog("药品信息变更通知")
    //@PostMapping("/standardProductUpdate")
    //public ApiResult standardProductUpdate(@RequestBody StandardProductDTO dto) throws Exception {
    //    log.info("进入药品信息变更通知接口-------------------------");
    //    log.info("StandardProductDTO：{}", dto);
    //    codexWeibaoService.standardProductUpdate(dto);
    //    return ApiResult.success();
    //}

    /**
     * 物流信息推送
     */
    @SecurityParameter
    @RpcLog("物流信息推送")
    @PostMapping("/deliverySync")
    public ApiResult deliverySync(@RequestBody DeliverySyncDTO dto) throws OpenApiException {
        log.info("进入物流信息推送接口-------------------------");
        log.info("DeliverySyncDTO：{}", dto);
        OpenApiChannel channel = openApiChannelService.getByAppId(dto.getAppId());

        codexWeibaoService.deliverySync(dto);
        return ApiResult.success();
    }

    /**
     * 配送轨迹推送
     */
    @SecurityParameter
    @RpcLog("配送轨迹推送")
    @PostMapping("/deliveryTrace")
    public ApiResult deliveryTrace(@RequestBody DeliveryTraceDTO dto) throws OpenApiException {
        log.info("进入配送轨迹推送接口-------------------------");
        log.info("DeliveryTraceDTO：{}", dto);
        OpenApiChannel channel = openApiChannelService.getByAppId(dto.getAppId());

        codexWeibaoService.deliveryTrace(dto);
        return ApiResult.success();
    }

    /**
     * 支付成功推送
     */
    @RpcLog("支付成功推送")
    @PostMapping("/payNotify/{type}")
    public ApiResult payNotify(@PathVariable("type") String type,
                               PayNotifyDTO dto) {
        log.info("进入微保支付成功推送接口-------------------------");
        log.info("PayNotifyDTO：{}", dto);
        if (type.equals("prescription")) {
            codexWeibaoService.prescriptionPayNotify(dto);
        } else if (type.equals("shop")) {
            shopOrderService.shopPayNotify(dto);
        }
        //异步处理发票发送
        new Thread(()->{
            InvoiceDataDTO invoiceDataDTO = new InvoiceDataDTO();
            invoiceDataDTO.setSendType(InvoiceDataDTO.FP_WBFP);
            invoiceDataDTO.setHuameiOrderId(dto.getPayOrderNo());
            invoiceDataService.notificationInvoices(invoiceDataDTO);
        }).start();
        return ApiResult.success();
    }


}
