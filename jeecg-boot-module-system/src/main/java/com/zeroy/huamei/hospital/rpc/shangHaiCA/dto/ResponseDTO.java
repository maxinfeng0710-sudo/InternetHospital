package com.zeroy.huamei.hospital.rpc.shangHaiCA.dto;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import lombok.Data;

@Data
public class ResponseDTO {
    private Integer code;
    private String msg;
    private String documentNo;
    private String pdf;

    public ResponseDTO(JSONObject json){
        if(json==null){
            return;
        }
        this.code = json.getInteger("ret_code");
        this.msg = json.getString("ret_msg");
        this.documentNo = json.getString("document_no");
        this.pdf = json.getString("pdf");
    }

    public ResponseDTO(JSONObject json,String type){
        if(json==null){
            this.code = 500;
            this.msg = "请联系系统管理员";
        } else {
            String ret = json.getString("ret");
            this.code = StringUtils.isBlank(ret) ? 500 : "success".equals(ret) ? 200 : 500;
            this.msg = json.getString("msg");
        }
    }
}
