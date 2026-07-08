package com.zeroy.huamei.hospital.messages.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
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
 * @Description: im_messages
 * @Author: zeroy-cloud
 * @Date:   2022-03-25
 * @Version: V1.0
 */
@Data
@TableName("im_messages")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="im_messages对象", description="im_messages")
public class Messages implements Serializable {
    private static final long serialVersionUID = 1L;

	/**ID*/
	@TableId(type = IdType.ASSIGN_ID)
	@Excel(name = "ID", width = 15)
    @ApiModelProperty(value = "ID")
    private Long id;
	/**消息内容*/
	@Excel(name = "消息内容", width = 15)
    @ApiModelProperty(value = "消息内容")
    private String messages;
	/**状态*/
	@Excel(name = "状态", width = 15)
    @ApiModelProperty(value = "状态")
    private Integer status;
	/**时间*/
	@Excel(name = "时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "时间")
    private Date createTime;
	/**发送者*/
	@Excel(name = "发送者", width = 15)
    @ApiModelProperty(value = "发送者")
    private Long fromId;
	/**接收者*/
	@Excel(name = "接收者", width = 15)
    @ApiModelProperty(value = "接收者")
    private Long toId;
	/**问诊id*/
	@Excel(name = "问诊id", width = 15)
    @ApiModelProperty(value = "问诊id")
    private Long interrogationId;

    // 1-文本消息；2-语音消息；3-视频消息；
    // 4-混流消息。存储的是文件id及文件地址
    private Integer type;

    /**IM消息标记-主要对医患双方聊天标识*/
    @Excel(name = "IM消息标记-主要对医患双方聊天标识", width = 15)
    @ApiModelProperty(value = "IM消息标记-主要对医患双方聊天标识")
    private String imChatId;

    /**IM消息标记-标记通话-角色 1：患者 2：医生*/
    @Excel(name = "IM消息标记-标记通话-角色", width = 15)
    @ApiModelProperty(value = "IM消息标记-标记通话-角色")
    private String userType;

    public Messages(){}

    public Messages(String messages, Integer status, Date createTime, Long fromId, Long toId, Long interrogationId, Integer type){
        this.messages = messages;
        this.status = status;
        this.createTime = createTime;
        this.fromId = fromId;
        this.toId = toId;
        this.interrogationId = interrogationId;
        this.type = type;
    }

    public Messages(QuoteInterrogation interrogation){
        this.fromId = interrogation.getDoctorId();
        this.toId = interrogation.getPersonId();
        this.createTime = new Date();
        this.interrogationId = interrogation.getId();
        this.status = ConstantUtil.MESSAGE_STATUS_RECEIVE;
        this.type = 4;
    }
}
