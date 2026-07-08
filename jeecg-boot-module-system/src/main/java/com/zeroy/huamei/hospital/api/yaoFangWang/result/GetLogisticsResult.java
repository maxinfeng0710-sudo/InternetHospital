package com.zeroy.huamei.hospital.api.yaoFangWang.result;

import lombok.Data;
import java.util.List;

/**
 * 获取物流费用接口出参结果体
 * 接口名：guest.hhzk.hhzkapi.getLogistics
 */
@Data
public class GetLogisticsResult {
    /**
     * 物流id
     */
    private String id;
    /**
     * 物流名称
     */
    private String name;
    /**
     * 物流价格
     */
    private String price;
    /**
     * 商家ID
     */
    private Integer storeid;
}
