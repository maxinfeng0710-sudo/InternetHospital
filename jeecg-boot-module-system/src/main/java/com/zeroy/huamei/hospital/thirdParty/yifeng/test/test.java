package com.zeroy.huamei.hospital.thirdParty.yifeng.test;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zeroy.huamei.hospital.thirdParty.yifeng.req.OrderRequest;
import com.zeroy.huamei.hospital.thirdParty.yifeng.util.OtpSignHelper;
import java.math.BigDecimal;
import java.util.Arrays;

public class test {

    private static final String ACCESS_KEY_ID = "VSNTANtr5d4ZPWWm";
    private static final String ACCESS_KEY_SECRET = "rDCj5qY6wphrm35pwG4hQkdiGmfFwy9E";

    public static void main(String[] args) {
        try {
            JSONObject body = JSONObject.parseObject(createOrderJson());
            body.put("_openx_head", OtpSignHelper.buildSignHeader(ACCESS_KEY_ID, ACCESS_KEY_SECRET));
            System.out.printf("--------------------" + body.toJSONString());
            String resp = HttpUtil.post("http://jot-te.pharmacyyf.com/jot-sales/jot-sales/OrderService/save", JSON.toJSONString(body));
            System.out.printf(resp);
            JSONObject jsonObject = JSONObject.parseObject(resp);
            System.out.print(jsonObject);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String createOrderJson() throws JsonProcessingException {
        OrderRequest orderRequest = new OrderRequest();
        orderRequest.setMerchantCode("yfdyf");
        orderRequest.setPlatformStoreCode("xx_5024");

        OrderRequest.OrderDetail orderDetail = new OrderRequest.OrderDetail();
        orderDetail.setPlatformCode("HMHL");
        orderDetail.setPlatformTradeCode("123456789");
        orderDetail.setPlatformRemark("用户备注");
        orderDetail.setNeedInvoice(true);

        OrderRequest.Invoice invoice = new OrderRequest.Invoice();
        invoice.setTaxId("1234567890");
        invoice.setTitle("公司抬头");
        orderDetail.setInvoice(invoice);

        OrderRequest.Amount amount = new OrderRequest.Amount();
        amount.setFreight(500);
        amount.setNeedPayAmount(1500);
        amount.setGoodsTotalAmount(2000);
        orderDetail.setAmount(amount);

        OrderRequest.Goods goods = new OrderRequest.Goods();
        goods.setSkuCode("1000131");
        goods.setGoodsName("阿莫西林胶囊 (益萨林) 0.5克*36粒 哈药集团制药总厂");
        goods.setSalePrice(1000);
        goods.setQuantity(new BigDecimal("2"));
        orderDetail.setGoodses(Arrays.asList(goods));

        OrderRequest.Receiver receiver = new OrderRequest.Receiver();
        receiver.setName("张三");
        receiver.setPhone("123456789");

        OrderRequest.Address address = new OrderRequest.Address();
        address.setProvince("安徽省");
        address.setProvinceCode("340000");
        address.setCity("合肥市");
        address.setCityCode("340100");
        address.setDistrict("蜀山区");
        address.setDistrictCode("340104");
        address.setDetailAddress("安徽省合肥市蜀山区某路123号");
        receiver.setAddress(address);
        orderDetail.setReceiver(receiver);

        OrderRequest.Delivery delivery = new OrderRequest.Delivery();
        delivery.setLogisticsType("NORMAL");
        orderDetail.setDelivery(delivery);

        OrderRequest.ReviewParams reviewParams = new OrderRequest.ReviewParams();
        reviewParams.setReviewItem("prescription");
        reviewParams.setName("医生编码");
        reviewParams.setKey("sourceCode");
        reviewParams.setValue("210252");
        orderDetail.setReviewParamses(Arrays.asList(reviewParams));

        orderRequest.setOrderDetail(orderDetail);

        ObjectMapper mapper = new ObjectMapper();
        String jsonRequest = mapper.writeValueAsString(orderRequest);
        return jsonRequest;
    }

}
