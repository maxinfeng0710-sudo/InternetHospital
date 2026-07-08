package com.zeroy.huamei.hospital.quoteinterrogation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotEmpty;
import java.util.Date;

/**
 * @Descrtion: 患者咨询延期
 */
@Data
@TableName("zeroy_consultation_delay")
@EqualsAndHashCode(callSuper = false)
public class ConsultationDelay {

    /**
     * ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @Excel(name = "ID", width = 15)
    @ApiModelProperty(value = "ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    /**
     * 问诊ID
     */
    @Excel(name = "问诊ID", width = 15)
    @ApiModelProperty(value = "问诊ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private String quoteInterrogationId;
    /**
     * 延长时长
     */
    @Excel(name = "延长时长", width = 15)
    @ApiModelProperty(value = "延长时长")
    private Integer duration;

    /**
     * createTime
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "createTime")
    private Date createTime;
    /**
     * updateTime
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "updateTime")
    private Date updateTime;

}
