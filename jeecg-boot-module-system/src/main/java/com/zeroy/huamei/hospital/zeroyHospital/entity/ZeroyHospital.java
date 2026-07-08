package com.zeroy.huamei.hospital.zeroyHospital.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecg.common.aspect.annotation.Dict;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Description: 医院机构表
 * @Author: zeroy-cloud
 * @Date: 2021-07-02
 * @Version: V1.0
 */
@Data
@TableName("zeroy_hospital")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "zeroy_hospital对象", description = "医院机构表")
public class ZeroyHospital implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "医院ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @ApiModelProperty(value = "名称")
    private String name;

    @ApiModelProperty(value = "是否启用")
    private Boolean isEnabled;

    @ApiModelProperty(value = "是否互联网医院")
    private Boolean isInternetHospital;

    @ApiModelProperty(value = "机构登记号")
    private String registerNumber;

    @ApiModelProperty(value = "负责人")
    private String chargePerson;

    @ApiModelProperty(value = "法人")
    private String legalPerson;

    @ApiModelProperty(value = "联系电话")
    private String telephone;

    @Dict(dicCode = "hospital_level")
    @ApiModelProperty(value = "医院级别")
    private Integer level;

    @Dict(dicCode = "hospital_grade")
    @ApiModelProperty(value = "医院等次")
    private Integer grade;

    @Dict(dicCode = "hospital_category")
    @ApiModelProperty(value = "机构类别")
    private String category;

    @ApiModelProperty(value = "实体医院地址")
    private String address;

    @ApiModelProperty(value = "行政区划")
    private String area;

    @ApiModelProperty(value = "行政区划名")
    private String areaName;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "批准日期")
    private Date approveDate;

    @ApiModelProperty(value = "批准文号")
    private String approveCode;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "有效开始日期")
    private Date approveBeginDate;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "有效截至日期")
    private Date approveEndDate;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "createTime")
    private Date createTime;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "updateTime")
    private Date updateTime;

    @ApiModelProperty(value = "createBy")
    private String createBy;

    @ApiModelProperty(value = "updateBy")
    private String updateBy;

    @ApiModelProperty(value = "sysOrgCode")
    private String sysOrgCode;

    @Dict(dictTable = "sys_depart", dicText = "depart_name", dicCode = "id")
    @ApiModelProperty(value = "sysOrgId")
    private String sysOrgId;
}
