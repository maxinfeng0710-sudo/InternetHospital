package com.zeroy.huamei.hospital.zeroyUserinfo.entity;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdcardUtil;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.RDoctorChannel;
import com.zeroy.huamei.hospital.zeroyDoctor.vo.ZeroyDoctorListVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecg.common.util.encryption.AesEncryptUtil;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Description: 医生账户
 * @Author: zeroy-cloud
 * @Date: 2021-07-04
 * @Version: V1.0
 */
@Data
@TableName("zeroy_userinfo")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "zeroy_userinfo对象", description = "医生账户")
public class ZeroyUserinfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @Excel(name = "用户ID", width = 15)
    @ApiModelProperty(value = "用户ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    /**
     * 登录账号
     */
    @Excel(name = "登录账号", width = 15)
    @ApiModelProperty(value = "登录账号")
    private String userAccount;
    /**
     * 登录密码
     */
    @Excel(name = "登录密码", width = 15)
    @ApiModelProperty(value = "登录密码")
    private String userPwd;
    /**
     * 用户名称
     */
    @Excel(name = "用户名称", width = 15)
    @ApiModelProperty(value = "用户名称")
    private String userName;
    /**
     * 身份证号
     */
    @Excel(name = "身份证号", width = 15)
    @ApiModelProperty(value = "身份证号")
    private String idCard;

    public String getIdCardDesEncrypt(){
        return AesEncryptUtil.desEncrypt(this.idCard);
    }
    /**
     * 是否有效
     */
    @Excel(name = "是否有效", width = 15)
    @ApiModelProperty(value = "是否有效")
    private Boolean isEnabled;
    /**
     * 是否展示
     */
    @Excel(name = "是否展示", width = 15)
    @ApiModelProperty(value = "是否展示")
    private Boolean isShow;
    /**
     * 用户类别
     * 1.西医医师
     * 2.中医医师
     * 3.药师
     */
    @Excel(name = "用户类别", width = 15, dicCode = "userinfo_type")
    @Dict(dicCode = "userinfo_type")
    @ApiModelProperty(value = "用户类别")
    private Integer userType;
    /**
     * 手机号
     */
    @Excel(name = "手机号", width = 15)
    @ApiModelProperty(value = "手机号")
    private String telephone;

    public String getTelephoneDesEncrypt() {
        return AesEncryptUtil.desEncrypt(this.telephone);
    }
    /**
     * 科室ID
     */
    @Excel(name = "科室ID", width = 15)
    @ApiModelProperty(value = "科室ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long organizationId;
    /**
     * 是否备案
     */
    @Excel(name = "是否备案", width = 15)
    @ApiModelProperty(value = "是否备案")
    private Boolean isBackUp;
    /**
     * 启用视频
     */
    @Excel(name = "启用视频", width = 15, dicCode = "enabled")
    @Dict(dicCode = "enabled")
    @ApiModelProperty(value = "启用视频")
    private Boolean isOpenVideo;
    /**
     * 启用电话
     */
    @Excel(name = "启用电话", width = 15, dicCode = "enabled")
    @Dict(dicCode = "enabled")
    @ApiModelProperty(value = "启用电话")
    private Boolean isOpenPhone;


    /**
     * 启用图文
     */
    @Excel(name = "启用图文", width = 15, dicCode = "enabled")
    @Dict(dicCode = "enabled")
    @ApiModelProperty(value = "启用图文")
    private Boolean isOpenGraphic;


    /**
     * 短信提醒
     */
    @Excel(name = "短信提醒", width = 15, dicCode = "enabled")
    @Dict(dicCode = "enabled")
    @ApiModelProperty(value = "短信提醒")
    private Boolean smsAlerts;

    /**
     * 标签
     */
    @ApiModelProperty(value = "标签")
    private String label;


    /**
     * 是否全科医生
     */
    @Excel(name = "是否全科医生", width = 15, dicCode = "enabled")
    @Dict(dicCode = "enabled")
    @ApiModelProperty(value = "是否全科医生")
    private Boolean isGp;
    /**
     * createTime
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "createTime")
    private java.util.Date createTime;
    /**
     * updateTime
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "updateTime")
    private java.util.Date updateTime;
    /**
     * createBy
     */
    @ApiModelProperty(value = "createBy")
    private String createBy;
    /**
     * updateBy
     */
    @ApiModelProperty(value = "updateBy")
    private String updateBy;
    /**
     * sysOrgCode
     */
    @ApiModelProperty(value = "sysOrgCode")
    private String sysOrgCode;
    /**
     * 后台管理系统用户id
     */
    @ApiModelProperty(value = "后台管理系统用户id")
    private String systemId;

    /**
     * 是否开启电话通知
     */
    private Boolean isOpenTelephoneReminder;
    /**
     * 电话通知时间范围
     */
    private Integer telephoneReminderBeginMinute;
    private Integer telephoneReminderBeginHour;
    private Integer telephoneReminderEndMinute;
    private Integer telephoneReminderEndHour;

    /**
     * 是否开启眼科审核权限
     */
    @Dict(dicCode = "enabled")
    private Boolean isOphthalmologyJurisdiction;

    /**
     * 登录状态：1-在线；0-离线
     */
    @TableField(exist = false)
    private Integer loginStatus;

    @TableField(exist = false)
    private Long doctorId;

    @TableField(exist = false)
    private List<String> channel;

    // 药师
    public static final int USER_TYPE_PHARMACIST = 3;
    public static final int USER_TYPE_PHARMACIST_FOUR = 4;

    public boolean izDoctor(){
        return this.userType != null && (this.userType == 1 || this.userType == 2);
    }
    public boolean izPharmacist(){
        return this.userType != null && (this.userType == USER_TYPE_PHARMACIST || this.userType == USER_TYPE_PHARMACIST_FOUR);
    }

    public String sexStr() {
        return IdcardUtil.getGenderByIdCard(this.getIdCardDesEncrypt()) == 1 ? "男" : "女";
    }
    public String birthdayStr() {
        return DateUtil.format(IdcardUtil.getBirthDate(this.getIdCardDesEncrypt()),"yyyy-MM-dd");
    }
    public Integer age() {
        return IdcardUtil.getAgeByIdCard(this.getIdCardDesEncrypt());
    }
    public boolean needCall(){
        if (isOpenTelephoneReminder == null || !isOpenTelephoneReminder){
            return false;
        }
        if (telephoneReminderBeginHour == null
                || telephoneReminderBeginMinute == null
                || telephoneReminderEndHour == null
                || telephoneReminderEndMinute == null) {
            return false;
        }

        Date now = new Date();
        int hour = DateUtil.hour(now, true);
        int minute = DateUtil.minute(now);

        if (telephoneReminderBeginHour < telephoneReminderEndHour
                || (telephoneReminderBeginHour.equals(telephoneReminderEndHour) && telephoneReminderBeginMinute < telephoneReminderEndMinute)) {
            // 开始时间在结束时间之前
            if (telephoneReminderBeginHour.equals(telephoneReminderEndHour)) {
                // 10:10 - 10:50
                if (hour == telephoneReminderBeginHour) {
                    return minute >= telephoneReminderBeginMinute && minute <= telephoneReminderEndMinute;
                }
                return false;
            } else {
                // 10:40 - 20:40
                if (hour > telephoneReminderBeginHour
                        && hour < telephoneReminderEndHour) {
                    return true;
                }
                if (hour == telephoneReminderBeginHour) {
                    return minute >= telephoneReminderBeginMinute;
                }
                if (hour == telephoneReminderEndHour) {
                    return minute <= telephoneReminderEndMinute;
                }
                return false;
            }

        } else if (telephoneReminderBeginHour.equals(telephoneReminderEndHour) && telephoneReminderBeginMinute.equals(telephoneReminderEndMinute)){
            // 两个时间相同，覆盖所有时间
            return true;
        } else {
            // 开始时间在结束时间之后，则反向计算
            if (telephoneReminderBeginHour.equals(telephoneReminderEndHour)) {
                // 20:50 - 20:10
                if (hour == telephoneReminderBeginHour) {
                    return minute >= telephoneReminderBeginMinute || minute <= telephoneReminderEndMinute;
                }
                return true;
            } else {
                // 20:40 - 10:40
                if (hour > telephoneReminderBeginHour
                        || hour < telephoneReminderEndHour) {
                    return true;
                }
                if (hour == telephoneReminderBeginHour) {
                    return minute >= telephoneReminderBeginMinute;
                }
                if (hour == telephoneReminderEndHour) {
                    return minute <= telephoneReminderEndMinute;
                }
                return false;
            }

        }
    }

    public boolean validateTelephoneReminder() {
        if (isOpenTelephoneReminder != null && isOpenTelephoneReminder){
            if (telephoneReminderBeginHour == null
                    || telephoneReminderBeginMinute == null
                    || telephoneReminderEndHour == null
                    || telephoneReminderEndMinute == null) {
                return false;
            }
        }

        if (telephoneReminderBeginHour != null) {
            if (telephoneReminderBeginHour < 0 || telephoneReminderBeginHour > 23) {
                return false;
            }
        }
        if (telephoneReminderBeginMinute != null) {
            if (telephoneReminderBeginMinute < 0 || telephoneReminderBeginMinute > 59) {
                return false;
            }
        }
        if (telephoneReminderEndHour != null) {
            if (telephoneReminderEndHour < 0 || telephoneReminderEndHour > 23) {
                return false;
            }
        }
        if (telephoneReminderEndMinute != null) {
            if (telephoneReminderEndMinute < 0 || telephoneReminderEndMinute > 59) {
                return false;
            }
        }
        return true;
    }
    public ZeroyUserinfo(){

    }
    public ZeroyUserinfo(ZeroyDoctorListVO dto){
        this.idCard = dto.getIdCard();
        this.isBackUp = dto.getIsBackUp();
        this.isEnabled = dto.getIsEnabled();
        this.isGp = dto.getIsGp();
        this.isOpenPhone = dto.getIsOpenPhone();
        this.isOpenTelephoneReminder = dto.getIsOpenTelephoneReminder();
        this.isOpenVideo = dto.getIsOpenVideo();
        this.isShow = dto.getIsShow();
        this.isOphthalmologyJurisdiction = dto.getIsOphthalmologyJurisdiction();
        this.telephone = dto.getTelephone();
        this.telephoneReminderBeginMinute= dto.getTelephoneReminderBeginMinute();
        this.telephoneReminderBeginHour= dto.getTelephoneReminderBeginHour();
        this.telephoneReminderEndMinute= dto.getTelephoneReminderEndMinute();
        this.telephoneReminderEndHour= dto.getTelephoneReminderEndHour();
        this.channel = dto.getChannel();
        this.isOpenGraphic = dto.getIsOpenGraphic();
        this.smsAlerts = dto.getSmsAlerts();
        this.label =   (dto.getLabel() != null)
                ? dto.getLabel().stream().collect(Collectors.joining(","))
                : null;
        this.userName=dto.getName();
        this.userAccount=dto.getTelephone();
        this.userType = dto.getUserType();
        this.organizationId = dto.getOrganizationId();
    }
}
