package com.zeroy.huamei.hospital.common.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zeroy.huamei.common.ChuanglanUtil;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.common.RedisKey;
import com.zeroy.huamei.common.wx.SubscribeType;
import com.zeroy.huamei.common.wx.WechatUtils;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.resp.SynchronousConsultationResult;
import com.zeroy.huamei.hospital.codex.service.ICodexJingDongWzService;
import com.zeroy.huamei.hospital.doctor.dto.InsuranceDiseaseDTO;
import com.zeroy.huamei.hospital.doctor.dto.InsuranceIcdDTO;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import com.zeroy.huamei.hospital.familyfiles.service.IFamilyfilesService;
import com.zeroy.huamei.hospital.inter.service.HealthCommissionBusinessService;
import com.zeroy.huamei.hospital.messages.entity.Messages;
import com.zeroy.huamei.hospital.messages.service.IMessagesService;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyChannelConfig;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyChannelConfigService;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.prescription.service.IPrescriptionService;
import com.zeroy.huamei.hospital.rpc.business.service.IBusinessSystemClient;
import com.zeroy.huamei.hospital.medicalRecord.entity.MedicalRecord;
import com.zeroy.huamei.hospital.medicalRecord.service.IMedicalRecordService;
import com.zeroy.huamei.hospital.patient.service.WeChatPayService;
import com.zeroy.huamei.hospital.person.entity.Person;
import com.zeroy.huamei.hospital.person.service.IPersonService;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
import com.zeroy.huamei.hospital.thirdParty.Channel;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.ZeroyDoctor;
import com.zeroy.huamei.hospital.zeroyDoctor.service.IDoctorService;
import com.zeroy.huamei.hospital.zeroyOrganization.entity.ZeroyOrganization;
import com.zeroy.huamei.hospital.zeroyOrganization.service.IZeroyOrganizationService;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.util.RedisUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 后台问诊处理方法
 * @author zeroy
 *
 */
@Service
@DS("hmService")
@RequiredArgsConstructor
@Slf4j
public class QuoteInterrogationService {

	private final IQuoteInterrogationService quoteInterrogationService;
	private final IZeroyUserinfoService zeroyUserinfoService;
	private final IDoctorService doctorService;
	private final IFamilyfilesService familyfilesService;
	private final HealthCommissionBusinessService healthCommissionBusinessService;
	private final IPersonService personService;
	private final RedisUtil redisUtil;
	private final IMedicalRecordService medicalRecordService;
	private final IBusinessSystemClient businessSystemClient;
	private final IZeroyOrganizationService zeroyOrganizationService;
	private final WeChatPayService payService;
	private final ICodexJingDongWzService iCodexJingDongWzService;
	private final IPrescriptionService prescriptionService;
	private final IMessagesService messagesService;
    private final IPharmacyChannelConfigService pharmacyChannelConfigService;

	@Transactional
	public Result<?> accept(Long interrogationId, String doctorPhone) {
		log.info("接诊日志 accept:" + interrogationId);
		String redisKey = "acceptWz" + interrogationId;
		if (!redisUtil.getLock(redisKey, 20)) {
			return Result.error("非待接诊状态，请刷新后重试！");
		}
		QuoteInterrogation quoteinterrogation = quoteInterrogationService.getById(interrogationId);
		if(quoteinterrogation.getInterrogationState() != ConstantUtil.QUOTE_INTERROGATION_STATE_WAITING) {
			return Result.error("非待接诊状态，请刷新后重试");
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
		quoteInterrogationService.updateById(quoteinterrogation);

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

		// 发送订阅消息给患者
		WechatUtils.sendSubscribe(SubscribeType.INTERROGATION, patient.getWechatId(), "/pages/im/im?idd=" + quoteinterrogation.getId() + "&id=" + quoteinterrogation.getDoctorId());
		if (Channel.JING_DONG_WZ.equals(quoteinterrogation.getSource())) {
			log.info("京东问诊回调进行中:{}",quoteinterrogation.getId());
			iCodexJingDongWzService.synchronousConsultation(String.valueOf(quoteinterrogation.getId()), SynchronousConsultationResult.RESULT_STATUE_1);
		}
        if(StringUtils.isNotBlank(quoteinterrogation.getSource())) {
            PharmacyChannelConfig pharmacyChannelConfig = pharmacyChannelConfigService.getByChannel(quoteinterrogation.getSource());
            if(pharmacyChannelConfig != null) {
                if(pharmacyChannelConfig.getAutomaticPushAddress()) {
                    Messages messages = new Messages();
                    messages.setMessages("notarizeAddress[unconfirmed]");
                    messages.setStatus(ConstantUtil.MESSAGE_STATUS_SEND);
                    messages.setCreateTime(new Date());
                    messages.setFromId(quoteinterrogation.getDoctorId());
                    messages.setToId(quoteinterrogation.getPersonId());
                    messages.setInterrogationId(quoteinterrogation.getId());
                    messagesService.save(messages);
                }
            }
        }
		return Result.OK("处理成功");
	}

	@Transactional
	public Result<?> refuse(Long id, String phone) {
		QuoteInterrogation quoteinterrogation = quoteInterrogationService.getById(id);
		if(null==quoteinterrogation) {
			return Result.error("参数错误");
		}
		ZeroyUserinfo userinfo = zeroyUserinfoService.getByTelephone(phone);
		ZeroyDoctor doctor = doctorService.getByUserId(userinfo.getId());
		if (!doctor.getId().equals(quoteinterrogation.getDoctorId())) {
			return Result.error("您不是接诊医生，无法操作");
		}

		if (quoteinterrogation.getInterrogationPrice().compareTo(BigDecimal.ZERO) > 0) {
			Person person = personService.getById(quoteinterrogation.getPersonId());
			payService.refund(quoteinterrogation, person);
		}
		quoteinterrogation.setReceiveTime(new Date());
		quoteinterrogation.setIsReply(true);
		quoteinterrogation.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_DOCTOR_CANCEL);//更新为不接诊
		quoteinterrogation.setMType(ConstantUtil.QUOTE_INTERROGATION_M_STATUS_REFUND);
		quoteInterrogationService.updateById(quoteinterrogation);
		return Result.OK("处理成功");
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

	//@Transactional
	//public Result<?> overInterrogation(HttpServletRequest req) {
	//	try {
	//		String[] interIds = req.getParameterValues("interrogationid");
	//		if(null==interIds || interIds.length<=0) {
	//			return Result.error("参数错误");
	//		}
	//		String[] servicetypes = req.getParameterValues("servicetype");
	//		if(null==servicetypes || servicetypes.length<=0) {
	//			return Result.error("参数错误");
	//		}
	//		String interrogationid = interIds[0];
	//		logger.info("acceptInterrogation : "+interrogationid);
	//		ZeroyUserinfo zeroyUserinfo = zeroyUserinfoService.getUserInfoBySystemid();
	//		return over(servicetypes[0], interrogationid, zeroyUserinfo);
	//
	//	} catch (Exception e) {
	//		logger.error(e.getMessage());
	//	}
	//	return Result.error("处理失败");
	//}

	@Transactional(rollbackFor = Exception.class)
	public Result<?> over(Long interrogationId, String doctorPhone,String reasonRejection) throws Exception {
		QuoteInterrogation quoteinterrogation = quoteInterrogationService.getById(interrogationId);
		if(quoteinterrogation.getInterrogationState() != ConstantUtil.QUOTE_INTERROGATION_STATE_ONGOING
				&& quoteinterrogation.getInterrogationState() != ConstantUtil.QUOTE_INTERROGATION_STATE_ELEVEN) {
			return Result.error("非接诊中状态，请刷新后重试");
		}
		ZeroyUserinfo userinfo = zeroyUserinfoService.getByTelephone(doctorPhone);
		ZeroyDoctor doctor = doctorService.getByUserId(userinfo.getId());
		if (userinfo.getIsGp()){
			if(quoteinterrogation.getNeedSummary() != null
					&& quoteinterrogation.getNeedSummary()
					&& StrUtil.isBlank(quoteinterrogation.getSuggest())
					&& quoteinterrogation.getBusinessIsEnabled() == null) {
				return Result.error("请填写问诊小结！");
			}
		}

		if(!doctor.getId().equals(quoteinterrogation.getDoctorId())) {
			return Result.error("您不是接诊医生，无法操作");
		}
		if(Channel.JING_DONG_WZ.equals(quoteinterrogation.getSource())
			||Channel.YUAN_LI_WZ.equals(quoteinterrogation.getSource())
			||Channel.JING_DONG_WZ_XIAN_XIA.equals(quoteinterrogation.getSource())) {
			MedicalRecord medicalRecord = medicalRecordService.getOne(
					new LambdaQueryWrapper<MedicalRecord>()
							.eq(MedicalRecord::getInterrogationId, interrogationId)
			);
			List<Prescription> list = prescriptionService.getPrescriptionByInterrogationId(quoteinterrogation.getId());
			//处方数据
			if (list.size() > 0) {
				Prescription prescription = list.get(0);
				if (prescription.getStatus() == ConstantUtil.PRESCRIPTION_STATUS_WAIT) {
					if(StringUtils.isBlank(reasonRejection)){
						return Result.error(2001, "请填写拒绝原因");
					}
				}
				if (prescription.getStatus() == ConstantUtil.PRESCRIPTION_STATUS_SUBMIT || prescription.getStatus() == ConstantUtil.PRESCRIPTION_STATUS_FIRST_CHECK) {
					return Result.error(2003, "请等待审方完成后结束问诊");
				}
			} else {
				if (medicalRecord == null || StrUtil.isBlank(medicalRecord.getCaPdfFilePath())) {
					if(StringUtils.isBlank(reasonRejection)){
						return Result.error(2001, "请填写拒绝原因");
					}
				}
			}
		}
		quoteinterrogation.setReasonRejection(reasonRejection);
		quoteinterrogation.setReasonTime(new Date());
		quoteinterrogation.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_FINISH);//更新为完成
		quoteInterrogationService.updateById(quoteinterrogation);

		try {
			boolean back;
			if (quoteInterrogationService.hasPrescription(quoteinterrogation.getOutpatientNo())) {
				back = healthCommissionBusinessService.uploadReferralIndicators(quoteinterrogation);
			} else {
				back = healthCommissionBusinessService.uploadConsultIndicators(quoteinterrogation);
			}
			if(!back) {
				log.info("卫健委接口调用异常");
			}
		}catch (Exception e){
			log.error("卫健委接口调用异常" + e.getMessage());
		} finally {
			log.error("卫健委接口调用异常");
		}

		quoteInterrogationService.callBackChannel(quoteinterrogation);
		if (Channel.JING_DONG_WZ.equals(quoteinterrogation.getSource())) {
			log.info("京东问诊回调结束:{}",quoteinterrogation.getId());
			iCodexJingDongWzService.synchronousConsultation(String.valueOf(quoteinterrogation.getId()),SynchronousConsultationResult.RESULT_STATUE_2);
		}
		if (Channel.YUAN_LI_WZ.equals(quoteinterrogation.getSource())) {
			if (StringUtils.isNotBlank(reasonRejection)){
				log.info("prescription.getStatus():{}",reasonRejection);
				log.info("ConstantUtil.PRESCRIPTION_STATUS_REFUSE:{}",ConstantUtil.PRESCRIPTION_STATUS_REFUSE);
				log.info("原力问诊回调结束:{}",quoteinterrogation.getId());
				iCodexJingDongWzService.theForcesynchronousConsultationOver(quoteinterrogation.getId().toString(),reasonRejection);
			}
		}
		if (Channel.QI_CHENG_XING.equals(quoteinterrogation.getSource())) {
			if (StringUtils.isNotBlank(reasonRejection)){
				log.info("prescription.getStatus():{}",reasonRejection);
				log.info("ConstantUtil.PRESCRIPTION_STATUS_REFUSE:{}",ConstantUtil.PRESCRIPTION_STATUS_REFUSE);
				log.info("启程星问诊回调结束:{}",quoteinterrogation.getId());
				iCodexJingDongWzService.qcxTheForcesynchronousConsultationOver(quoteinterrogation.getId().toString(),reasonRejection);
			}
		}
		if (Channel.YI_HU_ZHI_JIA.equals(quoteinterrogation.getSource())) {
			if (StringUtils.isNotBlank(reasonRejection)){
				log.info("prescription.getStatus():{}",reasonRejection);
				log.info("ConstantUtil.PRESCRIPTION_STATUS_REFUSE:{}",ConstantUtil.PRESCRIPTION_STATUS_REFUSE);
				log.info("启程星问诊回调结束:{}",quoteinterrogation.getId());
				iCodexJingDongWzService.yhzjTheForcesynchronousConsultationOver(quoteinterrogation.getId().toString(),reasonRejection);
			}
		}
		log.info("问诊结束:{}",quoteinterrogation.getId());
		if(StringUtils.isNotBlank(reasonRejection)) {
			Messages messages1 = new Messages();
			messages1.setMessages("waitOverReason[本次问诊无效，请您重新发起，拒绝原因：" + reasonRejection + "]");
			messages1.setStatus(ConstantUtil.MESSAGE_STATUS_SEND);
			messages1.setCreateTime(new Date());
			messages1.setFromId(quoteinterrogation.getDoctorId());
			messages1.setToId(quoteinterrogation.getPersonId());
			messages1.setInterrogationId(quoteinterrogation.getId());
			messagesService.save(messages1);
		}
		Messages messages = new Messages();
		messages.setMessages("waitOver[本次问诊已结束]");
		messages.setStatus(ConstantUtil.MESSAGE_STATUS_SEND);
		messages.setCreateTime(new Date());
		messages.setFromId(quoteinterrogation.getDoctorId());
		messages.setToId(quoteinterrogation.getPersonId());
		messages.setInterrogationId(quoteinterrogation.getId());
		messagesService.save(messages);

		Messages messagesDoctor = new Messages();
		messagesDoctor.setMessages("waitOver[本次问诊已结束]");
		messagesDoctor.setStatus(ConstantUtil.MESSAGE_STATUS_SEND);
		messagesDoctor.setCreateTime(new Date());
		messagesDoctor.setFromId(quoteinterrogation.getPersonId());
		messagesDoctor.setToId(quoteinterrogation.getDoctorId());
		messagesDoctor.setInterrogationId(quoteinterrogation.getId());
		messagesService.save(messagesDoctor);
		String counterKey = "doctor_order_counter:" + quoteinterrogation.getDoctorId();
		log.info("结束问诊：{}",counterKey);
		Integer count = (Integer) redisUtil.get(counterKey);
		log.info("结束问诊数量：{}",count);
		if (count != null && count > 0) {
			log.info("结束问诊递减：{}",count);
			redisUtil.decrement(counterKey);
		}
		return Result.OK("处理成功");
	}

	@Transactional(rollbackFor = Exception.class)
	public Result<?> overJDInterrogation(Long interrogationId) {
		QuoteInterrogation quoteinterrogation = quoteInterrogationService.getById(interrogationId);
		if(quoteinterrogation.getInterrogationState() != ConstantUtil.QUOTE_INTERROGATION_STATE_ONGOING
			&& quoteinterrogation.getInterrogationState() != ConstantUtil.QUOTE_INTERROGATION_STATE_ELEVEN) {
			return Result.error("非接诊中状态，请刷新后重试");
		}
		if(Channel.JING_DONG_WZ.equals(quoteinterrogation.getSource())
			|| Channel.JING_DONG_WZ_XIAN_XIA.equals(quoteinterrogation.getSource())) {
			MedicalRecord medicalRecord = medicalRecordService.getOne(
					new LambdaQueryWrapper<MedicalRecord>()
							.eq(MedicalRecord::getInterrogationId, interrogationId)
			);
			List<Prescription> list = prescriptionService.getPrescriptionByInterrogationId(quoteinterrogation.getId());
			//处方数据
			if (list.size() > 0) {
				Prescription prescription = list.get(0);
				if (prescription.getStatus() == ConstantUtil.PRESCRIPTION_STATUS_WAIT) {
					return Result.error(2001, "请填写拒绝原因");
				}
				if (prescription.getStatus() == ConstantUtil.PRESCRIPTION_STATUS_SUBMIT || prescription.getStatus() == ConstantUtil.PRESCRIPTION_STATUS_FIRST_CHECK
						|| prescription.getStatus() == ConstantUtil.PRESCRIPTION_STATUS_FINISH) {
					return Result.error(2003, "请等待审方完成自动结束问诊");
				}
			} else {
				if (medicalRecord == null || StrUtil.isBlank(medicalRecord.getCaPdfFilePath())) {
					return Result.error(2001, "请填写拒绝原因");
				} else {
					return Result.error(2002, "直接结束");
				}
			}
		}
		if(Channel.YUAN_LI_WZ.equals(quoteinterrogation.getSource()) || Channel.QI_CHENG_XING.equals(quoteinterrogation.getSource())) {
			MedicalRecord medicalRecord = medicalRecordService.getOne(
					new LambdaQueryWrapper<MedicalRecord>()
							.eq(MedicalRecord::getInterrogationId, interrogationId)
			);
			List<Prescription> list = prescriptionService.getPrescriptionByInterrogationId(quoteinterrogation.getId());
			//处方数据
			if (list.size() > 0) {
				Prescription prescription = list.get(0);
				if (prescription.getStatus() == ConstantUtil.PRESCRIPTION_STATUS_WAIT) {
					return Result.error(2001, "请填写拒绝原因");
				}
				if (prescription.getStatus() == ConstantUtil.PRESCRIPTION_STATUS_SUBMIT || prescription.getStatus() == ConstantUtil.PRESCRIPTION_STATUS_FIRST_CHECK) {
					return Result.error(2003, "请等待审方完成自动结束问诊");
				}
			} else {
				if (medicalRecord == null || StrUtil.isBlank(medicalRecord.getCaPdfFilePath())) {
					return Result.error(2001, "请填写拒绝原因");
				} else {
					return Result.error(2002, "直接结束");
				}
			}
		}
		return Result.error(2002, "直接结束");
	}

	@Transactional(rollbackFor = Exception.class)
	public Result<?> squareRootJDInterrogation(Long interrogationId) {
		QuoteInterrogation quoteinterrogation = quoteInterrogationService.getById(interrogationId);
		if((quoteinterrogation != null && Channel.JING_DONG_WZ.equals(quoteinterrogation.getSource())) ||
				quoteinterrogation != null && Channel.JING_DONG_WZ_XIAN_XIA.equals(quoteinterrogation.getSource())) {
			MedicalRecord medicalRecord = medicalRecordService.getOne(
					new LambdaQueryWrapper<MedicalRecord>()
							.eq(MedicalRecord::getInterrogationId, interrogationId)
			);
			List<Prescription> list = prescriptionService.getPrescriptionByInterrogationId(quoteinterrogation.getId());
			//处方数据
			if (list.size() > 0) {
				Prescription prescription = list.get(0);
				if (prescription.getStatus() == ConstantUtil.PRESCRIPTION_STATUS_SUBMIT || prescription.getStatus() == ConstantUtil.PRESCRIPTION_STATUS_FIRST_CHECK
						|| prescription.getStatus() == ConstantUtil.PRESCRIPTION_STATUS_REFUSE
						|| prescription.getStatus() == ConstantUtil.PRESCRIPTION_STATUS_FINISH
						|| prescription.getStatus() == ConstantUtil.PRESCRIPTION_STATUS_EXPIRED) {
					return Result.error(2001, "处方已开具完成，如需继续开方请让患者重新发起问诊");
				}
			} else {
				if (medicalRecord != null && StringUtils.isNotBlank(medicalRecord.getCaPdfFilePath())) {
					return Result.error(2001, "病历已开具完成，如需继续开具请让患者重新发起问诊");
				} else {
					return Result.error(2002, "直接结束");
				}
			}
		}
		return Result.error(2002, "直接结束");
	}

	public Result<?> getCaseList(HttpServletRequest req) {

		String[] idCardNos = req.getParameterValues("idCardNo");
		if(null==idCardNos || idCardNos.length<=0) {
			return Result.error("参数错误");
		}
		String[] personIds = req.getParameterValues("personId");
		if(null==personIds || personIds.length<=0) {
			return Result.error("参数错误");
		}

		Map<String, Object> columnMap = new HashMap<String, Object>();
		columnMap.put("PERSON_ID", personIds[0]);
		List<Familyfiles> familays = familyfilesService.listByMap(columnMap );
		if(null!=familays && familays.size()>0) {//更新患者关系表
			//oService.savePatientMedicalRecords(familays.get(0).getFamilyfilesId());
		}
		return null;
	}

    //public boolean checkQuoteInterrogationAddress(Long quoteInterrogationId) {
	//	QuoteInterrogation quoteInterrogation = quoteInterrogationService.getById(quoteInterrogationId);
	//	return quoteInterrogation != null && quoteInterrogation.getAddressId() == null;
    //}

	public List<InsuranceDiseaseDTO> getOutpatientInsuranceIcd(Long quoteInterrogationId, String keyword) {
		final String redisKey = "DISEASE:" + quoteInterrogationId;
		List<InsuranceIcdDTO> list;
		if (redisUtil.hasKey(redisKey)) {
			Object tmp = redisUtil.get(redisKey);
			list = (ArrayList<InsuranceIcdDTO>) tmp;
		} else {
			QuoteInterrogation quoteInterrogation = quoteInterrogationService.getById(quoteInterrogationId);
			list = businessSystemClient.getOutpatientInsuranceIcd(quoteInterrogation.getThirdPartyId());
			// 一小时过期
			redisUtil.set(redisKey, list, 3600);
		}

		Set<String> diseases = list.stream().map(InsuranceIcdDTO::getDisease).collect(Collectors.toSet());
		List<InsuranceDiseaseDTO> result = new ArrayList<>();
		for (String s : diseases) {
			if (s.contains(keyword)) {
				InsuranceDiseaseDTO d = new InsuranceDiseaseDTO(s);
				result.add(d);
			}
		}

		return result;
	}
}
