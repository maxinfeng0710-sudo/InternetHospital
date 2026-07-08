package com.zeroy.huamei.hospital.thirdParty.weibao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 微保处方信息
 *
 * @author lty
 */
@Data
@TableName("weibao_prescription")
public class WeibaoPrescription {

    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 处方ID，华美浩联
     */
    private Long prescriptionId;
    /**
     * 商店id
     */
    private Long merchantId;
    /**
     * 商店名
     */
    private String merchantName;
    /**
     * 创建时间
     */
    private Date createTime;

    public WeibaoPrescription(){}

    public WeibaoPrescription(Long prescriptionId, Long merchantId, String merchantName){
        this.prescriptionId = prescriptionId;
        this.merchantId = merchantId;
        this.merchantName = merchantName;
        this.createTime = new Date();
    }
}
