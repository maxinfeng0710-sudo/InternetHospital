package com.zeroy.huamei.hospital.rpc.business.dto;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

@Data
public class VideoSummaryDTO {
    // 综合业务系统客户ID
    private String userId;
    // 时间戳
    private Long timestamp;
    // 时间戳签名
    private String sign;
    // 综合业务系统客户卡号
    private String cardNumber;
    // 综合业务系统医生手机号
    private String doctorTelephone;
    // 医生建议
    private String suggest;
    // 本次问诊是否有效
    private Boolean isEnabled;
    // 综合业务系统video_record表ID
    private String videoId;
    // 无效原因
    private String invalidReason;
    // 综合业务系统患者ID
    private String patientId;

    public String toJSONString() {
        return JSONObject.toJSONString(this);
    }
}
