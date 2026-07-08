package com.zeroy.huamei.shop.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.zeroy.huamei.hospital.api.weiBao.dto.PayNotifyDTO;
import com.zeroy.huamei.hospital.express.vo.HuameiExpressDetailVO;
import com.zeroy.huamei.shop.dto.ChangeAddressDTO;
import com.zeroy.huamei.shop.dto.CreateOrderDTO;
import com.zeroy.huamei.shop.dto.ShopReimbursementDTO;
import com.zeroy.huamei.shop.dto.SwkDataDTO;
import com.zeroy.huamei.shop.entity.ShopOrder;
import com.zeroy.huamei.shop.query.ShopOrderQuery;
import com.zeroy.huamei.shop.query.SwkDataQuery;
import com.zeroy.huamei.shop.vo.ShopOrderDetailVO;
import com.zeroy.huamei.shop.vo.ShopOrderListVO;
import com.zeroy.huamei.shop.vo.ShopOrderPageVO;

import java.util.List;

public interface IShopOrderService extends IService<ShopOrder> {
    Integer createOrder(CreateOrderDTO order, Long personId) throws Exception;

    ShopOrderListVO orderList(Long personId);

    ShopOrderDetailVO orderDetail(Integer orderId) throws Exception;

    ShopOrder getByOutTradeNo(String outTradeNo);

    ShopOrderDetailVO changeAddress(ChangeAddressDTO dto) throws Exception;

    IPage<ShopOrderPageVO> page(ShopOrderQuery query);

    List<ShopOrderPageVO> queryList(ShopOrderQuery query);

    void reduceStock(ShopOrder order) throws Exception;

    void reimbursement(ShopReimbursementDTO dto) throws Exception;

    void shopPayNotify(PayNotifyDTO dto);

    void shopYfPayNotify(String outTradeNo);

    void shopYaoFangPayNotify(String outTradeNo);

    void shopDingDangPayNotify(String outTradeNo);

    IPage<SwkDataDTO> listShopBySwkData(SwkDataQuery query);

    IPage<SwkDataDTO> listShopBySwkPDFData(SwkDataQuery query);

    List<SwkDataDTO> listShopBySwkDataExportXls(SwkDataQuery query);

    List<HuameiExpressDetailVO> getOrderExpressDetail(Long orderId);
}
