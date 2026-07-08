package com.zeroy.huamei.hospital.person.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.common.DESUtil;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.dto.InterviewDataDTO;
import com.zeroy.huamei.hospital.patient.dto.PatientRegisterDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.RandomStringUtils;
import org.jeecg.common.util.encryption.AesEncryptUtil;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Description: 患者信息
 * @Author: zeroy-cloud
 * @Date:   2021-07-13
 * @Version: V1.0
 */
@Data
@TableName("zeroy_person")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="zeroy_person对象", description="患者信息")
public class Person implements Serializable {
    private static final long serialVersionUID = 1L;

    /**id*/
    @TableId(type = IdType.ASSIGN_ID)
    @Excel(name = "id", width = 15)
    @ApiModelProperty(value = "id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    /**姓名*/
    @Excel(name = "姓名", width = 15)
    @ApiModelProperty(value = "姓名")
    private String name;
    /**手机号码*/
    @Excel(name = "手机号码", width = 15)
    @ApiModelProperty(value = "手机号码")
    private String telephone;
    public String getTelephoneDesEncrypt(){
        return AesEncryptUtil.desEncrypt(this.telephone);
    }
    /**密码*/
    @Excel(name = "密码", width = 15)
    @ApiModelProperty(value = "密码")
    private String password;
    /**微信ID*/
    @Excel(name = "微信ID", width = 15)
    @ApiModelProperty(value = "微信ID")
    private String wechatId;
    /**头像*/
    @Excel(name = "头像", width = 15)
    @ApiModelProperty(value = "头像")
    private String avatar;
    /**状态*/
    @Excel(name = "是否启用", width = 15)
    @ApiModelProperty(value = "是否启用")
    private Boolean isEnabled;
    /**备注*/
    @Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private String remark;
    /**createTime*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "createTime")
    private Date createTime;
    /**updateTime*/
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "updateTime")
    private Date updateTime;

    public Person(){
    }


    public Person(Person p){
        this.name = "用户" + RandomStringUtils.random(8,"abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ");
        this.telephone = AesEncryptUtil.encrypt(p.getTelephoneDesEncrypt());
        this.password = DESUtil.encrypt("123456");
        this.wechatId = p.getWechatId();
        this.isEnabled = true;
        this.avatar = "https://health.hmhlwyy.com/uploads/defaultPatientAvatar.png";
        this.createTime = new Date();
    }

    public Person(PatientRegisterDTO dto){
        this.name = "用户" + RandomStringUtils.random(8,"abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ");
        this.telephone = AesEncryptUtil.encrypt(dto.getPhone());
        this.password = dto.getPassword();
        this.avatar = "https://health.hmhlwyy.com/uploads/defaultPatientAvatar.png";
        this.isEnabled = true;
        this.createTime = new Date();
    }


    public Person(InterviewDataDTO p){
        this.name = "用户" + RandomStringUtils.random(8,"abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ");
        this.telephone = AesEncryptUtil.encrypt(p.getTelephoneDesEncrypt());
        this.password = DESUtil.encrypt("123456");
        this.wechatId = AesEncryptUtil.encrypt("JDWZ" + p.getTelephoneDesEncrypt());;
        this.isEnabled = true;
        this.avatar = "https://health.hmhlwyy.com/uploads/defaultPatientAvatar.png";
        this.createTime = new Date();
    }

    /**typeSource 问诊类型渠道**/
    public Person(InterviewDataDTO p,String typeSource){
        this.name = "用户" + RandomStringUtils.random(8,"abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ");
        this.telephone = AesEncryptUtil.encrypt(p.getTelephoneDesEncrypt());
        this.password = DESUtil.encrypt("123456");
        this.wechatId = AesEncryptUtil.encrypt(typeSource + p.getTelephoneDesEncrypt());;
        this.isEnabled = true;
        this.avatar = "https://health.hmhlwyy.com/uploads/defaultPatientAvatar.png";
        this.createTime = new Date();
    }
}
