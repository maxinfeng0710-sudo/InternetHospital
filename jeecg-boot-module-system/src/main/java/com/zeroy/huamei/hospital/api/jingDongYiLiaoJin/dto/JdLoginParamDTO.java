package com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.dto;

import lombok.Data;


//加密URL联登
@Data
public class JdLoginParamDTO {

    private String userId;

    private String diagId;

    private String timestamp;

    private String requestId;

    private String token;
}

