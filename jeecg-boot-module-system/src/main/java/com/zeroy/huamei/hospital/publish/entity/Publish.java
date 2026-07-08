package com.zeroy.huamei.hospital.publish.entity;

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

/**
 * @Description: 医院动态
 * @Author: zeroy-cloud
 * @Date:   2021-07-13
 * @Version: V1.0
 */
@Data
@TableName("zeroy_publish")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="zeroy_publish对象", description="医院动态")
public class Publish implements Serializable {
    private static final long serialVersionUID = 1L;

	/**publishId*/
	@TableId(type = IdType.ASSIGN_ID)
	@Excel(name = "publishId", width = 15)
    @ApiModelProperty(value = "publishId")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
	/**机构编号*/
	@Excel(name = "机构编号", width = 15)
    @ApiModelProperty(value = "机构编号")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long institutionId;
	/**类型*/
	@Excel(name = "类型", width = 15, dicCode = "publish_type")
	@Dict(dicCode = "publish_type")
    @ApiModelProperty(value = "类型")
    private String type;
	/**标题*/
	@Excel(name = "标题", width = 15)
    @ApiModelProperty(value = "标题")
    private String title;
	/**内容*/
	@Excel(name = "内容", width = 15)
    @ApiModelProperty(value = "内容")
    private String content;
	/**图片*/
	@Excel(name = "图片", width = 15)
    @ApiModelProperty(value = "图片")
    private String imageUrl;
	/**状态*/
	@Excel(name = "状态", width = 15, dicCode = "publish_status")
	@Dict(dicCode = "publish_status")
    @ApiModelProperty(value = "状态")
    private Integer status;
	/**视频类别*/
	@Excel(name = "视频类别", width = 15, dicCode = "publish_video")
	@Dict(dicCode = "publish_video")
    @ApiModelProperty(value = "视频类别")
    private Integer videoType;
	/**简介*/
	@Excel(name = "简介", width = 15)
    @ApiModelProperty(value = "简介")
    private String description;
	/**htmlurl*/
	@Excel(name = "htmlurl", width = 15)
    @ApiModelProperty(value = "htmlurl")
    private String htmlUrl;
	/**createTime*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "createTime")
    private java.util.Date createTime;
	/**updateTime*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "updateTime")
    private java.util.Date updateTime;
	/**createBy*/
    @ApiModelProperty(value = "createBy")
    private String createBy;
	/**updateBy*/
    @ApiModelProperty(value = "updateBy")
    private String updateBy;
	/**sysOrgCode*/
    @ApiModelProperty(value = "sysOrgCode")
    private String sysOrgCode;

    public static final int STATUS_UNPUBLISHED = 0;
    public static final int STATUS_PUBLISHED = 1;
    public static final int STATUE_STOPED = 2;

}
