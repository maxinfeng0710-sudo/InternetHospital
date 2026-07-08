package com.zeroy.huamei.hospital.rpc.jingDong.dto;

import com.zeroy.huamei.hospital.prescription.dto.ItemsDTO;
import com.zeroy.huamei.hospital.rpc.jingDong.dto.common.BaseDTO;
import com.zeroy.huamei.hospital.rpc.jingDong.util.JDConstant;
import lombok.Data;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
public class CreateOrderDTO extends BaseDTO {
    // 订单唯一ID。
    private String orderId;
    // 1-寄付现结；2-到付现结；3-月结；
    private Integer settleType;
    // 下单备注；此信息显示在面单上，长度1-200；面单上截取前50个字符显示
    private String remark;
    // 扩展信息，转json后长度1-5000
    private Map<String, String> extendProps;

    public CreateOrderDTO() {
        super();
    }

    public CreateOrderDTO(String typeLogistics,
                          List<ItemsDTO> goods){
        super(typeLogistics, goods);
        this.orderId = UUID.randomUUID().toString();
        this.settleType = JDConstant.ORDER_SETTLE_TYPE;
        this.remark = JDConstant.ORDER_REMARK;
        this.extendProps = new HashMap<>();
        this.extendProps.put("autoSubscribe", "1");
    }
}
