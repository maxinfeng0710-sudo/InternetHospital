package com.zeroy.huamei.hospital.appAgreement.entity;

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
 * @Description: 客户端用户协议
 * @Author: zeroy-cloud
 * @Date:   2022-05-19
 * @Version: V1.0
 */
@Data
@TableName("zeroy_app_agreement")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="zeroy_app_agreement对象", description="客户端用户协议")
public class ZeroyAppAgreement implements Serializable {
    private static final long serialVersionUID = 1L;

	/**id*/
	@TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "id")
    private java.lang.Integer id;
	/**协议类型*/
	@Excel(name = "协议类型", width = 15, dicCode = "app_type")
	@Dict(dicCode = "app_type")
    @ApiModelProperty(value = "协议类型")
    private java.lang.Integer appType;
	/**协议内容*/
	@Excel(name = "协议内容", width = 15)
    @ApiModelProperty(value = "协议内容")
    private java.lang.String content;
	/**PDF文件*/
	@Excel(name = "PDF文件", width = 15)
    @ApiModelProperty(value = "PDF文件")
    private java.lang.String filePath;
	/**创建时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "创建时间")
    private java.util.Date createTime;
	/**修改时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "修改时间")
    private java.util.Date updateTime;
	/**所属机构*/
    @ApiModelProperty(value = "所属机构")
    private java.lang.String sysOrgCode;
}
