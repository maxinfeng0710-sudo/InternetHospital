package com.zeroy.huamei.hospital.swkExpressDetail.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.swkExpressDetail.dto.ShopDTO;
import com.zeroy.huamei.hospital.swkExpressDetail.entity.SwkExpressDetail;
import org.jeecg.common.api.vo.Result;

/**
 * @Description: 数维康物流信息
 * @Author: mxf
 * @Date:   2025年11月26日
 */
public interface SwkExpressDetailService extends IService<SwkExpressDetail> {


    Result<?> swkLogisticsUpdate(ShopDTO dto);

    SwkExpressDetail getByShopId(String shopId);
}
