package com.zeroy.huamei.hospital.thirdParty.nuanwa.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 暖哇报销回填信息
 *
 * @author lty
 */
@Data
@TableName("nuan_wa_reimbursement")
public class NuanWaReimbursement {

    @TableId(type = IdType.AUTO)
    private Integer id;

    // 1-问诊；2-商城
    private Integer type;

    // 报销金额
    private String amount;

    // 问诊则关联prescription；商城则关联shop_order
    private Long bizId;

    private Date createTime;

    public static final int TYPE_QUOTE = 1;
    public static final int TYPE_SHOP = 2;

}
