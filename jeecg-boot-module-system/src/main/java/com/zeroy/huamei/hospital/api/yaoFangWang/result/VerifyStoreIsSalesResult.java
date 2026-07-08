package com.zeroy.huamei.hospital.api.yaoFangWang.result;

import lombok.Data;

/**
 * 验证商家供应接口出参结果体
 */
@Data
public class VerifyStoreIsSalesResult {
    /**
     * 是否可以购买
     */
    private Boolean isCanBuy;
}
