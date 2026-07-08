package com.zeroy.huamei.hospital.thirdParty.weibao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zeroy.huamei.hospital.api.weiBao.dto.sub.OrderPackageDetailDTO;
import lombok.Data;

import java.util.Date;

/**
 * 微保快递包裹信息
 *
 * @author lty
 */
@Data
@TableName("weibao_express_package")
public class WeibaoExpressPackage {

    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 商户id
     */
    private String merchantId;
    /**
     * 商户名
     */
    private String merchantName;
    /**
     * 快递id
     */
    private Integer expressId;
    /**
     * 商品编码
     */
    private String productCode;
    /**
     * 出库数量
     */
    private Integer count;
    /**
     * 创建时间
     */
    private Date createTime;

    public WeibaoExpressPackage(){}

    public WeibaoExpressPackage(OrderPackageDetailDTO dto, Integer expressId){
        this.merchantId = dto.getMerchantId();
        this.merchantName = dto.getMerchantName();
        this.productCode = dto.getProductCode();
        this.count = dto.getCount();
        this.createTime = new Date();
        this.expressId = expressId;
    }
}
