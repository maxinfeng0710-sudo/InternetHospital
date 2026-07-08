package com.zeroy.huamei.hospital.zeroyTelephoneMaintenance.entity;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @Description: 电话维护
 * @Author: zeroy-cloud
 * @Date:   2023-03-15
 * @Version: V1.0
 */
@Data
@TableName("zeroy_telephone_maintenance")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="zeroy_telephone_maintenance对象", description="电话维护")
public class TelephoneMaintenance implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "主键")
    private String id;
	/**创建人*/
    @ApiModelProperty(value = "创建人")
    private String createBy;
	/**创建日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建日期")
    private Date createTime;
	/**更新人*/
    @ApiModelProperty(value = "更新人")
    private String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "更新日期")
    private Date updateTime;
	/**所属部门*/
    @ApiModelProperty(value = "所属部门")
    private String sysOrgCode;
	/**电话号码*/
	@Excel(name = "电话号码", width = 15)
    @ApiModelProperty(value = "电话号码")
    private String mobile;
	/**姓名*/
	@Excel(name = "姓名", width = 15)
    @ApiModelProperty(value = "姓名")
    private String name;
	/**短信模版*/
	@Excel(name = "短信模版", width = 15)
    @ApiModelProperty(value = "短信模版")
    private String smsDescription;
	/**状态*/
	@Excel(name = "状态", width = 15)
    @ApiModelProperty(value = "状态")
    private Integer statue;
    /**消息标识- JD*/
    @Excel(name = "消息标识", width = 15)
    @ApiModelProperty(value = "消息标识")
    private String type;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private String remark;


    @TableField(exist = false)
    private List<String> mobiles;

    @TableField(exist = false)
    private List<String> types;

    // 通知类型：1-短信；2-电话
    private Integer noticeType;

    /**
     * 电话通知时间范围
     */
    private Integer telephoneReminderBeginMinute;
    private Integer telephoneReminderBeginHour;
    private Integer telephoneReminderEndMinute;
    private Integer telephoneReminderEndHour;

    // 通知类型：短信
    public static final int NOTICE_TYPE_MSG = 1;
    // 通知类型：电话
    public static final int NOTICE_TYPE_PHONE = 2;

    public boolean needCall(){
        if (telephoneReminderBeginHour == null
                || telephoneReminderBeginMinute == null
                || telephoneReminderEndHour == null
                || telephoneReminderEndMinute == null) {
            return false;
        }

        Date now = new Date();
        int hour = DateUtil.hour(now, true);
        int minute = DateUtil.minute(now);

        if (telephoneReminderBeginHour < telephoneReminderEndHour
                || (telephoneReminderBeginHour.equals(telephoneReminderEndHour) && telephoneReminderBeginMinute < telephoneReminderEndMinute)) {
            // 开始时间在结束时间之前
            if (telephoneReminderBeginHour.equals(telephoneReminderEndHour)) {
                // 10:10 - 10:50
                if (hour == telephoneReminderBeginHour) {
                    return minute >= telephoneReminderBeginMinute && minute <= telephoneReminderEndMinute;
                }
                return false;
            } else {
                // 10:40 - 20:40
                if (hour > telephoneReminderBeginHour
                        && hour < telephoneReminderEndHour) {
                    return true;
                }
                if (hour == telephoneReminderBeginHour) {
                    return minute >= telephoneReminderBeginMinute;
                }
                if (hour == telephoneReminderEndHour) {
                    return minute <= telephoneReminderEndMinute;
                }
                return false;
            }

        } else if (telephoneReminderBeginHour.equals(telephoneReminderEndHour) && telephoneReminderBeginMinute.equals(telephoneReminderEndMinute)){
            // 两个时间相同，覆盖所有时间
            return true;
        } else {
            // 开始时间在结束时间之后，则反向计算
            if (telephoneReminderBeginHour.equals(telephoneReminderEndHour)) {
                // 20:50 - 20:10
                if (hour == telephoneReminderBeginHour) {
                    return minute >= telephoneReminderBeginMinute || minute <= telephoneReminderEndMinute;
                }
                return true;
            } else {
                // 20:40 - 10:40
                if (hour > telephoneReminderBeginHour
                        || hour < telephoneReminderEndHour) {
                    return true;
                }
                if (hour == telephoneReminderBeginHour) {
                    return minute >= telephoneReminderBeginMinute;
                }
                if (hour == telephoneReminderEndHour) {
                    return minute <= telephoneReminderEndMinute;
                }
                return false;
            }

        }
    }
}
