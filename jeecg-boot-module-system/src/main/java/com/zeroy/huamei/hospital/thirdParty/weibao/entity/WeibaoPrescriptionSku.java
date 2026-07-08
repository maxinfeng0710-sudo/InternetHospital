package com.zeroy.huamei.hospital.thirdParty.weibao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 微保处方内涵盖的药品信息
 *
 * @author lty
 */
@Data
@TableName("weibao_prescription_sku")
public class WeibaoPrescriptionSku {

    @TableId(type = IdType.AUTO)
    private Integer id;
    /**
     * 微保处方id
     */
    private Integer prescriptionId;
    /**
     * 单价
     */
    private BigDecimal price;
    /**
     * 店铺商品ID
     */
    private String productCode;
    /**
     * 数量
     */
    private Integer count;

    public WeibaoPrescriptionSku(){}

    public WeibaoPrescriptionSku(Integer prescriptionId,
                                 BigDecimal totalDose,
                                 BigDecimal retailPrice,
                                 String productCode) {
        this.prescriptionId = prescriptionId;
        this.price = retailPrice;
        this.count = totalDose.intValue();
        this.productCode = productCode;

    }
}
