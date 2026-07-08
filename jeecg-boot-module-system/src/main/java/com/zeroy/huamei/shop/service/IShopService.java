package com.zeroy.huamei.shop.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeroy.huamei.hospital.address.entity.PersonAddress;
import com.zeroy.huamei.shop.vo.ShopPharmacyVO;
import com.zeroy.huamei.shop.vo.ShopVO;

import java.util.List;

public interface IShopService {
    List<ShopPharmacyVO> listShops(String lng, String lat, String channelId) throws Exception;

    List<String> listTypes(String channelId, Long shopId, Long merchantId);

    IPage<ShopVO> listByType(String channelId, String type, Long shopId, Long merchantId, Integer pageNo, Integer pageSize) throws Exception;

    List<PersonAddress> getMyAddressByOrderId(Integer orderId, String wechatId) throws Exception;

    List<PersonAddress> getMyAddressByShopId(Long shopId, Long merchantId, String wechatId) throws Exception;

}
