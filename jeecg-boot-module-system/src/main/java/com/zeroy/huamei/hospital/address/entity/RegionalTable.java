package com.zeroy.huamei.hospital.address.entity;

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

import java.io.Serializable;

/**
 * @Description: 地区
 * @Author: qyw
 * @Date:   2024-11-21
 */
@Data
@TableName("regional_table")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="regional_table对象", description="地区")
public class RegionalTable implements Serializable {
    private static final long serialVersionUID = 1L;

	/**ID*/
	@TableId(type = IdType.ASSIGN_ID)
	@Excel(name = "ID", width = 15)
    @ApiModelProperty(value = "ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
	/**地区编码*/
	@Excel(name = "地区编码", width = 15)
    @ApiModelProperty(value = "地区编码")
    private String code;

    /**地区编码*/
    @Excel(name = "上级地区编码", width = 15)
    @ApiModelProperty(value = "上级地区编码")
    private String managerCode;

    /**地区名称*/
    @Excel(name = "地区名称", width = 15)
    @ApiModelProperty(value = "地区名称")
    private String areaName;


}
