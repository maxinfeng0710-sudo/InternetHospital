package com.zeroy.huamei.hospital.inter.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
public class RecipeIndicators implements Serializable {

    private static final long serialVersionUID = -6514632888909470030L;
    private String organID;
    private String organName;
    private String hosCode;
    private String hosName;
    @NotNull
    private String bussID;
    private String bussSource;
    @NotNull
    private String originalDiagnosis;
    @NotNull
    private String subjectCode;
    private String subjectName;
    private String deptID;
    private String deptName;
    private String doctorId;
    @NotNull
    private String doctorCertID;
    private String doctorName;
    private String auditDoctorId;
    @NotNull
    private String auditDoctorCertID;
    private String auditDoctor;
    private Date checkDate;
    private String patientCardType;
    @NotNull
    private String patientCertID;
    private String patientName;
    private Integer age;
    private String sex;
    private String mobile;
    private String costType;
    private String cardType;
    private String cardNo;
    private String guardianCertID;
    private String guardianName;
    private String guardianMobile;
    private String allergyInfo;
    private String diseasesHistory;
    @NotNull
    private String recipeUniqueID;
    @NotNull
    private String recipeID;
    private String recipeRecordNo;
    private String rationalFlag;
    private String rationalDrug;
    @JsonProperty("CAInfo")
    private String CAInfo;
    private String recipeFileId;
    private String medicalFileId;
    private String icdCode;
    private String icdName;
    private String recipeType;
    private Integer packetsNum;
    @NotNull
    private Date datein;
    private Integer effectivePeriod;
    private Date startDate;
    private Date endDate;
    private Double totalFee;
    private String isPay;
    private String tradeNo;
    private String recipeStatus;
    private String verificationStatus;
    private Date verificationTime;
    @NotNull
    private Date updateTime;
    private List<RecipeDetailIndicators> orderList;
    @NotNull
    private String unitID;
    private String outTradeNo;
    private Date payTime;

}
