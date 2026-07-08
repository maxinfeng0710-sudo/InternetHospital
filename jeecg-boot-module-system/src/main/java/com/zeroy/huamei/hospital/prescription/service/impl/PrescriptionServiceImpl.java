package com.zeroy.huamei.hospital.prescription.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseService;
import com.zeroy.huamei.hospital.doctor.common.DoctorHelper;
import com.zeroy.huamei.hospital.express.entity.HuameiExpressDetail;
import com.zeroy.huamei.hospital.express.service.HuameiExpressDetailServiceImpl;
import com.zeroy.huamei.hospital.familyfiles.dto.InsuranceCalcRequestDTO;
import com.zeroy.huamei.hospital.familyfiles.dto.InsuranceCalcResponseDTO;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import com.zeroy.huamei.hospital.familyfiles.service.IFamilyfilesService;
import com.zeroy.huamei.hospital.patient.dto.JumpCustomerServiceDTO;
import com.zeroy.huamei.hospital.pharmacy.entity.Pharmacy;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyChannelConfigService;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyService;
import com.zeroy.huamei.hospital.prescription.vo.LogisticsTrajectoryVO;
import com.zeroy.huamei.hospital.rpc.business.service.IBusinessSystemClient;
import com.zeroy.huamei.hospital.medicalRecord.entity.MedicalRecord;
import com.zeroy.huamei.hospital.medicalRecord.service.IMedicalRecordService;
import com.zeroy.huamei.hospital.order.entity.HuameiOrder;
import com.zeroy.huamei.hospital.prescription.dto.PrescriptionDTO;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.prescription.entity.WesternPrescriptionItem;
import com.zeroy.huamei.hospital.prescription.mapper.PrescriptionMapper;
import com.zeroy.huamei.hospital.prescription.query.PrescriptionQuery;
import com.zeroy.huamei.hospital.prescription.service.IPrescriptionService;
import com.zeroy.huamei.hospital.prescription.service.IWesternPrescriptionItemService;
import com.zeroy.huamei.hospital.prescription.vo.PrescriptionListAllVO;
import com.zeroy.huamei.hospital.prescription.vo.PrescriptionListVO;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.mapper.QuoteInterrogationMapper;
import com.zeroy.huamei.hospital.thirdParty.Channel;
import com.zeroy.huamei.hospital.thirdParty.dingdang.entity.DingDangShop;
import com.zeroy.huamei.hospital.thirdParty.dingdang.service.DingDangShopService;
import com.zeroy.huamei.hospital.thirdParty.weibao.entity.WeibaoExpressDetail;
import com.zeroy.huamei.hospital.thirdParty.weibao.service.IWeibaoExpressDetailService;
import com.zeroy.huamei.hospital.thirdParty.yifeng.entity.YfExpressDetailRealTime;
import com.zeroy.huamei.hospital.thirdParty.yifeng.service.IYfExpressDetailRealTimeService;
import com.zeroy.huamei.shop.entity.ShopOrder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Description: 西药处方明细
 * @Author: zeroy-cloud
 * @Date:   2021-07-12
 * @Version: V1.0
 */
@Service
@DS("hmService")
@RequiredArgsConstructor
@Slf4j
public class PrescriptionServiceImpl extends ServiceImpl<PrescriptionMapper, Prescription> implements IPrescriptionService {

	private final IWesternPrescriptionItemService westernPrescriptionItemService;
	private final QuoteInterrogationMapper quoteInterrogationMapper;
	private final ICodexBaseService codexBaseService;
	private final IFamilyfilesService familyfilesService;
	private final IBusinessSystemClient businessSystemClient;
    @Lazy
    @Autowired
	private IMedicalRecordService medicalRecordService;
    private final IYfExpressDetailRealTimeService iYfExpressDetailRealTimeService;
    private final IWeibaoExpressDetailService iWeibaoExpressDetailService;
    private final HuameiExpressDetailServiceImpl huameiExpressDetailService;
    private final IPharmacyService pharmacyService;
    private final IPharmacyChannelConfigService pharmacyChannelConfigService;
	private final DingDangShopService dingDangShopService;
	//@Override
	//public IPage<Prescription> newPage(Page<Prescription> page,
	//								   QueryWrapper<Prescription> queryWrapper) {
	//	return  page.setRecords(this.getBaseMapper().findListByNewPage(page, queryWrapper));
	//}

	@Override
	public List<Prescription> getByOutpatientNumber(String outPatientNumber) {
		return this.getBaseMapper().getByOutpatientNumber(outPatientNumber);
	}

	@Override
	public List<Prescription> listMedicalReceiveAndNotVerification() {
		return this.getBaseMapper().listMedicalReceiveAndNotVerification();
	}

	@Override
	public void dispensingStatus(Long prescriptionId, int expressStatus) {
		this.getBaseMapper().changeDispensingStatus(prescriptionId, expressStatus);
	}

	@Override
	public PrescriptionDTO getPrescription(Long id) {
		return this.getBaseMapper().getPrescription(id);
	}

	@Override
	public IPage<Prescription> getCaseList(Page<Prescription> page, PrescriptionQuery query) {
		return page.setRecords(this.getBaseMapper().getCaseList(page,query));
	}

	@Override
	public List<Prescription> getPrescriptionByInterrogationId(Long interrogationId) {
		return this.list(new LambdaQueryWrapper<Prescription>().eq(Prescription::getInterrogationId, interrogationId).orderByDesc(Prescription :: getCreateTime));
	}

	@Override
	public IPage<PrescriptionListVO> queryPage(PrescriptionQuery query, Page<PrescriptionListVO> page) {
        List<PrescriptionListVO> pageList = this.getBaseMapper().queryPageList(page, query);
        for(PrescriptionListVO  vo : pageList) {
			if (vo.getSource() != null){
				if(Channel.AI_AI_AI.equals(vo.getSource().toString())){
					if(StringUtils.isNotBlank(vo.getExpressDiscount())) {
						vo.setExpressAmount(new BigDecimal(vo.getExpressDiscount()));
					}
				}
			}

			if(vo.getMedicalSource() == CodexBase.SOURCE_DINGDANG){
				List<WesternPrescriptionItem> westernPrescriptionItems = westernPrescriptionItemService.list(
						new LambdaQueryWrapper<WesternPrescriptionItem>()
								.eq(WesternPrescriptionItem::getPrescriptionId, vo.getId()));
				if (westernPrescriptionItems != null){
					WesternPrescriptionItem westernPrescriptionItem = westernPrescriptionItems.get(0);
					DingDangShop dingDangShop = dingDangShopService.getOne(
							new LambdaQueryWrapper<DingDangShop>()
									.eq(DingDangShop::getShopId, westernPrescriptionItem.getMerchantId()));
					if (dingDangShop.getShopType().equals("1")){
						vo.setDeliveryType("同城配送");
					}else if (dingDangShop.getShopType().equals("2")){
						vo.setDeliveryType("快递配送");
					}
				}else {
					vo.setDeliveryType("");
				}

			}else if (vo.getMedicalSource() == CodexBase.SOURCE_QIANBS){
				vo.setDeliveryType("快递配送");
			}

            if (vo.getMedicalSource() == CodexBase.SOURCE_WEIBAO) {
                List<WeibaoExpressDetail> weibaoExpressDetails= iWeibaoExpressDetailService.list(
                        new LambdaQueryWrapper<WeibaoExpressDetail>()
                                .eq(WeibaoExpressDetail::getDeliveryExpressNbr, vo.getExpressCode()));
                List<LogisticsTrajectoryVO> list = weibaoExpressDetails.stream()
                        .map(detail -> {
                            LogisticsTrajectoryVO voNew = new LogisticsTrajectoryVO();
                            voNew.setOperationRemark(detail.getOperationRemark());
                            voNew.setOperationTime(detail.getOperationTime());
                            return voNew;
                        })
                        .collect(Collectors.toList());
                vo.setLogisticsTrajectory(list);
            } else if(vo.getMedicalSource() == CodexBase.SOURCE_YF){
                List<YfExpressDetailRealTime> yfExpressDetailRealTime= iYfExpressDetailRealTimeService.list(
                        new LambdaQueryWrapper<YfExpressDetailRealTime>()
                                .eq(YfExpressDetailRealTime::getThirdPartyId, vo.getThirdPartyId()));
                List<LogisticsTrajectoryVO> list = yfExpressDetailRealTime.stream()
                        .map(detail -> {
                            LogisticsTrajectoryVO voNew = new LogisticsTrajectoryVO();
                            //状态：0-未发货；1-已发货；2-已退回；3-已送达
                            if(detail.getStatus()==0){
                                voNew.setOperationRemark("未发货");
                            } else if(detail.getStatus()==1){
                                voNew.setOperationRemark("已发货");
                            } else if(detail.getStatus()==2){
                                voNew.setOperationRemark("已退回");
                            } else if(detail.getStatus()==3){
                                voNew.setOperationRemark("已送达");
                            }
                            voNew.setOperationTime(detail.getOperationTime());
                            return voNew;
                        })
                        .collect(Collectors.toList());
                vo.setLogisticsTrajectory(list);
				vo.setDeliveryType("同城配送");
            } else {
                List<HuameiExpressDetail> huameiExpressDetails = huameiExpressDetailService.list(
                        new LambdaQueryWrapper<HuameiExpressDetail>()
                                .eq(HuameiExpressDetail::getWaybillCode, vo.getExpressCode()));
                List<LogisticsTrajectoryVO> list = huameiExpressDetails.stream()
                        .map(detail -> {
                            LogisticsTrajectoryVO voNew = new LogisticsTrajectoryVO();
                            voNew.setOperationRemark(detail.getOperationRemark());
                            voNew.setOperationTime(detail.getOperationTime());
                            return voNew;
                        })
						// 时间倒序
						.sorted(Comparator.comparing(LogisticsTrajectoryVO::getOperationTime, Comparator.reverseOrder()))
						.collect(Collectors.toList());
                vo.setLogisticsTrajectory(list);
            }

            Pharmacy pharmacy = pharmacyService.getBySource(vo.getMedicalSource());
            if(pharmacy != null){
                vo.setSupportOnlineRefund(pharmacy.getSupportOnlineRefund());
                vo.setSupportCancelBeforeDelivery(pharmacy.getSupportCancelBeforeDelivery());
            }
        }
		return page.setRecords(pageList);
	}

	@Override
	public IPage<PrescriptionListVO> queryQianBaiSuiPageList(PrescriptionQuery query, Page<PrescriptionListVO> page) {
		return page.setRecords(this.getBaseMapper().queryQianBaiSuiPageList(page, query));
	}


	@Override
	public List<PrescriptionListVO> queryList(PrescriptionQuery query) {
		return this.getBaseMapper().queryPageList(null, query);
	}

	@Override
	public void reduceCodexStock(Long prescriptionId) {
		List<WesternPrescriptionItem> items = westernPrescriptionItemService.listByPrescriptionId(prescriptionId);
		for (WesternPrescriptionItem item : items) {
			codexBaseService.reduceStock(item.getCodexId(), item.getTotalDose());
		}

	}

	@Override
	public boolean stockEnough(HuameiOrder order) {
		Prescription prescription = this.getById(order.getPrescriptionId());
		// 九州通与微保不做库存校验
		if (prescription.getMedicalSource() == CodexBase.SOURCE_JIUZT
			|| prescription.getMedicalSource() == CodexBase.SOURCE_WEIBAO) {
			return true;
		}
		List<WesternPrescriptionItem> items = westernPrescriptionItemService.listByPrescriptionId(order.getPrescriptionId());
		for (WesternPrescriptionItem item : items) {
			if (!codexBaseService.stockEnough(item.getCodexId(), item.getTotalDose())) {
				return false;
			}
		}
		return true;
	}

	@Override
	public IPage<PrescriptionListAllVO> listAll(PrescriptionQuery query, Page<PrescriptionListAllVO> page) {
		List<PrescriptionListAllVO> list = this.getBaseMapper().listAll(page, query);
		for (PrescriptionListAllVO temp : list) {
			temp.setOpeningDoctor(DoctorHelper.getDoctorNameById(temp.getDoctorId()));
			temp.setDepartmentName(DoctorHelper.getOrganizationNameByDoctorId(temp.getDoctorId()));
			temp.setExamineDoctor(DoctorHelper.getDoctorNameById(temp.getExamineDoctorId()));
			temp.setReviewDoctor(DoctorHelper.getDoctorNameById(temp.getReviewDoctorId()));
		}
		return page.setRecords(list);
	}

	@Override
	public boolean reimbursementEnough(ShopOrder order) {
        //无门诊险逻辑
        if (order.getPharmacy() == CodexBase.SOURCE_YAOFANGWANG){
            return true;
        }
		if (pharmacyChannelConfigService.getByChannelBoolean(order.getSource())) {
			boolean reimbursementEnough = businessSystemClient.reimbursementEnough(order.getDiscountId());
			if (!reimbursementEnough) {
				InsuranceCalcRequestDTO dto = new InsuranceCalcRequestDTO(
						order.getThirdPartyId(),
						order.getGoodsAmount(),
						order.getExpressAmount());
				InsuranceCalcResponseDTO calcResponse = businessSystemClient.calcInsurancePrice(dto);
				order.setDiscountPrice(calcResponse);
			}
			return reimbursementEnough;
		}
		return true;
	}

	@Override
	public boolean reimbursementEnough(HuameiOrder order) {
		Prescription prescription = this.getById(order.getPrescriptionId());
        //无门诊险逻辑
        if (prescription.getMedicalSource() == CodexBase.SOURCE_YAOFANGWANG){
            return true;
        }
		QuoteInterrogation quoteInterrogation = quoteInterrogationMapper.selectById(prescription.getInterrogationId());
		if (pharmacyChannelConfigService.getByChannelBoolean(quoteInterrogation.getSource())) {
			boolean reimbursementEnough = businessSystemClient.reimbursementEnough(order.getDiscountId());
			if (!reimbursementEnough) {
				Familyfiles familyfiles = familyfilesService.getById(quoteInterrogation.getFamilyfilesId());
				MedicalRecord medicalRecord = medicalRecordService.getByInterrogationId(quoteInterrogation.getId());
				InsuranceCalcRequestDTO dto = new InsuranceCalcRequestDTO(
						quoteInterrogation.getThirdPartyId(),
						familyfiles.getName(),
						quoteInterrogation.getInterrogationType(),
						order.getMedicalAmount(),
						order.getExpressAmount(),
						medicalRecord.getDisease());
				InsuranceCalcResponseDTO calcResponse = businessSystemClient.calcInsurancePrice(dto);
				order.setDiscountPrice(calcResponse);
			}
			return reimbursementEnough;
		}
		return true;
	}

	@Override
	public JumpCustomerServiceDTO getJumpCustomerService(String prescriptionID) {
		return this.getBaseMapper().getJumpCustomerService(prescriptionID);
	}

}
