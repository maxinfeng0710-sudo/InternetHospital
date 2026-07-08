package com.zeroy.huamei.hospital.api.jiuzt.dto;

import lombok.Data;

/**
 * 药品信息
 *
 * @author lty
 */
@Data
public class MedicineDTO {
    /**
     * 渠道服务编码
     */
    private String channelCode;
    /**
     * 标品code
     */
    private String code;
    /**
     * 1:标品资料更新 ;2:店铺商品新增 ;3:店铺商品上架 ;4:店铺商品下架
     */
    private Integer type;
    /**
     * 更新时间
     */
    private Long updateTime;

}
