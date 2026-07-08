package com.zeroy.huamei.hospital.prescription.vo;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdcardUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import lombok.Data;
import org.jeecg.common.util.encryption.AesEncryptUtil;

import java.util.Date;

/**
 * @author lty
 */
@Data
public class PrescriptionVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 接诊时间
     */
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    private Date openingDate;


    // 就诊人姓名
    private String name;

    // 就诊人证件号
    @JsonIgnore
    private String idCard;

    // 就诊人性别
    private String sex;

    // 就诊人年龄
    private Integer age;

    // 诊断结果
    private String diagnosis;

    // 证型
    private String syndromeType;

    /**
     * 发药状态
     * 0-未发药；1-已发药；2-已退药；3-已邮寄
     */
    @JsonIgnore
    private Integer expressStatus;

    /**
     * 支付状态
     * 0-未支付；1-已支付；2-线下支付；3-HIS退费；4-已退费
     */
    @JsonIgnore
    private Integer orderStatus;

    // 药品来源
    private Integer medicalSource;

    // 确认订单页链接
    private String orderUrl;

    @JsonIgnore
    private Integer prescriptionStatus;

    // 处方类型：1-西药；3-草药
    private Integer recipeType;

    private Integer status;

    private Integer idCardType;
    private Date birthday;
    private Integer patientSex;

    public String obtainSexStr(){
        if (this.patientSex != null) {
            return this.patientSex == Familyfiles.SEX_MALE ? "男" : "女";
        }
        if (this.idCardType == Familyfiles.ID_CARD_TYPE_ID) {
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
        if (this.idCardType == Familyfiles.ID_CARD_TYPE_ID) {
            String idCard = AesEncryptUtil.desEncrypt(this.idCard);
            if (IdcardUtil.isValidCard(idCard)) {
                return IdcardUtil.getAgeByIdCard(idCard);
            }
        }
        return null;
    }

    // 1-待支付；2-配货中；3-配送中；8-已完成；9-已过期；10退款
    public Integer getStatus(){
        if (orderStatus == ConstantUtil.PRESCRIPTION_ORDER_STATUS_FIFTEEN) {
            return 15;
        }
        if (prescriptionStatus == ConstantUtil.PRESCRIPTION_STATUS_EXPIRED) {
            return 9;
        }
        if (orderStatus == ConstantUtil.PRESCRIPTION_ORDER_STATUS_UNPAID) {
            return 1;
        }
        if (orderStatus == ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID
                && expressStatus == ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_WAITING) {
            return 2;
        }
        if (orderStatus == ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID
                && expressStatus == ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_DISPENSING) {
            return 3;
        }
        if (orderStatus == ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID
                && expressStatus == ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_SEND_POST) {
            return 8;
        }
        if (orderStatus == ConstantUtil.PRESCRIPTION_ORDER_STATUS_REFUND) {
            return 10;
        }
        return -1;
    }

}
