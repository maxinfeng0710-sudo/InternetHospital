package com.zeroy.huamei.hospital.im.entity;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import lombok.Data;

import java.io.Serializable;

/**
 * @Description: IM
 * @Author: zeroy-cloud
 * @Date:   2021-07-04
 * @Version: V1.0
 */
@Data
public class IMEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    private String mine;
    private String friend;
    private String userfy;
    private String source;
    private String hospitalid;
    private String wzid;
    private String userType; //1：患者 2：医生
    
    private String channel;
    private Integer timing;
    
    private String messageid;
    private String msgcontent;
    
    private String message;
    // 1-文本消息；2-语音消息；3-视频消息
    private Integer msgType;
    
    public JSONObject getMessageObj() {
    	if(StringUtils.isNotBlank(message)) {
    		return JSONObject.parseObject(message);
    	}
    	return null;
    }
}
