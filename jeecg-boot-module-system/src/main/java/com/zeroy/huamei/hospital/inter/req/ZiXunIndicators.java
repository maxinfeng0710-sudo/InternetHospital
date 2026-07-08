package com.zeroy.huamei.hospital.inter.req;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Data

public class ZiXunIndicators implements Serializable {
    private static final long serialVersionUID = 8876344836573681661L;
    private String organID;
    @NotNull
    private String organName;
    @NotNull
    private String bussID;
    @NotNull
    private String subjectCode;
    @NotNull
    private String subjectName;
    private String doctorId;
    @NotNull
    private String doctorCertID;
    private String doctorName;
    private String patientCertType;
    private String patientCertID;
    private String patientName;
    private Integer age;
    private String sex;
    private String mobile;
    private String consultationType;
    private String onsultationAttribute;
    private Date applyDate;
    private Date startDate;
    private Date endDate;
    private String paymentChannel;
    private Double consultationPrice;
    private String content;
    @NotNull
    private String answerFlag;
    private Date refuseTime;
    private String refuseReason;
    private String refuseType;
    private String processDataURL;
    @NotNull
    private Date updateTime;
    @NotNull
    private String unitID;
    private String deptID;
    private String deptName;
    private String birthday;

}