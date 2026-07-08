package com.zeroy.huamei.hospital.pharmacy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.hospital.pharmacy.dto.PharmacyDecoctingAmountDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.List;

/**
 * @Description: 药房管理
 * @Author: zeroy-cloud
 * @Date:   2021-07-04
 * @Version: V1.0
 */
@Data
@TableName("zeroy_pharmacy")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="zeroy_pharmacy对象", description="药房管理")
public class Pharmacy implements Serializable {
    private static final long serialVersionUID = 1L;

	/**ID*/
	@TableId(type = IdType.ASSIGN_ID)
	@Excel(name = "ID", width = 15)
    @ApiModelProperty(value = "ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    /**名称*/
    @Excel(name = "药房", width = 15)
    @ApiModelProperty(value = "药房")
    private String name;
    /**药房来源*/
    @Excel(name = "药房来源", width = 15)
    @ApiModelProperty(value = "药房来源")
    private Integer source;
	/**地址*/
	@Excel(name = "地址", width = 15)
    @ApiModelProperty(value = "地址")
    private String address;
	/**电话*/
	@Excel(name = "电话", width = 15)
    @ApiModelProperty(value = "电话")
    private String phone;
	/**联系人*/
	@Excel(name = "联系人", width = 15)
    @ApiModelProperty(value = "联系人")
    private String contactsName;
	/**联系电话*/
	@Excel(name = "联系电话", width = 15)
    @ApiModelProperty(value = "联系电话")
    private String contactsPhone;
	/**药房类别*/
    // 0-西药房；1-中药房
	@Excel(name = "药房类别", width = 15, dicCode = "pharmacy_type")
	@Dict(dicCode = "pharmacy_type")
    @ApiModelProperty(value = "药房类别")
    private Integer pharmacyType;
	/**状态*/
	@Excel(name = "状态", width = 15)
    @ApiModelProperty(value = "状态")
    private Boolean isEnabled;

    @ApiModelProperty(value = "店员")
    private String clerk;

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
	/**创建人*/
    @ApiModelProperty(value = "创建人")
    private String createBy;
	/**修改人*/
    @ApiModelProperty(value = "修改人")
    private String updateBy;
	/**机构编码*/
    @ApiModelProperty(value = "机构编码")
    private String sysOrgCode;

    /**
     * 是否支持线上退款（true-支持，false-不支持）
     */
    @ApiModelProperty(value = "是否支持线上退款")
    private Boolean supportOnlineRefund;

    /**
     * 是否支持用户发货前取消订单（true-支持，false-不支持）
     */
    @ApiModelProperty(value = "是否支持用户发货前取消订单")
    private Boolean supportCancelBeforeDelivery;

    // 是否自有商户
    private Boolean isMch;
    // 微信收款商户号
    private String mchId;
    // 微信收款商户秘钥 APIv2
    private String mchKey;

    // 商户 API 密钥路径
    private String keyPath;
    // 微信支付商户私钥文件路径
    private String privateKeyPath;
    // 微信支付商户证书文件
    private String privateCertPath;

    // 中药代煎费支付方式：1-无；2-医生输入；3-固定
    private Integer decoctingType;

    // 是否在商城展示
    private Boolean isShowShop;

    @TableField(exist = false)
    private List<PharmacyDecoctingAmountDTO> decoctingAmount;

    @TableField(exist = false)
    private String qualification;

    public static final int DECOCTING_TYPE_ZERO = 1;
    public static final int DECOCTING_TYPE_DOCTOR_ENTER = 2;
    public static final int DECOCTING_TYPE_FIXED = 3;

}
