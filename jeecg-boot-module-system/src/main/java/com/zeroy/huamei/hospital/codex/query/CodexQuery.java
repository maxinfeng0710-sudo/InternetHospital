package com.zeroy.huamei.hospital.codex.query;

import com.zeroy.huamei.common.BaseQuery;
import lombok.Data;

import java.io.Serializable;

/**
 * @Description: 九州通药品查询对象
 * @Author: lty
 * @Date: 2022-09-14
 */
@Data
public class CodexQuery extends BaseQuery implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 目录ID
     */
    private Integer menuId;

    /**
     * code
     */
    private String code;
    /**
     * 商品通用名
     */
    private String generalName;
    /**
     * 商品名
     */
    private String chineseName;
    /**
     * 生产厂家
     */
    private String productArea;
    /**
     * 品牌名
     */
    private String brandName;
    /**
     * 类别
     */
    private String type;
    /**
     * 关键字
     */
    private String key;
    /**
     * 最小库存量
     */
    private Integer minStock;

    // 是否处方药
    private Boolean isPrescription;

    private Integer goodsState;

    private Long merchantId;
}
