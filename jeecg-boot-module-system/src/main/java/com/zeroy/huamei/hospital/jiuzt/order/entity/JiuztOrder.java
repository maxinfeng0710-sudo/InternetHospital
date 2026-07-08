package com.zeroy.huamei.hospital.jiuzt.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 九州通订单信息
 *
 * @author lty
 */
@Data
@TableName("jiuzt_order")
public class JiuztOrder {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 订单ID
     */
    private Long jiuztPrescriptionId;

    private Date createTime;

    /**
     * 订单编号
     */
    @NotEmpty(message = "订单编号不可为空")
    private String orderNo;

    /**
     * 订单总价
     */
    @NotNull(message = "订单总价不可为空")
    private BigDecimal amount;

    /**
     * 订单状态
     * 0-未支付；1-已支付；2-已关闭
     */
    private Integer status;

    private Boolean enabled;

    private Date paymentTime;

    public void setStatus(Integer status) {
        if (STATUS_UNPAID.equals(status) || STATUS_PAID.equals(status) || STATUS_CLOSED.equals(status)) {
            this.status = status;
        } else if (status_wait.equals(status)) {
            this.status = STATUS_UNPAID;
        } else if (status_close.equals(status)) {
            this.status = STATUS_CLOSED;
        } else {
            this.status = STATUS_PAID;
        }
    }

    public static final Integer STATUS_UNPAID = 0;
    public static final Integer STATUS_PAID = 1;
    public static final Integer STATUS_CLOSED = 2;

    //订单状态: 1010=待支付; 1020=已支付; 1030=待确认; 1031=已确认; 1040=待审核; 1050=待发货; 1060=已发货; 1070=已签收; 1999=已完成; 9000=已关闭
    private static final Integer status_wait = 1010;
    private static final Integer status_close = 9000;
}
