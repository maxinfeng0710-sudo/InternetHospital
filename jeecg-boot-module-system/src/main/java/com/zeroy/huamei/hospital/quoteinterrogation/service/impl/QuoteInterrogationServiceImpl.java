package com.zeroy.huamei.hospital.quoteinterrogation.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.common.ChuanglanUtil;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.common.RedisKey;
import com.zeroy.huamei.common.wx.SubscribeType;
import com.zeroy.huamei.common.wx.WechatUtils;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.util.PdfToImageUploader;
import com.zeroy.huamei.hospital.codex.entity.*;
import com.zeroy.huamei.hospital.codex.mapper.CodexWeibaoMapper;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseService;
import com.zeroy.huamei.hospital.doctor.util.PDFUtil;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import com.zeroy.huamei.hospital.familyfiles.service.IFamilyfilesService;
import com.zeroy.huamei.hospital.im.entity.Summary;
import com.zeroy.huamei.hospital.medicalRecord.entity.MedicalRecord;
import com.zeroy.huamei.hospital.medicalRecord.service.IMedicalRecordService;
import com.zeroy.huamei.hospital.messages.entity.Messages;
import com.zeroy.huamei.hospital.messages.service.IMessagesService;
import com.zeroy.huamei.hospital.patient.vo.InquiryVO;
import com.zeroy.huamei.hospital.patient.vo.QuestionVO;
import com.zeroy.huamei.hospital.person.entity.Person;
import com.zeroy.huamei.hospital.person.service.IPersonService;
import com.zeroy.huamei.hospital.prescription.entity.ChinesePrescriptionItem;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.prescription.entity.WesternPrescriptionItem;
import com.zeroy.huamei.hospital.prescription.service.IChinesePrescriptionItemService;
import com.zeroy.huamei.hospital.prescription.service.IPrescriptionService;
import com.zeroy.huamei.hospital.prescription.service.IWesternPrescriptionItemService;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.mapper.AnswerInfoMapper;
import com.zeroy.huamei.hospital.quoteinterrogation.mapper.QuoteInterrogationMapper;
import com.zeroy.huamei.hospital.quoteinterrogation.mapper.QuoteInterrogationPictureMapper;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
import com.zeroy.huamei.hospital.quoteinterrogation.vo.QuickQuestionCardVO;
import com.zeroy.huamei.hospital.quoteinterrogation.vo.QuoteInterrogationListVO;
import com.zeroy.huamei.hospital.quoteinterrogation.vo.QuoteInterrogationPatientCardVO;
import com.zeroy.huamei.hospital.report.dto.PrescriptionReimbursementDTO;
import com.zeroy.huamei.hospital.rpc.business.dto.yaoAnKang.YaoAnKangQuoteInterrogationDTO;
import com.zeroy.huamei.hospital.rpc.business.service.IBusinessSystemClient;
import com.zeroy.huamei.hospital.rpc.nuanWa.NuanWaClient;
import com.zeroy.huamei.hospital.rpc.nuanWa.dto.BizContentDTO;
import com.zeroy.huamei.hospital.rpc.nuanWa.dto.DrugDTO;
import com.zeroy.huamei.hospital.rpc.nuanWa.dto.DrugOrderDTO;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.CAClient;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.dto.MKeyParamDTO;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.dto.ResponseDTO;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.dto.SealSignParamDTO;
import com.zeroy.huamei.hospital.rpc.zhongJianKeGong.ZhongJianClient;
import com.zeroy.huamei.hospital.rpc.zhongJianKeGong.dto.ConsumeNotifyDTO;
import com.zeroy.huamei.hospital.thirdParty.Channel;
import com.zeroy.huamei.hospital.thirdParty.nuanwa.entity.NuanWaReimbursement;
import com.zeroy.huamei.hospital.thirdParty.nuanwa.service.INuanWaReimbursementService;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.ZeroyDoctor;
import com.zeroy.huamei.hospital.zeroyDoctor.service.IDoctorService;
import com.zeroy.huamei.hospital.zeroyOrganization.entity.ZeroyOrganization;
import com.zeroy.huamei.hospital.zeroyOrganization.service.IZeroyOrganizationService;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import com.zeroy.huamei.shop.dto.ShopReimbursementDTO;
import com.zeroy.huamei.shop.entity.ShopOrder;
import com.zeroy.huamei.shop.service.IShopOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.internal.util.stereotypes.Lazy;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.util.RedisUtil;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Description: 健康咨询
 * @Author: jeecg-boot
 * @Date:   2021-07-14
 * @Version: V1.0
 */
@Service
@DS("hmService")
@Slf4j
@RequiredArgsConstructor
public class QuoteInterrogationServiceImpl extends ServiceImpl<QuoteInterrogationMapper, QuoteInterrogation> implements IQuoteInterrogationService {

	private final QuoteInterrogationMapper quoteinterrogationMapper;
	private final AnswerInfoMapper answerinfoMapper;
	private final QuoteInterrogationPictureMapper quoteinterrogationpictureMapper;
	private final IZeroyUserinfoService zeroyUserinfoService;
	private final IMedicalRecordService patientMedicalRecordsService;
	private final IBusinessSystemClient businessSystemClient;
	private final IFamilyfilesService familyFilesService;
	private final IPrescriptionService prescriptionService;
	private final NuanWaClient nuanWaClient;
	private final INuanWaReimbursementService nuanWaReimbursementService;
	private final IWesternPrescriptionItemService westernPrescriptionItemService;
	private final IChinesePrescriptionItemService chinesePrescriptionItemService;
	private final ICodexBaseService codexBaseService;
	private final CodexWeibaoMapper codexWeibaoMapper;
	private final IPersonService personService;
	private final ZhongJianClient zhongJianClient;
	private final RedisUtil redisUtil;
	private final IDoctorService doctorService;
	private final IZeroyOrganizationService zeroyOrganizationService;
	private final IMedicalRecordService medicalRecordService;
    @Autowired
    @Lazy
    private IShopOrderService shopOrderService;

    private final CAClient caClient;

    private final IMessagesService messagesService;
    @Autowired
    private PdfToImageUploader pdfToImageUploader;

	@Override
	@Transactional
	public void delMain(String id) {
		answerinfoMapper.deleteByMainId(id);
		quoteinterrogationpictureMapper.deleteByMainId(id);
		quoteinterrogationMapper.deleteById(id);
	}

	@Override
	@Transactional
	public void delBatchMain(Collection<? extends Serializable> idList) {
		for(Serializable id:idList) {
			answerinfoMapper.deleteByMainId(id.toString());
			quoteinterrogationpictureMapper.deleteByMainId(id.toString());
			quoteinterrogationMapper.deleteById(id);
		}
	}

	@Override
	public IPage<QuoteInterrogation> newPage(Page<QuoteInterrogation> page,
                                             QueryWrapper<QuoteInterrogation> queryWrapper) {
		return page.setRecords(quoteinterrogationMapper.findListByNewPage(page, queryWrapper));
	}


	@Override
	public IPage<QuoteInterrogationListVO> queryQuoteInterrogationList(Page<QuoteInterrogationListVO> page, QueryWrapper<QuoteInterrogationListVO> queryWrapper) {
		return page.setRecords(quoteinterrogationMapper.queryQuoteInterrogationList(page, queryWrapper));
	}

	@Override
	public void saveSummary(Summary summary) {
		QuoteInterrogation quoteinterrogation = this.getById(summary.getQuoteInterrogationId());
		quoteinterrogation.setSuggest(summary.getSuggest());
		quoteinterrogation.setBusinessIsEnabled(summary.getIsEnabled());
		quoteinterrogation.setInvalidReason(summary.getInvalidReason());
		// 如果没有主诉，患者直接选择就诊人进入问诊，则以医生填写的主诉更新源数据
		if (StrUtil.isEmpty(quoteinterrogation.getInterrogationQuestion())) {
			quoteinterrogation.setInterrogationQuestion(summary.getMainStatement());
		}
		this.updateById(quoteinterrogation);
		patientMedicalRecordsService.update(
				new LambdaUpdateWrapper<MedicalRecord>()
						.eq(MedicalRecord::getOutpatientNo, quoteinterrogation.getOutpatientNo())
						.set(MedicalRecord::getMainStatement, summary.getMainStatement())
		);

		if (Channel.YAO_AN_KANG.equals(quoteinterrogation.getSource()) && summary.getIsEnabled()) {
			List<Prescription> prescriptions = prescriptionService.getPrescriptionByInterrogationId(quoteinterrogation.getId());
			prescriptions = prescriptions.stream().filter(p -> ConstantUtil.PRESCRIPTION_STATUS_FINISH == p.getStatus()).collect(Collectors.toList());
			YaoAnKangQuoteInterrogationDTO dto = new YaoAnKangQuoteInterrogationDTO(quoteinterrogation, summary);
			buildYaoAnKangQuoteInterrogation(prescriptions, dto);
			businessSystemClient.yaoAnKangQuoteInterrogation(dto);
		}
		//Familyfiles familyFile = familyFilesService.getById(quoteinterrogation.getFamilyfilesId());
		//ZeroyUserinfo doctor = zeroyUserinfoService.getUserInfoByDoctorId(quoteinterrogation.getDoctorId());
		//if (quoteinterrogation.getInterrogationType() == ConstantUtil.QUOTE_INTERROGATION_TYPE_VIDEO) {
		//	VideoSummaryDTO dto = new VideoSummaryDTO();
		//	dto.setSuggest(summary.getSuggest());
		//	dto.setIsEnabled(summary.getIsEnabled());
		//	dto.setUserId(quoteinterrogation.getBusinessUserId());
		//	dto.setCardNumber(quoteinterrogation.getBusinessCardNumber());
		//	dto.setDoctorTelephone(doctor.getTelephone());
		//	dto.setVideoId(quoteinterrogation.getVideoId());
		//	dto.setInvalidReason(summary.getInvalidReason());
		//	dto.setPatientId(familyFile.getBusinessPatientId());
		//	businessSystemClient.saveVideoSummary(dto, quoteinterrogation.getId());
		//}else if (quoteinterrogation.getInterrogationType() == ConstantUtil.QUOTE_INTERROGATION_TYPE_PICTURE
		//|| (quoteinterrogation.getNeedSummary()!=null && quoteinterrogation.getNeedSummary())) {
		//	PictureSummaryDTO dto = new PictureSummaryDTO(quoteinterrogation, summary);
		//	Person person = personService.getById(quoteinterrogation.getPersonId());
		//	dto.setPhone(person.getTelephone());
		//	businessSystemClient.savePictureSummary(dto, quoteinterrogation.getId());
		//}
	}


    @Override
    public Result<?> getSWKMedicalFileId(String interrogationId) throws Exception {
        MedicalRecord medicalRecord = medicalRecordService.getOne(
                new LambdaQueryWrapper<MedicalRecord>()
                        .eq(MedicalRecord::getInterrogationId,interrogationId)
        );
        if (medicalRecord.getMedicalRecordTime() != null){
            return Result.error("一次问诊仅可开一次病历！");
        }
        Familyfiles familyfiles = familyFilesService.getById(medicalRecord.getFamilyfilesId());
        // 医生签名，加盖公章
        String path = signPDF(medicalRecord, familyfiles);
        medicalRecord.setCaPdfFilePath(path);
        String bingliUrl = medicalRecord.getCaPdfFilePath();
        String urlImages =pdfToImageUploader.shangChuan(bingliUrl);
        medicalRecord.setUrlImages(urlImages);
        medicalRecord.setMedicalRecordTime(new Date());
        medicalRecordService.updateById(medicalRecord);
        QuoteInterrogation interrogation = quoteinterrogationMapper.selectById(interrogationId);
        interrogation.setStatue(ConstantUtil.QUOTEINTERROGATION_STATUE_1);
        quoteinterrogationMapper.updateById(interrogation);
        Messages messages = new Messages();
        log.info("interrogationId:{}",interrogationId);
        List<ShopOrder> orders = shopOrderService.list(new LambdaQueryWrapper<ShopOrder>()
                .eq(ShopOrder::getInterrogationId, interrogationId));
        String s = medicalRecord.getCaPdfFilePath().split("/")[1];
        log.info("s:{}",s);
        messages.setMessages("inform[医生已为您书写病历,,"+ medicalRecord.getCaPdfFilePath()+ ",查看病历]");
        messages.setStatus(ConstantUtil.MESSAGE_STATUS_SEND);
        messages.setCreateTime(new Date());
        messages.setFromId(interrogation.getDoctorId());
        messages.setToId(interrogation.getPersonId());
        messages.setInterrogationId(interrogation.getId());
        messagesService.save(messages);

        ShopOrder order = orders.get(0);
        order.setStatus(ShopOrder.STATUS_UNPAID);
        order.setCreateTime(new Date());
        order.setExpireTime(new Date(System.currentTimeMillis() + 1000 * 60 * 30));
        shopOrderService.updateById(order);
        return Result.OK("数维康药品生成成功");
    }

    private String signPDF(MedicalRecord medicalRecord, Familyfiles familyfiles) throws Exception {
        // 医生签名
        ResponseDTO mKeyResponse = doctorSign(medicalRecord, familyfiles);

        // 加盖公章
        return sealSign(medicalRecord, mKeyResponse);
    }

    private ResponseDTO doctorSign(MedicalRecord medicalRecord, Familyfiles familyfiles) throws Exception {
        String path = PDFUtil.createMedicalFile(medicalRecord, familyfiles);
        ZeroyDoctor doctor = doctorService.getById(medicalRecord.getDoctorId());
        MKeyParamDTO mKeyParam = new MKeyParamDTO();
        mKeyParam.getSeal().setDocument_no(medicalRecord.getId().toString() + System.currentTimeMillis());
        ZeroyUserinfo zeroyUserinfo = zeroyUserinfoService.getById(doctor.getUserId());
        mKeyParam.getSeal().setUuid(zeroyUserinfo.getTelephoneDesEncrypt());
        mKeyParam.getSeal().setPicture(null);
        mKeyParam.getSeal().setPdf(PDFUtil.fileToBase64(path));
        // 医师
        mKeyParam.getSeal().getKeyword().setContent(URLEncoder.encode("医师", "UTF-8"));
        // 发请求，处理返回结果
        ResponseDTO mKeyResponse = caClient.MKeySign(mKeyParam);
        if (mKeyResponse.getCode() != 0) {
            log.error("病历医生签名失败：" + mKeyResponse);
            throw new Exception();
        }
        return mKeyResponse;
    }

    @Nullable
    private String sealSign(MedicalRecord patientMedicalRecord, ResponseDTO mKeyResponse) throws Exception {
        SealSignParamDTO sealSignParam = new SealSignParamDTO("主诉：");
        sealSignParam.getSeal().setDocument_no(patientMedicalRecord.getId().toString() + System.currentTimeMillis());
        sealSignParam.getSeal().setPdf(mKeyResponse.getPdf());
        ResponseDTO sealSignResponse = caClient.sealSign(sealSignParam);
        if (sealSignResponse.getCode() != 0) {
            log.error("病历加盖公章失败：" + sealSignResponse);
            throw new Exception();
        }

        String filaName = patientMedicalRecord.getOutpatientNo() + "_final.pdf";
        return PDFUtil.base64StringToPdfZos(sealSignResponse.getPdf(), filaName);
    }

	private void buildYaoAnKangQuoteInterrogation(List<Prescription> prescriptions, YaoAnKangQuoteInterrogationDTO dto) {
		for (Prescription prescription : prescriptions) {
			if (prescription.getRecipeType() == null || prescription.getRecipeType() == Prescription.RECIPE_TYPE_WESTERN) {
				List<WesternPrescriptionItem> items = westernPrescriptionItemService.listByPrescriptionId(prescription.getId());
				for (WesternPrescriptionItem item : items) {
					CodexBase base = codexBaseService.getById(item.getCodexId());
					if (base.getSource() == CodexBase.SOURCE_JIUZT) {
						CodexJiuzt jiuzt = codexBaseService.getJiuztByBaseId(base.getId());
						dto.addMedications(item, base, jiuzt.getChineseName(), jiuzt.getMedicalType() != null && jiuzt.getMedicalType() == 1);
					} else if (base.getSource() == CodexBase.SOURCE_QIANBS) {
						CodexQianbs qianbs = codexBaseService.getQianbsByBaseId(base.getId());
						dto.addMedications(item, base, qianbs.getChineseName(), qianbs.getIsPrescription());
					} else if (base.getSource() == CodexBase.SOURCE_YAOFANGWANG) {
                        CodexYaoFangWang yaoFangWang = codexBaseService.getCodexYaoFangWangByBaseId(base.getId());
                        dto.addMedications(item, base, yaoFangWang.getChineseName(), yaoFangWang.getIsPrescription());
                    } else if (base.getSource() == CodexBase.SOURCE_FUSX) {
						CodexFusx fusx = codexBaseService.getFusxByBaseId(base.getId());
						dto.addMedications(item, base, fusx.getChineseName(), fusx.getIsPrescription());
					} else if (base.getSource() == CodexBase.SOURCE_RENZ) {
						CodexRenz renz = codexBaseService.getRenzByBaseId(base.getId());
						dto.addMedications(item, base, renz.getChineseName(), renz.getIsPrescription());
					} else if (base.getSource() == CodexBase.SOURCE_MUK) {
						CodexMuk muk = codexBaseService.getMukByBaseId(base.getId());
						dto.addMedications(item, base, muk.getChineseName(), muk.getIsPrescription());
					} else if (base.getSource() == CodexBase.SOURCE_HFQC) {
						CodexHfqc hfqc = codexBaseService.getHfqcByBaseId(base.getId());
						dto.addMedications(item, base, hfqc.getChineseName(), hfqc.getIsPrescription());
					} else if (base.getSource() == CodexBase.SOURCE_WEIBAO) {
						CodexWeibao weibao = codexWeibaoMapper.selectOne(
								new LambdaQueryWrapper<CodexWeibao>()
										.eq(CodexWeibao::getBaseId, base.getId())
						);
						dto.addMedications(item, base, weibao.getChineseName(), weibao.getIsPrescription());
					} else {
						dto.addMedications(item, base);
					}
				}
			} else if (prescription.getRecipeType() == Prescription.RECIPE_TYPE_CHINESE) {
				List<ChinesePrescriptionItem> items = chinesePrescriptionItemService.listByPrescriptionId(prescription.getId());
				for (ChinesePrescriptionItem item : items) {
					CodexBase codexBase = codexBaseService.getById(item.getCodexId());
					dto.addMedications(item, codexBase);
				}
			}
		}
	}

	@Override
	public boolean hasPrescription(String outpatientNumber) {
		return prescriptionService.getByOutpatientNumber(outpatientNumber).size() > 0;
	}

	@Override
	public List<InquiryVO> getMyInquiries(String wechatId) {
		return quoteinterrogationMapper.getMyInquiries(wechatId);
	}

	@Override
	public List<InquiryVO> getJDMyInquiries(String diagId) {
		return quoteinterrogationMapper.getJDMyInquiries(diagId);
	}

	@Override
	public List<QuoteInterrogationPatientCardVO> getInquiryCardByWechatIdAndStatus(String wechatId, int inquiryStatus) {
		return this.getBaseMapper().getInquiryCardByPhoneAndStatus(wechatId, inquiryStatus);
	}

	@Override
	public List<QuestionVO> listQuestion(String wechatId, IPage<QuestionVO> pageHelper) {
		return this.getBaseMapper().listQuestion(wechatId, pageHelper);
	}

	@Override
	public Result<?> getInterrogations(int page, int pageSize, String phone) {
		Page<QuickQuestionCardVO> pageHelper = new Page<>();
		List<QuickQuestionCardVO> list = this.getBaseMapper().getInterrogations(pageHelper, phone);
		pageHelper.setRecords(list);
		return Result.OK(pageHelper);
	}

	@Override
	public void reimbursement(PrescriptionReimbursementDTO dto) throws Exception {
		QuoteInterrogation quoteInterrogation = this.getById(dto.getId());
		if (quoteInterrogation.getSource() != null && Channel.NUAN_WA.equals(quoteInterrogation.getSource())) {
			BizContentDTO param = new BizContentDTO(quoteInterrogation.getThirdPartyId());
			List<NuanWaReimbursement> list = new ArrayList<>();

			List<DrugOrderDTO> drugOrderDTOS = new ArrayList<>();
			for (ShopReimbursementDTO shopReimbursementDTO : dto.getPrescription()) {
				Prescription prescription = prescriptionService.getById(shopReimbursementDTO.getId());

				DrugOrderDTO drugOrderDTO = new DrugOrderDTO(prescription, shopReimbursementDTO.getReimbursementAmount());

				if (prescription.getRecipeType() == null || prescription.getRecipeType() == Prescription.RECIPE_TYPE_WESTERN) {
					List<WesternPrescriptionItem> items = westernPrescriptionItemService.listByPrescriptionId(prescription.getId());
					for (WesternPrescriptionItem item : items) {
						CodexBase codexBase = codexBaseService.getById(item.getCodexId());
						String ChineseName = getCodexChineseName(codexBase);
						drugOrderDTO.getDrugDTOs().add(new DrugDTO(codexBase, item, ChineseName));
					}
				} else if (prescription.getRecipeType() == Prescription.RECIPE_TYPE_CHINESE) {
					List<ChinesePrescriptionItem> items = chinesePrescriptionItemService.listByPrescriptionId(prescription.getId());
					for (ChinesePrescriptionItem item : items) {
						CodexBase codexBase = codexBaseService.getById(item.getCodexId());
						String ChineseName = getCodexChineseName(codexBase);
						drugOrderDTO.getDrugDTOs().add(new DrugDTO(codexBase, item, ChineseName));
					}
				}

				drugOrderDTOS.add(drugOrderDTO);

				NuanWaReimbursement reimbursement = new NuanWaReimbursement();
				reimbursement.setType(NuanWaReimbursement.TYPE_QUOTE);
				reimbursement.setAmount(shopReimbursementDTO.getReimbursementAmount().toString());
				reimbursement.setBizId(prescription.getId());
				reimbursement.setCreateTime(new Date());
				list.add(reimbursement);
			}
			param.setDrugOrderDTOs(JSON.toJSONString(drugOrderDTOS));
			nuanWaClient.reimbursement(param);
			nuanWaReimbursementService.saveBatch(list);

		}
	}

	@Override
	public QuoteInterrogation getByTransactionId(String transactionId) throws Exception {
		QuoteInterrogation interrogation = this.getOne(
				new LambdaQueryWrapper<QuoteInterrogation>()
						.eq(QuoteInterrogation::getOrderNo, transactionId)
		);
		if (interrogation == null) {
			log.error("微信回调异常：没有查到transactionId对应的问诊");
			throw new Exception("异常数据");
		}
		return interrogation;
	}

	@Override
	public List<QuoteInterrogation> listByState(int state) {
		return this.list(
				new LambdaQueryWrapper<QuoteInterrogation>()
						.eq(QuoteInterrogation::getInterrogationState, state)
		);
	}

	@Override
	public void callBackChannel(QuoteInterrogation quoteInterrogation) {
		if (Channel.ZHONG_JIAN.equals(quoteInterrogation.getSource())) {
			ConsumeNotifyDTO dto = new ConsumeNotifyDTO();
			dto.setOrderId(quoteInterrogation.getThirdPartyId());
			dto.setUid(quoteInterrogation.getThirdPartyId());
			dto.setServiceOrderId(quoteInterrogation.getId().toString());
			dto.setConsumeTime(DateUtil.now());
			zhongJianClient.consumeNotify(dto);
		}

		if (Channel.MING_YA.equals(quoteInterrogation.getSource()) || Channel.MING_YA_SHOP.equals(quoteInterrogation.getSource())) {
			if (quoteInterrogation.getBusinessIsEnabled() == null || quoteInterrogation.getBusinessIsEnabled()) {
				// 明亚回调
				Familyfiles familyfiles = familyFilesService.getById(quoteInterrogation.getFamilyfilesId());
				businessSystemClient.mingyaQuoteInterrogation(
						familyfiles.getName(),
						familyfiles.getRelationship(),
						quoteInterrogation.getThirdPartyId(),
						quoteInterrogation.getCreateTime()
				);
			}
		}

		if (Channel.MING_QSC.equals(quoteInterrogation.getSource())) {
			if (quoteInterrogation.getBusinessIsEnabled() == null || quoteInterrogation.getBusinessIsEnabled()) {
				// 轻松筹中医问诊回调
				businessSystemClient.qscQuoteInterrogation(quoteInterrogation.getThirdPartyId());
			}
		}
	}

	private String getCodexChineseName(CodexBase codexBase) {
		String ChineseName = "";
		if (codexBase.getSource() == CodexBase.SOURCE_JIUZT) {
			CodexJiuzt codex = codexBaseService.getJiuztByBaseId(codexBase.getId());
			ChineseName = codex.getChineseName();
		} else if (codexBase.getSource() == CodexBase.SOURCE_QIANBS) {
			CodexQianbs codex = codexBaseService.getQianbsByBaseId(codexBase.getId());
			ChineseName = codex.getChineseName();
		}  else if (codexBase.getSource() == CodexBase.SOURCE_YAOFANGWANG) {
            CodexYaoFangWang codexYaoFangWang = codexBaseService.getCodexYaoFangWangByBaseId(codexBase.getId());
            ChineseName = codexYaoFangWang.getChineseName();
        } else if (codexBase.getSource() == CodexBase.SOURCE_FUSX) {
			CodexFusx codex = codexBaseService.getFusxByBaseId(codexBase.getId());
			ChineseName = codex.getChineseName();
		} else if (codexBase.getSource() == CodexBase.SOURCE_RENZ) {
			CodexRenz codex = codexBaseService.getRenzByBaseId(codexBase.getId());
			ChineseName = codex.getChineseName();
		} else if (codexBase.getSource() == CodexBase.SOURCE_MUK) {
			CodexMuk codex = codexBaseService.getMukByBaseId(codexBase.getId());
			ChineseName = codex.getChineseName();
		} else if (codexBase.getSource() == CodexBase.SOURCE_HFQC) {
			CodexHfqc codex = codexBaseService.getHfqcByBaseId(codexBase.getId());
			ChineseName = codex.getChineseName();
		} else if (codexBase.getSource() == CodexBase.SOURCE_YF) {
			CodexYf codex = codexBaseService.getYfByBaseId(codexBase.getId());
			ChineseName = codex.getChineseName();
		}
		return ChineseName;
	}

	@Override
	public void accept(Long interrogationId, String doctorPhone) {
		log.info("接诊日志 accept:" + interrogationId);
		String redisKey = "acceptWz" + interrogationId;
		if (!redisUtil.getLock(redisKey, 20)) {
			 log.info("非待接诊状态，请刷新后重试！");
		}
		QuoteInterrogation quoteinterrogation = this.getById(interrogationId);
		if(quoteinterrogation.getInterrogationState() != ConstantUtil.QUOTE_INTERROGATION_STATE_WAITING) {
			log.info("非待接诊状态，请刷新后重试");
		}
		ZeroyUserinfo userinfo = zeroyUserinfoService.getByTelephone(doctorPhone);
		ZeroyDoctor doctor = doctorService.getByUserId(userinfo.getId());
		ZeroyOrganization organization = zeroyOrganizationService.getById(userinfo.getOrganizationId());
		quoteinterrogation.setOutpatientNo(getQuoteInterrogationUUID());
		quoteinterrogation.setReceiveTime(new Date());
		quoteinterrogation.setIsReply(true);
		quoteinterrogation.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_ONGOING);
		quoteinterrogation.setDoctorId(doctor.getId());
		quoteinterrogation.setUpdateTime(new Date());
		this.updateById(quoteinterrogation);
		Person patient = personService.getById(quoteinterrogation.getPersonId());
		if (!redisUtil.hasKey(RedisKey.IM_ONLINE_PATIENT_KEY + patient.getId())) {
			// 如果患者不在线，则给患者推送消息
			if (quoteinterrogation.getInterrogationType() == ConstantUtil.QUOTE_INTERROGATION_TYPE_VIDEO) {
				ChuanglanUtil.sendSMSByPhone("您申请的视频问诊，医生已接诊，请及时进入问诊间",patient.getTelephoneDesEncrypt());
			}else if (quoteinterrogation.getInterrogationType() == ConstantUtil.QUOTE_INTERROGATION_TYPE_PICTURE) {
				ChuanglanUtil.sendSMSByPhone("您申请的图文问诊，医生已接诊，请及时进入问诊间",patient.getTelephoneDesEncrypt());
			}else if (quoteinterrogation.getInterrogationType() == ConstantUtil.QUOTE_INTERROGATION_TYPE_TELEPHONE) {
				ChuanglanUtil.sendSMSByPhone("您申请的电话问诊，医生已接诊，请及时进入问诊间",patient.getTelephoneDesEncrypt());
			}
		}
		// 如果患者在线，则添加redis缓存，使患者与医生建立关联
		redisUtil.del(RedisKey.PATIENT_UNTREATED + quoteinterrogation.getPersonId());
		MedicalRecord record = this.medicalRecordService.getByInterrogationId(quoteinterrogation.getId());
		if (record != null) {
			record.setOutpatientNo(quoteinterrogation.getOutpatientNo());
			record.setDoctorId(doctor.getId());
			record.setTreatmentDepartment(organization.getOrganizationName());
			medicalRecordService.updateById(record);
		}
	}

	private String getQuoteInterrogationUUID(){
		long i;
		String redisKey = DateUtil.today()+":total:interrogation";
		if(redisUtil.hasKey(redisKey)){
			i = Long.parseLong(redisUtil.get(redisKey).toString());
		}else{
			i = 1;
		}
		redisUtil.set(redisKey,i + 1,86400);
		String index = i + "";
		while (index.length() < 8) {
			index = "0" + index;
		}
		return DateUtil.format(new Date(),"yyyyMMdd") + index;
	}

}
