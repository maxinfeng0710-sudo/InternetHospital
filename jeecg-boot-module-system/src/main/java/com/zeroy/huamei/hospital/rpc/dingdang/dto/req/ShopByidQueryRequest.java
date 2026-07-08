package com.zeroy.huamei.hospital.rpc.dingdang.dto.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;


/**
 * 运费查询接口
 * 接口cmd: ddky.thirdopen.shop.byid
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShopByidQueryRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 店铺id必填
     */
    private Long shopId;

}
