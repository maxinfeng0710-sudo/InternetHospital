package com.zeroy.huamei.hospital.rpc.business.dto;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.annotation.JSONField;
import com.zeroy.huamei.common.DESUtil;
import com.zeroy.huamei.hospital.im.entity.Summary;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import lombok.Data;

import java.util.Date;

@Data
public class PictureSummaryDTO {
    // 综合业务系统会员卡号
    private String cardNumber;
    // 综合业务系统专家建议
    @JSONField(name = "conRemak")
    private String conRemark;
    // 综合业务系统主诉
    private String conMain;
    // 问诊开始时间
    private Date conBegin;
    // 问诊结束时间
    private Date conEnd;
    // 综合业务系统客户ID
    private String userId;
    // 综合业务系统客户手机号
    private String phone;
    // 时间戳
    private Long timestamp;
    // 时间戳签名
    private String sign;

    public PictureSummaryDTO(){}

    public PictureSummaryDTO(QuoteInterrogation quoteInterrogation, Summary summary){
        this.cardNumber = quoteInterrogation.getBusinessCardNumber();
        this.conRemark = summary.getSuggest();
        this.conMain = summary.getMainStatement();
        this.conBegin = quoteInterrogation.getCreateTime();
        this.conEnd = new Date();
        this.userId = quoteInterrogation.getBusinessUserId();
        this.timestamp = System.currentTimeMillis();
        this.sign = DESUtil.encrypt(this.timestamp.toString());
    }

    public String toJSONString() {
        return JSONObject.toJSONString(this);
    }

    public static void main(String[] args) {
        PictureSummaryDTO dto = new PictureSummaryDTO();
        dto.setConRemark("123");
        System.out.println(dto.toJSONString());
    }
}
