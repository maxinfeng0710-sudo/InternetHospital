package com.zeroy.huamei.hospital.zeroyDoctor.vo;

import cn.hutool.core.util.StrUtil;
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
public class ZeroyDoctorDetailVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "医生ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    @ApiModelProperty(value = "医生姓名")
    private String doctorName;
    @ApiModelProperty(value = "职称")
    private String professionalTitle;
    @ApiModelProperty(value = "擅长")
    private String specialty;
    @ApiModelProperty(value = "简介")
    private String briefIntroduction;
    @ApiModelProperty(value = "头像")
    private String avatar;
    @ApiModelProperty(value = "科室名")
    private String organizationName;
    @ApiModelProperty(value = "是否开通语音问诊")
    private Boolean isOpenPhone;
    @ApiModelProperty(value = "是否开通视频问诊")
    private Boolean isOpenVideo;
    @ApiModelProperty(value = "是否开通图文问诊")
    private Boolean isOpenGraphic;
    @ApiModelProperty(value = "图文费用")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal imageFee;
    @ApiModelProperty(value = "电话费用")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal phoneFee;
    @ApiModelProperty(value = "视频费用")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal videoFee;
    @ApiModelProperty(value = "问诊量")
    private Integer interrogationNumber;
    private Boolean isFocus;
    // 医院名称
    private String hospitalName;

    private String workNumber;
    public String getWorkNumber() {
        if (StrUtil.isBlank(workNumber)) {
            return "";
        }
        return StrUtil.hide(workNumber, 1, workNumber.length() - 1);
    }
}
