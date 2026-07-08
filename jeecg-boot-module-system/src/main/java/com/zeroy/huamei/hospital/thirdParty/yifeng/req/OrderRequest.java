package com.zeroy.huamei.hospital.thirdParty.yifeng.req;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

//创建订单
@Data
public class OrderRequest {

    // 商户编号, 如: yfdyf (必填)
    private String merchantCode;

    // 渠道编码, 规则: 平台编码_门店编码 (示例: xx_5024) (必填)
    private String platformStoreCode;

    // 订单信息 (必填)
    private OrderDetail orderDetail;

    @Data
    public static class OrderDetail {
        // 平台编码 (示例: xx) (必填)
        private String platformCode;

        // 平台交易编号 (必填)
        private String platformTradeCode;

        // 用户备注 (限制128个字节, 64个汉字) (非必填)
        private String platformRemark;

        // 是否需要发票 (必填)
        private boolean needInvoice;

        // 发票信息 (不支持电子发票功能，仅支持开纸质发票, 随药品寄出) (非必填)
        private Invoice invoice;

        // 订单价钱信息 (必填)
        private Amount amount;

        // 商品信息 (必填)
        private List<Goods> goodses;

        // 收货人信息 (必填)
        private Receiver receiver;

        // 运单信息 (必填)
        private Delivery delivery;

        // 评审参数 (处方订单为必填项) (非必填)
        private List<ReviewParams> reviewParamses;
    }

    @Data
    public static class Invoice {
        // 税号 (非必填)
        private String taxId;

        // 抬头 (非必填)
        private String title;

        // 手机号 (非必填)
        private String phone;

        // 邮箱 (若填写了邮箱地址, 系统不会自动发送电子发票至邮箱, 而是由运营人员手工发送) (非必填)
        private String email;
    }

    @Data
    public static class Amount {
        // 运费 (分) (必填)
        private int freight;

        // 用户应付金额 (分) (必填)
        private int needPayAmount;

        // 商品总价 (分) (必填)
        // (计算公式: 商品总价 = SUM(渠道价 * 商品数量))
        private int goodsTotalAmount;

        //平台补贴金额(分)
        private int platformSubsidyAmount;

        //优惠总金额(分)
        private int preferentialAmount;
    }

    @Data
    public static class Goods {
        // 商品编码 (益丰商品编码) (示例: 1000131) (必填)
        private String skuCode;

        // 商品名称 (必须包含规格、厂家信息)
        // 拼接规则: 通用名 + 空格 + 规格 + 空格 + 厂家
        // 示例: 阿莫西林胶囊 (益萨林) 0.5克*36粒 哈药集团制药总厂 (必填)
        private String goodsName;

        // 渠道价 (分) (必填)
        private int salePrice;

        // 商品数量 (必填)
        private BigDecimal quantity;
    }

    @Data
    public static class Receiver {
        // 收货人姓名 (必填)
        private String name;

        // 收货人电话 (必填)
        private String phone;

        // 收货人地址 (必填)
        private Address address;
    }

    @Data
    public static class Address {
        // 省级名称 (参见附录: 省市区编码对照表) (必填)
        private String province;

        // 省级区域编码 (参见附录: 省市区编码对照表, 传文档对应ID值) (必填)
        private String provinceCode;

        // 市级名称 (参见附录: 省市区编码对照表) (必填)
        private String city;

        // 市级区域编码 (参见附录: 省市区编码对照表, 传文档对应ID值) (必填)
        private String cityCode;

        // 区级名称 (参见附录: 省市区编码对照表) (必填)
        private String district;

        // 区级区域编码 (参见附录: 省市区编码对照表, 传文档对应ID值) (必填)
        private String districtCode;

        // 详细收货地址 (必须包含省市区) (必填)
        private String detailAddress;

        // 经纬度
        private String latitude;

        // 经纬度
        private String longitude;
    }

    @Data
    public static class Delivery {
        // 物流类型 (参见附录: 物流类型对照表) (必填)
        private String logisticsType;
    }

    @Data
    public static class ReviewParams {
        // 评审项 (订单处方数据填 prescription, 订单附属数据填 orderAdditional) (必填)
        private String reviewItem;

        // 评审名称 (必填)
        private String name;

        // 评审键 (固定值) (必填)
        private String key;

        // 评审值 (必填)
        private String value;
    }
}
