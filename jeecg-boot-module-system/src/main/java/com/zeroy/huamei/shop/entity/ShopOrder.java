package com.zeroy.huamei.shop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.hospital.familyfiles.dto.InsuranceCalcResponseDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description: 商店订单
 * @Date:   2023-08-08
 */
@Slf4j
@Data
@TableName("shop_order")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="shop_order对象", description="商店订单")
public class ShopOrder implements Serializable {
    private static final long serialVersionUID = 1L;

	@TableId(type = IdType.AUTO)
    private Integer id;

    // 支付状态：1-未支付；2-已支付；3-已退款；4-已超时取消 11-退款中
    private Integer status;

    // 物流状态：0-未发货；1-已发货；2-已退回；3-已送达
    private Integer deliveryStatus;

    // 商户订单号
    private String outTradeNo;

    // 交易单号（微信回调返回
    private String transactionNo;

    // 商品金额（折扣后，未计算保险）金额
    private BigDecimal goodsAmount;

    // 商品金额（实际应付）
    private BigDecimal goodsActualAmount;

    // 物流金额（实际应付）
    private BigDecimal expressAmount;

    // 总金额
    private BigDecimal totalAmount;

    // 创建时间
    private Date createTime;

    // 过期时间
    private Date expireTime;

    // 支付时间
    private Date payTime;

    // 完成时间
    private Date finishTime;

    // 交付方式：1-物流；2-自取
    private Integer deliveryType;

    // 订单来源：CodexBase.SOURCE_XXX
    private Integer pharmacy;

    // 用户ID
    private Long personId;

    // 来源：99-浩瀚众康；103-暖哇
    private String source;

    // 三方ID
    private String thirdPartyId;

    // 原总价
    private BigDecimal originalAmount;

    // 原商品总价
    private BigDecimal originalGoodsAmount;

    // 商品优惠金额
    private BigDecimal goodsDiscount;

    // 物流优惠金额
    private BigDecimal expressDiscount;

    // 京东物流类型ed-m-0001特惠送、ed-m-0001、特惠送
    private String typeLogistics;

    // 权益中商品优惠金额
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal equityGoodsDiscount;

    // 权益中物流优惠金额
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal equityExpressDiscount;

    // 权益中保险赔付金额
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal insuranceClaim;

    // 权益中总优惠金额
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal totalDiscount;

    // 优惠活动ID（业务系统的计算价格id，支付前需校验是否有效）
    @JsonSerialize(using = ToStringSerializer.class)
    private Integer discountId;

    // 门诊病历ID
    private String interrogationId;

    // 商家ID(药房网独特属性)
    private String storeId;

    // 物流ID(药房网独特属性)
    private String logisticsId;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "退款时间")
    private Date refundTime;

    /**
     * 退款备注信息
     */
    private String refundRemark;

    public BigDecimal getEquityGoodsDiscount() {
        return this.equityGoodsDiscount == null ? BigDecimal.ZERO : this.equityGoodsDiscount;
    }
    public BigDecimal getEquityExpressDiscount() {
        return this.equityExpressDiscount == null ? BigDecimal.ZERO : this.equityExpressDiscount;
    }
    public BigDecimal getInsuranceClaim() {
        return this.insuranceClaim == null ? BigDecimal.ZERO : this.insuranceClaim;
    }

    /**
     * 设置商品应付价。
     * 如果物流价格已有，则设置应付总价
     * 如果商品原价已有，则设置商品折扣额
     */
    public void setGoodsAmount(BigDecimal goodsAmount) {
        this.goodsAmount = goodsAmount;
        if (this.goodsAmount == null) {
            return;
        }
        // 商品原价已有，则设置商品折扣额
        if (this.originalGoodsAmount != null) {
            this.goodsDiscount = this.originalGoodsAmount.subtract(this.goodsAmount);
        }
    }

    public void setGoodsActualAmount(BigDecimal goodsActualAmount) {
        this.goodsActualAmount = goodsActualAmount;
        if (this.goodsActualAmount == null) {
            return;
        }
        if (this.expressAmount != null) {
            this.totalAmount = this.goodsActualAmount.add(this.expressAmount);
        }
    }

    /**
     * 设置商品原总价。
     * 如果物流价格已有，则设置划线价
     * 如果商品应付价已有，则设置商品折扣价
     */
    public void setOriginalGoodsAmount(BigDecimal originalGoodsAmount) {

        this.originalGoodsAmount = originalGoodsAmount;
        if (this.originalGoodsAmount == null) {
            return;
        }
        // 物流价格已有，则设置划线价
        if (this.expressAmount != null) {
            this.originalAmount = this.originalGoodsAmount.add(this.expressAmount);
        }
        // 商品应付价已有，则设置商品折扣价
        if (this.goodsAmount != null) {
            this.goodsDiscount = this.originalGoodsAmount.subtract(this.goodsAmount);
        }
    }

    /**
     * 设置物流价格。
     * 如果商品应付价已有，则设置应付总价
     * 如果原商品总价已有，则设置原总价
     */
    public void setExpressAmount(BigDecimal expressAmount) {
        this.expressAmount = expressAmount;
        if (this.expressAmount == null) {
            return;
        }
        if (this.goodsActualAmount != null) {
            this.totalAmount = this.goodsActualAmount.add(this.expressAmount);
        }
        if (this.originalGoodsAmount != null) {
            this.originalAmount = this.originalGoodsAmount.add(this.expressAmount);
        }
    }

    /**
     * 是否支付过期
     */
    public boolean overtimeUnpaid(){
        return this.status == STATUS_UNPAID && this.expireTime.getTime() < System.currentTimeMillis();
    }

    /**
     * 是否是待支付状态
     */
    public boolean unpaid(){
        return this.status == STATUS_UNPAID && this.expireTime.getTime() > System.currentTimeMillis();
    }

    // 支付状态：-1 未生效订单；1-未支付；2-已支付；3-已退款；4-已超时取消
    public static final int STATUS_DISABLED = -1;
    public static final int STATUS_UNPAID = 1;
    public static final int STATUS_PAID = 2;
    public static final int STATUS_REFUND = 3;
    public static final int STATUS_EXPIRE = 4;
    public static final int STATUS_FIFTEEN = 15;

    // 物流状态：0-未发货；1-已发货；2-已退回；3-已送达
    public static final int DELIVERY_STATUS_WAITING = 0;
    public static final int DELIVERY_STATUS_DISPENSING = 1;
    public static final int DELIVERY_STATUS_SEND_BACK = 2;
    public static final int DELIVERY_STATUS_SEND_POST = 3;

    // 交付方式：1-物流；2-自取；3-同城配送
    public static final int DELIVERY_TYPE_EXPRESS = 1;
    public static final int DELIVERY_TYPE_SELF_PICKUP = 2;
    public static final int DELIVERY_TYPE_O2O = 3;

    // 药房：1-仟佰岁
    public static final int PHARMACY_QIANBS = 1;

    //药房网
    /**
     * 处方支付状态：已支付
     */
    public static int ORDER_STATUS_PAID = 1;

    /**
     * 处方支付状态：已退费
     */
    public static int ORDER_STATUS_REFUND = 2;


    /**
     * 处方物流状态：已发出
     */
    public static int EXPRESS_STATUS_DISPENSING = 3;

    /**
     * 处方物流状态：已送达
     */
    public static int EXPRESS_STATUS_SEND_POST = 4;


    /**
     * 处方物流状态：未发出
     */
    public static int EXPRESS_STATUS_WAITING = 5;

    /**
     * 处方物流状态：已退回
     */
    public static int EXPRESS_STATUS_SEND_BACK = 6;

    public ShopOrder(){}

    public ShopOrder(Long personId){
        this.status = STATUS_DISABLED;
        this.deliveryStatus = DELIVERY_STATUS_WAITING;
        this.expressAmount = BigDecimal.ZERO;
        this.expressDiscount = BigDecimal.ZERO;
        this.personId = personId;
    }

    public void setDiscountPrice(InsuranceCalcResponseDTO calcResponse) {
        this.insuranceClaim = calcResponse.getInsuranceClaim();
        this.equityGoodsDiscount = calcResponse.getMedicalDiscount();
        this.equityExpressDiscount = calcResponse.getExpressDiscount();
        this.totalDiscount = calcResponse.getTotalDiscount();
        this.discountId = calcResponse.getId();
        this.totalAmount = this.goodsActualAmount.add(this.expressAmount);
        this.setGoodsActualAmount(calcResponse.getMedicalTotalAmount()
                .subtract(calcResponse.getInsuranceClaim())
                .subtract(calcResponse.getMedicalDiscount()));
    }
}
