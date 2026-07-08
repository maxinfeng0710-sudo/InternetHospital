package com.zeroy.huamei.hospital.api.jiuzt.util;

import lombok.Data;

/**
 * @author lty
 */
@Data
public class SignRequestDTO {
    private String cmd;
    private String platform;
    private String source;
    private Long timestamp;
    private String operator;
    private String body;
}
