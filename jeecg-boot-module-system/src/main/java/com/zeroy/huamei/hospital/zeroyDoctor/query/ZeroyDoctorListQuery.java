package com.zeroy.huamei.hospital.zeroyDoctor.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class ZeroyDoctorListQuery implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "姓名")
    private String userName;

    @ApiModelProperty(value = "科室")
    private Long organizationId;

    @ApiModelProperty(value = "医院")
    private Long institutionId;

    @ApiModelProperty(value = "手机号")
    private String telephoneDesEncrypt;

    @ApiModelProperty(value = "是否启用")
    private Boolean isEnabled;

    @ApiModelProperty(value = "是否备案")
    private Boolean isBackUp;

    @ApiModelProperty(value = "审核状态")
    private String state;

    private String id;

    private String userCode;

    private List<String> label;

}
