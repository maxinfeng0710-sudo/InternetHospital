package com.zeroy.huamei.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeroy.huamei.shop.dto.SwkDataDTO;
import com.zeroy.huamei.shop.entity.ShopOrder;
import com.zeroy.huamei.shop.query.ShopOrderQuery;
import com.zeroy.huamei.shop.query.SwkDataQuery;
import com.zeroy.huamei.shop.vo.ShopOrderPageVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ShopOrderMapper extends BaseMapper<ShopOrder> {

    List<ShopOrderPageVO> list(@Param("query") ShopOrderQuery query,
                               IPage<ShopOrderPageVO> page);

    List<SwkDataDTO> listShopBySwkData(@Param("query")SwkDataQuery query,
                                       IPage<SwkDataDTO> page);

    List<SwkDataDTO> listShopBySwkPDFData(@Param("query")SwkDataQuery query, IPage<SwkDataDTO> result);

    List<SwkDataDTO> listShopBySwkPDFDataExportXls(@Param("query")SwkDataQuery query);
}
