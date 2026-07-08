package com.zeroy.huamei.hospital.view.entity;

import java.io.Serializable;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 浏览记录
 * @Author: zeroy-cloud
 * @Date:   2022-03-23
 * @Version: V1.0
 */
@Data
@TableName("zeroy_view")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="zeroy_view对象", description="浏览记录")
public class View implements Serializable {
    private static final long serialVersionUID = 1L;
	/**ID*/
	@Excel(name = "ID", width = 15)
    @ApiModelProperty(value = "ID")
	@TableId(value = "viewid", type = IdType.ASSIGN_ID)
    private java.lang.String id;
	/**问诊ID*/
	@Excel(name = "问诊ID", width = 15)
    @ApiModelProperty(value = "问诊ID")
    @TableField(value = "interrogationid")
    private java.lang.String vid;
	/**浏览人*/
	@Excel(name = "浏览人", width = 15)
    @ApiModelProperty(value = "浏览人")
    @TableField(value = "publish_id")
    private java.lang.String pid;
	/**浏览时间*/
	@Excel(name = "浏览时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "浏览时间")
    private java.util.Date creattime;
}
