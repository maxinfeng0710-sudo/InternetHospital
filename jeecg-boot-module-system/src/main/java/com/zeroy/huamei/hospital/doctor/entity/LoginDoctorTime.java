package com.zeroy.huamei.hospital.doctor.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Author QYW
 * @Description 医生登录记录时间表
 * @Email **********@**
 * @since 2024/6/14
 */
@Data
@TableName("login_doctor_time")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="login_doctor_time对象", description="医生登录记录时间表")
public class LoginDoctorTime implements Serializable {

    /**医生ID*/
    @TableId(type = IdType.ASSIGN_ID)
    @Excel(name = "医生ID", width = 15)
    @ApiModelProperty(value = "医生ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @ApiModelProperty(value = "登录账号")
    private String userAccount;

    @ApiModelProperty(value = "医生名字")
    private String doctorName;

    @ApiModelProperty(value = "登录时间")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private Date loginTime;

    @ApiModelProperty(value = "退出时间")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private Date logoutTime;

    @ApiModelProperty(value = "本次在线的时长")
    private String thisTime;

    @ApiModelProperty(value = "创建时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

}
