package com.zeroy.huamei.hospital.rpc.business.dto.cheZhuPuZi;

import com.alibaba.fastjson.JSON;
import com.zeroy.huamei.hospital.address.entity.PersonAddress;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.order.entity.HuameiOrder;
import com.zeroy.huamei.hospital.prescription.entity.ChinesePrescriptionItem;
import com.zeroy.huamei.hospital.prescription.entity.WesternPrescriptionItem;
import com.zeroy.huamei.hospital.rpc.business.dto.BaseDTO;
import com.zeroy.huamei.shop.entity.OrderAddress;
import com.zeroy.huamei.shop.entity.OrderGoods;
import com.zeroy.huamei.shop.entity.ShopOrder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Data
public class CheZhuPuZiOrderDTO extends BaseDTO {
    private String thirdPartyId;
    // 订单ID
    private Long orderId;
    // 就诊人姓名
    private String patient;
    // 就诊人手机号
    private String phone;
    // 支付时间
    private Long payTime;
    // 药品实付总价
    private BigDecimal medicalTotalAmount;
    // 物流实付总价
    private BigDecimal expressTotalAmount;
    // 实付总金额
    private BigDecimal actualAmount;
    // 保险赔付金额
    private BigDecimal insuranceClaim;
    // 物流优惠金额
    private BigDecimal expressDiscount;
    // 门店类型：1-同城；2-快递
    private Integer shopType;
    // 药品列表
    private List<CheZhuPuZiMedicalDTO> medical;

    public CheZhuPuZiOrderDTO(ShopOrder order,
                              OrderAddress address,
                              List<OrderGoods> goods){
        super();
        this.orderId = order.getId().longValue();
        this.thirdPartyId = order.getThirdPartyId();
        this.patient = address.getName();
        this.phone = address.getPhone();
        this.payTime = order.getPayTime().getTime();
        this.medicalTotalAmount = order.getGoodsActualAmount();
        this.expressTotalAmount = order.getExpressAmount();
        this.actualAmount = order.getTotalAmount();
        // 药品优惠加上运费优惠
        this.insuranceClaim = order.getInsuranceClaim();
        this.expressDiscount = order.getExpressDiscount();
        this.medical = goods.stream().map(CheZhuPuZiMedicalDTO::new).collect(Collectors.toList());
        if (order.getDeliveryType() == ShopOrder.DELIVERY_TYPE_EXPRESS) {
            this.shopType = 2;
        } else if (order.getDeliveryType() == ShopOrder.DELIVERY_TYPE_O2O) {
            this.shopType = 1;
        }
    }

    public CheZhuPuZiOrderDTO(HuameiOrder order,
                              PersonAddress address){
        super();
        this.orderId = order.getId();
        this.patient = address.getRecipient();
        this.phone = address.getPhone();
        this.payTime = order.getPayTime().getTime();
        this.medicalTotalAmount = order.getMedicalAmount();
        this.expressTotalAmount = order.getExpressAmount();
        this.actualAmount = order.getTotalAmount();
        // 药品优惠加上运费优惠
        this.insuranceClaim = order.getInsuranceClaim();
        this.expressDiscount = order.getExpressDiscount();
    }

    public CheZhuPuZiOrderDTO(){super();}

    public String toJSONString() {
        return JSON.toJSONString(this);
    }

    public void setChineseItems(List<ChinesePrescriptionItem> items, List<CodexBase> codexBaseList) {
        this.medical = new ArrayList<>();
        Map<Long, CodexBase> map = codexBaseList.stream().collect(Collectors.toMap(CodexBase::getId, a -> a));
        for (ChinesePrescriptionItem item : items) {
            CheZhuPuZiMedicalDTO dto = new CheZhuPuZiMedicalDTO(item, map.get(item.getCodexId()));
            this.medical.add(dto);
        }
    }

    public void setWesternItems(List<WesternPrescriptionItem> items, List<CodexBase> codexBaseList) {
        this.medical = new ArrayList<>();
        Map<Long, CodexBase> map = codexBaseList.stream().collect(Collectors.toMap(CodexBase::getId, a -> a));
        for (WesternPrescriptionItem item : items) {
            CheZhuPuZiMedicalDTO dto = new CheZhuPuZiMedicalDTO(item, map.get(item.getCodexId()));
            this.medical.add(dto);
        }
    }
}
