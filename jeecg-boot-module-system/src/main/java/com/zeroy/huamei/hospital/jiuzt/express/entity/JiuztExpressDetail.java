package com.zeroy.huamei.hospital.jiuzt.express.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zeroy.huamei.hospital.api.jiuzt.dto.OrderPackageDetailBean;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 九州通快递信息
 *
 * @author lty
 */
@Data
@TableName("jiuzt_express_detail")
public class JiuztExpressDetail {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 快递ID
     */
    private Long expressId;

    /**
     * 店铺商品ID
     */
    private String shopSkuId;

    /**
     * 标品id
     */
    private String skuId;

    /**
     * 商店id
     */
    private String shopId;

    /**
     * 商品名
     */
    private String productName;

    /**
     * 出库数量
     */
    private BigDecimal productItemOutNum;

    public JiuztExpressDetail(){}

    public JiuztExpressDetail(OrderPackageDetailBean detail){
        this.shopSkuId = detail.getStoreMpId();
        this.skuId = detail.getCode();
        this.shopId = detail.getMpId();
        this.productName = detail.getProductCname();
        this.productItemOutNum = detail.getProductItemOutNum();
    }

}
