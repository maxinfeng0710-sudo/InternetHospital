package org.jeecg.modules.system.req;

import lombok.Data;

@Data
public class SysDictReq {

    /**
     * 字典编码
     */
    private String dictCode;

    /**
     * 字典名称
     */
    private String dictName;
}
