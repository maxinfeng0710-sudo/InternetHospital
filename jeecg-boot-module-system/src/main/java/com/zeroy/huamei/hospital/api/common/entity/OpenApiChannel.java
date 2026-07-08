package com.zeroy.huamei.hospital.api.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @Description: openApi渠道管理
 * @Author: lty
 * @Date:   2024-03-04
 */
@Data
@TableName("open_api_channel")
@ApiModel(value="openApi渠道管理", description="openApi渠道管理")
public class OpenApiChannel implements Serializable {
    private static final long serialVersionUID = 1L;

	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    private Long id;

    @ApiModelProperty(value = "提供给三方的渠道ID")
    private String appId;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @ApiModelProperty(value = "描述")
    @TableField("`desc`")
    private String desc;
}
