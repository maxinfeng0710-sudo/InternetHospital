package com.zeroy.huamei.hospital.rpc.jiuzt.query;

import com.zeroy.huamei.hospital.codex.entity.CodexJiuzt;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 商品查询参数
 *
 * @author lty
 */
@Data
public class SkuQuery {
    /**
     * 区域编码：区域code, emergency为true必传
     */
    private String areaCode;
    /**
     * 是否加急：true : 是   false:  否。 区分B2C还是O2O
     */
    private Boolean emergency;
    /**
     * 店铺id
     */
    private String merchantShopId;
    /**
     * 标品id数组
     */
    private List<String> merchantSkuIds;
    /**
     * 店铺商品数量数组
     */
    private List<Integer> merchantSkuNums;
    /**
     * 纬度：emergency为true必传
     */
    private String shipLat;
    /**
     * 经度：emergency为true必传
     */
    private String shipLng;

    public SkuQuery(){}

    public SkuQuery(List<CodexJiuzt> codex) {
        List<String> merchantSkuIds = new ArrayList<>();
        for (CodexJiuzt jiuzt : codex) {
            merchantSkuIds.add(jiuzt.getCode());
        }
        this.merchantSkuIds = merchantSkuIds;
        this.emergency = false;
    }
}
