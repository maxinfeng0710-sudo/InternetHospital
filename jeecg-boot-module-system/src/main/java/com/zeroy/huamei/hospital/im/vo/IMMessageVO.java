package com.zeroy.huamei.hospital.im.vo;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;

import java.util.Date;

@Data
public class IMMessageVO {

    private String name;
    private String avatar;
    private Integer type;
    private String message;
    private Date time;
    private Boolean isDr;

    public Object getMessage(){
        if (type == 4 && StrUtil.isNotBlank(message)) {
            return JSONObject.parseObject(message);
        }
        return message;
    }

}
