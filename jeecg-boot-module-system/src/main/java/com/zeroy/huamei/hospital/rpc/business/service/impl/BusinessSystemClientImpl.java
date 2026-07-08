package com.zeroy.huamei.hospital.rpc.business.service.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.zeroy.huamei.common.DESUtil;
import com.zeroy.huamei.common.HttpUtil;
import com.zeroy.huamei.hospital.doctor.dto.InsuranceIcdDTO;
import com.zeroy.huamei.hospital.familyfiles.dto.FamilyFilesDTO;
import com.zeroy.huamei.hospital.familyfiles.dto.InsuranceCalcRequestDTO;
import com.zeroy.huamei.hospital.familyfiles.dto.InsuranceCalcResponseDTO;
import com.zeroy.huamei.hospital.medicationReminder.entity.MedicationReminder;
import com.zeroy.huamei.hospital.optometry.dto.OptometryImportUserDTO;
import com.zeroy.huamei.hospital.optometry.entity.Optometry;
import com.zeroy.huamei.hospital.optometry.service.OptometryService;
import com.zeroy.huamei.hospital.optometryOrder.entity.OptometryOrder;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.rpc.business.dto.PictureSummaryDTO;
import com.zeroy.huamei.hospital.rpc.business.dto.VideoSummaryDTO;
import com.zeroy.huamei.hospital.rpc.business.dto.ZhongYouCallBackDTO;
import com.zeroy.huamei.hospital.rpc.business.dto.cheZhuPuZi.CheZhuPuZiExpressStatusDTO;
import com.zeroy.huamei.hospital.rpc.business.dto.cheZhuPuZi.CheZhuPuZiOrderDTO;
import com.zeroy.huamei.hospital.rpc.business.dto.yaoAnKang.YaoAnKangOrderDTO;
import com.zeroy.huamei.hospital.rpc.business.dto.yaoAnKang.YaoAnKangOrderStatusDTO;
import com.zeroy.huamei.hospital.rpc.business.dto.yaoAnKang.YaoAnKangQuoteInterrogationDTO;
import com.zeroy.huamei.hospital.rpc.business.entity.BusinessSystemRpcLog;
import com.zeroy.huamei.hospital.rpc.business.service.IBusinessSystemClient;
import com.zeroy.huamei.hospital.rpc.business.service.IBusinessSystemRpcLogService;
import com.zeroy.huamei.hospital.taiKangPayOrder.entity.TaiKangPayOrder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Slf4j
@Service
@DS("hmService")
@RequiredArgsConstructor
public class BusinessSystemClientImpl implements IBusinessSystemClient {

    private final IBusinessSystemRpcLogService businessSystemRpcLogService;
    private final OptometryService optometryService;

    @Value("${business-system.url.add-patient}")
    private String ADD_PATIENT_URL;

    @Value("${business-system.url.add-video-record}")
    private String ADD_VIDEO_RECORD_URL;

    @Value("${business-system.url.doctor-accept}")
    private String DOCTOR_ACCEPT_URL;

    @Value("${business-system.url.save-video-summary}")
    private String BUSINESS_URL_SAVE_VIDEO_SUMMARY;

    @Value("${business-system.url.save-picture-summary}")
    private String BUSINESS_URL_SAVE_PICTURE_SUMMARY;

    @Value("${business-system.url.save-prescription-summary}")
    private String BUSINESS_URL_SAVE_PRESCRIPTION_SUMMARY;

    @Value("${business-system.url.zhong-you}")
    private String BUSINESS_URL_ZHONG_YOU;

    @Value("${business-system.url.optometryUpdateUserSent}")
    private String BUSINESS_URL_SENT_URL;

    @Value("${optometry.cardTypeId}")
    private String OPTOMETRY_CARD_TYPE_ID;
    @Value("${business-system.url.outpatient-insurance.get-icd}")
    private String OUTPATIENT_INSURANCE_GET_ICD_URL;

    @Value("${business-system.url.outpatient-insurance.calc-insurance-price}")
    public String OUTPATIENT_INSURANCE_CALC_INSURANCE_PRICE_URL;

    @Value("${business-system.url.outpatient-insurance.return-of-rights}")
    public String OUTPATIENT_INSURANCE_CALC_INSURANCE_RETURN_OF_RIGHTS_URL;

    @Value("${business-system.url.outpatient-insurance.reimbursement-enough}")
    private String OUTPATIENT_INSURANCE_REIMBURSEMENT_ENOUGH_URL;

    @Value("${business-system.url.outpatient-insurance.use-reimbursement}")
    private String OUTPATIENT_INSURANCE_USE_REIMBURSEMENT_URL;

    @Value("${business-system.url.mingya.quote-interrogation}")
    private String MINGYA_QUOTE_INTERROGATION_URL;

    @Value("${business-system.url.mingya.medication-reminder}")
    private String MINGYA_MEDICATION_REMINDER_URL;

    @Value("${business-system.url.mingya.shop-order}")
    private String MINGYA_SHOP_ORDER_URL;

    @Value("${business-system.url.gong-yin-an-sheng}")
    private String GONG_YIN_AN_SHENG_URL;

    @Value("${business-system.url.qsc.quote-interrogation}")
    private String QSC_QUOTE_INTERROGATION_URL;

    @Value("${business-system.url.zsxn.yao-an-kang.quote-interrogation}")
    private String ZSXN_YAO_AN_KANG_QUOTE_INTERROGATION_URL;

    @Value("${business-system.url.zsxn.yao-an-kang.order}")
    private String ZSXN_YAO_AN_KANG_ORDER_URL;

    @Value("${business-system.url.zsxn.yao-an-kang.order-status}")
    private String ZSXN_YAO_AN_KANG_ORDER_STATUS_URL;

    @Value("${business-system.url.che-zhu-pu-zi.order}")
    private String CHE_ZHU_PU_ZI_ORDER_URL;

    @Value("${business-system.url.che-zhu-pu-zi.express-status}")
    private String CHE_ZHU_PU_ZI_EXPRESS_STATUS_URL;

    @Value("${business-system.url.taikangCallbackHost}")
    private String TAI_KANG_CALLBACK_hOST;

    @Value("${business-system.url.che-zhu-pu-zi-three.order}")
    private String CHE_ZHU_PU_ZI_ORDER_URL_THREE;

    @Value("${business-system.url.che-zhu-pu-zi-three.express-status}")
    private String CHE_ZHU_PU_ZI_EXPRESS_STATUS_URL_THREE;



    @Override
    public String addPatient(FamilyFilesDTO dto) {
        // 调用业务系统，更新member_card,新增medical_record
        JSONObject response = HttpUtil.post(ADD_PATIENT_URL, dto.toJSONString());
        BusinessSystemRpcLog log = BusinessSystemRpcLog.buildAddPatientLog(ADD_PATIENT_URL, dto.toJSONString(), response);
        businessSystemRpcLogService.save(log);
        return response.getString("result");
    }

    @Override
    public String zhongYouCallBack(ZhongYouCallBackDTO dto, Long interrogationId) {
        // 调用业务系统，更新member_card,新增medical_record
        JSONObject response = HttpUtil.post(BUSINESS_URL_ZHONG_YOU, dto.toJSONString());
        BusinessSystemRpcLog log = BusinessSystemRpcLog.buildZhongYou(ADD_PATIENT_URL, dto.toJSONString(), response);
        log.setInterrogationId(interrogationId);
        businessSystemRpcLogService.save(log);
        return response == null ? null : response.getString("result");
    }

    @Override
    public List<InsuranceIcdDTO> getOutpatientInsuranceIcd(String token) {
        // 调用业务系统，更新member_card,新增medical_record
        JSONObject param = new JSONObject();
        param.put("token", token);
        param.put("timestamp", System.currentTimeMillis());
        param.put("sign", DESUtil.encrypt(param.getString("timestamp")));
        JSONObject response = HttpUtil.post(OUTPATIENT_INSURANCE_GET_ICD_URL, param.toJSONString());
        BusinessSystemRpcLog rpcLog = BusinessSystemRpcLog.buildOutpatientInsuranceLog(OUTPATIENT_INSURANCE_GET_ICD_URL, param.toJSONString(), response);
        businessSystemRpcLogService.save(rpcLog);

        List<InsuranceIcdDTO> result = new ArrayList<>();
        if (response.getIntValue("code") == 2000) {
            JSONArray array = response.getJSONArray("result");
            for (int i = 0; i < array.size(); i++) {
                JSONObject json = array.getJSONObject(i);
                result.add(new InsuranceIcdDTO(json));
            }
        } else {
            log.error("请求业务系统查询icd异常:{}", response);
        }
        return result;
    }

    @Override
    public InsuranceCalcResponseDTO calcInsurancePrice(InsuranceCalcRequestDTO dto) {
        // 调用业务系统，更新member_card,新增medical_record
        JSONObject response = HttpUtil.post(OUTPATIENT_INSURANCE_CALC_INSURANCE_PRICE_URL, dto.toJSONString());
        BusinessSystemRpcLog rpcLog = BusinessSystemRpcLog.buildOutpatientInsuranceLog(OUTPATIENT_INSURANCE_CALC_INSURANCE_PRICE_URL, dto.toJSONString(), response);
        businessSystemRpcLogService.save(rpcLog);

        InsuranceCalcResponseDTO responseDTO;
        if (response.getIntValue("code") == 2000) {
            responseDTO = response.getObject("result", InsuranceCalcResponseDTO.class);
        } else {
            log.error("请求业务系统计算价格异常:{}", response);
            responseDTO = new InsuranceCalcResponseDTO(dto);
        }
        return responseDTO;
    }

    @Override
    public void returnOfRights(Integer discountId) {
        JSONObject param = new JSONObject();
        param.put("id", discountId);
        param.put("timestamp", System.currentTimeMillis());
        param.put("sign", DESUtil.encrypt(param.getString("timestamp")));
        JSONObject response = HttpUtil.post(OUTPATIENT_INSURANCE_CALC_INSURANCE_RETURN_OF_RIGHTS_URL, param.toJSONString());
        BusinessSystemRpcLog log = BusinessSystemRpcLog.buildOutpatientInsuranceLog(OUTPATIENT_INSURANCE_CALC_INSURANCE_RETURN_OF_RIGHTS_URL, param.toJSONString(), response);
        businessSystemRpcLogService.save(log);
    }

    @Override
    public boolean reimbursementEnough(Integer discountId) {
        JSONObject param = new JSONObject();
        param.put("id", discountId);
        param.put("timestamp", System.currentTimeMillis());
        param.put("sign", DESUtil.encrypt(param.getString("timestamp")));
        JSONObject response = HttpUtil.post(OUTPATIENT_INSURANCE_REIMBURSEMENT_ENOUGH_URL, param.toJSONString());
        BusinessSystemRpcLog log = BusinessSystemRpcLog.buildOutpatientInsuranceLog(OUTPATIENT_INSURANCE_REIMBURSEMENT_ENOUGH_URL, param.toJSONString(), response);
        businessSystemRpcLogService.save(log);
        return response.getIntValue("code") == 2000;
    }

    @Override
    public void useReimbursement(Integer discountId) {
        JSONObject param = new JSONObject();
        param.put("id", discountId);
        param.put("timestamp", System.currentTimeMillis());
        param.put("sign", DESUtil.encrypt(param.getString("timestamp")));
        JSONObject response = HttpUtil.post(OUTPATIENT_INSURANCE_USE_REIMBURSEMENT_URL, param.toJSONString());
        BusinessSystemRpcLog log = BusinessSystemRpcLog.buildOutpatientInsuranceLog(OUTPATIENT_INSURANCE_USE_REIMBURSEMENT_URL, param.toJSONString(), response);
        businessSystemRpcLogService.save(log);
    }

    @Override
    public void mingyaShopOrder(String patientName, String thirdPartyId, Date payTime) {
        JSONObject param = new JSONObject();
        param.put("orderId", thirdPartyId);
        param.put("payTime", payTime);
        param.put("patientName", patientName);
        param.put("timestamp", System.currentTimeMillis());
        param.put("sign", DESUtil.encrypt(param.getString("timestamp")));
        JSONObject response = HttpUtil.post(MINGYA_SHOP_ORDER_URL, param.toJSONString());
        BusinessSystemRpcLog log = BusinessSystemRpcLog.buildMingyaShopOrderLog(MINGYA_SHOP_ORDER_URL, param, response);
        businessSystemRpcLogService.save(log);
    }

    @Override
    public void mingyaQuoteInterrogation(String patientName, String relation, String thirdPartyId, Date beginTime) {
        JSONObject param = new JSONObject();
        param.put("orderId", thirdPartyId);
        param.put("beginTime", beginTime);
        param.put("patientName", patientName);
        param.put("relation", relation);
        param.put("timestamp", System.currentTimeMillis());
        param.put("sign", DESUtil.encrypt(param.getString("timestamp")));
        JSONObject response = HttpUtil.post(MINGYA_QUOTE_INTERROGATION_URL, param.toJSONString());
        BusinessSystemRpcLog log = BusinessSystemRpcLog.buildMingyaQuoteInterrogationLog(MINGYA_QUOTE_INTERROGATION_URL, param, response);
        businessSystemRpcLogService.save(log);
    }

    @Override
    public void qscQuoteInterrogation(String thirdPartyId) {
        JSONObject param = new JSONObject();
        param.put("orderId", thirdPartyId);
        param.put("timestamp", System.currentTimeMillis());
        param.put("sign", DESUtil.encrypt(param.getString("timestamp")));
        JSONObject response = HttpUtil.post(QSC_QUOTE_INTERROGATION_URL, param.toJSONString());
        BusinessSystemRpcLog log = BusinessSystemRpcLog.buildMingyaMedicationReminderLog(QSC_QUOTE_INTERROGATION_URL, param, response);
        businessSystemRpcLogService.save(log);
    }

    @Override
    public void yaoAnKangQuoteInterrogation(YaoAnKangQuoteInterrogationDTO dto) {
        JSONObject param = dto.toJSON();
        JSONObject response = HttpUtil.post(ZSXN_YAO_AN_KANG_QUOTE_INTERROGATION_URL, param.toJSONString());
        BusinessSystemRpcLog log = BusinessSystemRpcLog.buildYaoAnKangLog(ZSXN_YAO_AN_KANG_QUOTE_INTERROGATION_URL, param, response);
        businessSystemRpcLogService.save(log);
    }

    @Override
    public void yaoAnKangOrder(YaoAnKangOrderDTO dto) {
        JSONObject param = dto.toJSON();
        JSONObject response = HttpUtil.post(ZSXN_YAO_AN_KANG_ORDER_URL, param.toJSONString());
        BusinessSystemRpcLog log = BusinessSystemRpcLog.buildYaoAnKangLog(ZSXN_YAO_AN_KANG_ORDER_URL, param, response);
        businessSystemRpcLogService.save(log);
    }

    @Override
    public void yaoAnKangOrderStatus(YaoAnKangOrderStatusDTO dto) {
        JSONObject param = dto.toJSON();
        JSONObject response = HttpUtil.post(ZSXN_YAO_AN_KANG_ORDER_STATUS_URL, param.toJSONString());
        BusinessSystemRpcLog log = BusinessSystemRpcLog.buildYaoAnKangLog(ZSXN_YAO_AN_KANG_ORDER_STATUS_URL, param, response);
        businessSystemRpcLogService.save(log);
    }

    @Override
    public void cheZhuPuZiOrder(CheZhuPuZiOrderDTO dto) {
        JSONObject response = HttpUtil.post(CHE_ZHU_PU_ZI_ORDER_URL, dto.toJSONString());
        BusinessSystemRpcLog log = BusinessSystemRpcLog.buildCheZhuPuZiLog(CHE_ZHU_PU_ZI_ORDER_URL, dto.toJSONString(), response);
        businessSystemRpcLogService.save(log);
    }

    @Override
    public void cheZhuPuZiExpressStatus(CheZhuPuZiExpressStatusDTO dto) {
        JSONObject response = HttpUtil.post(CHE_ZHU_PU_ZI_EXPRESS_STATUS_URL, dto.toJSONString());
        BusinessSystemRpcLog log = BusinessSystemRpcLog.buildCheZhuPuZiLog(CHE_ZHU_PU_ZI_EXPRESS_STATUS_URL, dto.toJSONString(), response);
        businessSystemRpcLogService.save(log);
    }

    @Override
    public void cheZhuPuZiOrderThree(CheZhuPuZiOrderDTO dto) {
        JSONObject response = HttpUtil.post(CHE_ZHU_PU_ZI_ORDER_URL_THREE, dto.toJSONString());
        BusinessSystemRpcLog log = BusinessSystemRpcLog.buildCheZhuPuZiLog(CHE_ZHU_PU_ZI_ORDER_URL_THREE, dto.toJSONString(), response);
        businessSystemRpcLogService.save(log);
    }

    @Override
    public void cheZhuPuZiExpressStatusThree(CheZhuPuZiExpressStatusDTO dto) {
        JSONObject response = HttpUtil.post(CHE_ZHU_PU_ZI_EXPRESS_STATUS_URL_THREE, dto.toJSONString());
        BusinessSystemRpcLog log = BusinessSystemRpcLog.buildCheZhuPuZiLog(CHE_ZHU_PU_ZI_EXPRESS_STATUS_URL_THREE, dto.toJSONString(), response);
        businessSystemRpcLogService.save(log);
    }

    @Override
    public void taiKangCallBackState(TaiKangPayOrder payOrder) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("taikangOrderNo",payOrder.getTaiKangOrder());
        String post = cn.hutool.http.HttpUtil.post(TAI_KANG_CALLBACK_hOST, jsonObject.toString());
        System.out.println(post);
    }

    public static void main(String[] args) {
        CheZhuPuZiExpressStatusDTO dto = new CheZhuPuZiExpressStatusDTO("716268E28662907CB4E68D64AF9B55EFD9849506DC94559C3517070AFEAF6CCE", 1022L, 1);
        JSONObject response = HttpUtil.post("https://hmhl.ehealthnowsolutions.com/jeecg-boot/internetHospital/cheZhuPuZi/expressStatus", dto.toJSONString());
        System.out.println(response);
    }


    @Override
    public void mingyaMedicationReminder(MedicationReminder reminder, Integer type) {
        JSONObject param = new JSONObject();
        param.put("orderId", reminder.getThirdPartyId());
        param.put("operateTime", reminder.getCreateTime());
        param.put("medicalName", reminder.getMedicalName());
        param.put("type", type);
        param.put("timestamp", System.currentTimeMillis());
        param.put("sign", DESUtil.encrypt(param.getString("timestamp")));
        JSONObject response = HttpUtil.post(MINGYA_MEDICATION_REMINDER_URL, param.toJSONString());
        BusinessSystemRpcLog log = BusinessSystemRpcLog.buildMingyaMedicationReminderLog(MINGYA_MEDICATION_REMINDER_URL, param, response);
        businessSystemRpcLogService.save(log);
    }

    @Override
    public void internetHospitalImportUser(OptometryOrder order) {
        OptometryImportUserDTO dto = new OptometryImportUserDTO();
        dto.setCardTypeId(Integer.valueOf(OPTOMETRY_CARD_TYPE_ID));
        JSONObject response = HttpUtil.post(BUSINESS_URL_SENT_URL, dto.toJSONString());
        log.info("眼科回调数据{}",response);
        BusinessSystemRpcLog log = BusinessSystemRpcLog.buildAddPatientLog(BUSINESS_URL_SENT_URL, dto.toJSONString(), response);
        businessSystemRpcLogService.save(log);
        Optometry optometry = new Optometry();
        JSONObject result = response.getJSONObject("result");
        optometry.setCardNumber(result.getString("cardNumber"));
        optometry.setCardNumberPwd(result.getString("cardPwd"));
        optometry.setWxId(order.getOpenId());
        optometry.setOrderId(order.getId()+"");
        optometry.setPurchaseTime(order.getPayTime());
        optometryService.save(optometry);
    }

    @Override
    public String addVideoRecord(String businessUserId, Long interrogationId) {
        // 调用业务系统，添加一条member_card_order，video_record记录。
        if (StrUtil.isBlank(businessUserId)) {
            return null;
        }
        JSONObject param = new JSONObject();
        param.put("userId", businessUserId);
        param.put("timestamp", System.currentTimeMillis());
        param.put("sign", DESUtil.encrypt(param.getString("timestamp")));
        JSONObject response = HttpUtil.post(ADD_VIDEO_RECORD_URL, param.toJSONString());
        BusinessSystemRpcLog log = BusinessSystemRpcLog.buildVideoRecordLog(ADD_VIDEO_RECORD_URL, param, response, interrogationId);
        businessSystemRpcLogService.save(log);
        return response.getString("result");
    }

    @Override
    public void doctorAccept(String businessUserId, String telephone, String videoId, Long interrogationId) {
        // 调用业务系统，更新video_record的dname字段
        if (StrUtil.isBlank(businessUserId) || StrUtil.isBlank(videoId)) {
            return;
        }
        JSONObject param = new JSONObject();
        param.put("userId", businessUserId);
        param.put("doctorTelephone", telephone);
        param.put("videoId", videoId);
        param.put("timestamp", System.currentTimeMillis());
        param.put("sign", DESUtil.encrypt(param.getString("timestamp")));
        JSONObject response = HttpUtil.post(DOCTOR_ACCEPT_URL, param.toJSONString());
        BusinessSystemRpcLog log = BusinessSystemRpcLog.buildDoctorAcceptLog(DOCTOR_ACCEPT_URL, param, response, interrogationId);
        businessSystemRpcLogService.save(log);
    }

    @Override
    public void saveVideoSummary(VideoSummaryDTO dto, Long interrogationId) {
        // 调用业务系统，更新member_card,新增medical_record
        if (StrUtil.isBlank(dto.getUserId())) {
            return;
        }
        dto.setTimestamp(System.currentTimeMillis());
        dto.setSign(DESUtil.encrypt(dto.getTimestamp().toString()));
        JSONObject response = HttpUtil.post(BUSINESS_URL_SAVE_VIDEO_SUMMARY, dto.toJSONString());
        BusinessSystemRpcLog log = BusinessSystemRpcLog.buildSummaryLog(BUSINESS_URL_SAVE_VIDEO_SUMMARY, dto.toJSONString(), response, interrogationId);
        businessSystemRpcLogService.save(log);
    }

    @Override
    public void savePictureSummary(PictureSummaryDTO dto, Long interrogationId) {
        // 调用业务系统，更新member_card,新增medical_record
        JSONObject response = HttpUtil.post(BUSINESS_URL_SAVE_PICTURE_SUMMARY, dto.toJSONString());
        BusinessSystemRpcLog log = BusinessSystemRpcLog.buildSummaryLog(BUSINESS_URL_SAVE_PICTURE_SUMMARY, dto.toJSONString(), response, interrogationId);
        businessSystemRpcLogService.save(log);
    }

    @Override
    public String savePrescriptionSummary(VideoSummaryDTO dto, Long interrogationId) {
        // 调用业务系统，更新member_card,新增medical_record
        if (StrUtil.isBlank(dto.getUserId())) {
            return null;
        }
        dto.setTimestamp(System.currentTimeMillis());
        dto.setSign(DESUtil.encrypt(dto.getTimestamp().toString()));
        JSONObject response = HttpUtil.post(BUSINESS_URL_SAVE_PRESCRIPTION_SUMMARY, dto.toJSONString());
        BusinessSystemRpcLog log = BusinessSystemRpcLog.buildSummaryLog(BUSINESS_URL_SAVE_PRESCRIPTION_SUMMARY, dto.toJSONString(), response, interrogationId);
        businessSystemRpcLogService.save(log);
        return response.getString("result");
    }

    @Override
    public void gongYinAnSheng(String thirdPartyId, Prescription prescription) {
        JSONObject param = new JSONObject();
        param.put("id", thirdPartyId);
        param.put("prescriptionNo", prescription.getId());
        if (prescription.getOrderStatus() == 0) {
            param.put("payStatus", "未支付");
        } else if (prescription.getOrderStatus() == 1) {
            param.put("payStatus", "已支付");
        } else if (prescription.getOrderStatus() == 9) {
            param.put("payStatus", "已过期");
        }
        if (prescription.getStatus() == 2) {
            param.put("prescriptionStatus", "已完成");
        } else if (prescription.getStatus() == 9) {
            param.put("prescriptionStatus", "已过期");
        }
        if (prescription.getExpressStatus() == 0) {
            param.put("expressStatus", "待发货");
        } else if (prescription.getExpressStatus() == 1) {
            param.put("expressStatus", "配送中");
        } else if (prescription.getExpressStatus() == 3) {
            param.put("expressStatus", "已签收");
        }
        JSONObject response = HttpUtil.post(GONG_YIN_AN_SHENG_URL, param.toJSONString());
        BusinessSystemRpcLog log = BusinessSystemRpcLog.buildGongYinAnShengLog(GONG_YIN_AN_SHENG_URL, param, response);
        businessSystemRpcLogService.save(log);
    }

}
