package com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.resp;

import lombok.Data;

import java.io.Serializable;

@Data
public class ApiJDDiagResult implements Serializable {

    //合作方问诊单
    private String diagId;

    //问诊单详情的加密url
    private String diagUrl;


}
