package com.zeroy.huamei.hospital.log.entity;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * @author lty
 */
@Data
@TableName("call_log")
public class CallLog {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 被叫手机号
     */
    private String phone;

    /**
     * 被叫姓名
     */
    private String name;

    /**
     * 语音信息
     */
    private String msg;

    /**
     * 容联七陌返回值
     */
    private String response;

    /**
     * 是否成功
     */
    private Boolean isSuccess;

    /**
     * 拨号时间
     */
    private Date callTime;

    /**
     * 创建时间
     */
    private Date createTime;

    public CallLog(String phone, String name, String msg, Date callTime, JSONObject response) {
        this.phone = phone;
        this.name = name;
        this.msg = msg;
        this.callTime = callTime;
        if (response != null) {
            this.response = response.toJSONString();
            isSuccess = response.containsKey("Succeed") && response.getBooleanValue("Succeed");
        }else{
            isSuccess = false;
        }
        this.createTime = new Date();
    }


}
