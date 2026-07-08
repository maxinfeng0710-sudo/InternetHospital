package com.zeroy.huamei.hospital.frequency.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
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
 * @Description: 用药频次
 * @Author: zeroy-cloud
 * @Date:   2021-07-04
 * @Version: V1.0
 */
@Data
@TableName("zeroy_frequency")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="zeroy_frequency对象", description="用药频次")
public class Frequency implements Serializable {
    private static final long serialVersionUID = 1L;

	/**ID*/
	@TableId(type = IdType.ASSIGN_ID)
	@Excel(name = "ID", width = 15)
    @ApiModelProperty(value = "ID")
    private String id;

    /**拼音码*/
	@Excel(name = "拼音码", width = 15)
    @ApiModelProperty(value = "拼音码")
    private String spellNo;

    /**名称*/
	@Excel(name = "名称", width = 15)
    @ApiModelProperty(value = "名称")
    private String chineseName;

    /**次数*/
	@Excel(name = "次数", width = 15)
    @ApiModelProperty(value = "次数")
    private Integer times;

    /**是否停用*/
	@Excel(name = "是否停用", width = 15, dicCode = "yn")
	@Dict(dicCode = "yn")
    @ApiModelProperty(value = "是否停用")
    private Integer stopFlag;

    /**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private String remarks;

    /**类别*/
    @Excel(name = "类别", width = 15, dicCode = "use_type")
    @Dict(dicCode = "use_type")
    @ApiModelProperty(value = "类别")
    private Integer useType;

    @Excel(name = "频次类别", width = 15, dicCode = "frequency_type")
    @Dict(dicCode = "frequency_type")
    @ApiModelProperty(value = "频次类别")
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer frequencyType;

    // 顺序
    private Integer sort;

	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @ApiModelProperty(value = "机构编码")
    private String sysOrgCode;
}
