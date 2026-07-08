package com.zeroy.huamei.hospital.familyfiles.dto;

import com.alibaba.fastjson.JSONObject;
import com.zeroy.huamei.common.DESUtil;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class InsuranceCalcRequestDTO {

    // 疾病是否需要保险赔付
    private Boolean diseaseCalcInsurance;
    // 患者名，判断是否本人
    private String patientName;
    // 1-视频；2-图文
    private Integer type;
    // 处方总价
    private BigDecimal medicalTotalAmount;
    // 物流总价
    private BigDecimal expressTotalAmount;
    // 时间戳
    private Long timestamp;
    // 时间戳签名
    private String sign;

    private String token;

    public String toJSONString() {
        return JSONObject.toJSONString(this);
    }

    public InsuranceCalcRequestDTO(){}

    public InsuranceCalcRequestDTO(String token,
                                   String patientName,
                                   Integer type,
                                   BigDecimal medicalAmount,
                                   BigDecimal expressAmount,
                                   String disease){
        this.patientName = patientName;
        // 互联网医院与业务系统问诊类型字典不一致
        this.type = type == 1? 2 : 1;
        this.medicalTotalAmount = medicalAmount;
        this.expressTotalAmount = expressAmount;
        this.timestamp = System.currentTimeMillis();
        this.sign = DESUtil.encrypt(this.timestamp.toString());
        this.token = token;
        if ("其他不赔付疾病".equals(disease)) {
            this.diseaseCalcInsurance = false;
        } else {
            this.diseaseCalcInsurance = true;
        }
    }

    public InsuranceCalcRequestDTO(String token,
                                   BigDecimal medicalAmount,
                                   BigDecimal expressAmount){
        this.medicalTotalAmount = medicalAmount;
        this.expressTotalAmount = expressAmount;
        this.timestamp = System.currentTimeMillis();
        this.sign = DESUtil.encrypt(this.timestamp.toString());
        this.token = token;
        this.diseaseCalcInsurance = true;
    }

}
