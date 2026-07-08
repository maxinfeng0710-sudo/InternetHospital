package com.zeroy.huamei.hospital.hcInterface.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecg.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 卫健委接口调用记录
 * @Author: zeroy-cloud
 * @Date:   2022-05-17
 * @Version: V1.0
 */
@Data
@TableName("zeroy_hc_interface")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="zeroy_hc_interface对象", description="卫健委接口调用记录")
public class ZeroyHcInterface implements Serializable {
    private static final long serialVersionUID = 1L;

	/**请求id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "请求id")
    private java.lang.String id;
	/**请求时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "请求时间")
    private java.util.Date createTime;
	/**返回时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "返回时间")
    private java.util.Date updateTime;
	/**请求参数*/
	@Excel(name = "请求参数", width = 15)
    @ApiModelProperty(value = "请求参数")
    private java.lang.String reqContent;
	/**返回参数*/
	@Excel(name = "返回参数", width = 15)
    @ApiModelProperty(value = "返回参数")
    private java.lang.String resContent;
	/**1 成功 0 失败*/
	@Excel(name = "1 成功 0 失败", width = 15)
    @ApiModelProperty(value = "1 成功 0 失败")
    private java.lang.Integer reqSuccess;
    private java.lang.String service;
    private java.lang.String method;
}
