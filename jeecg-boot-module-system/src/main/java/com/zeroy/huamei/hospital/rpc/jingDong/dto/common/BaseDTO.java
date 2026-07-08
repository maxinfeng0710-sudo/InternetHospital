package com.zeroy.huamei.hospital.rpc.jingDong.dto.common;

import com.alibaba.fastjson.JSONArray;
import com.zeroy.huamei.hospital.address.entity.PersonAddress;
import com.zeroy.huamei.hospital.pharmacy.entity.Pharmacy;
import com.zeroy.huamei.hospital.prescription.dto.ItemsDTO;
import com.zeroy.huamei.hospital.rpc.jingDong.util.JDConstant;
import com.zeroy.huamei.shop.entity.OrderAddress;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class BaseDTO {

    private ContactDTO senderContact;
    private ContactDTO receiverContact;
    // 0-c2c；1-b2c；2-c2b；
    private Integer orderOrigin;
    // 客户编码，长度1-32；orderOrigin为 1 或者2 时必填，与京东物流签约后生成
    private String customerCode;
    private ProductDTO productsReq;
    // 货品信息
    private List<CargoDTO> cargoes;
    // 报关信息，港澳跨境涉及必填
    private CustomsInfoDTO customsInfo;
    // 商品信息
    private List<GoodsDTO> goods;

    public BaseDTO() {}

    public BaseDTO(String typeLogistics){
        this.orderOrigin = JDConstant.ORDER_ORIGIN;
        // 客户编码，长度1-32；orderOrigin为 1 或者2 时必填，与京东物流签约后生成
        this.customerCode = JDConstant.CUSTOMER_CODE;
        this.productsReq = new ProductDTO(typeLogistics);
        this.senderContact = new ContactDTO();
        this.receiverContact = new ContactDTO();
        this.cargoes = new ArrayList<>();
        this.cargoes.add(new CargoDTO());
        this.goods = new ArrayList<>();
        this.goods.add(new GoodsDTO());
    }

    public BaseDTO(String typeLogistics,
                   List<ItemsDTO> goods){
        this.orderOrigin = JDConstant.ORDER_ORIGIN;
        // 客户编码，长度1-32；orderOrigin为 1 或者2 时必填，与京东物流签约后生成
        this.customerCode = JDConstant.CUSTOMER_CODE;
        this.productsReq = new ProductDTO(typeLogistics);
        this.senderContact = new ContactDTO();
        this.receiverContact = new ContactDTO();
        this.cargoes = goods.stream().map(CargoDTO::new).collect(Collectors.toList());
        this.goods = goods.stream().map(GoodsDTO::new).collect(Collectors.toList());
    }

    public String bodyString(){
        JSONArray bodyArray = new JSONArray();
        bodyArray.add(this);
        return bodyArray.toJSONString();
    }

    public void setSender(Pharmacy pharmacy){
        this.senderContact.setName(pharmacy.getName());
        this.senderContact.setFullAddress(pharmacy.getAddress());
        this.senderContact.setMobile(pharmacy.getPhone());
        if (this.senderContact.getFullAddress().startsWith("香港") ||
                this.senderContact.getFullAddress().startsWith("澳门") ||
                this.senderContact.getFullAddress().startsWith("台湾")) {
            this.customsInfo = new CustomsInfoDTO();
        }
    }

    public void setReceiver(PersonAddress personAddress) {
        this.receiverContact.setName(personAddress.getRecipient());
        this.receiverContact.setFullAddress(personAddress.fullAddress());
        this.receiverContact.setMobile(personAddress.getPhone());
        if (this.receiverContact.getFullAddress().startsWith("香港") ||
                this.receiverContact.getFullAddress().startsWith("澳门") ||
                this.receiverContact.getFullAddress().startsWith("台湾")) {
            this.customsInfo = new CustomsInfoDTO();
        }
    }

    public void setReceiver(OrderAddress personAddress) {
        this.receiverContact.setName(personAddress.getName());
        this.receiverContact.setFullAddress(personAddress.getAddress());
        this.receiverContact.setMobile(personAddress.getPhone());
        if (this.receiverContact.getFullAddress().startsWith("香港") ||
                this.receiverContact.getFullAddress().startsWith("澳门") ||
                this.receiverContact.getFullAddress().startsWith("台湾")) {
            this.customsInfo = new CustomsInfoDTO();
        }
    }
}
