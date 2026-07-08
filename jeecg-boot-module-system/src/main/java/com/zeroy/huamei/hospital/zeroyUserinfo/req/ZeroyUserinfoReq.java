package com.zeroy.huamei.hospital.zeroyUserinfo.req;

import lombok.Data;

@Data
public class ZeroyUserinfoReq {

    /**
     * 登录账号
     */
    private String userAccount;


    /**
     * 用户名称
     */
    private String userName;


    /**
     * 科室ID
     */
    private Long organizationId;
}
