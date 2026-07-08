package com.zeroy.huamei.hospital.jiuzt.express.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 九州通快递状态
 *
 * @author lty
 */
@Data
@TableName("jiuzt_express_status")
public class JiuztExpressStatus {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 快递单id
     */
    private Long expressId;

    private Integer status;

    // 已发货
    public static int STATUS_SEND = 1;
    // 已收货
    public static int STATUS_RECEIVE = 2;

    public JiuztExpressStatus(){}

    public JiuztExpressStatus(Long expressId){
        this.expressId = expressId;
        this.status = STATUS_RECEIVE;
    }

}
