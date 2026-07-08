package com.zeroy.huamei.shop.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class CreateOrderDTO {
    @NotEmpty(message = "商品列表不可为空")
    private List<OrderGoodsDTO> goods;
    @NotNull(message = "商品来源不可为空")
    private Long shopId;
    private Integer merchantId;
    // 来源：99-浩瀚众康；103-暖哇
    private String source;
    // 三方ID
    private String thirdPartyId;

}
