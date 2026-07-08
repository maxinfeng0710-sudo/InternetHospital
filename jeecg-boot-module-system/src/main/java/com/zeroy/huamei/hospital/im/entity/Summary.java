package com.zeroy.huamei.hospital.im.entity;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class Summary {
    // 问诊ID
    @NotBlank(message = "quoteInterrogationId不可为空！")
    private String quoteInterrogationId;
    // 是否有效
    @NotNull(message = "isEnabled不可为空！")
    private Boolean isEnabled;
    // 专家建议
    //@NotBlank(message = "suggest不可为空！")
    private String suggest;
    // 主诉
    //@NotBlank(message = "mainStatement不可为空！")
    private String mainStatement;
    // 无效原因
    private String invalidReason;

}
