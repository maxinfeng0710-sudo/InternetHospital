package com.zeroy.huamei.hospital.rpc.shangHaiCA.dto;

import lombok.Data;

@Data
public class SealDTO {
    // 文档唯一编号
    private String document_no;
    // Mkey服务器UUID，可以理解为医生ID
    private String uuid;
    // 签章策略标识，上海CA提供
    private String seal_strategy_id;
    // base64后的签章图片
    private String picture;
    // base64后的pdf
    private String pdf;
    // 签名类型，取值：push
    private String sign_type;
    // 是否显示页码，取值：false
    private Boolean show_page;
    // 签章位置，取值：keyword
    private String type;
    // 签章位置信息
    private KeyWordDTO keyword;
    // 印章大小
    private SizeDTO size;
    // 透明度，1-10，数字越小透明度越高
    private Integer alpha;

    public SealDTO(){
        this.sign_type = "push";
        this.show_page = false;
        this.type = "keyword";
        this.keyword = new KeyWordDTO();
        this.size = new SizeDTO();
    }
}
