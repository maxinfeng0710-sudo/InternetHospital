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

/**
 * 患者端各种问诊列表展示数据对象
 */
@Data
public class QuoteInterrogationPatientCardVO {
    // 问诊记录表ID
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    // 门诊编号
    private String outpatientNo;
    // 问诊内容
    private String interrogationQuestion;
    // 问诊价格
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal interrogationPrice;
    // 问诊创建时间
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    // 问诊单状态
    private Integer interrogationState;
    // 接诊时间
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date receiveTime;
    // 问诊类型（图文/视频/语音）
    private Integer interrogationType;
    // 查看次数
    private Integer lookNumber;
    // 支付状态
    private Integer mType;
    // 是否已评价
    private Boolean isPj;
    // 上次就诊诊断结论
    private String lastDiagnosis;
    // 微信ID
    private String wxId;
    // 患病时间
    private String timeOfOnset;
    // 接诊医生ID
    @JsonSerialize(using = ToStringSerializer.class)
    private Long doctorId;
    // 接诊医生姓名
    private String doctorName;
    // 接诊医生头像
    private String doctorAvatar;
    // 接诊医生职称
    private String doctorProfessionalTitle;
    // 接诊医生部门名
    private String organizationName;
    // 用户ID
    @JsonSerialize(using = ToStringSerializer.class)
    private Long patientId;
    // 就诊人ID
    @JsonSerialize(using = ToStringSerializer.class)
    private Long familyfilesId;
    // 患者姓名
    private String patientName;
    // 患者身份证号码
    private String patientIdCard;
    // 患者与客户关系
    private String patientRelationship;
    // 年龄
    private Integer patientAge;
    // 性别
    private String patientSex;
    // 是否全科医生
    private Boolean isGp;
    private Integer sex;
    private Date patientBirthday;
    private Integer patientIdCardType;


    public String obtainSexStr(){
        if (this.sex != null) {
            return this.sex == Familyfiles.SEX_MALE ? "男" : "女";
        }
        if (this.patientIdCardType == Familyfiles.ID_CARD_TYPE_ID) {
            String idCard = AesEncryptUtil.desEncrypt(this.patientIdCard);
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
            String idCard = AesEncryptUtil.desEncrypt(this.patientIdCard);
            if (IdcardUtil.isValidCard(idCard)) {
                return IdcardUtil.getAgeByIdCard(idCard);
            }
        }
        return null;
    }

}

