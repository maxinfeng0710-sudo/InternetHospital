package com.zeroy.huamei.hospital.codex.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

@Data
public class CodexQiChengXingUploadImage {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long baseId;
    private String generalName;
    private String spec;
    private String productArea;
}
