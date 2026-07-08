package com.zeroy.huamei.hospital.pharmacy.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zeroy.huamei.hospital.pharmacy.dto.PharmacyDecoctingAmountDTO;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Description: 药房代煎费配置
 */
@Data
@TableName("pharmacy_decocting_amount")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "pharmacy_decocting_amount对象", description = "药房代煎费配置")
public class PharmacyDecoctingAmount implements Serializable {
    private static final long serialVersionUID = 1L;

	@TableId(type = IdType.ASSIGN_ID)
    private Long id;

    // 药房ID
    private Long pharmacyId;

    // 制药方式  1,2,3
    private String drugDosage;

    // 每剂费用
    private BigDecimal amount;

    public PharmacyDecoctingAmount(){}

    public PharmacyDecoctingAmount(PharmacyDecoctingAmountDTO dto){
        this.drugDosage = String.join(",", dto.getDrugDosage());
        this.amount = dto.getAmount();
    }
}
