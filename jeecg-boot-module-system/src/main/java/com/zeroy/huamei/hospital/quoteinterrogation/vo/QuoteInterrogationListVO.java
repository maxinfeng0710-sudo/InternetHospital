package com.zeroy.huamei.hospital.quoteinterrogation.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

@Data
public class QuoteInterrogationListVO implements Serializable {
    private static final long serialVersionUID = 1L;


    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    // 问诊类型
    private Integer interrogationType;

    // 患者ID
    @JsonSerialize(using = ToStringSerializer.class)
    private Long personId;

    // 患者姓名
    private String name;

    // 问题
    private String interrogationQuestion;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date createTime;

    // 医生姓名
    private String userName;
    // 接诊时间
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date receiveTime;
    // 就诊人身份证
    private String idCard;
    // 就诊人性别
    private String sex;
}
