package com.zeroy.huamei.hospital.rpc.jiuzt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.List;

/**
 * 九州通处方保存返回信息
 *
 * @author lty
 */
@TableName("jiuzt_prescription")
@Data
public class JiuztPrescription {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 保存步骤
     * 0-尚未调用接口；1-保存处方；2-标品查商品；3-获取确认订单页链接
     */
    private Integer step;

    /**
     * 用药人ID，九州通
     */
    private Integer patientId;

    /**
     * 处方ID，华美浩联
     */
    private Long hmPrescriptionId;

    /**
     * 处方中心URL，九州通
     */
    private String prescriptionImageUrl;

    /**
     * 处方中心处方号，九州通
     */
    private String jztClaimNo;

    /**
     * 商店id，九州通
     */
    private String merchantShopId;

    /**
     * 商店logo，九州通
     */
    private String merchantShopLogo;

    /**
     * 商店名
     */
    private String merchantName;

    /**
     * 确认订单页URL
     */
    private String confirmOrderUrl;

    /**
     * 订单详情页URL
     */
    private String orderDetailUrl;

    /**
     * 1-成功；0-失败
     */
    private Boolean isSuccess;

    /**
     * 重试次数
     */
    private Integer retryTimes;

    /**
     * 药品清单
     */
    @TableField(exist = false)
    private List<JiuztPrescriptionSku> skus;

    public static final Integer STEP_BEGIN = 0;
    public static final Integer STEP_SAVE_PRESCRIPTION = 1;
    public static final Integer STEP_QUERY_SPU = 2;
    public static final Integer STEP_CONFIRM_ORDER_URL = 3;

    public JiuztPrescription(){}

    public JiuztPrescription(Long prescriptionId){
        this.step = STEP_BEGIN;
        this.hmPrescriptionId = prescriptionId;
        this.isSuccess = false;
        this.retryTimes = 0;
    }


}
