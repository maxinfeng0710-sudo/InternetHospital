package com.zeroy.huamei.hospital.rpc.jiuzt.entity;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 九州通标品表
 *
 * @author lty
 */
@TableName("jiuzt_prescription_sku")
@Data
public class JiuztPrescriptionSku {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 九州通处方ID
     */
    private Long prescriptionId;

    /**
     * 单价
     */
    private BigDecimal price;

    /**
     * 库存
     */
    private BigDecimal stock;

    /**
     * 商品在店铺中的ID
     */
    private String shopSkuId;

    /**
     * 标品ID
     */
    private String skuId;

    /**
     * 更新时间（13位）
     */
    private Long updateTime;

    public JiuztPrescriptionSku() {
    }

    public JiuztPrescriptionSku(JSONObject consult) {
        this.price = new BigDecimal(consult.getString("price"));
        this.stock = consult.getBigDecimal("stock");
        this.shopSkuId = consult.getString("merchantShopSkuId");
        this.skuId = consult.getString("merchantSkuId");
        this.updateTime = consult.getLong("updateTime");
    }
}
