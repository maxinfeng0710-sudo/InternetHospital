package com.zeroy.huamei.hospital.doctor.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
@TableName("doctor_common_phrases")
@EqualsAndHashCode(callSuper = false)
public class DoctorCommonPhrases {

    @TableId(type = IdType.ASSIGN_ID)
    @Excel(name = "常用语ID", width = 15)
    @ApiModelProperty(value = "常用语ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 医生ID
     */
    private String doctorId;

    /**
     * 常用语
     */
    private String commonPhrases;

    @ApiModelProperty(value = "创建时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @ApiModelProperty(value = "修改时间")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**状态*/
    @ApiModelProperty(value = "状态 1 显示 0 删除")
    private Integer statue;

    /**排序*/
    @ApiModelProperty(value = "排序")
    private Integer sort;



}
