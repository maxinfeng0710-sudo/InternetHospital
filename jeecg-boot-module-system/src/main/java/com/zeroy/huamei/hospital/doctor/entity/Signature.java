package com.zeroy.huamei.hospital.doctor.entity;

import lombok.Data;

@Data
public class Signature {

    private String userId;//医生主键
    private String pType;//处方类型 1：中药；2：西药
    private String pNumber;//处方编号
    private String pin;
    private String entityId;
    private String toSigner;//时间戳
    private String requestId;
    private String UserAccount;
    private String UserPwd;
    private Integer type;
}
