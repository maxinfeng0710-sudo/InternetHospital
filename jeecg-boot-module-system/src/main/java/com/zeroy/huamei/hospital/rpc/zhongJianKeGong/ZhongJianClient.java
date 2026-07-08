package com.zeroy.huamei.hospital.rpc.zhongJianKeGong;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.zeroy.huamei.hospital.rpc.jiuzt.service.IRequestLogService;
import com.zeroy.huamei.hospital.rpc.zhongJianKeGong.dto.ConsumeNotifyDTO;
import com.zeroy.huamei.hospital.rpc.zhongJianKeGong.util.SignUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ZhongJianClient {

    private final IRequestLogService requestLogService;

    @Value("${zhongJian.client-code}")
    private String clientCode;

    @Value("${zhongJian.api-host}")
    private String apiHost;

    private final String consumeNotifyUrl = "/service_api/open/order/trade_service_order/serviceFinishNotify.do";

    public void consumeNotify(ConsumeNotifyDTO dto) {
        String nonce = UUID.randomUUID().toString();
        long timestamp = System.currentTimeMillis() / 1000;
        String sign = SignUtil.sign(clientCode, nonce, timestamp);

        String url = apiHost
                + consumeNotifyUrl
                + "?u-clientCode=" + clientCode
                + "&u-nonce=" + nonce
                + "&u-sign=" + sign
                + "&u-signType=md5"
                + "&u-timestamp=" + timestamp;

        log.info("url:{}", url);
        String body = JSONObject.toJSONString(dto);
        log.info("body:{}", body);
        String responseStr = HttpUtil.post(url, body);
        if (StrUtil.isBlank(responseStr) || !(JSON.parse(responseStr) instanceof JSONObject)) {
            requestLogService.saveZhongJianLog(url, body, responseStr, false);
            log.error("中建用户消费权益使用服务通知接口调用失败，{}", responseStr);
        }
        JSONObject response = JSON.parseObject(responseStr);
        if (response.getIntValue("status") == 1) {
            requestLogService.saveZhongJianLog(url, body, responseStr, true);
            log.info("中建接口调用成功：{}", responseStr);
        } else {
            requestLogService.saveZhongJianLog(url, body, responseStr, false);
            log.error("中建接口调用失败：{}", responseStr);
        }
    }

}
