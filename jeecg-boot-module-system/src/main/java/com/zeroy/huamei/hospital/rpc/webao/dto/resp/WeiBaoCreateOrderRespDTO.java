package com.zeroy.huamei.hospital.rpc.webao.dto.resp;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class WeiBaoCreateOrderRespDTO {

    // 订单号
    private String orderNo;

    // 子订单号列表
    private List<String> childOrderNo;

    // 总价格
    private String totalAmount;

    // 商品数量
    private String totalCount;

    // 运费
    private String totalFreight;

    // 商品总价
    private String totalProductAmount;

    // 预计配送时间
    private String deliveryTime;

    private List<Product> orderProductInfos;

    public static class Product {
        private String productCode;
        private Integer count;
        private BigDecimal price;
        private BigDecimal totalPrice;

        public String getProductCode() {
            return productCode;
        }

        public void setProductCode(String productCode) {
            this.productCode = productCode;
        }

        public Integer getCount() {
            return count;
        }

        public void setCount(Integer count) {
            this.count = count;
        }

        public BigDecimal getPrice() {
            return price;
        }

        public void setPrice(BigDecimal price) {
            this.price = price;
        }

        public BigDecimal getTotalPrice() {
            return totalPrice;
        }

        public void setTotalPrice(BigDecimal totalPrice) {
            this.totalPrice = totalPrice;
        }
    }
}
