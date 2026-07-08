package com.zeroy.huamei.hospital.pharmacy.dto;

import cn.hutool.core.util.StrUtil;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyChannelConfig;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @Description: 药房代煎费配置
 */
@Data
public class PharmacyChannelConfigDTO {
    // 目录ID
    private List<Integer> menuIds;
    // 渠道号
    @NotBlank(message = "渠道号不可为空！")
    private String channel;
    // 是否展示划线价
    @NotNull(message = "展示划线价不可为空！")
    private Boolean showOriginalPrice;
    // 是否允许同城配送
    @NotNull(message = "是否允许同城配送！")
    private Boolean allowOto;
    // 健康商城展示文案
    private String shopDoc;
    // 医生开方展示文案
    private String doctorDoc;
    // 自动推送地址
    private Boolean automaticPushAddress;
    // 是否门诊险
    private Boolean isInsurance;

    public PharmacyChannelConfigDTO(){}

    public PharmacyChannelConfigDTO(PharmacyChannelConfig config, String channel) {
        this.menuIds = new ArrayList<>();
        this.allowOto = true;
        this.channel = channel;
        if (config == null) {
            return;
        }
        this.channel = config.getChannel();
        this.showOriginalPrice = config.getShowOriginalPrice();
        this.allowOto = config.getAllowOto();
        this.shopDoc = config.getShopDoc();
        this.doctorDoc = config.getDoctorDoc();
        this.automaticPushAddress = config.getAutomaticPushAddress();
        this.isInsurance = config.getIsInsurance();
        if (StrUtil.isNotEmpty(config.getMenuIds())) {
            List<String> t = Arrays.asList(config.getMenuIds().split(","));
            this.menuIds = new ArrayList<>();
            for (String s : t) {
                this.menuIds.add(Integer.parseInt(s));
            }
        }

    }

}
