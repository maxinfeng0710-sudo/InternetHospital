package com.zeroy.huamei.hospital.doctor.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
public class DoctorDetailVO {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    private String certNumber;
    private String userAccount;
    private String doctorName;
    private Integer userType;
    private String telephone;
    private String idCard;
    private Boolean isOpenPhone;
    private Boolean isOpenVideo;
    private Boolean isEnabled;
    private String institutionName;
    private String organizationName;
    private String avatar;
    private String professionalTitle;
    private String briefIntroduction;
    private String specialty;
    private String scgedule;
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date birthday;
    private String sex;
    private Boolean isGp;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long organizationId;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long institutionId;
    private Boolean isPharmacist;

    @ApiModelProperty(value = "是否开启眼科审核权限")
    private Integer isOphthalmologyJurisdiction;
    /**
     * 派单状态：1-在线；0-离线
     */
    private Integer dispatchesStatus;
    @ApiModelProperty(value = "是否开通图文问诊")
    private Boolean isOpenGraphic;
}
