package com.zeroy.huamei.hospital.patient.vo;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdcardUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import lombok.Data;
import org.jeecg.common.util.encryption.AesEncryptUtil;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author lty
 */
@Data
public class InquiryVO {

    // 就诊人姓名
    private String name;
    // 就诊人身份证号
    private String idCard;
    // 就诊人性别
    private String sex;
    // 就诊人生日
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private Date birthday;
    // 就诊人与用户关系
    private String relationship;
    // 问诊ID
    @JsonSerialize(using = ToStringSerializer.class)
    private Long interrogationId;
    // 医生ID
    @JsonSerialize(using = ToStringSerializer.class)
    private Long doctorId;
    // 门(急)诊号，接诊编码
    private String outpatientNo;

    private String interrogationQuestion;
    // 问诊价格
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal interrogationPrice;
    // 问诊时间
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    private Integer interrogationState;

    private Integer interrogationType;

    private Integer mType;

    private Boolean isPj;

    private String doctorName;

    private String doctorAvatar;

    private String professionalTitle;

    private Boolean isGp;

    private String organizationName;

    private Boolean hasPrescription;

    private Integer age;

    private Integer idCardType;

    private Integer patientSex;

    private String mine;

    private String id;

    public String obtainSexStr(){
        if (this.patientSex != null) {
            return this.patientSex == Familyfiles.SEX_MALE ? "男" : "女";
        }
        if (this.idCardType == null || this.idCardType == Familyfiles.ID_CARD_TYPE_ID) {
            String idCard = AesEncryptUtil.desEncrypt(this.idCard);
            if (IdcardUtil.isValidCard(idCard)) {
                return IdcardUtil.getGenderByIdCard(idCard) == 1 ? "男" : "女";
            }
        }
        return "未知";
    }

    public Integer obtainAge(){
        if (this.birthday != null) {
            return DateUtil.ageOfNow(this.birthday);
        }
        if (this.idCardType == null || this.idCardType == Familyfiles.ID_CARD_TYPE_ID) {
            String idCard = AesEncryptUtil.desEncrypt(this.idCard);
            if (IdcardUtil.isValidCard(idCard)) {
                return IdcardUtil.getAgeByIdCard(idCard);
            }
        }
        return null;
    }
}
