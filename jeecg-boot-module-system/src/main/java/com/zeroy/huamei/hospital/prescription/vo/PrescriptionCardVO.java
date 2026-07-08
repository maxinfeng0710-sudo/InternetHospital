package com.zeroy.huamei.hospital.prescription.vo;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdcardUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import com.zeroy.huamei.hospital.medicalRecord.entity.MedicalRecord;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.util.encryption.AesEncryptUtil;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Description: 医生端处方展示
 * @Author: lty
 * @Date: 2023-03-17
 */
@Slf4j
@Data
public class PrescriptionCardVO extends MedicalRecord implements Serializable {

    /**
     * 处方开立日期
     */
    @Excel(name = "处方开立日期", width = 15, format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "处方开立日期")
    private Date openingDate;

    private String diagnostic;

    /**
     * 开方医生ID
     */
    @Excel(name = "开方医生ID", width = 15)
    @ApiModelProperty(value = "开方医生ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long openDoctorId;
    /**
     * 审方药师ID
     */
    @Excel(name = "审方药师ID", width = 15)
    @ApiModelProperty(value = "审方药师ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long examineDoctorId;
    /**
     * 复核药师ID
     */
    @Excel(name = "复核药师ID", width = 15)
    @ApiModelProperty(value = "复核药师ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long reviewDoctorId;
    /**
     * 处方备注信息
     */
    @Excel(name = "处方备注信息", width = 15)
    @ApiModelProperty(value = "处方备注信息")
    private String remark;
    /**
     * 状态
     */
    @Excel(name = "状态", width = 15)
    @ApiModelProperty(value = "状态")
    private Integer status;

    // 处方类型：1-西药；3-草药
    private Integer recipeType;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long personId;
    private String openDoctorName;
    private String examineDoctorName;
    private String reviewDoctorName;
    private String name;
    private String organizationName;
    private String interrogationQuestion;
    private Integer interrogationState;
    private Integer interrogationType;

    private Long medicalRecordId;

    private String idCard;
    private String expressStatus;
    private Integer age;
    private String sex;

    private Integer idCardType;
    private Integer patientSex;
    private Date birthday;

    private String medicalSource;


    public String obtainSexStr(){
        try{
            if (this.patientSex != null) {
                return this.patientSex == Familyfiles.SEX_MALE ? "男" : "女";
            }
            if (this.idCardType == Familyfiles.ID_CARD_TYPE_ID) {
                String idCard = AesEncryptUtil.desEncrypt(this.idCard);
                if (IdcardUtil.isValidCard(idCard)) {
                    return IdcardUtil.getGenderByIdCard(idCard) == 1 ? "男" : "女";
                }
            }
        } catch (Exception e){
            return "未知";
        }
        return "未知";
    }

    public Integer obtainAge(){
        try {
            if (this.birthday != null) {
                return DateUtil.ageOfNow(this.birthday);
            }
            if (this.idCardType == Familyfiles.ID_CARD_TYPE_ID) {
                String idCard = AesEncryptUtil.desEncrypt(this.idCard);
                if (IdcardUtil.isValidCard(idCard)) {
                    return IdcardUtil.getAgeByIdCard(idCard);
                }
            }
        } catch (Exception e){
            return null;
        }
        return null;
    }
}
