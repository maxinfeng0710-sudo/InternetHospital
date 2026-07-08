package com.zeroy.huamei.hospital.quoteinterrogation.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 医生端一问一答
 */
@Data
public class QuickQuestionCardVO {
    // 问诊记录表ID
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    // 就诊人姓名
    private String patientName;
    // 问诊内容
    private String question;
    // 问诊创建时间
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    // 接诊医生ID
    @JsonSerialize(using = ToStringSerializer.class)
    private Long doctorId;
    // 查看次数
    private Integer lookNumber;
    // 接诊医生姓名
    private String doctorName;
    // 接诊医生职称
    private String doctorProfessionalTitle;
    // 接诊医生部门名
    private String organizationName;
    // 接诊医生医院名
    private String hospitalName;
    // 医生头像
    private String avatar;
    private String answerText;
    private Integer answerNumber;
}

