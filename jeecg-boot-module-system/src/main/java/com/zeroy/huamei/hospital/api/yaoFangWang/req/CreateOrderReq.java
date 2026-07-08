package com.zeroy.huamei.hospital.api.yaoFangWang.req;

import com.zeroy.huamei.hospital.api.yaoFangWang.dto.*;
import lombok.Data;
import java.util.List;

/**
 * 下单接口入参
 * 接口名：guest.hhzk.hhzkapi.createOrder
 */
@Data
public class CreateOrderReq {
    /**
     * 合作方用户ID
     */
    private String userid;

    /**
     * 微信用户的openid
     */
    private String wx_openid;

    /**
     *支持传"h5","miniAppWX”
     */
    private String client_source;

    /**
     * 合作方单号或唯一号
     */
    private String orderno;
    /**
     * 商家ID
     */
    private String storeid;
    /**
     * 回调地址(支付成功时调回第三方)
     */
    private String callback_url;
    /**
     * 订单总价(单位：元)
     */
    private Double order_total;
    /**
     * 发票信息
     */
    private InvoiceInfoDTO invoice_info;
    /**
     * 收货地址信息
     */
    private AddressInfoDTO address_info;
    /**
     * 物流方式信息
     */
    private LogisticsInfoDTO logistics_info;
    /**
     * 处方信息,针对非处方药
     */
    private RxInfoDTO rx_info;
    /**
     * 药品明细
     */
    private List<MedicineOrderDTO> medicine_list;
}
