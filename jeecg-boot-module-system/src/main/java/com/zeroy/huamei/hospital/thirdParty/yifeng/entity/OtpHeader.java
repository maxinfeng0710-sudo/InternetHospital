package com.zeroy.huamei.hospital.thirdParty.yifeng.entity;

import lombok.Data;
import java.util.Date;

@Data
public class OtpHeader {
    private String accessKeyId;
    private String signature;
    private String contentMd5;
    private String contentType;
    private Date date;
    private String apiVersion;
}
