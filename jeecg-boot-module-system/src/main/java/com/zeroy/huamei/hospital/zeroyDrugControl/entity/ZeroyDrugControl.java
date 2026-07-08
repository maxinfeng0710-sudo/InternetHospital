package com.zeroy.huamei.hospital.zeroyDrugControl.entity;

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
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;
import java.io.Serializable;
import java.util.Date;

/**
 * @Description: 药品管制表
 * @Author: zeroy-cloud
 * @Date:   2024-10-15
 * @Version: V1.0
 */
@Data
@TableName("zeroy_drug_control")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "zeroy_drug_control对象", description = "药品管制表")
public class ZeroyDrugControl implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "药品管制ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @Excel(name = "管制类别（必填）", width = 15)
    @Dict(dicCode = "control_category")
    @ApiModelProperty(value = "管制类别（必填）")
    private String controlCategory;

    @Excel(name = "品名（必填）", width = 15)
    @Dict(dicCode = "product_name")
    @ApiModelProperty(value = "品名（必填）")
    private String productName;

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
}
