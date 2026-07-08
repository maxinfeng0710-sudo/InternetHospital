package com.zeroy.huamei.hospital.quoteinterrogation.vo;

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
import java.util.List;

@Data
public class QuoteInterrogationDoctorCardVO {
    // 问诊ID
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    // 患者ID
    @JsonSerialize(using = ToStringSerializer.class)
    private Long personId;
    // 患者头像
    private String photo;
    // 门诊病历号
    private String outpatientNo;
    // 问诊问题
    private String interrogationQuestion;
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal interrogationPrice;
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long doctorId;
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private Date receiveTime;
    private Integer interrogationType;
    private Boolean isSaveSummary;
    private Boolean needSummary;
    private Integer interrogationState;
    private Integer mType;
    private String supervisionIdCard;
    private String supervisionName;
    // 患病时间
    private String timeOfOnset;
    // 是否复诊
    private Boolean isFurtherConsultation;
    // 就诊人ID
    @JsonSerialize(using = ToStringSerializer.class)
    private Long familyfilesId;
    // 就诊人姓名
    private String name;
    // 就诊人电话号码
    private String telephone;
    // 就诊人身份证
    private String idCard;
    // 就诊人年龄
    private Integer age;
    // 就诊人性别
    private String sex;
    // 渠道
    private String source;

    private List<String> image;

    private Integer idCardType;
    private Integer patientSex;
    private Date birthday;

    // 1已提交 0未提交
    private Integer statue;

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
