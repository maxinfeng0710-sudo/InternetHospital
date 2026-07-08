package com.zeroy.huamei.hospital.rpc.shangHaiCA.dto;

import lombok.Data;

@Data
public class KeyWordDTO {
    // 关键字位置，使用URLEncode传输
    private String content;
    // 左下角为原点，最大50000
    private Integer x;
    // 左下角为原点，最大50000
    private Integer y;
    // 页码，从1开始
    private Integer page;
}
