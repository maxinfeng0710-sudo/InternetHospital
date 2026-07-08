package com.zeroy.huamei.hospital.medicalRecord.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.hospital.DoctorLabel.entity.DoctorLabel;
import com.zeroy.huamei.hospital.DoctorLabel.service.IDoctorLabelService;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.util.PdfToImageUploader;
import com.zeroy.huamei.hospital.doctor.util.PDFUtil;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import com.zeroy.huamei.hospital.familyfiles.service.IFamilyfilesService;
import com.zeroy.huamei.hospital.inter.service.HealthCommissionCommonService;
import com.zeroy.huamei.hospital.inter.util.RegulatoryPlatformClient;
import com.zeroy.huamei.hospital.medicalRecord.dto.JdDataOverviewDTO;
import com.zeroy.huamei.hospital.medicalRecord.entity.MedicalRecord;
import com.zeroy.huamei.hospital.medicalRecord.mapper.MedicalRecordMapper;
import com.zeroy.huamei.hospital.medicalRecord.query.MedicalRecordQuery;
import com.zeroy.huamei.hospital.medicalRecord.req.MedicalDoctorReq;
import com.zeroy.huamei.hospital.medicalRecord.req.MedicalQueryReq;
import com.zeroy.huamei.hospital.medicalRecord.service.IMedicalRecordService;
import com.zeroy.huamei.hospital.medicalRecord.vo.MedicalRecordDoctorVO;
import com.zeroy.huamei.hospital.medicalRecord.vo.MedicalRecordListAllVO;
import com.zeroy.huamei.hospital.messages.entity.Messages;
import com.zeroy.huamei.hospital.messages.service.IMessagesService;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.mapper.QuoteInterrogationMapper;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.CAClient;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.dto.MKeyParamDTO;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.dto.ResponseDTO;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.dto.SealSignParamDTO;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.ZeroyDoctor;
import com.zeroy.huamei.hospital.zeroyDoctor.service.IDoctorService;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.util.DateUtils;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.text.ParseException;
import java.util.*;

/**
 * @Description: 门诊病例
 * @Author: zeroy-cloud
 * @Date:   2021-07-15
 * @Version: V1.0
 */
@Service
@RequiredArgsConstructor
@DS("hmService")
@Slf4j
public class MedicalRecordServiceImpl extends ServiceImpl<MedicalRecordMapper, MedicalRecord> implements IMedicalRecordService {

    private final HealthCommissionCommonService commonService;
	private final IFamilyfilesService familyFilesService;
	private final IDoctorService doctorService;
	private final CAClient caClient;
	private final IZeroyUserinfoService zeroyUserinfoService;
	private final QuoteInterrogationMapper quoteinterrogationMapper;
	private final IMessagesService messagesService;
	private final IDoctorLabelService doctorLabelService;
	@Autowired
	private PdfToImageUploader pdfToImageUploader;
    @Autowired
    private RegulatoryPlatformClient regulatoryClient;

	@Value("${jingdongylj.pdf-url}")
	private String PDF_URL = "https://app.hmhlwyy.com/downPrescription/";

	@Value("${jingdongylj.upload}")
	private String upload = "/data/nginx";

	@Override
	public IPage<MedicalRecord> newPage(Page<MedicalRecord> page, QueryWrapper<MedicalRecord> queryWrapper) {
		return page.setRecords(this.getBaseMapper().findListByNewPage(page, queryWrapper));
	}

	@Override
	public MedicalRecord getByInterrogationId(Long interrogationId) {
		return this.getBaseMapper().selectOne(
				new LambdaQueryWrapper<MedicalRecord>()
						.eq(MedicalRecord::getInterrogationId,interrogationId)
		);
	}

	@Override
	public MedicalRecord getMedicalFileId(Long interrogationId) throws Exception {
		MedicalRecord medicalRecord = this.getOne(
				new LambdaQueryWrapper<MedicalRecord>()
						.eq(MedicalRecord::getInterrogationId,interrogationId)
		);
		Familyfiles familyfiles = familyFilesService.getById(medicalRecord.getFamilyfilesId());
        boolean needUpdate = false;
        if (StrUtil.isBlank(medicalRecord.getCaPdfFilePath())) {
			// 医生签名，加盖公章
			String path = signPDF(medicalRecord, familyfiles);
            medicalRecord.setCaPdfFilePath(path);
            needUpdate = true;
        }
        if (StrUtil.isBlank(medicalRecord.getCaFlowId())) {
			// 病历PDF上传监管
            String fileHcId = commonService.uploadFile(medicalRecord.getCaPdfFilePath());
            medicalRecord.setCaFlowId(fileHcId);
            needUpdate = true;
        }
        if (StrUtil.isBlank(medicalRecord.getCaFlowNewId())) {
            //新平台
            String fileId = regulatoryClient.uploadFile(medicalRecord.getCaPdfFilePath());
            medicalRecord.setCaFlowNewId(fileId);
            needUpdate = true;
        }
        if(needUpdate){
            this.updateById(medicalRecord);
        }
		return medicalRecord;
	}

	@Override
	public Result<?> getJDFYMedicalFileId(String interrogationId) throws Exception {
		MedicalRecord medicalRecord = this.getOne(
				new LambdaQueryWrapper<MedicalRecord>()
						.eq(MedicalRecord::getInterrogationId,interrogationId)
		);
		Familyfiles familyfiles = familyFilesService.getById(medicalRecord.getFamilyfilesId());
		// 医生签名，加盖公章
		String path = signPDF(medicalRecord, familyfiles);
		medicalRecord.setCaPdfFilePath(path);
		String bingliUrl = medicalRecord.getCaPdfFilePath();
		String urlImages =pdfToImageUploader.shangChuan(bingliUrl);
		medicalRecord.setUrlImages(urlImages);
		medicalRecord.setMedicalRecordTime(new Date());
		this.updateById(medicalRecord);
		QuoteInterrogation interrogation = quoteinterrogationMapper.selectById(interrogationId);
		interrogation.setStatue(ConstantUtil.QUOTEINTERROGATION_STATUE_1);
		quoteinterrogationMapper.updateById(interrogation);
		Messages messages = new Messages();
		messages.setMessages("inform[医生已为您书写病历," + interrogation.getBuyUrl() + interrogation.getId() + "," + medicalRecord.getCaPdfFilePath().split("/")[1] + ",查看病历]");
		messages.setStatus(ConstantUtil.MESSAGE_STATUS_SEND);
		messages.setCreateTime(new Date());
		messages.setFromId(interrogation.getDoctorId());
		messages.setToId(interrogation.getPersonId());
		messages.setInterrogationId(interrogation.getId());
		messagesService.save(messages);
		return Result.OK("京东病历生成成功");
	}


	@Override
	public IPage<MedicalRecordListAllVO> jdListAll(MedicalRecordQuery query, Integer pageNo,Integer pageSize) throws ParseException {
		List<MedicalRecordListAllVO> list = this.getBaseMapper().jdListAll(pageNo, pageSize, query);
		List<ZeroyDoctor> doctors = doctorService.list();


		for (MedicalRecordListAllVO vo : list) {
			String caPdfFilePath = vo.getCaPdfFilePath();
			String reviewTimeStr = vo.getReviewTime();
			String examineTimeStr = vo.getExamineTime();
			String medicalRecordTime = vo.getMedicalRecordTime();
			String updateTime = vo.getUpdateTime();
			Date faqiTime = vo.getFaqiTime();
			Date receiveTime = vo.getReceiveTime();
			Date examineTime = null;
			Date reviewTime = null;

			if (StringUtils.isNotBlank(vo.getPreliminaryExaminationReasonTime())){
				vo.setExamineTime(vo.getPreliminaryExaminationReasonTime());
			} else if (StringUtils.isNotBlank(vo.getExamineTime())){
				vo.setExamineTime(examineTimeStr);
			} else {
				vo.setExamineTime("-");
			}

//			初审拒绝时间
			String preliminaryExaminationReasonTimeStr = vo.getPreliminaryExaminationReasonTime();

			if (StringUtils.isNotBlank(vo.getExamineTime()) && !"-".equals(vo.getExamineTime())){
				examineTime = DateUtils.parseDate(vo.getExamineTime(), "yyyy-MM-dd HH:mm:ss");
			}

			if (StringUtils.isNotBlank(reviewTimeStr)){
				reviewTime = DateUtils.parseDate(reviewTimeStr,"yyyy-MM-dd HH:mm:ss");
			}
//			判断是否是复审拒绝
			boolean b = StringUtils.isNotBlank(vo.getReasonRejection());
			if ("4".equals(vo.getConsultationState()) && b && StringUtils.isNotBlank(reviewTimeStr)){
				reviewTime = DateUtils.parseDate(vo.getUpdateTime(),"yyyy-MM-dd HH:mm:ss");
			}

			if (caPdfFilePath == null || caPdfFilePath.trim().isEmpty()) {
				vo.setBingliOverTime("-");
			} else if (StringUtils.isNotBlank(reviewTimeStr)) {
				vo.setBingliOverTime(reviewTimeStr);
			} else if (StringUtils.isNotBlank(medicalRecordTime)) {
				vo.setBingliOverTime(medicalRecordTime);
			} else {
				vo.setBingliOverTime(updateTime);
			}


			if (StringUtils.isNotBlank(vo.getWpiId())){
//				药品类型问诊单，显示处方变为待初审（开处方）的时间点
				vo.setDoctorProcessingTime(vo.getOpeningDate());
			}else if (StringUtils.isBlank(vo.getWpiId())){
//				非药品类型问诊单，显示医生提交病历的时间点
				vo.setDoctorProcessingTime(vo.getMedicalRecordTime());
			}
			if (StringUtils.isNotBlank(vo.getReasonRejection())){
//				任意类型问诊单，问诊拒绝原因字段有值，显示医生拒绝问诊的时间点
				if (StringUtils.isNotBlank(vo.getReasonTime())){
					vo.setDoctorProcessingTime(vo.getReasonTime());
				}
			}

			if (StringUtils.isBlank(vo.getDoctorProcessingTime())){
				vo.setDoctorProcessingTime("-");
			}
			Date doctorProcessingTimeD = null;
			if (!"-".equals(vo.getDoctorProcessingTime())){
				//				转换为Date数据医生处理时间
				doctorProcessingTimeD = DateUtils.parseDate(vo.getDoctorProcessingTime(), "yyyy-MM-dd HH:mm:ss");
			}
//			处理医生处理时间差（秒）
			if (StringUtils.isNotBlank(vo.getDoctorProcessingTime()) && !"-".equals(vo.getDoctorProcessingTime())){
				vo.setDoctorProcessingTimeDifference(String.valueOf(DateUtil.betweenMs(doctorProcessingTimeD, faqiTime) / 1000));
			}else {
				vo.setDoctorProcessingTimeDifference("-");
			}

//			处理初审时间差
			if (StringUtils.isNotBlank(vo.getExamineTime()) || StringUtils.isNotBlank(preliminaryExaminationReasonTimeStr)){
				if (!"-".equals(vo.getDoctorProcessingTime()) && StringUtils.isNotBlank(vo.getExamineTime()) && !"-".equals(vo.getExamineTime())){
//				逻辑 如果初审时间有数据则取初审时间  否则去取初审拒绝时间
					if (StringUtils.isNotBlank(vo.getExamineTime())){
						vo.setExamineDifference(String.valueOf(DateUtil.betweenMs(examineTime, doctorProcessingTimeD) / 1000));
					}else if (StringUtils.isNotBlank(vo.getReasonRejection())){
//						初审拒绝
						Date preliminaryExaminationReasonTime = DateUtils.parseDate(preliminaryExaminationReasonTimeStr, "yyyy-MM-dd HH:mm:ss");
						vo.setExamineDifference(String.valueOf(DateUtil.betweenMs(preliminaryExaminationReasonTime, doctorProcessingTimeD) / 1000));
					}else {
						vo.setExamineDifference("-");
					}
				}else {
					vo.setExamineDifference("-");
				}
			}else {
				vo.setExamineDifference("-");
			}

//			处理复审时间差 reviewDifference
			if (reviewTime != null && examineTime != null){
				vo.setReviewDifference(String.valueOf(DateUtil.betweenMs(reviewTime,examineTime) / 1000));
			}else {
				vo.setReviewDifference("-");
			}


			if (faqiTime != null && receiveTime != null){
				vo.setTreatmentTimeDifference(String.valueOf(DateUtil.betweenMs(receiveTime, faqiTime) / 1000));
			} else {
				vo.setTreatmentTimeDifference("-");
			}

//			全流程时间差计算
			if (!"-".equals(vo.getBingliOverTime()) && StringUtils.isNotBlank(vo.getBingliOverTime()) && StringUtils.isBlank(vo.getRemark())){
				Date bingliOverTime = DateUtils.parseDate(vo.getBingliOverTime(), "yyyy-MM-dd HH:mm:ss");
				vo.setProcessTimeDifference(String.valueOf(DateUtil.betweenMs(bingliOverTime, faqiTime) / 1000));
			} else {
				vo.setProcessTimeDifference("-");
			}

			if (StringUtils.isBlank(reviewTimeStr)){
				vo.setReviewTime("-");
			}

			if (StringUtils.isBlank(vo.getReasonRejection())){
				vo.setReasonRejection("-");
			}
			if (StringUtils.isBlank(vo.getRemark())){
				vo.setRemark("-");
			}
			if (StringUtils.isNotBlank(vo.getWpiId())){
				vo.setType("药品");
			} else {
				vo.setType("非药品");
			}

			if (!"-".equals(vo.getReasonRejection()) || !"-".equals(vo.getRemark())){
				vo.setConsultationState("5");
			}

			if (vo.getDoctorName() != null){
				vo.setDoctorName(vo.getDoctorName() + findDoctorLabel(vo.getUserId()));
			}

			// 保持原有医生姓名处理逻辑不变
			if (StringUtils.isBlank(vo.getReviewer())) {
				vo.setReviewer("-");
			} else {
				vo.setReviewer(findDoctorName(doctors, vo.getReviewer()));
			}

			if (StringUtils.isBlank(vo.getReexamine())) {
				vo.setReexamine("-");
			} else {
				vo.setReexamine(findDoctorName(doctors, vo.getReexamine()));
			}
			if (vo.getOpeningDate() == null){
				vo.setOpeningDate("-");
			}
		}

		Page<MedicalRecordListAllVO> page = new Page<>();
		page.setRecords(list);
		int count =  this.getBaseMapper().jdListAllCount(query);
		page.setTotal(count);
		int pages = (int) Math.ceil((double) count / pageSize);
		page.setPages(pages);
		return page;
	}

	private long parseLongSafely(String value) {
		try {
			return Long.parseLong(value);
		} catch (NumberFormatException e) {
			return -1;
		}
	}
	private String findDoctorName(List<ZeroyDoctor> doctors, String doctorId) {
		if (doctors == null || doctorId == null) {
			return "-";
		}
		for (ZeroyDoctor doctor : doctors) {
			if (doctor != null && doctor.getId() != null
					&& doctor.getId().toString().equals(doctorId)) {
				return doctor.getName()+findDoctorLabel(doctor.getUserId().toString());
			}
		}
		return "-";
	}

	private String findDoctorLabel(String userId) {
		if (StringUtils.isBlank(userId)){
			return "";
		}
		List<ZeroyUserinfo> userinfoList = zeroyUserinfoService.list();
		List<DoctorLabel> doctorLabels = doctorLabelService.list();
// 参数校验
		StringBuilder sb = new StringBuilder();
		for (ZeroyUserinfo userinfo : userinfoList) {
			if (ObjectUtil.isNotNull(userinfo)){
				String string = userinfo.getId().toString();
				if (userId.equals(string)){
					sb.append("(");
					String[] labels = new String[0];
					if (StringUtils.isNotBlank(userinfo.getLabel())){
						labels = userinfo.getLabel().split(",");
					}
					List<String> matchedNames = new ArrayList<>();

					for (DoctorLabel doctorLabel : doctorLabels) {
						for (String s : labels) {
							if (doctorLabel.getId().toString().equals(s)) {
								matchedNames.add(doctorLabel.getName());
							}
						}
					}
					for (int i = 0; i < matchedNames.size(); i++) {
						sb.append(matchedNames.get(i));
						// 如果不是最后一个元素，才添加逗号
						if (i != matchedNames.size() - 1) {
							sb.append("、");
						}
					}
					sb.append(")");
				}
			}
		}
		return sb.toString();
	}

	@Override
	public List<MedicalRecordListAllVO> jdListAllExport(MedicalRecordQuery query) throws ParseException {
		List<MedicalRecordListAllVO> list = this.getBaseMapper().jdListAllExport(query);
		List<ZeroyDoctor> doctors = doctorService.list();


		for (MedicalRecordListAllVO vo : list) {
			String caPdfFilePath = vo.getCaPdfFilePath();
			String reviewTimeStr = vo.getReviewTime();
			String examineTimeStr = vo.getExamineTime();
			String medicalRecordTime = vo.getMedicalRecordTime();
			String updateTime = vo.getUpdateTime();
			Date faqiTime = vo.getFaqiTime();
			Date receiveTime = vo.getReceiveTime();
			Date examineTime = null;
			Date reviewTime = null;

			if (StringUtils.isNotBlank(vo.getPreliminaryExaminationReasonTime())){
				vo.setExamineTime(vo.getPreliminaryExaminationReasonTime());
			} else if (StringUtils.isNotBlank(vo.getExamineTime())){
				vo.setExamineTime(examineTimeStr);
			} else {
				vo.setExamineTime("-");
			}

//			初审拒绝时间
			String preliminaryExaminationReasonTimeStr = vo.getPreliminaryExaminationReasonTime();

			if (StringUtils.isNotBlank(vo.getExamineTime()) && !"-".equals(vo.getExamineTime())){
				examineTime = DateUtils.parseDate(vo.getExamineTime(), "yyyy-MM-dd HH:mm:ss");
			}

			if (StringUtils.isNotBlank(reviewTimeStr)){
				reviewTime = DateUtils.parseDate(reviewTimeStr,"yyyy-MM-dd HH:mm:ss");
			}
//			判断是否是复审拒绝
			boolean b = StringUtils.isNotBlank(vo.getReasonRejection());
			if ("4".equals(vo.getConsultationState()) && b && StringUtils.isNotBlank(reviewTimeStr)){
				reviewTime = DateUtils.parseDate(vo.getUpdateTime(),"yyyy-MM-dd HH:mm:ss");
			}

			if (caPdfFilePath == null || caPdfFilePath.trim().isEmpty()) {
				vo.setBingliOverTime("-");
			} else if (StringUtils.isNotBlank(reviewTimeStr)) {
				vo.setBingliOverTime(reviewTimeStr);
			} else if (StringUtils.isNotBlank(medicalRecordTime)) {
				vo.setBingliOverTime(medicalRecordTime);
			} else {
				vo.setBingliOverTime(updateTime);
			}


			if (StringUtils.isNotBlank(vo.getWpiId())){
//				药品类型问诊单，显示处方变为待初审（开处方）的时间点
				vo.setDoctorProcessingTime(vo.getOpeningDate());
			}else if (StringUtils.isBlank(vo.getWpiId())){
//				非药品类型问诊单，显示医生提交病历的时间点
				vo.setDoctorProcessingTime(vo.getMedicalRecordTime());
			}
			if (StringUtils.isNotBlank(vo.getReasonRejection())){
//				任意类型问诊单，问诊拒绝原因字段有值，显示医生拒绝问诊的时间点
				if (StringUtils.isNotBlank(vo.getReasonTime())){
					vo.setDoctorProcessingTime(vo.getReasonTime());
				}
			}

			if (StringUtils.isBlank(vo.getDoctorProcessingTime())){
				vo.setDoctorProcessingTime("-");
			}
			Date doctorProcessingTimeD = null;
			if (!"-".equals(vo.getDoctorProcessingTime())){
				//				转换为Date数据医生处理时间
				doctorProcessingTimeD = DateUtils.parseDate(vo.getDoctorProcessingTime(), "yyyy-MM-dd HH:mm:ss");
			}
//			处理医生处理时间差（秒）
			if (StringUtils.isNotBlank(vo.getDoctorProcessingTime()) && !"-".equals(vo.getDoctorProcessingTime())){
				vo.setDoctorProcessingTimeDifference(String.valueOf(DateUtil.betweenMs(doctorProcessingTimeD, faqiTime) / 1000));
			}else {
				vo.setDoctorProcessingTimeDifference("-");
			}

//			处理初审时间差
			if (StringUtils.isNotBlank(vo.getExamineTime()) || StringUtils.isNotBlank(preliminaryExaminationReasonTimeStr)){
				if (!"-".equals(vo.getDoctorProcessingTime()) && StringUtils.isNotBlank(vo.getExamineTime()) && !"-".equals(vo.getExamineTime())){
//				逻辑 如果初审时间有数据则取初审时间  否则去取初审拒绝时间
					if (StringUtils.isNotBlank(vo.getExamineTime())){
						vo.setExamineDifference(String.valueOf(DateUtil.betweenMs(examineTime, doctorProcessingTimeD) / 1000));
					}else if (StringUtils.isNotBlank(vo.getReasonRejection())){
//						初审拒绝
						Date preliminaryExaminationReasonTime = DateUtils.parseDate(preliminaryExaminationReasonTimeStr, "yyyy-MM-dd HH:mm:ss");
						vo.setExamineDifference(String.valueOf(DateUtil.betweenMs(preliminaryExaminationReasonTime, doctorProcessingTimeD) / 1000));
					}else {
						vo.setExamineDifference("-");
					}
				}else {
					vo.setExamineDifference("-");
				}
			}else {
				vo.setExamineDifference("-");
			}

//			处理复审时间差 reviewDifference
			if (reviewTime != null && examineTime != null){
				vo.setReviewDifference(String.valueOf(DateUtil.betweenMs(reviewTime,examineTime) / 1000));
			}else {
				vo.setReviewDifference("-");
			}


			if (faqiTime != null && receiveTime != null){
				vo.setTreatmentTimeDifference(String.valueOf(DateUtil.betweenMs(receiveTime, faqiTime) / 1000));
			} else {
				vo.setTreatmentTimeDifference("-");
			}

//			全流程时间差计算
			if (!"-".equals(vo.getBingliOverTime()) && StringUtils.isNotBlank(vo.getBingliOverTime()) && StringUtils.isBlank(vo.getRemark())){
				Date bingliOverTime = DateUtils.parseDate(vo.getBingliOverTime(), "yyyy-MM-dd HH:mm:ss");
				vo.setProcessTimeDifference(String.valueOf(DateUtil.betweenMs(bingliOverTime, faqiTime) / 1000));
			} else {
				vo.setProcessTimeDifference("-");
			}

			if (StringUtils.isBlank(reviewTimeStr)){
				vo.setReviewTime("-");
			}

			if (StringUtils.isBlank(vo.getReasonRejection())){
				vo.setReasonRejection("-");
			}
			if (StringUtils.isBlank(vo.getRemark())){
				vo.setRemark("-");
			}
			if (StringUtils.isNotBlank(vo.getWpiId())){
				vo.setType("药品");
			} else {
				vo.setType("非药品");
			}

			if (!"-".equals(vo.getReasonRejection()) || !"-".equals(vo.getRemark())){
				vo.setConsultationState("5");
			}

			if (vo.getDoctorName() != null){
				vo.setDoctorName(vo.getDoctorName() + findDoctorLabel(vo.getUserId()));
			}

			// 保持原有医生姓名处理逻辑不变
			if (StringUtils.isBlank(vo.getReviewer())) {
				vo.setReviewer("-");
			} else {
				vo.setReviewer(findDoctorName(doctors, vo.getReviewer()));
			}

			if (StringUtils.isBlank(vo.getReexamine())) {
				vo.setReexamine("-");
			} else {
				vo.setReexamine(findDoctorName(doctors, vo.getReexamine()));
			}
			if (vo.getOpeningDate() == null){
				vo.setOpeningDate("-");
			}
		}

		return list;
	}

	@Override
	public JdDataOverviewDTO jdDataOverview(MedicalQueryReq medicalQueryReq) {
		List<MedicalRecordListAllVO> voList = this.baseMapper.jdDataOverview(medicalQueryReq);
		JdDataOverviewDTO dto = new JdDataOverviewDTO();
		int treatmentTimeDifferenceCount = 0;
		int processTimeDifference = 0;
		int refuse = 0;

		for (MedicalRecordListAllVO vo : voList) {
			if (parseLongSafely(vo.getTreatmentTimeDifference()) > 30) {
				if (StringUtils.isBlank(vo.getRemark()) && StringUtils.isBlank(vo.getReasonRejection())){
					treatmentTimeDifferenceCount++;
				}
			}
			if (parseLongSafely(vo.getProcessTimeDifference()) > 120 && "4".equals(vo.getConsultationState())){
				if (StringUtils.isBlank(vo.getRemark()) && StringUtils.isBlank(vo.getReasonRejection())){
					processTimeDifference++;
				}
			}
			if ("4".equals(vo.getConsultationState()) && (StringUtils.isNotBlank(vo.getReasonRejection())) || StringUtils.isNotBlank(vo.getRemark())){
				refuse++;
			}
		}
		int size = voList.size();
		dto.setOutpatientTimeoutTate(calculatePercentage(treatmentTimeDifferenceCount, size));
		dto.setFullProcessTimeoutRate(calculatePercentage(processTimeDifference, size));
		dto.setRefusalRate(calculatePercentage(refuse, size));
		return dto;
	}

	@Override
	public Map<String, Object> jdDataChart(Integer type) {
		List<Map<String, Object>> dataList = this.baseMapper.jdDataChart(type);
		List<String> timeGroups = new ArrayList<>();
		List<Integer> counts = new ArrayList<>();
		for (Map<String, Object> item : dataList) {
			timeGroups.add((String) item.get("time_group"));
			counts.add(((Number) item.get("count")).intValue());
		}
		Map<String, Object> result = new HashMap<>();
		result.put("timeGroups", timeGroups);
		result.put("counts", counts);
		return result;
	}

	@Override
	public Page<MedicalRecordDoctorVO> jdDoctorData(MedicalDoctorReq req,
													Integer pageNo,
													Integer pageSize) throws ParseException {
		// 1. 查询基础数据
		List<MedicalRecordDoctorVO> doctorList = this.baseMapper.jdDoctorData(pageNo, pageSize);
		MedicalRecordQuery medicalRecordQuery = new MedicalRecordQuery();
		medicalRecordQuery.setStartTime(req.getStartTime());
		medicalRecordQuery.setEndTime(req.getEndTime());
		List<MedicalRecordListAllVO> medicalRecordListAllVOS = this.baseMapper.jdListAllExport(medicalRecordQuery);

		// 2. 创建集合副本避免并发修改异常
		List<MedicalRecordListAllVO> voCopyList = new ArrayList<>(medicalRecordListAllVOS);
		List<MedicalRecordDoctorVO> doctorListCopy = new ArrayList<>(doctorList);

		// 3. 处理统计数据（提取为单独方法，简化主流程）
		processDoctorStatistics(doctorList, doctorListCopy, voCopyList);

		Page<MedicalRecordDoctorVO> page = new Page<>();
		page.setRecords(doctorList);
		Integer count = this.getBaseMapper().jdDoctorDataCount();
		page.setTotal(count);
		int pages = (int) Math.ceil((double)count / pageSize);
		page.setPages(pages);
		return page;
	}

	@Override
	public List<MedicalRecordDoctorVO> jdDoctorDataExport(MedicalDoctorReq req, Integer pageNo, Integer pageSize) throws ParseException {
		// 1. 查询基础数据
		List<MedicalRecordDoctorVO> doctorList = this.baseMapper.jdDoctorDataExportXls();
		MedicalRecordQuery medicalRecordQuery = new MedicalRecordQuery();
		medicalRecordQuery.setStartTime(req.getStartTime());
		medicalRecordQuery.setEndTime(req.getEndTime());
		List<MedicalRecordListAllVO> medicalRecordListAllVOS = this.baseMapper.jdListAllExport(medicalRecordQuery);

		// 2. 创建集合副本避免并发修改异常
		List<MedicalRecordListAllVO> voCopyList = new ArrayList<>(medicalRecordListAllVOS);
		List<MedicalRecordDoctorVO> doctorListCopy = new ArrayList<>(doctorList);

		// 3. 处理统计数据（提取为单独方法，简化主流程）
		processDoctorStatistics(doctorList, doctorListCopy, voCopyList);
		return doctorList;
	}

	/**
	 * 处理医生统计数据（提取冗余逻辑为单独方法）
	 */
	private void processDoctorStatistics(List<MedicalRecordDoctorVO> originalDoctorList,
										 List<MedicalRecordDoctorVO> doctorListCopy,
										 List<MedicalRecordListAllVO> voCopyList) throws ParseException {

		List<DoctorLabel> list = doctorLabelService.list();

		for (MedicalRecordDoctorVO doctor : doctorListCopy) {
			// 初始化统计计数器
			int processingCapacityCount = 0;
			int refusalQuantityCount = 0;
			int timeoutAmountCount = 0;
			boolean hasMatchingData = false;

			// 遍历病历数据计算统计值
			for (MedicalRecordListAllVO vo : voCopyList) {
				// 处理量统计
				if (isDoctorRelated(doctor.getDoctorId(), vo)) {
					hasMatchingData = true;
					processingCapacityCount++;
					// 仅在状态为"4"时处理拒单和超时统计
					if ("4".equals(vo.getConsultationState())) {
						refusalQuantityCount += calculateRefusalCount(doctor.getDoctorId(), vo);
						if (StringUtils.isBlank(vo.getReasonRejection()) && StringUtils.isBlank(vo.getRemark())){
							timeoutAmountCount += calculateTimeoutCount(doctor.getDoctorId(), vo);
						}
					}
				}
			}


			// 更新原集合中的医生数据
			updateOriginalDoctor(originalDoctorList, doctor, processingCapacityCount,
					refusalQuantityCount, timeoutAmountCount);


			if (!hasMatchingData) {
				doctor.setTimeoutRate("0%");
			}

			StringBuilder sb = new StringBuilder();
			String[] labels = doctor.getLabel().split(",");
			List<String> matchedNames = new ArrayList<>();

			for (DoctorLabel doctorLabel : list) {
				for (String s : labels) {
					if (doctorLabel.getId().toString().equals(s)) {
						matchedNames.add(doctorLabel.getName());
						break;
					}
				}
			}
			for (int i = 0; i < matchedNames.size(); i++) {
				sb.append(matchedNames.get(i));
				// 如果不是最后一个元素，才添加逗号
				if (i != matchedNames.size() - 1) {
					sb.append("、");
				}
			}
			if (matchedNames.size() != 0){
				doctor.setLabel(String.valueOf(sb));
			}else {
				doctor.setLabel("-");
			}



		}
	}

	/**
	 * 判断医生是否与当前病历相关
	 */
	private boolean isDoctorRelated(String doctorId, MedicalRecordListAllVO vo) {
		return doctorId.equals(vo.getReviewer())
				|| doctorId.equals(vo.getReexamine())
				|| doctorId.equals(vo.getDoctorId());
	}

	/**
	 * 计算拒单量
	 */
	private int calculateRefusalCount(String doctorId, MedicalRecordListAllVO vo) {
		// 医生拒单
		if (StringUtils.isNotBlank(vo.getReasonRejection()) && doctorId.equals(vo.getDoctorId())) {
			return 1;
		}
		// 初审药师拒单
		if (vo.getPreliminaryExaminationReasonTime() != null && doctorId.equals(vo.getReviewer())) {
			return 1;
		}
		// 复审药师拒单
		if (vo.getReviewTime() != null && StringUtils.isNotBlank(vo.getRemark()) && doctorId.equals(vo.getReexamine())) {
			return 1;
		}
		return 0;
	}

	/**
	 * 计算超时量（提取复杂的超时判断逻辑）
	 */
	private int calculateTimeoutCount(String doctorId, MedicalRecordListAllVO vo) throws ParseException {


		if (StringUtils.isNotBlank(vo.getWpiId())){
//				药品类型问诊单，显示处方变为待初审（开处方）的时间点
			vo.setDoctorProcessingTime(vo.getOpeningDate());
		}else if (StringUtils.isBlank(vo.getWpiId())){
//				非药品类型问诊单，显示医生提交病历的时间点
			vo.setDoctorProcessingTime(vo.getMedicalRecordTime());
		}
		if (StringUtils.isNotBlank(vo.getReasonRejection())){
//				任意类型问诊单，问诊拒绝原因字段有值，显示医生拒绝问诊的时间点
			if (StringUtils.isNotBlank(vo.getReasonTime())){
				vo.setDoctorProcessingTime(vo.getReasonTime());
			}
		}
		// 解析时间字段（只解析一次，避免重复操作）
		Date faqiTime = vo.getFaqiTime();
		Date receiveTime = vo.getReceiveTime();
		Date doctorProcessingTime = parseDate(vo.getDoctorProcessingTime());
		Date examineTime = parseDate(vo.getExamineTime());
		Date openingDate = parseDate(vo.getOpeningDate());
		Date reviewTime = parseDate(vo.getReviewTime());

		// 补充获取缺失的三个字段（从vo中获取）
		String medicalRecordTime = vo.getMedicalRecordTime();  // 病历时间
		String updateTime = vo.getUpdateTime();                // 更新时间
		String caPdfFilePath = vo.getCaPdfFilePath();          // CA PDF文件路径

		// 处理病历超时时间和时间差（现在参数均已定义）
		processTimeDifference(vo, faqiTime, receiveTime, reviewTime,
				medicalRecordTime, updateTime, caPdfFilePath);

		// 判断超时条件
		if (isTimeoutConditionMet(vo)) {
			// 医生超时判断
			if (doctorId.equals(vo.getDoctorId()) && receiveTime != null && doctorProcessingTime != null) {
				long receiveTimeout = DateUtil.betweenMs(receiveTime, faqiTime) / 1000;  // 接诊超时 -> receiveTimeout
				long submitTimeout = DateUtil.betweenMs(doctorProcessingTime, faqiTime) / 1000;  // 提交超时 -> submitTimeout
				if (receiveTimeout > 30 || submitTimeout > 60) {
					return 1;
				}
			}
			// 初审药师超时判断
			if (StringUtils.isNotBlank(vo.getReviewer()) && doctorId.equals(vo.getReviewer())
					&& examineTime != null && openingDate != null) {
				long preliminaryExamineTimeout = DateUtil.betweenMs(examineTime, openingDate) / 1000;  // 初审超时 -> preliminaryExamineTimeout
				if (preliminaryExamineTimeout > 30) {
					return 1;
				}
			}
			// 复审药师超时判断
			if (StringUtils.isNotBlank(vo.getReexamine()) && doctorId.equals(vo.getReexamine())
					&& reviewTime != null && examineTime != null) {
				long reexamineTimeout = DateUtil.betweenMs(reviewTime, examineTime) / 1000;  // 复审超时 -> reexamineTimeout
				if (reexamineTimeout > 30) {
					return 1;
				}
			}
		}
		return 0;
	}

	/**
	 * 解析日期（提取重复的日期解析逻辑）
	 */
	private Date parseDate(String dateStr) throws ParseException {
		return StringUtils.isNotBlank(dateStr) ? DateUtils.parseDate(dateStr, "yyyy-MM-dd HH:mm:ss") : null;
	}

	/**
	 * 处理时间差计算（提取重复的时间差处理逻辑）
	 */
	private void processTimeDifference(MedicalRecordListAllVO vo, Date faqiTime, Date receiveTime,
									   Date reviewTime, String medicalRecordTime, String updateTime,
									   String caPdfFilePath) throws ParseException {
		// 设置病历超时时间
		if (caPdfFilePath == null || caPdfFilePath.trim().isEmpty()) {
			vo.setBingliOverTime("-");
		} else if (StringUtils.isNotBlank(vo.getReviewTime())) {
			vo.setBingliOverTime(vo.getReviewTime());
		} else if (StringUtils.isNotBlank(medicalRecordTime)) {
			vo.setBingliOverTime(medicalRecordTime);
		} else {
			vo.setBingliOverTime(updateTime);
		}

		// 计算治疗时间差
		if (faqiTime != null && receiveTime != null) {
			vo.setTreatmentTimeDifference(String.valueOf(DateUtil.betweenMs(receiveTime, faqiTime) / 1000));
		}

		// 计算全流程时间差
		if (!"-".equals(vo.getBingliOverTime()) && StringUtils.isNotBlank(vo.getBingliOverTime())
				&& StringUtils.isBlank(vo.getRemark())) {
			Date bingliOverTime = DateUtils.parseDate(vo.getBingliOverTime(), "yyyy-MM-dd HH:mm:ss");
			vo.setProcessTimeDifference(String.valueOf(DateUtil.betweenMs(bingliOverTime, faqiTime) / 1000));
		}
	}

	/**
	 * 判断超时条件是否满足
	 */
	private boolean isTimeoutConditionMet(MedicalRecordListAllVO vo) {
		String treatmentDiff = vo.getTreatmentTimeDifference();
		String processDiff = vo.getProcessTimeDifference();
		// 治疗时间差>30s 或 全流程时间差>120s
		return (treatmentDiff != null && !treatmentDiff.isEmpty() && Integer.parseInt(treatmentDiff) > 30)
				|| (processDiff != null && !processDiff.isEmpty() && Integer.parseInt(processDiff) > 120);
	}

	/**
	 * 更新原集合中的医生数据
	 */
	private void updateOriginalDoctor(List<MedicalRecordDoctorVO> originalDoctorList,
									  MedicalRecordDoctorVO doctorCopy,
									  int processingCapacity, int refusalQuantity, int timeoutAmount) {
		for (MedicalRecordDoctorVO originalDoctor : originalDoctorList) {
			if (originalDoctor.getDoctorId().equals(doctorCopy.getDoctorId())) {
				originalDoctor.setProcessingCapacity(processingCapacity);
				originalDoctor.setRefusalQuantity(refusalQuantity);
				originalDoctor.setTimeoutAmount(timeoutAmount);
				originalDoctor.setEffectiveDose(processingCapacity - timeoutAmount);
				originalDoctor.setTimeoutRate(divideAndRoundWithPercent(timeoutAmount, processingCapacity));
				// 统一处理label为空的情况（合并重复判断）
				originalDoctor.setLabel(StringUtils.isBlank(originalDoctor.getLabel()) ? "-" : originalDoctor.getLabel());
				break;
			}
		}
	}


	/**
	 * 计算两个int类型数值的商，并四舍五入保留两位小数
	 * @param dividend 被除数（字段1）
	 * @param divisor 除数（字段2）
	 * @return 四舍五入后保留两位小数的结果
	 * @throws ArithmeticException 当除数为0时抛出异常
	 */
	public static String divideAndRoundWithPercent(int dividend, int divisor) {
		// 检查除数是否为0，如果是则忽略这条数据，返回null
		if (divisor == 0) {
			return null;
		}

		// 先将int转换为double再进行除法运算，避免整数除法导致的精度丢失
		double result = (double) dividend / divisor;

		// 四舍五入保留两位小数：先乘以100，四舍五入后再除以100
		result = Math.round(result * 100) / 100.0;

		// 格式化结果为带百分号的字符串，确保始终显示两位小数
		return String.format("%.2f%%", result * 100);
	}


	private String calculatePercentage(int numerator, int denominator) {
		if (denominator == 0) {
			return "0.00%";
		}
		return new BigDecimal(numerator)
				.divide(new BigDecimal(denominator), 4, RoundingMode.HALF_UP) // 中间计算保留4位小数
				.multiply(new BigDecimal(100))
				.setScale(2, RoundingMode.HALF_UP) // 最终结果保留2位小数
				.toString() + "%";
	}

	@Override
	public List<MedicalRecord> getByFamilyId(Long familyfilesId) {
		return this.list(
				new LambdaQueryWrapper<MedicalRecord>()
						.eq(MedicalRecord::getFamilyfilesId, familyfilesId)
						.orderByDesc(MedicalRecord::getCreateTime)
		);
	}

	private String signPDF(MedicalRecord medicalRecord, Familyfiles familyfiles) throws Exception {
		// 医生签名
		ResponseDTO mKeyResponse = doctorSign(medicalRecord, familyfiles);

		// 加盖公章
		return sealSign(medicalRecord, mKeyResponse);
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


	@Override
	public String getJdMedicalFileId(String interrogationId) throws Exception {
		MedicalRecord medicalRecord = this.getOne(
				new LambdaQueryWrapper<MedicalRecord>()
						.eq(MedicalRecord::getInterrogationId,interrogationId)
		);
		Familyfiles familyfiles = familyFilesService.getById(medicalRecord.getFamilyfilesId());
		if (StrUtil.isBlank(medicalRecord.getCaPdfFilePath())) {
			// 医生签名，加盖公章
			String path = signPDF(medicalRecord, familyfiles);
			medicalRecord.setCaPdfFilePath(path);
			String bingliUrl = medicalRecord.getCaPdfFilePath();
			String urlImages =pdfToImageUploader.shangChuan(bingliUrl);
			medicalRecord.setUrlImages(urlImages);
			this.updateById(medicalRecord);
		}
		return medicalRecord.getCaPdfFilePath();
	}

	@Override
	public String getTyMedicalFileId(String interrogationId) throws Exception {
		MedicalRecord medicalRecord = this.getOne(
				new LambdaQueryWrapper<MedicalRecord>()
						.eq(MedicalRecord::getInterrogationId,interrogationId)
		);
		Familyfiles familyfiles = familyFilesService.getById(medicalRecord.getFamilyfilesId());
		if (StrUtil.isBlank(medicalRecord.getCaPdfFilePath())) {
			// 医生签名，加盖公章
			String path = signPDF(medicalRecord, familyfiles);
			medicalRecord.setCaPdfFilePath(path);
			this.updateById(medicalRecord);
		}
		String caPdfFilePath =  medicalRecord.getCaPdfFilePath();
		if (caPdfFilePath.startsWith("prescription/")) {
			caPdfFilePath = PDF_URL + caPdfFilePath.split("/")[1];
		}
		return caPdfFilePath;
	}
}
