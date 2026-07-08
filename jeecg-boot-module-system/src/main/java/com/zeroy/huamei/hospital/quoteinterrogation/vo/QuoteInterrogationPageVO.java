package com.zeroy.huamei.hospital.quoteinterrogation.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.AnswerInfo;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogationPicture;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecgframework.poi.excel.annotation.ExcelCollection;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.List;

/**
 * @Descrtion: 健康咨询
 * @Author: jeecg-boot
 * @Date:   2021-07-14
 * @Version: V1.0
 */
@Data
public class QuoteInterrogationPageVO {

	/**ID*/
	@Excel(name = "ID", width = 15)
	@ApiModelProperty(value = "ID")
    private java.lang.String interrogationid;
	/**患者*/
	@Excel(name = "患者", width = 15)
	@ApiModelProperty(value = "患者")
    private java.lang.String personId;
	/**标题*/
	@Excel(name = "标题", width = 15)
	@ApiModelProperty(value = "标题")
    private java.lang.String interrogationtitle;
	/**问题*/
	@Excel(name = "问题", width = 15)
	@ApiModelProperty(value = "问题")
    private java.lang.String interrogationqueswer;
	/**报价*/
	@Excel(name = "报价", width = 15)
	@ApiModelProperty(value = "报价")
    private java.math.BigDecimal interrogationprice;
	/**发布时间*/
	@Excel(name = "发布时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty(value = "发布时间")
    private java.util.Date interrogationtime;
	/**接诊状态*/
	@Excel(name = "接诊状态", width = 15, dicCode = "inter_state")
    @Dict(dicCode = "inter_state")
	@ApiModelProperty(value = "接诊状态")
    private java.lang.Integer interrogationstate;
	/**接诊医生*/
	@Excel(name = "接诊医生", width = 15)
	@ApiModelProperty(value = "接诊医生")
    private java.lang.String doctorid;
	/**接诊时间*/
	@Excel(name = "接诊时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty(value = "接诊时间")
    private java.util.Date receivetime;
	/**问诊类型*/
	@Excel(name = "问诊类型", width = 15, dicCode = "inter_type")
    @Dict(dicCode = "inter_type")
	@ApiModelProperty(value = "问诊类型")
    private java.lang.Integer interrogationtype;
	/**查看次数*/
	@Excel(name = "查看次数", width = 15)
	@ApiModelProperty(value = "查看次数")
    private java.lang.Integer looknumber;
	/**支付状态*/
	@Excel(name = "支付状态", width = 15, dicCode = "m_type")
    @Dict(dicCode = "m_type")
	@ApiModelProperty(value = "支付状态")
    private java.lang.Integer mType;
	/**订单号*/
	@Excel(name = "订单号", width = 15)
	@ApiModelProperty(value = "订单号")
    private java.lang.String orderNumber;
	/**有效开始时间*/
	@Excel(name = "有效开始时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty(value = "有效开始时间")
    private java.util.Date createConsultationTime;
	/**有效结束时间*/
	@Excel(name = "有效结束时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
	@ApiModelProperty(value = "有效结束时间")
    private java.util.Date endConsultationTime;
	/**familyfilesId*/
	@Excel(name = "familyfilesId", width = 15)
	@ApiModelProperty(value = "familyfilesId")
    private java.lang.String familyfilesId;
	/**ispj*/
	@Excel(name = "ispj", width = 15)
	@ApiModelProperty(value = "ispj")
    private java.lang.Integer ispj;
	/**timing*/
	@Excel(name = "timing", width = 15)
	@ApiModelProperty(value = "timing")
    private java.lang.Integer timing;
	/**上次就诊时间*/
	@Excel(name = "上次就诊时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
	@ApiModelProperty(value = "上次就诊时间")
    private java.util.Date consultationTime;
	/**上次就诊医院*/
	@Excel(name = "上次就诊医院", width = 15)
	@ApiModelProperty(value = "上次就诊医院")
    private java.lang.String lasthospitalvisit;
	/**lastdiagnosis*/
	@Excel(name = "lastdiagnosis", width = 15)
	@ApiModelProperty(value = "lastdiagnosis")
    private java.lang.String lastdiagnosis;
	/**wxid*/
	@Excel(name = "wxid", width = 15)
	@ApiModelProperty(value = "wxid")
    private java.lang.String wxid;
	/**转诊类型*/
	@Excel(name = "转诊类型", width = 15)
	@ApiModelProperty(value = "转诊类型")
    private java.lang.Integer referraltype;
	/**回复*/
	@Excel(name = "回复", width = 15)
	@ApiModelProperty(value = "回复")
    private java.lang.Integer reply;
	/**患病时间*/
	@Excel(name = "患病时间", width = 15)
	@ApiModelProperty(value = "患病时间")
    private java.lang.String timeofonset;
	/**服务类型*/
	@Excel(name = "服务类型", width = 15, dicCode = "service_type")
    @Dict(dicCode = "service_type")
	@ApiModelProperty(value = "服务类型")
    private java.lang.Integer servicetype;
	/**次数*/
	@Excel(name = "次数", width = 15)
	@ApiModelProperty(value = "次数")
    private java.lang.Integer chatcount;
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
    private java.lang.String createBy;
	/**updateBy*/
	@ApiModelProperty(value = "updateBy")
    private java.lang.String updateBy;
	/**sysOrgCode*/
	@ApiModelProperty(value = "sysOrgCode")
    private java.lang.String sysOrgCode;

	@ExcelCollection(name="咨询回答")
	@ApiModelProperty(value = "咨询回答")
	private List<AnswerInfo> AnswerinfoList;
	@ExcelCollection(name="咨询图片")
	@ApiModelProperty(value = "咨询图片")
	private List<QuoteInterrogationPicture> QuoteinterrogationpictureList;

}
