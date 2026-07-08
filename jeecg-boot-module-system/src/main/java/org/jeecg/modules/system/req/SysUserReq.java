package org.jeecg.modules.system.req;

import lombok.Data;

@Data
public class SysUserReq {

    /**
     * 登录账号
     */
    private String username;


    /**
     * 性别（1：男 2：女）
     */
    private Integer sex;
}
