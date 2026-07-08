package com.zeroy.huamei.hospital.api.yaoFangWang.req;

import com.zeroy.huamei.hospital.api.yaoFangWang.dto.AddressInfoDTO;
import com.zeroy.huamei.hospital.api.yaoFangWang.dto.MedicineBaseDTO;
import lombok.Data;
import java.util.List;

/**
 * 验证商家供应接口入参
 * 接口名：guest.hhzk.hhzkapi.verifyStoreIsSales
 */
@Data
public class VerifyStoreIsSalesReq {
    /**
     * 商品列表
     */
    private List<MedicineBaseDTO> medicine_list;
    /**
     * 地址信息
     */
    private AddressInfoDTO address_info;
}
