package com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.dto;

import lombok.Data;


//问诊数据
@Data
public class SplYlReqDTO {

    private String channelNo;

    private SplYlDataDTO data;

    private String requestId;

    private String sign;

    private String timeStamp;
}

