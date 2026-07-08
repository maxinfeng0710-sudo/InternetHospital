package com.zeroy.huamei.hospital.address.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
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
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Description: 用户地址
 * @Author: lty
 * @Date:   2023-02-27
 */
@Data
@TableName("person_address")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="person_address对象", description="用户地址")
public class PersonAddress implements Serializable {
    private static final long serialVersionUID = 1L;

	/**ID*/
	@TableId(type = IdType.ASSIGN_ID)
	@Excel(name = "ID", width = 15)
    @ApiModelProperty(value = "ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
	@Excel(name = "用户ID", width = 15)
    @ApiModelProperty(value = "用户ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long personId;
	@Excel(name = "地区", width = 15)
    @ApiModelProperty(value = "地区")
    private String location;
    @Excel(name = "门牌号", width = 15)
    @ApiModelProperty(value = "门牌号")
    private String houseNumber;
	/**收件人*/
	@Excel(name = "收件人", width = 15)
    @ApiModelProperty(value = "收件人")
    private String recipient;
	/**电话*/
	@Excel(name = "电话", width = 15)
    @ApiModelProperty(value = "电话")
    private String phone;
	/**是否默认*/
	@Excel(name = "是否默认", width = 15)
    @ApiModelProperty(value = "是否默认")
    private Boolean isDefault;
	/**操作时间*/
	@Excel(name = "操作时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "操作时间")
    private Date createTime;
    /**是否生效*/
    @Excel(name = "是否生效", width = 15)
    @ApiModelProperty(value = "是否生效")
    private Boolean isEnabled;

    @Excel(name = "区code", width = 15)
    @ApiModelProperty(value = "地区code")
    private String districtCode;

    // 经度
    private String lng;
    // 纬度
    private String lat;

    @TableField(exist = false)
    private Boolean cover;

    public String fullAddress(){
        return this.location + this.houseNumber;
    }

    public boolean isHkOrMacaoOrTaiWan() {
        return this.location.startsWith("香港") || this.location.startsWith("澳门") || this.location.startsWith("台湾");
    }
}
