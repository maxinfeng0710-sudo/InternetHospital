package com.zeroy.huamei.hospital.zeroyDoctor.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Description: 首页推荐医生信息
 */
@Data
public class ZeroyDoctorTopVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "医生ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    @ApiModelProperty(value = "医生类别")
    private Integer userType;
    @ApiModelProperty(value = "是否全科医生")
    private Boolean isGp;
    @ApiModelProperty(value = "医生姓名")
    private String doctorName;
    @ApiModelProperty(value = "身份证号")
    private String idCard;
    @ApiModelProperty(value = "年龄")
    private Integer age;
    @ApiModelProperty(value = "性别")
    private String sex;
    @ApiModelProperty(value = "职称")
    private String professionalTitle;
    @ApiModelProperty(value = "简介")
    private String briefIntroduction;
    @ApiModelProperty(value = "擅长")
    private String specialty;
    @ApiModelProperty(value = "头像")
    private String avatar;
    @ApiModelProperty(value = "医院名称")
    private String hospitalName;
    @ApiModelProperty(value = "接诊时段")
    private String scgedule;
    @ApiModelProperty(value = "医院级别")
    private String level;
    @ApiModelProperty(value = "部门名称")
    private String organizationName;
    @ApiModelProperty(value = "图文费用")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal imageFee;
    @ApiModelProperty(value = "电话费用")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal phoneFee;
    @ApiModelProperty(value = "视频费用")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal videoFee;
    @ApiModelProperty(value = "是否开通语音问诊")
    private Boolean isOpenPhone;
    @ApiModelProperty(value = "是否开通视频问诊")
    private Boolean isOpenVideo;
    @ApiModelProperty(value = "问诊数")
    private Integer interrogationNumber;
    // 是否关注
    private Boolean isFocus;
    // 是否推荐
    private Boolean isRecommend;
    @ApiModelProperty(value = "是否开通图文问诊")
    private Boolean isOpenGraphic;
}
