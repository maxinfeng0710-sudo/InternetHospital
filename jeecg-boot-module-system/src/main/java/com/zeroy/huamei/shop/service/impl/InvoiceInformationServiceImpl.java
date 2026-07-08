package com.zeroy.huamei.shop.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.order.entity.HuameiOrder;
import com.zeroy.huamei.hospital.order.service.HuameiOrderServiceImpl;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.prescription.service.IPrescriptionService;
import com.zeroy.huamei.hospital.zeroyTelephoneMaintenance.service.ITelephoneMaintenanceService;
import com.zeroy.huamei.shop.dto.InvoiceDataDTO;
import com.zeroy.huamei.shop.dto.InvoiceInformationDTO;
import com.zeroy.huamei.shop.entity.InvoiceInformation;
import com.zeroy.huamei.shop.entity.ShopOrder;
import com.zeroy.huamei.shop.mapper.InvoiceInformationMapper;
import com.zeroy.huamei.shop.service.IShopOrderService;
import com.zeroy.huamei.shop.service.InvoiceInformationService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;

@Service
@DS("hmService")
@Slf4j
public class InvoiceInformationServiceImpl extends ServiceImpl<InvoiceInformationMapper, InvoiceInformation> implements InvoiceInformationService {


    @Autowired
    private ITelephoneMaintenanceService telephoneMaintenanceService;

    @Autowired
    private HuameiOrderServiceImpl huameiOrderService;

    @Autowired
    private IShopOrderService shopOrderService;

    @Autowired
    private IPrescriptionService prescriptionService;

    @Override
    public InvoiceInformation saveOrUpdate(InvoiceInformationDTO dto) {
        InvoiceInformation invoiceInformation = this.getOne((new LambdaQueryWrapper<InvoiceInformation>()
                .eq(InvoiceInformation::getHuameiOrderId, dto.getHuameiOrderId())
                .eq(InvoiceInformation::getType, dto.getType())));
        if(invoiceInformation == null){
            invoiceInformation =new InvoiceInformation();
            invoiceInformation.setEmail(dto.getEmail());
            invoiceInformation.setTaxId(dto.getTaxId());
            invoiceInformation.setTitle(dto.getTitle());
            invoiceInformation.setType(dto.getType());
            invoiceInformation.setStatue(dto.getStatue());
            invoiceInformation.setSource(dto.getSource());
            invoiceInformation.setHuameiOrderId(dto.getHuameiOrderId());
            invoiceInformation.setSendStatue(InvoiceDataDTO.SEND_STATUE_TWO);
            this.save(invoiceInformation);
        } else {
            invoiceInformation.setEmail(dto.getEmail());
            invoiceInformation.setTaxId(dto.getTaxId());
            invoiceInformation.setTitle(dto.getTitle());
            invoiceInformation.setType(dto.getType());
            invoiceInformation.setStatue(dto.getStatue());
            invoiceInformation.setSource(dto.getSource());
            invoiceInformation.setHuameiOrderId(dto.getHuameiOrderId());
            this.updateById(invoiceInformation);
        }
        return invoiceInformation;
    }

    @Override
    public InvoiceInformation selectInvoiceInformation(InvoiceInformationDTO dto) {
        InvoiceInformation invoiceInformation = this.getOne((new LambdaQueryWrapper<InvoiceInformation>()
                .eq(InvoiceInformation::getHuameiOrderId, dto.getHuameiOrderId())
                .eq(InvoiceInformation::getType, dto.getType())));
        return invoiceInformation;
    }


    @Override
    public void notificationInvoices(InvoiceDataDTO invoiceDataDTO) {
        log.info("发票推送：{}", JSON.toJSONString(invoiceDataDTO));
        /**处方**/
        HuameiOrder order = huameiOrderService.getByOutTradeNo(invoiceDataDTO.getHuameiOrderId());
        InvoiceInformation invoiceData;
        if(order != null) {
            invoiceData = this.getOne(new LambdaQueryWrapper<InvoiceInformation>()
                    .eq(InvoiceInformation::getHuameiOrderId,order.getId()));
            if(invoiceData != null){
                if(InvoiceDataDTO.STATUE_ONE.equals(invoiceData.getStatue()) && InvoiceDataDTO.SEND_STATUE_TWO == invoiceData.getSendStatue()) {
                    Prescription prescription = prescriptionService.getById(order.getPrescriptionId());
                    //处方开立日期
                    Date openingDate = prescription.getOpeningDate();
                    //实际应付金额
                    BigDecimal totalAmount = order.getTotalAmount();
                    //物流金额
                    BigDecimal expressAmount = order.getExpressAmount();
                    invoiceDataDTO.setPlaceOrderData(openingDate);
                    invoiceDataDTO.setTotalAmount(totalAmount);
                    invoiceDataDTO.setExpressAmount(expressAmount);
                    invoiceDataDTO.setTitle(invoiceData.getTitle());
                    invoiceDataDTO.setTaxId(invoiceData.getTaxId());
                    invoiceDataDTO.setEmail(invoiceData.getEmail());
                    this.sendInvoices(invoiceDataDTO);
                    invoiceData.setSendStatue(InvoiceDataDTO.SEND_STATUE_ONE);
                    this.updateById(invoiceData);
                }
            }
        } else {
            /**商城**/
            ShopOrder shopOrder = shopOrderService.getByOutTradeNo(invoiceDataDTO.getHuameiOrderId());
            invoiceData = this.getOne(new LambdaQueryWrapper<InvoiceInformation>()
                    .eq(InvoiceInformation::getHuameiOrderId,shopOrder.getId()));
            if(invoiceData != null){
                if(InvoiceDataDTO.STATUE_ONE.equals(invoiceData.getStatue()) && InvoiceDataDTO.SEND_STATUE_TWO == invoiceData.getSendStatue()) {
                    //下单时间
                    Date createTime = shopOrder.getCreateTime();
                    //实际应付金额
                    BigDecimal totalAmount = shopOrder.getTotalAmount();
                    //物流金额
                    BigDecimal expressAmount = shopOrder.getExpressAmount();
                    invoiceDataDTO.setPlaceOrderData(createTime);
                    invoiceDataDTO.setTotalAmount(totalAmount);
                    invoiceDataDTO.setExpressAmount(expressAmount);
                    invoiceDataDTO.setTitle(invoiceData.getTitle());
                    invoiceDataDTO.setTaxId(invoiceData.getTaxId());
                    invoiceDataDTO.setEmail(invoiceData.getEmail());
                    this.sendInvoices(invoiceDataDTO);
                    invoiceData.setSendStatue(InvoiceDataDTO.SEND_STATUE_ONE);
                    this.updateById(invoiceData);
                }
            }
        }
    }

    //发送短信
    private void sendInvoices(InvoiceDataDTO invoiceDataDTO){
        //发票通知
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String placeOrderData = formatter.format(invoiceDataDTO.getPlaceOrderData());
        String taxId = StringUtils.isNotBlank(invoiceDataDTO.getTaxId()) ? invoiceDataDTO.getTaxId() : "无";
        String txt = "有顾客申请互联网医院发票，请您于5个工作日内开具并发送指定邮箱\n" +
                "下单时间：" + placeOrderData + "\n" +
                "抬头：" +invoiceDataDTO.getTitle()+ "\n" +
                "税号：" + taxId + "\n" +
                "实付商品金额：" + invoiceDataDTO.getTotalAmount().stripTrailingZeros().toPlainString() + "\n" +
                "实付运费金额：" + invoiceDataDTO.getExpressAmount().stripTrailingZeros().toPlainString() + "\n" +
                "接收邮箱：" + invoiceDataDTO.getEmail();
        telephoneMaintenanceService.sendToCustomerService(txt, invoiceDataDTO.getSendType());
    }
}
