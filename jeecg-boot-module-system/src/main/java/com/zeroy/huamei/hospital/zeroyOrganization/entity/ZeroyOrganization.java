package com.zeroy.huamei.hospital.zeroyOrganization.entity;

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
 * @Description: 科室管理
 * @Author: zeroy-cloud
 * @Date:   2021-07-03
 * @Version: V1.0
 */
@Data
@TableName("zeroy_organization")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="zeroy_organization对象", description="科室管理")
public class ZeroyOrganization implements Serializable {
    private static final long serialVersionUID = 1L;

	/**科室ID*/
	@TableId(type = IdType.ASSIGN_ID)
	@Excel(name = "科室ID", width = 15)
    @ApiModelProperty(value = "科室ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
	/**编码*/
	@Excel(name = "编码", width = 15)
    @ApiModelProperty(value = "编码")
    private String organizationCode;
    /**名称*/
    @Excel(name = "名称", width = 15)
    @ApiModelProperty(value = "名称")
    private String organizationName;
    /**名称*/
    @Excel(name = "正高级医师姓名", width = 15)
    @ApiModelProperty(value = "正高级医师姓名")
    private String principalDoctorName;
    /**名称*/
    @Excel(name = "正高级医师身份证号码", width = 15)
    @ApiModelProperty(value = "正高级医师身份证号码")
    private String principalDoctorCertId;
    /**名称*/
    @Excel(name = "副高级医师姓名", width = 15)
    @ApiModelProperty(value = "副高级医师姓名")
    private String deputyDoctorName;
    /**名称*/
    @Excel(name = "副高级医师身份证号码", width = 15)
    @ApiModelProperty(value = "副高级医师身份证号码")
    private String deputyDoctorCertId;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private String organizationRemark;
	/**显示顺序*/
	@Excel(name = "显示顺序", width = 15)
    @ApiModelProperty(value = "显示顺序")
    private Integer sortCode;
	/**是否停用*/
	@Excel(name = "是否启用", width = 15)
    @ApiModelProperty(value = "是否启用")
    private Boolean isEnabled;
	/**上级ID*/
	@Excel(name = "上级ID", width = 15)
    @ApiModelProperty(value = "上级ID")
    private String parentId;
	/**联系电话*/
	@Excel(name = "联系电话", width = 15)
    @ApiModelProperty(value = "联系电话")
    private String phone;
	/**负责人*/
	@Excel(name = "负责人", width = 15)
    @ApiModelProperty(value = "负责人")
    private String manager;
	/**联系人*/
	@Excel(name = "联系人", width = 15)
    @ApiModelProperty(value = "联系人")
    private String linker;
	/**类型*/
	@Excel(name = "类型", width = 15, dicCode = "office_type")
	@Dict(dicCode = "office_type")
    @ApiModelProperty(value = "类型")
    private String officeType;
	/**科室状态*/
	@Excel(name = "科室状态", width = 15, dicCode = "depart_state")
	@Dict(dicCode = "depart_state")
    @ApiModelProperty(value = "科室状态")
    private String state;
	/**医院ID*/
	@Excel(name = "医院ID", width = 15)
    @ApiModelProperty(value = "医院ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long institutionId;
	/**是否推荐*/
	@Excel(name = "是否推荐", width = 15, dicCode = "yn")
	@Dict(dicCode = "yn")
    @ApiModelProperty(value = "是否推荐")
    private Boolean isRecommend;
	/**图片*/
	@Excel(name = "图片", width = 15)
    @ApiModelProperty(value = "图片")
    private String organizationImg;
	/**创建时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;
	/**修改时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "修改时间")
    private Date updateTime;
	/**创建人*/
    @ApiModelProperty(value = "创建人")
    private String createBy;
	/**修改人*/
    @ApiModelProperty(value = "修改人")
    private String updateBy;
	/**部门编码*/
    @ApiModelProperty(value = "部门编码")
    private String sysOrgCode;
}
