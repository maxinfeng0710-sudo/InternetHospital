package com.zeroy.huamei.hospital.jiuzt.express.vo;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.util.Date;

/**
 * 九州通快递状态
 *
 * @author lty
 */
@Data
@TableName("jiuzt_express_status")
public class JiuztExpressStatusVO {
    /**
     * 快递单id
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long expressId;

    private String expressCompany;

    private String expressNo;

    private Integer status;

    private Date createTime;

    // 已发货
    public static int STATUS_SEND = 1;
    // 已收货
    public static int STATUS_RECEIVE = 2;

}
