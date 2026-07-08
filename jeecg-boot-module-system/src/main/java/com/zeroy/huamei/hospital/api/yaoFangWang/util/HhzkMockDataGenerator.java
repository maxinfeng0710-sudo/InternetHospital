package com.zeroy.huamei.hospital.api.yaoFangWang.util;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdcardUtil;
import com.alibaba.fastjson.JSON;
import com.zeroy.huamei.hospital.address.entity.PersonAddress;
import com.zeroy.huamei.hospital.address.service.RegionalTableService;
import com.zeroy.huamei.hospital.address.vo.RegionalTableVO;
import com.zeroy.huamei.hospital.api.yaoFangWang.dto.*;
import com.zeroy.huamei.hospital.api.yaoFangWang.req.*;
import com.zeroy.huamei.hospital.api.yaoFangWang.resp.HhzkCommonResponse;
import com.zeroy.huamei.hospital.api.yaoFangWang.result.CreateOrderResult;
import com.zeroy.huamei.hospital.api.yaoFangWang.result.GetLogisticTrackResult;
import com.zeroy.huamei.hospital.api.yaoFangWang.result.GetLogisticsResult;
import com.zeroy.huamei.hospital.api.yaoFangWang.result.GetPaymentUrlResult;
import com.zeroy.huamei.hospital.codex.entity.CodexYaoFangWang;
import com.zeroy.huamei.hospital.codex.service.ICodexYaoFangWangService;
import com.zeroy.huamei.hospital.doctor.entity.Recipe;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import com.zeroy.huamei.hospital.medicalRecord.entity.MedicalRecord;
import com.zeroy.huamei.hospital.order.entity.HuameiOrder;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.prescription.entity.WesternPrescriptionItem;
import com.zeroy.huamei.hospital.prescription.vo.WesternPrescriptionItemForOutpatientVO;
import com.zeroy.huamei.hospital.prescription.vo.WesternPrescriptionItemVO;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.ZeroyDoctor;
import com.zeroy.huamei.hospital.zeroyOrganization.entity.ZeroyOrganization;
import com.zeroy.huamei.hospital.zeroyOrganization.service.IZeroyOrganizationService;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import com.zeroy.huamei.shop.entity.InvoiceInformation;
import com.zeroy.huamei.shop.entity.OrderAddress;
import com.zeroy.huamei.shop.entity.OrderGoods;
import com.zeroy.huamei.shop.entity.ShopOrder;
import org.jeecg.common.util.encryption.AesEncryptUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 华美&浩瀚众康 接口模拟数据生成（严格沿用原实体类结构）
 * 包含：获取物流费用、下单、获取支付链接、物流轨迹查询
 */
@Component
public class HhzkMockDataGenerator {

    @Autowired
    private ICodexYaoFangWangService iCodexYaoFangWangService;

    @Autowired
    private RegionalTableService regionalTableService;

    @Autowired
    private  IZeroyOrganizationService zeroyOrganizationService;

    @Autowired
    private  IZeroyUserinfoService zeroyUserinfoService;

    @Autowired
    private HhzkApiClient hhzkApiClient;

    // ===================== 1. 获取物流费用接口 - 模拟数据 =====================
    public  HhzkCommonResponse<GetLogisticsResult> generateGetLogisticsShop(List<OrderGoods> orderGoods, OrderAddress orderAddress) {
        VerifyStoreIsSalesReq req = new VerifyStoreIsSalesReq();
        // 药品列表
        List<MedicineBaseDTO> medicineList = new ArrayList<>();
        for (OrderGoods orderGood : orderGoods) {
            CodexYaoFangWang codexYaoFangWang= iCodexYaoFangWangService.getAllInfoById(orderGood.getBizId());
            MedicineBaseDTO medicineBaseDTO = new MedicineBaseDTO();
            medicineBaseDTO.setMedicineid(Integer.valueOf(codexYaoFangWang.getCode()));
            medicineBaseDTO.setQty(orderGood.getGoodsCount());
            medicineBaseDTO.setPrice(orderGood.getTotalPrice().doubleValue());
            medicineList.add(medicineBaseDTO);
        }
        req.setMedicine_list(medicineList);
        List<RegionalTableVO> regionalTableVOList = regionalTableService.regionalTableVOList(orderAddress.getDistrictCode());
        RegionalTableVO regionalTableVO = regionalTableVOList.get(0);
        // 地址信息
        AddressInfoDTO address = new AddressInfoDTO();
        address.setProvince(regionalTableVO.getProvinceName());
        address.setCity(regionalTableVO.getCityName());
        address.setArea(regionalTableVO.getDistrictCode());
        req.setAddress_info(address);
        HhzkCommonResponse<GetLogisticsResult> getLogisticsResp = hhzkApiClient.getLogistics(req);
        return getLogisticsResp;
    }


    public  HhzkCommonResponse<GetLogisticsResult> generateGetLogisticsPrescription(List<WesternPrescriptionItem> items, PersonAddress personAddress) {
        VerifyStoreIsSalesReq req = new VerifyStoreIsSalesReq();
        // 药品列表
        List<MedicineBaseDTO> medicineList = new ArrayList<>();
        for (WesternPrescriptionItem westernPrescriptionItem : items) {
            CodexYaoFangWang codexYaoFangWang= iCodexYaoFangWangService.getAllInfoById(westernPrescriptionItem.getCodexId());
            MedicineBaseDTO medicineBaseDTO = new MedicineBaseDTO();
            medicineBaseDTO.setMedicineid(Integer.valueOf(codexYaoFangWang.getCode()));
            medicineBaseDTO.setQty(westernPrescriptionItem.getTotalDose().intValue());
            medicineBaseDTO.setPrice(westernPrescriptionItem.getTotalPrice().doubleValue());
            medicineList.add(medicineBaseDTO);
        }
        req.setMedicine_list(medicineList);
        List<RegionalTableVO> regionalTableVOList = regionalTableService.regionalTableVOList(personAddress.getDistrictCode());
        RegionalTableVO regionalTableVO = regionalTableVOList.get(0);
        // 地址信息
        AddressInfoDTO address = new AddressInfoDTO();
        address.setProvince(regionalTableVO.getProvinceName());
        address.setCity(regionalTableVO.getCityName());
        address.setArea(regionalTableVO.getDistrictCode());
        req.setAddress_info(address);
        HhzkCommonResponse<GetLogisticsResult> getLogisticsResp = hhzkApiClient.getLogistics(req);
        return getLogisticsResp;
    }


    public  HhzkCommonResponse<GetLogisticsResult> generateGetLogisticsPrescriptionDoctor(Recipe recipe, PersonAddress personAddress) {
        VerifyStoreIsSalesReq req = new VerifyStoreIsSalesReq();
        // 药品列表
        List<MedicineBaseDTO> medicineList = new ArrayList<>();
        CodexYaoFangWang codexYaoFangWang= iCodexYaoFangWangService.getAllInfoById(recipe.getBaseId());
        MedicineBaseDTO medicineBaseDTO = new MedicineBaseDTO();
        medicineBaseDTO.setMedicineid(Integer.valueOf(codexYaoFangWang.getCode()));
        medicineBaseDTO.setQty(recipe.getTotalDose().intValue());
        medicineBaseDTO.setPrice(recipe.getPrice().doubleValue());
        medicineList.add(medicineBaseDTO);
        req.setMedicine_list(medicineList);
        List<RegionalTableVO> regionalTableVOList = regionalTableService.regionalTableVOList(personAddress.getDistrictCode());
        RegionalTableVO regionalTableVO = regionalTableVOList.get(0);
        // 地址信息
        AddressInfoDTO address = new AddressInfoDTO();
        address.setProvince(regionalTableVO.getProvinceName());
        address.setCity(regionalTableVO.getCityName());
        address.setArea(regionalTableVO.getDistrictCode());
        req.setAddress_info(address);
        HhzkCommonResponse<GetLogisticsResult> getLogisticsResp = hhzkApiClient.getLogistics(req);
        return getLogisticsResp;
    }


    public  HhzkCommonResponse<GetLogisticsResult> generateGetLogisticsPrescriptionPatient(List<WesternPrescriptionItemForOutpatientVO> items, PersonAddress personAddress) {
        VerifyStoreIsSalesReq req = new VerifyStoreIsSalesReq();
        // 药品列表
        List<MedicineBaseDTO> medicineList = new ArrayList<>();
        for (WesternPrescriptionItemForOutpatientVO westernPrescriptionItem : items) {
            CodexYaoFangWang codexYaoFangWang= iCodexYaoFangWangService.getAllInfoById(westernPrescriptionItem.getId());
            MedicineBaseDTO medicineBaseDTO = new MedicineBaseDTO();
            medicineBaseDTO.setMedicineid(Integer.valueOf(codexYaoFangWang.getCode()));
            medicineBaseDTO.setQty(westernPrescriptionItem.getTotalDose().intValue());
            medicineBaseDTO.setPrice(westernPrescriptionItem.getPrice().doubleValue());
            medicineList.add(medicineBaseDTO);
        }
        req.setMedicine_list(medicineList);
        List<RegionalTableVO> regionalTableVOList = regionalTableService.regionalTableVOList(personAddress.getDistrictCode());
        RegionalTableVO regionalTableVO = regionalTableVOList.get(0);
        // 地址信息
        AddressInfoDTO address = new AddressInfoDTO();
        address.setProvince(regionalTableVO.getProvinceName());
        address.setCity(regionalTableVO.getCityName());
        address.setArea(regionalTableVO.getDistrictCode());
        req.setAddress_info(address);
        HhzkCommonResponse<GetLogisticsResult> getLogisticsResp = hhzkApiClient.getLogistics(req);
        return getLogisticsResp;
    }

    // ===================== 2. 下单接口 - 模拟数据（含处方药场景） =====================
    public HhzkCommonResponse<CreateOrderResult> generateCreateOrderDataShop(String openId,OrderAddress orderAddress,
                                           List<OrderGoods> orderGoods,
                                           ShopOrder order,
                                           InvoiceInformation invoiceInformation) {
        CreateOrderReq req = new CreateOrderReq();
        // 基础订单信息
        req.setUserid(String.valueOf(order.getPersonId()));
        req.setWx_openid(openId);
        req.setClient_source("miniAppWX");
        req.setOrderno(String.valueOf(order.getId()));
        req.setStoreid(order.getStoreId());
        req.setCallback_url("/pages-my/my/orderCarList/orderCarList?id=" + order.getId());
        req.setOrder_total(order.getTotalAmount().doubleValue()); // 59.9*2 + 89.8 + 29.9*3 + 15（物流费）
        // 发票信息
        InvoiceInfoDTO invoice = new InvoiceInfoDTO();
        if(invoiceInformation == null){
            invoice.setInvoice_type("0"); // 0=不需要发票
        } else {
            invoice.setInvoice_type("1"); // 1=需要发票
            invoice.setInvoice_name(invoiceInformation.getTitle());
        }
        req.setInvoice_info(invoice);
        // 收货地址
        /**收货人地址**/
        List<RegionalTableVO> regionalTableVOList = regionalTableService.regionalTableVOList(orderAddress.getDistrictCode());
        RegionalTableVO regionalTableVO = regionalTableVOList.get(0);
        AddressInfoDTO address = new AddressInfoDTO();
        address.setProvince(regionalTableVO.getProvinceName());
        address.setCity(regionalTableVO.getCityName());
        address.setArea(regionalTableVO.getDistrictName());
        address.setAddress_name(orderAddress.getAddress());
        address.setReal_name(orderAddress.getName());
        address.setMobile(orderAddress.getPhone());
        req.setAddress_info(address);
        // 物流方式信息
        LogisticsInfoDTO logistics = new LogisticsInfoDTO();
        logistics.setId(order.getLogisticsId()); // 顺丰物流ID
        logistics.setPrice(order.getExpressAmount().doubleValue()); // 物流费用
        req.setLogistics_info(logistics);
        // 药品明细（含服用说明）
        List<MedicineOrderDTO> medicineList = new ArrayList<>();
        for (OrderGoods orderGood : orderGoods) {
            CodexYaoFangWang codexYaoFangWang= iCodexYaoFangWangService.getAllInfoById(orderGood.getBizId());
            MedicineOrderDTO medicineOrderDTO = new MedicineOrderDTO();
            medicineOrderDTO.setMedicineid(Integer.valueOf(codexYaoFangWang.getCode()));
            medicineOrderDTO.setQty(orderGood.getGoodsCount());
            medicineOrderDTO.setPrice(orderGood.getTotalPrice().doubleValue());
            medicineList.add(medicineOrderDTO);
        }
        req.setMedicine_list(medicineList);
        HhzkCommonResponse<CreateOrderResult> createOrderResp = hhzkApiClient.createOrder(req);
        return createOrderResp;
    }


    public HhzkCommonResponse<CreateOrderResult> generateCreateOrderDataPrescription(String clientSource,
                                                                                     String callbackUrl,
                                                                                     String openId,
                                                                                     Prescription prescription,
                                                                                     PersonAddress personAddress,
                                                                                     List<WesternPrescriptionItemVO> westernPrescriptionItemVOS,
                                                                                     HuameiOrder order,
                                                                                     Familyfiles familyfiles,
                                                                                     ZeroyDoctor zeroyDoctor,
                                                                                     MedicalRecord medicalRecord,
                                                                                     InvoiceInformation invoiceInformation) {
        CreateOrderReq req = new CreateOrderReq();

        // 基础订单信息
        req.setUserid(String.valueOf(familyfiles.getPersonId()));
        req.setWx_openid(openId);
        req.setClient_source(clientSource);
        req.setOrderno(String.valueOf(order.getId()));
        req.setStoreid(order.getStoreId());
        req.setCallback_url(callbackUrl);
        req.setOrder_total(order.getTotalAmount().doubleValue()); // 59.9*2 + 89.8 + 29.9*3 + 15（物流费）

        // 发票信息
        InvoiceInfoDTO invoice = new InvoiceInfoDTO();
        if(invoiceInformation == null){
            invoice.setInvoice_type("0"); // 0=不需要发票
        } else {
            invoice.setInvoice_type("1"); // 1=需要发票
            invoice.setInvoice_name(invoiceInformation.getTitle());
        }
        req.setInvoice_info(invoice);

        // 收货地址
        /**收货人地址**/
        List<RegionalTableVO> regionalTableVOList = regionalTableService.regionalTableVOList(personAddress.getDistrictCode());
        RegionalTableVO regionalTableVO = regionalTableVOList.get(0);
        AddressInfoDTO address = new AddressInfoDTO();
        address.setProvince(regionalTableVO.getProvinceName());
        address.setCity(regionalTableVO.getCityName());
        address.setArea(regionalTableVO.getDistrictName());
        address.setAddress_name(personAddress.getHouseNumber());
        address.setReal_name(personAddress.getRecipient());
        address.setMobile(personAddress.getPhone());
        req.setAddress_info(address);

        // 物流方式信息
        LogisticsInfoDTO logistics = new LogisticsInfoDTO();
        logistics.setId(order.getLogisticsId()); // 顺丰物流ID
        logistics.setPrice(order.getExpressAmount().doubleValue()); // 物流费用
        req.setLogistics_info(logistics);

        // 处方信息（处方药场景，完整参数）
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        ZeroyUserinfo zeroyUserinfo = zeroyUserinfoService.getById(zeroyDoctor.getUserId());
        ZeroyOrganization zeroyOrganization = zeroyOrganizationService.getById(zeroyUserinfo.getOrganizationId());
        ZeroyUserinfo userinfoFh = zeroyUserinfoService.getUserInfoByDoctorId(prescription.getReviewDoctorId());
        RxInfoDTO rxInfo = new RxInfoDTO();
        rxInfo.setRp_no(String.valueOf(prescription.getId())); // 处方编号
        rxInfo.setDepartment_name(zeroyOrganization.getOrganizationName());
        rxInfo.setDescription(medicalRecord.getMainStatement());
        rxInfo.setDoctor_name(zeroyDoctor.getName());
        rxInfo.setDoctor_position(zeroyDoctor.getProfessionalTitle());
        rxInfo.setDoctor_hospital("银川浩瀚众康互联网医院");
        rxInfo.setDoctor_hospital_level("未定级");
        rxInfo.setEnjoin("");
        rxInfo.setDiagnostic_result(medicalRecord.getDiagnosis());
        rxInfo.setAudit_pharmacist_name(userinfoFh.getUserName());
        LocalDateTime localDateTime = prescription.getReviewTime().toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
        String rxTime = localDateTime.format(formatter);
        rxInfo.setAudit_pharmacist_time(rxTime);
        LocalDateTime openDate = prescription.getOpeningDate().toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
        String openDateStart = openDate.format(formatter);
        rxInfo.setRx_start_time(openDateStart);
        LocalDateTime openDatePlus3Days = openDate.plusDays(3);
        String openDateEnd = openDatePlus3Days.format(formatter);
        rxInfo.setRx_end_time(openDateEnd);
        rxInfo.setRp_file_stamp_file_url(prescription.getPdfPath());

        // 疾病信息列表
        List<DiseaseDTO> diseaseList = new ArrayList<>();
        DiseaseDTO disease = new DiseaseDTO();
        disease.setDisease_name(medicalRecord.getDiagnosis());
        diseaseList.add(disease);
        rxInfo.setDisease_list(diseaseList);

        // 用药人信息列表
        PatientInfoDTO patient = new PatientInfoDTO();
        patient.setPatient_name(familyfiles.getName());
        Integer idCardType = familyfiles.getIdCardType();
        String idCardTypeName = "其它"; // 默认值：99-其它
        if (idCardType != null) {
            switch (idCardType) {
                case 1:
                    idCardTypeName = "身份证";
                    break;
                case 2:
                    idCardTypeName = "护照";
                    break;
                case 3:
                    idCardTypeName = "军官证";
                    break;
                case 4:
                    idCardTypeName = "台胞证";
                    break;
                case 5:
                    idCardTypeName = "同乡证";
                    break;
                case 99:
                    idCardTypeName = "其它";
                    break;
                default:
                    // 未知编码时，默认设为“其它”，并打印日志提醒
                    idCardTypeName = "其它";
                    break;
            }
        }
        patient.setPatientid_no_type(idCardTypeName);
        if(idCardType == 1){
            String sex = IdcardUtil.getGenderByIdCard(AesEncryptUtil.desEncrypt(familyfiles.getIdCard())) == 1 ? "1" : "0";
            familyfiles.setSex(Integer.valueOf(sex));
        }
        patient.setPatientid_no(AesEncryptUtil.desEncrypt(familyfiles.getIdCard()));
        patient.setPatient_mobile(AesEncryptUtil.desEncrypt(familyfiles.getTelephone()));
        patient.setPatient_sex(String.valueOf(familyfiles.getSex())); // 1=男

        if(idCardType == 1){
            int age = IdcardUtil.getAgeByIdCard(AesEncryptUtil.desEncrypt(familyfiles.getIdCard()));
            patient.setPatient_age(String.valueOf(age));
        } else {
            int age = DateUtil.ageOfNow(familyfiles.getBirthday());
            patient.setPatient_age(String.valueOf(age));
        }
        patient.setPatient_weight("0");
        patient.setFmh_type("0"); // 0=无家族病史
        patient.setPmh_type("0"); // 1=有过往病史
        patient.setAmh_type("0"); // 0=无过敏史
        patient.setNurse_type("0"); // 0=无妊娠哺乳
        rxInfo.setPatient_info(patient);
        // 药品明细（含服用说明）
        List<MedicineOrderDTO> medicineList = new ArrayList<>();
        for (WesternPrescriptionItemVO westernPrescriptionItem : westernPrescriptionItemVOS) {
            CodexYaoFangWang codexYaoFangWang= iCodexYaoFangWangService.getAllInfoById(westernPrescriptionItem.getBaseId());
            MedicineOrderDTO medicineBaseDTO = new MedicineOrderDTO();
            medicineBaseDTO.setMedicineid(Integer.valueOf(codexYaoFangWang.getCode()));
            medicineBaseDTO.setQty(westernPrescriptionItem.getTotalDose().intValue());
            medicineBaseDTO.setPrice(westernPrescriptionItem.getTotalPrice().doubleValue());
            medicineBaseDTO.setUsage_instructions(westernPrescriptionItem.getWayTo());
            medicineBaseDTO.setUsage(westernPrescriptionItem.getUseFrequency());
            medicineList.add(medicineBaseDTO);
        }
        rxInfo.setRx_medicine_list(medicineList);
        req.setRx_info(rxInfo);
        req.setMedicine_list(medicineList);
        HhzkCommonResponse<CreateOrderResult> createOrderResp = hhzkApiClient.createOrder(req);
        return createOrderResp;
    }



    // ===================== 3. 获取支付链接接口 - 模拟数据 =====================
    public  HhzkCommonResponse<GetPaymentUrlResult> generateGetPaymentUrlData(String clientSource,String openId,String outTradeNo,String userId) {
        GetPaymentUrlReq req = new GetPaymentUrlReq();
        req.setOrderno(outTradeNo); // 下单接口返回的药房网订单号
        req.setWx_openid(openId);
        req.setClient_source(clientSource);
        req.setUserid(userId); // 第三方用户ID
        HhzkCommonResponse<GetPaymentUrlResult> getPaymentUrlResp = hhzkApiClient.getPaymentUrl(req);
        return getPaymentUrlResp;
    }

    // ===================== 4. 物流轨迹查询接口 - 模拟数据 =====================
    public HhzkCommonResponse<GetLogisticTrackResult> generateGetLogisticTrackData(String outTradeNo,String userId) {
        GetLogisticTrackReq req = new GetLogisticTrackReq();
        req.setOrderno(outTradeNo); // 药房网订单号
        req.setUserid(userId);
        HhzkCommonResponse<GetLogisticTrackResult> hhzkCommonResponse = hhzkApiClient.getOrderLogisticTrack(req);
        return hhzkCommonResponse;
    }

    // ===================== 5. 发票付链接接口 - 模拟数据 =====================
    public HhzkCommonResponse<GetLogisticTrackResult> applyInvoice(String outTradeNo,String userId,String invoice_title) {
        ApplyInvoiceReq req = new ApplyInvoiceReq();
        req.setOrderno(outTradeNo); // 药房网订单号
        req.setUserid(userId);
        req.setInvoice_title(invoice_title);
        HhzkCommonResponse<GetLogisticTrackResult> hhzkCommonResponse = hhzkApiClient.applyInvoice(req);
        return hhzkCommonResponse;
    }



    // ===================== 测试入口 =====================
    public static void main(String[] args) {
        // 1. 生成获取物流费用模拟数据
        //System.out.println(generateGetLogisticsData());

        // 2. 生成下单接口模拟数据
       /// System.out.println(generateCreateOrderData());

        // 3. 生成获取支付链接模拟数据
       /// System.out.println(generateGetPaymentUrlData());

        // 4. 生成物流轨迹查询模拟数据
      ///  System.out.println(generateGetLogisticTrackData());
    }
}
