package com.zeroy.huamei.hospital.rpc.jingDong.dto.common;

import lombok.Data;

/**
 * 报关信息，港澳跨境涉及必填
 */
@Data
public class CustomsInfoDTO {
    // 是否文件，港澳跨境涉及必填，0：否 1：是
    private Integer fileTag;
    // 报关方式，港澳跨境涉及必填，1：正式报关   2：简易报关
    private String clearanceMode;

    public CustomsInfoDTO() {
        this.fileTag = 0;
        this.clearanceMode = "2";
    }

}
