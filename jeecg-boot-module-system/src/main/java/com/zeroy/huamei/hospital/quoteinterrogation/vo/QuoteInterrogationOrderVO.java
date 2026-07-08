package com.zeroy.huamei.hospital.quoteinterrogation.vo;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdcardUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecg.common.util.encryption.AesEncryptUtil;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;


@Data
public class QuoteInterrogationOrderVO implements Serializable {
    private static final long serialVersionUID = 1L;


    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    @ApiModelProperty(value = "就诊人ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long familyfilesId;
    @ApiModelProperty(value = "患者ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long personId;
    @ApiModelProperty(value = "门诊编号")
    private String outpatientNo;
    @ApiModelProperty(value = "问题")
    private String interrogationQuestion;
    @ApiModelProperty(value = "报价")
    private BigDecimal interrogationPrice;
    @ApiModelProperty(value = "接诊状态")
    private Integer interrogationState;
    @ApiModelProperty(value = "接诊医生")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long doctorId;
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "接诊时间")
    private Date receiveTime;
    @ApiModelProperty(value = "问诊类型")
    private Integer interrogationType;
    @ApiModelProperty(value = "查看次数")
    private Integer lookNumber;
    @ApiModelProperty(value = "支付状态")
    private Integer mType;
    @ApiModelProperty(value = "是否已评价")
    private Boolean isPj;
    @ApiModelProperty(value = "上次就诊诊断结论")
    private String lastDiagnosis;
    @ApiModelProperty(value = "wxId")
    private String wxId;
    @ApiModelProperty(value = "患病时间")
    private String timeOfOnset;

    @ApiModelProperty(value = "就诊人姓名")
    private String name;
    @ApiModelProperty(value = "就诊人证件号")
    private String idCard;
    @ApiModelProperty(value = "就诊人性别")
    private String sex;
    @ApiModelProperty(value = "就诊人年龄")
    private Integer age;
    @ApiModelProperty(value = "就诊人关系")
    private String relationship;
    @ApiModelProperty(value = "医生姓名")
    private String doctorName;
    @ApiModelProperty(value = "医生头像")
    private String avatar;
    @ApiModelProperty(value = "医生头衔")
    private String professionalTitle;
    @ApiModelProperty(value = "医生科室")
    private String organizationName;
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "问诊创建时间")
    private Date createTime;

    private Integer number;

    private Integer patientSex;
    private Date patientBirthday;
    private Integer patientIdCardType;



    public String obtainSexStr(){
        if (this.patientSex != null) {
            return this.patientSex == Familyfiles.SEX_MALE ? "男" : "女";
        }
        if (this.patientIdCardType == Familyfiles.ID_CARD_TYPE_ID) {
            String idCard = AesEncryptUtil.desEncrypt(this.idCard);
            if (IdcardUtil.isValidCard(idCard)) {
                return IdcardUtil.getGenderByIdCard(idCard) == 1 ? "男" : "女";
            }
        }
        return "未知";
    }

    public Integer obtainAge(){
        if (this.patientBirthday != null) {
            return DateUtil.ageOfNow(this.patientBirthday);
        }
        if (this.patientIdCardType == Familyfiles.ID_CARD_TYPE_ID) {
            String idCard = AesEncryptUtil.desEncrypt(this.idCard);
            if (IdcardUtil.isValidCard(idCard)) {
                return IdcardUtil.getAgeByIdCard(idCard);
            }
        }
        return null;
    }

}
