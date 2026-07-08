package com.zeroy.huamei.hospital.patient.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
public class QuestionVO {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    private String question;
    private String patientName;
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long doctorId;
    private Integer lookNumber;
    private Integer answerNumber;
    private String answerText;
    private String doctorName;
    private String professionalTitle;
    private String organizationName;
    private String hospitalName;
    private String doctorAvatar;
}
