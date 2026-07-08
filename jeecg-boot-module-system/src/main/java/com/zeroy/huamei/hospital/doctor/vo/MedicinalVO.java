package com.zeroy.huamei.hospital.doctor.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.codex.entity.CodexWeibao;
import com.zeroy.huamei.hospital.codex.entity.CodexWeibaoTemp;
import lombok.Data;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * @author lty
 */
@Data
public class MedicinalVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long baseId;

    @JsonIgnore
    private Integer menuId;
    /**
     * 商品通用名
     */
    private String generalName;

    /**
     * 商品名
     */
    private String chineseName;
    /**
     * 规格
     */
    private String spec;
    /**
     * 打包单位
     */
    private String unit;
    /**
     * 单位
     */
    private String doseUnit;
    /**
     * 用药途径
     */
    private String wayTo;
    /**
     * 用药天数
     */
    private Integer days;
    /**
     * 药物使用频次
     */
    private String useFrequency;
    /**
     * 药物使用次剂量
     */
    private BigDecimal secondaryDose;

    /**
     * 品牌
     */
    private String brand;
    /**
     * 来源
     */
    private Integer source;

    //医生端展示价格
    private BigDecimal displayPrice;
    //益丰药品ID
    private String code;

    private BigDecimal originalPrice;

    private BigDecimal price;

    // 配送方式：1.同城配送；2.物流配送
    private Integer deliveryType;

    // 中药代煎费支付方式：1-无；2-医生输入；3-固定
    private Integer decoctingType;

    public String getOriginalPrice(){
        if (this.originalPrice == null) {
            return "";
        }
        return this.originalPrice.stripTrailingZeros().toPlainString();
    }

//    public String getPrice(){
//        if (this.price == null) {
//            return "";
//        }
//        return this.price.stripTrailingZeros().toPlainString();
//    }

    /**
     * 限制级抗生素
     */
    private Boolean isRestrictedGradeAntibiotics;

    public MedicinalVO(){}

    public MedicinalVO(CodexWeibaoTemp codexWeibaoTemp){
        this.id = codexWeibaoTemp.getId().longValue();
        this.generalName = codexWeibaoTemp.getCommonName();
        this.spec = codexWeibaoTemp.getSpecs();
        this.price = codexWeibaoTemp.getShowPrice();
        this.source = CodexBase.SOURCE_WEIBAO;
    }

    public MedicinalVO(CodexWeibao codexWeibao){
        this.baseId = codexWeibao.getBaseId();
        this.generalName = codexWeibao.getGeneralName();
        this.spec = codexWeibao.getSpec();
        this.source = codexWeibao.getSource();
        this.price = codexWeibao.getPrice();
        this.menuId = codexWeibao.getMenuId();
        this.doseUnit = codexWeibao.getConsumptionUnit();
        this.unit = codexWeibao.getPackingUnit();
    }

    public void calcPriceWithOriginal(Integer discount) {
        this.originalPrice = this.price;
        if (this.price == null) {
            return;
        }
        this.price = this.price.multiply(new BigDecimal(discount)).divide(new BigDecimal("100"), 2, RoundingMode.DOWN);
    }

    public void calcPriceWithoutOriginal(Integer discount) {
        if (this.price == null) {
            return;
        }
        this.price = this.price.multiply(new BigDecimal(discount)).divide(new BigDecimal("100"), 2, RoundingMode.DOWN);
    }
}
