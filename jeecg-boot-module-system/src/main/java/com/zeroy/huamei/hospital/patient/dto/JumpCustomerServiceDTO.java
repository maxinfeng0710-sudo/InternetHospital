package com.zeroy.huamei.hospital.patient.dto;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

@Data
public class JumpCustomerServiceDTO {
//    订单号
    private Long orderId;
//    患者姓名
    private String patientName;
//    配送类型  同城配送/快递配送
    private String deliveryType;
//    配送药房：仟佰岁/叮当/益丰
    private String deliveryPharmacy;
//    渠道
    private String channel;
//    配送分店
    private String shopName;
//    收货人
    private String receiver;
//    联系电话
    private String receiverMobile;
//    收货地址
    private String receiverAddress;

//    处方id
    private String prescriptionId;

    public JumpCustomerServiceDTO(){

    }


    public JSONObject buildRequestBody(){
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("订单号",this.getOrderId()+"");
        jsonObject.put("患者姓名", StringUtils.isNotBlank(this.getPatientName()) ? this.getPatientName() : "");
        jsonObject.put("渠道",StringUtils.isNotBlank(this.getChannel()) ? this.getChannel() :"");
        jsonObject.put("配送类型",StringUtils.isNotBlank(this.getDeliveryType()) ? this.getDeliveryType() : "");
        jsonObject.put("配送药房",StringUtils.isNotBlank(this.getDeliveryPharmacy()) ? this.getDeliveryPharmacy() : "");
        jsonObject.put("配送分店",StringUtils.isNotBlank(this.getShopName()) ? this.getShopName() : "");
        jsonObject.put("收货人(患者)",StringUtils.isNotBlank(this.getReceiver()) ? this.getReceiver() : "");
        jsonObject.put("联系电话(患者)",StringUtils.isNotBlank(this.getReceiverMobile()) ? this.getReceiverMobile() : "");
        jsonObject.put("收货地址(患者)",StringUtils.isNotBlank(this.getReceiverAddress()) ? this.getReceiverAddress() : "");
        return jsonObject;
    }

}

