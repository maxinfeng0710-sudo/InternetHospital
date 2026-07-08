package com.zeroy.huamei.hospital.pharmacy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zeroy.huamei.hospital.pharmacy.dto.PharmacyChannelConfigDTO;
import io.swagger.annotations.ApiModel;
import lombok.Data;

/**
 * @Description: 药房目录分渠道配置
 * @Author: lty
 * @Date: 2024-01-03
 */
@Data
@TableName("pharmacy_channel_config")
@ApiModel(value = "pharmacy_channel_config对象", description = "药房目录分渠道配置表")
public class PharmacyChannelConfig {

    @TableId(type = IdType.AUTO)
    private Integer id;
    // 目录ID
    private String menuIds;
    // 渠道号
    private String channel;
    // 是否展示划线价
    private Boolean showOriginalPrice;
    // 是否允许同城配送
    private Boolean allowOto;
    // 健康商城展示文案
    private String shopDoc;
    // 医生开方展示文案
    private String doctorDoc;
    // 是否门诊险
    private Boolean isInsurance;

    // 自动推送地址
    private Boolean automaticPushAddress;

    public PharmacyChannelConfig(){}

    public PharmacyChannelConfig(PharmacyChannelConfigDTO dto){
        if (dto.getMenuIds() != null) {
            this.menuIds = "";
            for (Integer menuId : dto.getMenuIds()) {
                this.menuIds += menuId + ",";
            }
            if (this.menuIds.length() > 0) {
                this.menuIds = this.menuIds.substring(0, this.menuIds.length() - 1);
            }
        }
        this.channel = dto.getChannel();
        this.showOriginalPrice = dto.getShowOriginalPrice();
        this.allowOto = dto.getAllowOto();
        this.shopDoc = dto.getShopDoc();
        this.doctorDoc = dto.getDoctorDoc();
        this.automaticPushAddress = dto.getAutomaticPushAddress();
        this.isInsurance = dto.getIsInsurance();
    }
}
