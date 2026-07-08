package com.zeroy.huamei.hospital.suggestions.entity;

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
 * @Description: 用户意见
 * @Author: zeroy-cloud
 * @Date:   2022-03-28
 * @Version: V1.0
 */
@Data
@TableName("zeroy_suggestions")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="zeroy_suggestions对象", description="用户意见")
public class Suggestions implements Serializable {
    private static final long serialVersionUID = 1L;

	/**ID*/
	@Excel(name = "ID", width = 15)
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "ID")
    private java.lang.String suggestionsId;
	/**姓名*/
	@Excel(name = "姓名", width = 15)
    @ApiModelProperty(value = "姓名")
    private java.lang.String name;
	/**电话*/
	@Excel(name = "电话", width = 15)
    @ApiModelProperty(value = "电话")
    private java.lang.String phone;
	/**类型*/
	@Excel(name = "类型", width = 15)
    @ApiModelProperty(value = "类型")
    private java.lang.String questiontype;
	/**内容*/
	@Excel(name = "内容", width = 15)
    @ApiModelProperty(value = "内容")
    private java.lang.String situationdescription;
	/**图片1*/
	@Excel(name = "图片1", width = 15)
    @ApiModelProperty(value = "图片1")
    private java.lang.String image1;
	/**image2*/
	@Excel(name = "image2", width = 15)
    @ApiModelProperty(value = "image2")
    private java.lang.String image2;
	/**image3*/
	@Excel(name = "image3", width = 15)
    @ApiModelProperty(value = "image3")
    private java.lang.String image3;
	/**image4*/
	@Excel(name = "image4", width = 15)
    @ApiModelProperty(value = "image4")
    private java.lang.String image4;
	/**image5*/
	@Excel(name = "image5", width = 15)
    @ApiModelProperty(value = "image5")
    private java.lang.String image5;
	/**image6*/
	@Excel(name = "image6", width = 15)
    @ApiModelProperty(value = "image6")
    private java.lang.String image6;
	/**建议*/
	@Excel(name = "建议", width = 15)
    @ApiModelProperty(value = "建议")
    private java.lang.String suggest;
	/**用户ID*/
	@Excel(name = "用户ID", width = 15)
    @ApiModelProperty(value = "用户ID")
    private java.lang.String personId;
	/**创建时间*/
	@Excel(name = "创建时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "创建时间")
    private java.util.Date creattime;
	/**处理人*/
	@Excel(name = "处理人", width = 15)
    @ApiModelProperty(value = "处理人")
    private java.lang.String userId;
	/**处理时间*/
	@Excel(name = "处理时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "处理时间")
    private java.util.Date processingtime;
	/**处理意见*/
	@Excel(name = "处理意见", width = 15)
    @ApiModelProperty(value = "处理意见")
    private java.lang.String handingopinions;
	/**是否解决*/
	@Excel(name = "是否解决", width = 15, dicCode = "yn")
	@Dict(dicCode = "yn")
    @ApiModelProperty(value = "是否解决")
    private java.lang.Integer status;
}
