package com.zeroy.huamei.hospital.quoteinterrogation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;

/**
 * @Descrtion: 咨询回答
 */
@Data
@TableName("zeroy_answer_info")
public class AnswerInfo implements Serializable {
    private static final long serialVersionUID = 1L;

	/**回答ID*/
	@TableId(type = IdType.ASSIGN_ID)
	@Excel(name = "回答ID", width = 15)
    @ApiModelProperty(value = "回答ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
	/**回答人*/
	@Excel(name = "回答人", width = 15)
    @ApiModelProperty(value = "回答人")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long doctorId;
	/**回答详情*/
	@Excel(name = "回答详情", width = 15)
    @ApiModelProperty(value = "回答详情")
    private String answerText;
	/**问题*/
    @ApiModelProperty(value = "问题")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long questionId;
	/**createTime*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "createTime")
    private java.util.Date createTime;
}
