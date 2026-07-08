package com.zeroy.huamei.hospital.prescription.vo;

import com.zeroy.huamei.hospital.prescription.entity.WesternPrescriptionItem;
import com.zeroy.huamei.hospital.thirdParty.weibao.entity.WeibaoShop;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * @author lty
 */
@Data
public class WesternPrescriptionWithItemsVO extends PrescriptionWithItemsVO{

    // 药品
    private List<WesternPrescriptionItemVO> items;

    public WesternPrescriptionWithItemsVO(){}

    public WesternPrescriptionWithItemsVO(List<WesternPrescriptionItem> prescriptionItems){
        super.setTotalPrice(BigDecimal.ZERO);
        items = new ArrayList<>();
        for (WesternPrescriptionItem item : prescriptionItems) {
            super.setTotalPrice(super.getTotalPrice().add(item.getTotalPrice()));
            WesternPrescriptionItemVO vo = new WesternPrescriptionItemVO(item);
            items.add(vo);
        }
    }

    public void setShop(WeibaoShop shop) {
        if (shop == null) {
            return;
        }
        super.setShopId(shop.getShopId());
        super.setMerchantId(shop.getMerchantId());
    }
}
