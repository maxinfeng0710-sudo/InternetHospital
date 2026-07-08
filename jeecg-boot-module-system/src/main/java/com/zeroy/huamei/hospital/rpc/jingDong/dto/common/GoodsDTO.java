package com.zeroy.huamei.hospital.rpc.jingDong.dto.common;

import com.zeroy.huamei.hospital.prescription.dto.ItemsDTO;
import com.zeroy.huamei.hospital.rpc.jingDong.util.JDConstant;
import lombok.Data;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Data
public class GoodsDTO {
    // 拖寄物描述；长度1-200；不可含有生僻字或Emoji表情
    private String name;
    // 商品件数，单位：件，需大于0，orderOrigin为2时必填；港澳跨境业务必填
    private Integer quantity;
    // 重量，长度1-5；单位：kg；保留小数点后两位；长度1-8，必须大于0，不同的产品类型，重量上限不同，最大不能超过10000KG
    private Integer weight;
    // 体积，长度1-5：单位：cm³；保留小数点后两位；长度1-8，必须大于0，如果length、width、 hight均不是空，此处应填写三者之积
    private Integer volume;
    // 币种编码，长度30；港澳进出口业务必填，其他场景可不填写
    private String currencyCode;
    // 件数单位 如件、个；港澳进出口业务必填，其他场景可不填写
    private String quantityUnit;
    // 商品单价港澳进出口业务必填，其他场景可不填写
    private BigDecimal unitPrice;
    // 港澳下单必传
    private Map<String, String> extendProps;

    public GoodsDTO() {
        this.name = JDConstant.CARGO_DEFAULT_NAME;
        this.quantity = JDConstant.CARGO_DEFAULT_QUANTITY;
        this.weight = JDConstant.CARGO_DEFAULT_WEIGHT;
        this.volume = JDConstant.CARGO_DEFAULT_VOLUME;
        this.currencyCode = "CNY";
        this.quantityUnit = "件";
        this.unitPrice = BigDecimal.ONE;
        // https://open.jdl.com/#/open-business-document/access-guide/267/55307
        this.extendProps = new HashMap<>();
        this.extendProps.put("hsCode", "3004909099");
        this.extendProps.put("goodsQuantityUnitCode", "35");
        this.extendProps.put("oriProductionField", "中国大陆");
        this.extendProps.put("oriProductionFieldCode", "142");
        this.extendProps.put("specifications", "盒");
    }

    public GoodsDTO(ItemsDTO item) {
        this.name = item.getName();
        this.quantity = item.getTotalDose().intValue();
        this.weight = JDConstant.CARGO_DEFAULT_WEIGHT;
        this.volume = JDConstant.CARGO_DEFAULT_VOLUME;
        this.currencyCode = "CNY";
        this.quantityUnit = "件";
        this.unitPrice = item.getRetailPrice();
        // https://open.jdl.com/#/open-business-document/access-guide/267/55307
        this.extendProps = new HashMap<>();
        this.extendProps.put("hsCode", "3004909099");
        this.extendProps.put("goodsQuantityUnitCode", "35");
        this.extendProps.put("oriProductionField", "中国大陆");
        this.extendProps.put("oriProductionFieldCode", "142");
        this.extendProps.put("specifications", item.getSpec());
    }
}
