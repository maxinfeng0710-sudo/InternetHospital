package com.zeroy.huamei.hospital.rpc.webao.dto.req;

import com.alibaba.fastjson.serializer.JSONSerializer;
import com.alibaba.fastjson.serializer.SerializeWriter;
import com.zeroy.huamei.hospital.codex.entity.CodexWeibao;
import com.zeroy.huamei.hospital.doctor.util.PDFUtil;
import com.zeroy.huamei.hospital.prescription.entity.WesternPrescriptionItem;
import com.zeroy.huamei.hospital.rpc.webao.dto.sub.DeliveryAddressDTO;
import com.zeroy.huamei.hospital.rpc.webao.dto.sub.MerchantDTO;
import com.zeroy.huamei.shop.entity.OrderGoods;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class WeiBaoCreateOrderDTO {
    // 商户药品列表
    private List<MerchantDTO> merchantOrders;
    // 商户地址对象
    private DeliveryAddressDTO deliveryAddress;

    public String toJsonStr(){
        SerializeWriter out = new SerializeWriter();
        String var2;
        try {
            (new JSONSerializer(out)).write(this);
            var2 = out.toString();
        } finally {
            out.close();
        }
        return var2;
    }

    public void addMerchant(CodexWeibao weibao, WesternPrescriptionItem item, String pdfPath) {
        MerchantDTO dto;
        if (this.merchantOrders == null) {
            this.merchantOrders = new ArrayList<>();
            // pdf转换png
            dto = new MerchantDTO(weibao, PDFUtil.convertToPng(pdfPath));
            this.merchantOrders.add(dto);
        } if (this.merchantOrders.size() == 0) {
            // pdf转换png
            dto = new MerchantDTO(weibao, PDFUtil.convertToPng(pdfPath));
            this.merchantOrders.add(dto);
        } else {
            dto = this.merchantOrders.get(0);
        }
        dto.addProduct(item.getTotalDose().intValue(), weibao.getProductCode());
    }

    public void addMerchant(CodexWeibao weibao, OrderGoods item) {
        MerchantDTO dto;
        if (this.merchantOrders == null) {
            this.merchantOrders = new ArrayList<>();
            // pdf转换png
            dto = new MerchantDTO(weibao);
            this.merchantOrders.add(dto);
        } if (this.merchantOrders.size() == 0) {
            // pdf转换png
            dto = new MerchantDTO(weibao);
            this.merchantOrders.add(dto);
        } else {
            dto = this.merchantOrders.get(0);
        }
        dto.addProduct(item.getGoodsCount(), weibao.getProductCode());
    }
}
