package com.zeroy.huamei.hospital.rpc.business.dto.yaoAnKang;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.order.entity.HuameiOrder;
import com.zeroy.huamei.hospital.prescription.entity.ChinesePrescriptionItem;
import com.zeroy.huamei.hospital.prescription.entity.WesternPrescriptionItem;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.rpc.business.dto.yaoAnKang.common.BaseDTO;
import com.zeroy.huamei.hospital.rpc.business.dto.yaoAnKang.common.YaoAnKangMedicationDTO;
import com.zeroy.huamei.shop.entity.OrderGoods;
import com.zeroy.huamei.shop.entity.ShopOrder;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Data
public class YaoAnKangOrderDTO extends BaseDTO {
    // yao_an_kang_order_id
    private String thirdPartyId;
    // huamei_order或者shop_order ID
    private String orderId;
    // 药品总金额
    private BigDecimal medicalAmount;
    // 快递费用
    private BigDecimal expressAmount;
    // 实际支付金额
    private BigDecimal totalAmount;
    // 支付时间
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date payTime;
    // 药品列表
    private List<YaoAnKangMedicationDTO> medications;

    public YaoAnKangOrderDTO(){
        super();
    }

    public YaoAnKangOrderDTO(ShopOrder order, List<OrderGoods> goods){
        super();
        this.thirdPartyId = order.getThirdPartyId();
        this.orderId = order.getId().toString();
        this.medicalAmount = order.getGoodsAmount();
        this.expressAmount = order.getExpressAmount();
        this.totalAmount = order.getTotalAmount();
        this.payTime = order.getPayTime();
        this.medications = goods.stream().map(YaoAnKangMedicationDTO::new).collect(Collectors.toList());
    }

    public YaoAnKangOrderDTO(HuameiOrder order, QuoteInterrogation quoteinterrogation, Long id){
        super();
        this.thirdPartyId = quoteinterrogation.getThirdPartyId();
        this.orderId = id.toString();
        this.medicalAmount = order.getMedicalAmount();
        this.expressAmount = order.getExpressAmount();
        this.totalAmount = order.getTotalAmount();
        this.payTime = order.getPayTime();
    }

    public JSONObject toJSON() {
        return JSONObject.parseObject(JSON.toJSONString(this));
    }

    public void setChineseItems(List<ChinesePrescriptionItem> items, List<CodexBase> codexBaseList) {
        this.medications = new ArrayList<>();
        Map<Long, CodexBase> map = codexBaseList.stream().collect(Collectors.toMap(CodexBase::getId, a -> a));
        for (ChinesePrescriptionItem item : items) {
            YaoAnKangMedicationDTO dto = new YaoAnKangMedicationDTO(item, map.get(item.getCodexId()));
            this.medications.add(dto);
        }
    }

    public void setWesternItems(List<WesternPrescriptionItem> items, List<CodexBase> codexBaseList) {
        this.medications = new ArrayList<>();
        Map<Long, CodexBase> map = codexBaseList.stream().collect(Collectors.toMap(CodexBase::getId, a -> a));
        for (WesternPrescriptionItem item : items) {
            YaoAnKangMedicationDTO dto = new YaoAnKangMedicationDTO(item, map.get(item.getCodexId()));
            this.medications.add(dto);
        }
    }
}
