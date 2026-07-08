package com.zeroy.huamei.hospital.rpc.business.service;

import com.zeroy.huamei.hospital.doctor.dto.InsuranceIcdDTO;
import com.zeroy.huamei.hospital.familyfiles.dto.FamilyFilesDTO;
import com.zeroy.huamei.hospital.familyfiles.dto.InsuranceCalcRequestDTO;
import com.zeroy.huamei.hospital.familyfiles.dto.InsuranceCalcResponseDTO;
import com.zeroy.huamei.hospital.medicationReminder.entity.MedicationReminder;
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
import com.zeroy.huamei.hospital.taiKangPayOrder.entity.TaiKangPayOrder;

import java.util.Date;
import java.util.List;

public interface IBusinessSystemClient {
    String addVideoRecord(String businessUserId, Long interrogationId);

    void doctorAccept(String businessUserId, String telephone, String videoId, Long interrogationId);

    void saveVideoSummary(VideoSummaryDTO dto, Long interrogationId);

    void savePictureSummary(PictureSummaryDTO dto, Long interrogationId);

    String savePrescriptionSummary(VideoSummaryDTO dto, Long interrogationId);

    String addPatient(FamilyFilesDTO dto);

    String zhongYouCallBack(ZhongYouCallBackDTO dto, Long interrogationId);

    void internetHospitalImportUser(OptometryOrder order);

    List<InsuranceIcdDTO> getOutpatientInsuranceIcd(String token);

    InsuranceCalcResponseDTO calcInsurancePrice(InsuranceCalcRequestDTO calcDTO);

    void returnOfRights(Integer discountId);

    boolean reimbursementEnough(Integer discountId);

    void useReimbursement(Integer discountId);

    /**
     * 明亚用药提醒回传
     * @param reminder 提醒对象
     * @param type 类型：1-添加；2-删除
     */
    void mingyaMedicationReminder(MedicationReminder reminder, Integer type);

    /**
     * 明亚在线药房回传
     * @param patientName 患者姓名
     * @param thirdPartyId 三方id
     * @param payTime 支付时间
     */
    void mingyaShopOrder(String patientName, String thirdPartyId, Date payTime);

    /**
     * 明亚中医名医问诊回传
     * @param patientName 患者姓名
     * @param relation 患者关系
     * @param thirdPartyId 三方id
     * @param beginTime 问诊开始时间
     */
    void mingyaQuoteInterrogation(String patientName, String relation, String thirdPartyId, Date beginTime);

    /**
     * 工银安盛回调
     * 支付状态、处方状态、物流状态发生改变时，进行信息推送
     * @param thirdPartyId
     * @param prescription
     */
    void gongYinAnSheng(String thirdPartyId, Prescription prescription);

    /**
     * 轻松筹中医问诊回传
     * @param thirdPartyId 三方id
     */
    void qscQuoteInterrogation(String thirdPartyId);

    /**
     * 药安康问诊回传
     */
    void yaoAnKangQuoteInterrogation(YaoAnKangQuoteInterrogationDTO dto);

    /**
     * 药安康订单信息回传
     */
    void yaoAnKangOrder(YaoAnKangOrderDTO dto);

    /**
     * 药安康订单状态变更回传
     */
    void yaoAnKangOrderStatus(YaoAnKangOrderStatusDTO dto);

    /**
     * 车主铺子回传订单信息
     */
    void cheZhuPuZiOrder(CheZhuPuZiOrderDTO dto);

    /**
     * 车主铺子回传物流状态信息
     */
    void cheZhuPuZiExpressStatus(CheZhuPuZiExpressStatusDTO dto);

    void taiKangCallBackState(TaiKangPayOrder payOrder);

    /**
     * 车主铺子三期回传订单信息
     */
    void cheZhuPuZiOrderThree(CheZhuPuZiOrderDTO dto);

    /**
     * 车主铺子三期回传物流状态信息
     */
    void cheZhuPuZiExpressStatusThree(CheZhuPuZiExpressStatusDTO dto);

}
