package com.zeroy.huamei.hospital.rpc.nuanWa;

import com.alibaba.fastjson.JSONObject;
import com.zeroy.huamei.hospital.rpc.jiuzt.service.IRequestLogService;
import com.zeroy.huamei.hospital.rpc.jiuzt.util.HttpsUtil;
import com.zeroy.huamei.hospital.rpc.nuanWa.dto.BizContentDTO;
import com.zeroy.huamei.hospital.rpc.nuanWa.dto.NuanWaReimbursementDTO;
import com.zeroy.huamei.hospital.rpc.nuanWa.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class NuanWaClient {

    private final IRequestLogService requestLogService;

    @Value("${nuanwa.reimbursement-url}")
    private String REIMBURSEMENT_URL;

    @Value("${nuanwa.app-key}")
    private String APP_KEY;

    @Value("${nuanwa.app-secret}")
    private String APP_SECRET;

    private final String SUCCESS_KEY = "code";

    public void reimbursement(BizContentDTO bizContent) throws Exception {
        log.info("暖哇接口：报销配置接口调用");
        // 构建参数
        NuanWaReimbursementDTO dto = new NuanWaReimbursementDTO();
        dto.setAppKey(APP_KEY);
        dto.setTimestamp(System.currentTimeMillis());

        dto.setSignValue(SecurityUtils.generateSign(bizContent, dto.getTimestamp(), APP_SECRET));
        dto.setBizContent(SecurityUtils.encryptAES(bizContent, APP_SECRET));

        JSONObject param = JSONObject.parseObject(JSONObject.toJSONString(dto));
        // 拼接url
        String url = REIMBURSEMENT_URL;
        // 发起请求
        JSONObject result = HttpsUtil.httpsPostJson(url, param);
        log.info("暖哇接口：报销配置接口返回：{}", result.toJSONString());
        // 数据处理
        if ("0".equals(result.getString(SUCCESS_KEY))) {
            // 保存请求日志
            requestLogService.saveNuanWaLog(url, param.toJSONString(), result.toJSONString(), true);
            log.info(result.toJSONString());
        } else {
            // 保存请求日志
            requestLogService.saveNuanWaLog(url, param.toJSONString(), result.toJSONString(), false);
            log.error(result.toJSONString());
            throw new Exception(result.getString("msg"));
        }
    }

}

