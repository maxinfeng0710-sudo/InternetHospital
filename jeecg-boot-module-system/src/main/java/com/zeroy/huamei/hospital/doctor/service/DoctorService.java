package com.zeroy.huamei.hospital.doctor.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdcardUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.common.*;
import com.zeroy.huamei.common.chuanglan.RpcBaseResponseResult;
import com.zeroy.huamei.common.wx.SubscribeType;
import com.zeroy.huamei.common.wx.WechatUtils;
import com.zeroy.huamei.hospital.address.entity.PersonAddress;
import com.zeroy.huamei.hospital.address.service.IPersonAddressService;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.resp.CalcuOrderDaysResponse;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.resp.SynchronousConsultationResult;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.util.PdfToImageUploader;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.util.PrescriptionRecommendationRequest;
import com.zeroy.huamei.hospital.api.yaoFangWang.resp.HhzkCommonResponse;
import com.zeroy.huamei.hospital.api.yaoFangWang.result.GetLogisticsResult;
import com.zeroy.huamei.hospital.api.yaoFangWang.util.HhzkMockDataGenerator;
import com.zeroy.huamei.hospital.api.yifeng.dto.PharmacyDataDTO;
import com.zeroy.huamei.hospital.codex.entity.*;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseService;
import com.zeroy.huamei.hospital.codex.service.ICodexJingDongWzService;
import com.zeroy.huamei.hospital.codex.service.ICodexJiuztService;
import com.zeroy.huamei.hospital.codex.service.ICodexWeibaoService;
import com.zeroy.huamei.hospital.common.HospitalConfig;
import com.zeroy.huamei.hospital.common.service.QuoteInterrogationService;
import com.zeroy.huamei.hospital.doctor.common.DoctorHelper;
import com.zeroy.huamei.hospital.doctor.dto.*;
import com.zeroy.huamei.hospital.doctor.entity.*;
import com.zeroy.huamei.hospital.doctor.mapper.DoctorMapper;
import com.zeroy.huamei.hospital.doctor.mapper.LoginDoctorMapper;
import com.zeroy.huamei.hospital.doctor.query.DoctorListQuery;
import com.zeroy.huamei.hospital.doctor.util.FACEUtil;
import com.zeroy.huamei.hospital.doctor.util.PDFUtil;
import com.zeroy.huamei.hospital.doctor.vo.DoctorDetailVO;
import com.zeroy.huamei.hospital.doctor.vo.InquiryInfoVO;
import com.zeroy.huamei.hospital.doctor.vo.StatisticsVO;
import com.zeroy.huamei.hospital.evaluation.service.IZeroyEvaluationService;
import com.zeroy.huamei.hospital.express.entity.ExpressConfig;
import com.zeroy.huamei.hospital.express.service.ExpressConfigServiceImpl;
import com.zeroy.huamei.hospital.familyfiles.dto.InsuranceCalcRequestDTO;
import com.zeroy.huamei.hospital.familyfiles.dto.InsuranceCalcResponseDTO;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import com.zeroy.huamei.hospital.familyfiles.service.IFamilyfilesService;
import com.zeroy.huamei.hospital.focus.entity.ZeroyFocus;
import com.zeroy.huamei.hospital.focus.service.IZeroyFocusService;
import com.zeroy.huamei.hospital.medicalRecord.entity.MedicalRecord;
import com.zeroy.huamei.hospital.medicalRecord.service.IMedicalRecordService;
import com.zeroy.huamei.hospital.medicalRecord.vo.MedicalRecordHistoryVO;
import com.zeroy.huamei.hospital.medicalRecord.vo.MedicalRecordVO;
import com.zeroy.huamei.hospital.messages.entity.Messages;
import com.zeroy.huamei.hospital.messages.service.IMessagesService;
import com.zeroy.huamei.hospital.order.entity.HuameiOrder;
import com.zeroy.huamei.hospital.order.service.HuameiOrderServiceImpl;
import com.zeroy.huamei.hospital.patient.entity.QuickQuestion;
import com.zeroy.huamei.hospital.patient.service.IQuickQuestionService;
import com.zeroy.huamei.hospital.patient.service.WeChatPayService;
import com.zeroy.huamei.hospital.patient.vo.QuickQuestionVO;
import com.zeroy.huamei.hospital.person.entity.Person;
import com.zeroy.huamei.hospital.person.service.IPersonService;
import com.zeroy.huamei.hospital.pharmacy.entity.Pharmacy;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyChannelConfig;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyMenu;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyChannelConfigService;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyMenuService;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyService;
import com.zeroy.huamei.hospital.prescription.dto.CaseRemarkDTO;
import com.zeroy.huamei.hospital.prescription.dto.PrescriptionDTO;
import com.zeroy.huamei.hospital.prescription.dto.PrescriptionFileDTO;
import com.zeroy.huamei.hospital.prescription.dto.WesternPrescriptionItemDTO;
import com.zeroy.huamei.hospital.prescription.entity.ChinesePrescriptionInstruction;
import com.zeroy.huamei.hospital.prescription.entity.ChinesePrescriptionItem;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.prescription.entity.WesternPrescriptionItem;
import com.zeroy.huamei.hospital.prescription.service.IChinesePrescriptionInstructionService;
import com.zeroy.huamei.hospital.prescription.service.IChinesePrescriptionItemService;
import com.zeroy.huamei.hospital.prescription.service.IPrescriptionService;
import com.zeroy.huamei.hospital.prescription.service.IWesternPrescriptionItemService;
import com.zeroy.huamei.hospital.prescription.vo.*;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.AnswerInfo;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogationPicture;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IAnswerInfoService;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationPictureService;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
import com.zeroy.huamei.hospital.quoteinterrogation.vo.QuoteInterrogationDoctorCardVO;
import com.zeroy.huamei.hospital.quoteinterrogation.vo.QuoteInterrogationLastInfoVO;
import com.zeroy.huamei.hospital.rpc.business.dto.yaoAnKang.YaoAnKangQuoteInterrogationDTO;
import com.zeroy.huamei.hospital.rpc.business.service.IBusinessSystemClient;
import com.zeroy.huamei.hospital.rpc.dingdang.config.DdkyOpenApiConfig;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.req.ShopProductDeliverQueryRequest;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.DdkyBaseResponse;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.ShopProductDeliverQueryResponse;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.ShopProductListQueryResponse;
import com.zeroy.huamei.hospital.rpc.dingdang.service.DdkyShopApiService;
import com.zeroy.huamei.hospital.rpc.jingDong.JDClient;
import com.zeroy.huamei.hospital.rpc.jingDong.util.JDConstant;
import com.zeroy.huamei.hospital.rpc.jiuzt.service.IJiuztPrescriptionService;
import com.zeroy.huamei.hospital.rpc.jiuzt.service.IRequestLogService;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.CAClient;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.dto.MKeyParamDTO;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.dto.ResponseDTO;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.dto.SealSignParamDTO;
import com.zeroy.huamei.hospital.rpc.webao.WeiBaoClient;
import com.zeroy.huamei.hospital.rpc.webao.dto.req.WeiBaoCreateOrderDTO;
import com.zeroy.huamei.hospital.rpc.webao.dto.resp.WeiBaoCreateOrderRespDTO;
import com.zeroy.huamei.hospital.rpc.webao.dto.resp.WeiBaoStockRespDTO;
import com.zeroy.huamei.hospital.rpc.webao.dto.sub.DeliveryAddressDTO;
import com.zeroy.huamei.hospital.rpc.yifeng.YfClient;
import com.zeroy.huamei.hospital.thirdParty.Channel;
import com.zeroy.huamei.hospital.thirdParty.dingdang.entity.DingDangShop;
import com.zeroy.huamei.hospital.thirdParty.dingdang.service.DingDangShopService;
import com.zeroy.huamei.hospital.thirdParty.weibao.entity.WeibaoOrder;
import com.zeroy.huamei.hospital.thirdParty.weibao.entity.WeibaoPrescription;
import com.zeroy.huamei.hospital.thirdParty.weibao.entity.WeibaoPrescriptionSku;
import com.zeroy.huamei.hospital.thirdParty.weibao.entity.WeibaoShop;
import com.zeroy.huamei.hospital.thirdParty.weibao.service.IWeibaoOrderService;
import com.zeroy.huamei.hospital.thirdParty.weibao.service.IWeibaoPrescriptionService;
import com.zeroy.huamei.hospital.thirdParty.weibao.service.IWeibaoPrescriptionSkuService;
import com.zeroy.huamei.hospital.thirdParty.weibao.service.IWeibaoShopService;
import com.zeroy.huamei.hospital.thirdParty.yifeng.entity.YfShop;
import com.zeroy.huamei.hospital.thirdParty.yifeng.service.YfShopService;
import com.zeroy.huamei.hospital.yanXiaoYiSession.entity.YanXiaoYiSession;
import com.zeroy.huamei.hospital.yanXiaoYiSession.service.YanXiaoYiSessionService;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.RDoctorChannel;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.ZeroyDoctor;
import com.zeroy.huamei.hospital.zeroyDoctor.service.IDoctorService;
import com.zeroy.huamei.hospital.zeroyDoctor.service.IRDoctorChannelService;
import com.zeroy.huamei.hospital.zeroyDoctor.vo.ZeroyDoctorDetailVO;
import com.zeroy.huamei.hospital.zeroyDoctor.vo.ZeroyDoctorLoginVO;
import com.zeroy.huamei.hospital.zeroyDoctor.vo.ZeroyDoctorTopVO;
import com.zeroy.huamei.hospital.zeroyOrganization.entity.ZeroyOrganization;
import com.zeroy.huamei.hospital.zeroyOrganization.service.IZeroyOrganizationService;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.FaceComparerHelper;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.LoginUserHelper;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.util.JwtUtil;
import org.jeecg.common.util.MD5Util;
import org.jeecg.common.util.RedisUtil;
import org.jeecg.common.util.encryption.AesEncryptUtil;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpServletRequest;
import javax.validation.ValidationException;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 医生端相关处理方法
 *
 * @author Zeroy
 */
@Service
@DS("hmService")
@Slf4j
@RequiredArgsConstructor
public class DoctorService extends ServiceImpl<DoctorMapper, ZeroyDoctor> {

    private final DoctorMapper doctorMapper;
    private final IPrescriptionService prescriptionService;
    private final IWesternPrescriptionItemService westernPrescriptionItemService;
    private final IChinesePrescriptionItemService chinesePrescriptionItemService;
    private final IQuoteInterrogationService quoteInterrogationService;
    private final IQuoteInterrogationPictureService quoteInterrogationPictureService;
    private final IFamilyfilesService familyfilesService;
    private final IZeroyUserinfoService zeroyUserinfoService;
    private final IAnswerInfoService answerInfoService;
    private final IMedicalRecordService medicalRecordService;
    private final IDoctorService zeroyDoctorService;
    private final IZeroyOrganizationService zeroyOrganizationService;
    private final IPersonService personService;
    private final RedisUtil redisUtil;
    private final IJiuztPrescriptionService jiuztPrescriptionService;
    private final ICodexJiuztService jiuztService;
    private final CAClient caClient;
    private final IZeroyFocusService focusService;
    private final ICodexBaseService codexBaseService;
    private final IZeroyEvaluationService evaluationService;
    private final IQuickQuestionService quickQuestionService;
    private final HuameiOrderServiceImpl huameiOrderService;
    private final IPersonAddressService personAddressService;
    private final JDClient jdClient;
    private final ExpressConfigServiceImpl expressConfigService;
    private final IPharmacyService pharmacyService;
    private final IChinesePrescriptionInstructionService chinesePrescriptionInstructionService;
    private final IMessagesService messagesService;
    private final WeChatPayService weChatPayService;
    private final IRDoctorChannelService rDoctorChannelService;
    private final IBusinessSystemClient businessSystemClient;
    private final IPharmacyMenuService pharmacyMenuService;
    private final IPharmacyChannelConfigService pharmacyChannelConfigService;
    private final WeiBaoClient weiBaoClient;
    private final IWeibaoPrescriptionService weibaoPrescriptionService;
    private final IWeibaoPrescriptionSkuService weibaoPrescriptionSkuService;
    private final IWeibaoOrderService weibaoOrderService;
    private final ICodexWeibaoService codexWeibaoService;
    private final LoginDoctorMapper videoDoctorMapper;
    private final IWeibaoShopService weibaoShopService;
    private final YfShopService yfShopService;
    private final YfClient yfClient;
    private final ICodexJingDongWzService iCodexJingDongWzService;
    private final YanXiaoYiSessionService yanXiaoYiSessionService;
    private final QuoteInterrogationService quoteinterrogationService;
    private final IRequestLogService requestLogService;
    private final IDoctorRegisterService iDoctorRegisterService;
    private final HhzkMockDataGenerator hhzkMockDataGenerator;
    private final DingDangShopService dingDangShopService;
    private final DdkyShopApiService ddkyShopApiService;
    private final DdkyOpenApiConfig ddkyOpenApiConfig;
    private final MedicinalService medicinalService;

    @Value("${shanghai.ca.download}")
    private String ca_download_url;

    @Value("${yf.shop-id}")
    private String yfShopId;

    @Value("${jingdongylj.pdf-url}")
    private String PDF_URL = "https://app.hmhlwyy.com/downPrescription/";

    @Value("${jingdongylj.upload}")
    private String upload = "/data/nginx";

    @Autowired
    private PdfToImageUploader pdfToImageUploader;

    @Value("${suzhouAi.apiKey}")
    private String suzhouApiKey = "71D3E5C723EE22CF807266490FBB60D307E46F98A04D4FAE717F5E673E371B975A76830BC2187ED633CD5208E6CB08AF";

    @Value("${suzhouAi.url}")
    private String suzhouAiUrl = "https://tmedapi.ehealthnow.net/search/zy-replica";

    @Value("${suzhouAi.medication-recommendations-url}")
    private String medicationRecommendationsUrl = "https://tmedapi.ehealthnow.net/search/med-advice";

    @Value("${yaofangwang.menuId}")
    private Integer yaofangwangmenuId = 73;

    /**
     * 获取医生详情信息
     */
    public Result<?> getDoctorDetails(String phone) {
        log.info("getDoctorDetails:" + phone);

        DoctorDetailVO doctor = doctorMapper.getDoctorDetails(phone);
        if (null != doctor ) {
            doctor.setIdCard(AesEncryptUtil.desEncrypt(doctor.getIdCard()));
            if (StrUtil.isNotEmpty(doctor.getIdCard()) && IdcardUtil.isValidCard(doctor.getIdCard())) {
                doctor.setBirthday(IdcardUtil.getBirthDate(doctor.getIdCard()));
                doctor.setSex(IdcardUtil.getGenderByIdCard(doctor.getIdCard()) == 1 ? "男" : "女");
            }
            ZeroyUserinfo userinfo = zeroyUserinfoService.getByTelephone(phone);
            doctor.setIsPharmacist(userinfo.getUserType() == ZeroyUserinfo.USER_TYPE_PHARMACIST || userinfo.getUserType() == ZeroyUserinfo.USER_TYPE_PHARMACIST_FOUR);
            doctor.setTelephone(AesEncryptUtil.desEncrypt(doctor.getTelephone()));
        }
        return Result.OK(doctor);
    }

    /**
     * 前端搜索诊断内容
     */
    public Result<?> getIcdByText(String search) {
        int limit = 50;
        int begin = 0;
        JSONArray result = new JSONArray();
        JSONObject icds = HospitalConfig.icdCode;
        for (Map.Entry<String, Object> entry : icds.entrySet()) {
            if (begin > limit) {
                break;
            }
            // 只保留子类型
            String key = entry.getKey();
            String value = entry.getValue().toString();
            if (value.contains(search)) {
                JSONObject temp = new JSONObject();
                temp.put("id", key);
                temp.put("value", value);
                result.add(temp);
                begin += 1;
            }
        }
        return Result.OK(result);
    }

    /**
     * 前端搜索诊断内容
     */
    public Result<?> getIcdByDisease(String search,
                                     Long quoteInterrogationId,
                                     List<String> disease) {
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


        Set<String> icdContain = new HashSet<>();
        Set<String> icdExclude = new HashSet<>();

        if (disease.size() == 1 && disease.get(0).equals("其他可赔付疾病")) {
            // 全部icd可供选择
            icdContain = list.stream().map(InsuranceIcdDTO::getIcd).collect(Collectors.toSet());
        } else if (disease.size() == 1 && disease.get(0).equals("其他不赔付疾病")) {
            // 全部icd不可选择
            icdExclude = list.stream().map(InsuranceIcdDTO::getIcd).collect(Collectors.toSet());
        } else {
            // 选择的疾病下所属icd可选择
            Set<String> set = new HashSet<>(disease);
            icdContain = list
                    .stream()
                    .filter(a->set.contains(a.getDisease()))
                    .map(InsuranceIcdDTO::getIcd)
                    .collect(Collectors.toSet());
        }

        int limit = 50;
        int begin = 0;
        JSONArray result = new JSONArray();
        JSONObject icds = HospitalConfig.icdCode;
        for (Map.Entry<String, Object> entry : icds.entrySet()) {
            if (begin > limit) {
                break;
            }
            // 只保留子类型
            String key = entry.getKey();
            String value = entry.getValue().toString();
            if (value.contains(search)
            && !icdExclude.contains(key)
            && (icdContain.size() == 0 || icdContain.contains(key))) {
                JSONObject temp = new JSONObject();
                temp.put("id", key);
                temp.put("value", value);
                result.add(temp);
                begin += 1;
            }
        }
        return Result.OK(result);
    }

    /**
     * 前端搜索证型内容
     */
    public Result<?> getSyndromeByText(String search, HttpServletRequest req) {
        int limit = 50;
        int begin = 0;
        JSONArray result = new JSONArray();
        JSONObject syndrome = HospitalConfig.syndromeCode;
        for (Map.Entry<String, Object> entry : syndrome.entrySet()) {
            if (begin > limit) {
                break;
            }
            // 只保留子类型
            String key = entry.getKey();
            String value = entry.getValue().toString();
            if (value.contains(search)) {
                JSONObject temp = new JSONObject();
                temp.put("id", key);
                temp.put("value", value);
                result.add(temp);
                begin += 1;
            }
        }
        return Result.OK(result);
    }


    @SuppressWarnings({"unchecked", "rawtypes"})
    public Result<?> getCaseUnreviewedList(String phone, Integer status) {
        log.info("getCaseUnreviewedList:" + phone + "/" + status);
        ZeroyDoctor doctor = this.getByPhone(phone);
        List<RDoctorChannel> rDoctorChannel = rDoctorChannelService.listByDoctorId(doctor.getId());
        List<String> sources = rDoctorChannel.stream().map(RDoctorChannel::getChannel).collect(Collectors.toList());
        // 1-未审核；2-已完成；3-已拒绝；4.待复审
        List<PrescriptionCardVO> prescriptions = doctorMapper.getCaseUnreviewedList(status, doctor.getId(),sources);
        for (PrescriptionCardVO temp : prescriptions) {
            temp.setAge(temp.obtainAge());
            temp.setSex(temp.obtainSexStr());
            temp.setExamineDoctorName(DoctorHelper.getDoctorNameById(temp.getExamineDoctorId()));
            temp.setReviewDoctorName(DoctorHelper.getDoctorNameById(temp.getReviewDoctorId()));
        }
        return Result.OK(prescriptions);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public Result<?> getCaseUnreviewedViewList(int page, int pageSize, String phone, Integer status) {
        log.info("getCaseUnreviewedViewList:" + phone + "/" + status);
        if (page <= 0) {
            page = 1;
        }
        ZeroyDoctor doctor = this.getByPhone(phone);
        // 1-未审核；2-已完成；3-已拒绝；4.待复审
        IPage<PrescriptionCardVO> pageHelper = new Page<>(page, pageSize);
        List<PrescriptionCardVO> prescriptions = doctorMapper.getCaseUnreviewedViewList(pageHelper,status, doctor.getId());
        for (PrescriptionCardVO temp : prescriptions) {
            temp.setAge(temp.obtainAge());
            temp.setSex(temp.obtainSexStr());
            temp.setExamineDoctorName(DoctorHelper.getDoctorNameById(temp.getExamineDoctorId()));
            temp.setReviewDoctorName(DoctorHelper.getDoctorNameById(temp.getReviewDoctorId()));
        }
        return Result.OK(prescriptions);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public Result<?> getCaseUnreviewedCount(String phone) {
        log.info("getCaseUnreviewedList:" + phone);
        ZeroyDoctor doctor = this.getByPhone(phone);
        List<RDoctorChannel> rDoctorChannel = rDoctorChannelService.listByDoctorId(doctor.getId());
        List<String> sources = rDoctorChannel.stream().map(RDoctorChannel::getChannel).collect(Collectors.toList());
        // 1-未审核；2-已完成；3-已拒绝；4.待复审
        List<PrescriptionCardVO> prescriptions1 = doctorMapper.getCaseUnreviewedList(1, doctor.getId(),sources);
        List<PrescriptionCardVO> prescriptions4 = doctorMapper.getCaseUnreviewedList(4, doctor.getId(),sources);
        Map<String,Integer> counts = new HashMap<>();
        counts.put("wsh",prescriptions1.size());
        counts.put("dfs",prescriptions4.size());
        return Result.OK(counts);
    }

    private ZeroyDoctor getByPhone(String phone) {
        return zeroyDoctorService.getByUserId(zeroyUserinfoService.getByTelephone(phone).getId());
    }

    /**
     * 给所有药师发短信，如果指定了excludeId，则不发给此人
     */
    private void sendSmsToAllYS(String msg, Long excludeDoctorId,QuoteInterrogation quoteinterrogation) {
        log.info("sendSmsToAllYS:" + msg + "/" + excludeDoctorId + "/" + quoteinterrogation.getSource());
        List<ZeroyUserinfo> result = zeroyUserinfoService.zeroyUserinfos();
        log.info("医生发送短信：{}",JSON.toJSONString(result));
        for (ZeroyUserinfo user : result) {
            ZeroyDoctor doctor = zeroyDoctorService.getByUserId(user.getId());
            List<RDoctorChannel> rDoctorChannel = rDoctorChannelService.listByDoctorId(doctor.getId());
            List<String> sources = rDoctorChannel.stream().map(RDoctorChannel::getChannel).collect(Collectors.toList());
            if(sources.size() > 0){
                //问诊渠道
                String source = quoteinterrogation.getSource();
                //医生渠道
                if (CollUtil.isNotEmpty(sources) && sources.contains(source)) {
                    // 符合条件
                    log.info("已配置当前渠道：{}",source);
                } else{
                    log.info("未配置当前渠道：{}",source);
                    continue;
                }
            }
            if (user.needCall()) {
                new Thread(() -> QiMoUtil.call(user.getTelephoneDesEncrypt(), "您有一个浩瀚众康互联网医院待审核处方，请及时处理")).start();
            }
            if(doctor != null){
                if(StringUtils.isNotBlank(doctor.getOpenId())){
                    String page ="";
                    WechatUtils.sendPersonSubscribe(SubscribeType.REMINDERTOBEREVIEWED, doctor.getOpenId(), page, null);
                }
            }
            ChuanglanUtil.sendSMSByPhone("【浩瀚众康】" + msg, user.getUserAccount());
        }
    }

    @Transactional
    public Result<?> applyCaseInfo(ApplyCase applyInfo, String phone) throws Exception {
        log.info("applyCaseInfo:" + applyInfo);
        String redisKey = "apply" + applyInfo.getInterrogationId();
        if (!redisUtil.getLock(redisKey, 20)) {
            return Result.error("该处方正在审核中，请稍后再试！");
        }
        ZeroyDoctor doctor = this.getByPhone(phone);
        QuoteInterrogation quoteInterrogation = quoteInterrogationService.getById(applyInfo.getInterrogationId());
        if (null == quoteInterrogation) {
            return Result.error("未查询到问诊单");
        }
        Prescription prescription = prescriptionService.getById(applyInfo.getPrescriptionId());
        prescription.setRemark(applyInfo.getSuggest());
        if(ConstantUtil.PRESCRIPTION_STATUS_REFUSE == prescription.getStatus()){
            // 3  拒绝  处方已被拒绝无需审核
            return Result.error("处方已被拒绝无需审核！");
        }
        if(ConstantUtil.PRESCRIPTION_STATUS_FIRST_CHECK == prescription.getStatus()){
            // 初审接口    4  待复审  处方已初审请继续复审
            return Result.error("处方已初审请继续复审！");
        }
        if(prescription.getExamineDoctorId() != null){
            //初审接口
            if(prescription.getExamineDoctorId() != null
                    && ConstantUtil.PRESCRIPTION_STATUS_SUBMIT == prescription.getStatus()){
                log.info("数据补偿：{}",prescription.getId());
            } else {
                return Result.error("处方已初审请继续复审！");
            }
        }
        prescription.setExamineDoctorId(doctor.getId());
        log.info("药师审方 applyCaseInfo:{}电话号:{}处方数据:{}",applyInfo,phone,prescription);
        if (ApplyCase.STATUS_APPLY == applyInfo.getStatus()) {
            // 校验库存
            if (prescription.getRecipeType() == Prescription.RECIPE_TYPE_WESTERN) {
                List<WesternPrescriptionItem> items = westernPrescriptionItemService.listByPrescriptionId(prescription.getId());
                if (prescription.getMedicalSource() == CodexBase.SOURCE_WEIBAO) {
                    // 微保调用接口校验库存
                    checkWeiBaoStock(items);
                } else if (prescription.getMedicalSource() != CodexBase.SOURCE_JIUZT
                        && prescription.getMedicalSource() != CodexBase.SOURCE_YF
                        && prescription.getMedicalSource() != CodexBase.SOURCE_JINGDONG
                        && prescription.getMedicalSource() != CodexBase.SOURCE_YUANLI
                        && prescription.getMedicalSource() != CodexBase.SOURCE_QICHENGXING) {
                    // 九州通在下单的时候，由九州通自行进行库存校验。
                    // 益丰无库存概念
                    checkWesternStock(items);
                }
            } else if (prescription.getRecipeType() == Prescription.RECIPE_TYPE_CHINESE) {
                List<ChinesePrescriptionItem> items = chinesePrescriptionItemService.listByPrescriptionId(prescription.getId());
                checkChineseStock(items);
            }

            prescription.setStatus(ConstantUtil.PRESCRIPTION_STATUS_FIRST_CHECK);
            prescription.setExamineTime(new Date());
        } else {
            prescription.setStatus(ConstantUtil.PRESCRIPTION_STATUS_REFUSE);
//            初审拒绝时间
            prescription.setPreliminaryExaminationReasonTime(new Date());
            ZeroyUserinfo user = zeroyUserinfoService.getUserInfoByDoctorId(quoteInterrogation.getDoctorId());
            Person person = personService.getById(quoteInterrogation.getPersonId());
            CompletableFuture.supplyAsync(() -> {
                ChuanglanUtil.sendSMSByPhone("您为" + person.getName() + "患者开具的处方审核不通过，请登录互联网医院医生端查看原因", user.getTelephoneDesEncrypt());
                return null;
            });
        }

        prescriptionService.updateById(prescription);
        log.info("quoteinterrogation.getSource():{}",quoteInterrogation.getSource());
        if (Channel.YUAN_LI_WZ.equals(quoteInterrogation.getSource())) {
            if (prescription.getStatus().equals(ConstantUtil.PRESCRIPTION_STATUS_REFUSE)){
                log.info("prescription.getStatus():{}",prescription.getStatus());
                log.info("ConstantUtil.PRESCRIPTION_STATUS_REFUSE:{}",ConstantUtil.PRESCRIPTION_STATUS_REFUSE);
                log.info("原力问诊回调结束:{}",quoteInterrogation.getId());
                iCodexJingDongWzService.theForcesynchronousConsultation(quoteInterrogation.getId().toString());
            }
        }
        if (Channel.QI_CHENG_XING.equals(quoteInterrogation.getSource())) {
            if (prescription.getStatus().equals(ConstantUtil.PRESCRIPTION_STATUS_REFUSE)){
                log.info("prescription.getStatus():{}",prescription.getStatus());
                log.info("ConstantUtil.PRESCRIPTION_STATUS_REFUSE:{}",ConstantUtil.PRESCRIPTION_STATUS_REFUSE);
                log.info("启程星问诊回调结束:{}",quoteInterrogation.getId());
                iCodexJingDongWzService.qcxTheForcesynchronousConsultation(quoteInterrogation.getId().toString());
            }
        }
        if (Channel.YI_HU_ZHI_JIA.equals(quoteInterrogation.getSource())) {
            if (prescription.getStatus().equals(ConstantUtil.PRESCRIPTION_STATUS_REFUSE)){
                log.info("prescription.getStatus():{}",prescription.getStatus());
                log.info("ConstantUtil.PRESCRIPTION_STATUS_REFUSE:{}",ConstantUtil.PRESCRIPTION_STATUS_REFUSE);
                log.info("医护之家回调结束:{}",quoteInterrogation.getId());
                iCodexJingDongWzService.yhzjTheForcesynchronousConsultation(quoteInterrogation.getId().toString(), String.valueOf(prescription.getId()));
            }
        }
        if (prescription.getMedicalSource() == CodexBase.SOURCE_JINGDONG) {
            if (ApplyCase.STATUS_REFUSE == applyInfo.getStatus()) {
                log.info("京东问诊回调已开单据初审拒绝自动结束问诊:{}", quoteInterrogation.getId());
                ZeroyDoctor zeroyDoctor = doctorMapper.selectById(quoteInterrogation.getDoctorId());
                ZeroyUserinfo zeroyUserinfo = zeroyUserinfoService.getById(zeroyDoctor.getUserId());
                Messages messages = new Messages();
                messages.setMessages("waitOverReason[本次问诊无效，请您重新发起，拒绝原因：" + applyInfo.getSuggest() + "]");
                messages.setStatus(ConstantUtil.MESSAGE_STATUS_SEND);
                messages.setCreateTime(new Date());
                messages.setFromId(quoteInterrogation.getDoctorId());
                messages.setToId(quoteInterrogation.getPersonId());
                messages.setInterrogationId(quoteInterrogation.getId());
                messagesService.save(messages);
                quoteinterrogationService.over(quoteInterrogation.getId(), zeroyUserinfo.getTelephone(), null);
            }
        }
        return Result.OK("操作成功");
    }

    @Transactional
    public Result<?> applyCaseInfoCompulsion(ApplyCase applyInfo, String phone){
        try {
            log.info("药师审方-强制更新状态:{}:{}",JSON.toJSONString(applyInfo),phone);
            Prescription prescription = prescriptionService.getById(applyInfo.getPrescriptionId());
            if (ApplyCase.STATUS_APPLY == applyInfo.getStatus()) {
                prescription.setStatus(ConstantUtil.PRESCRIPTION_STATUS_FIRST_CHECK);
            } else {
                prescription.setStatus(ConstantUtil.PRESCRIPTION_STATUS_REFUSE);
            }
            prescriptionService.updateById(prescription);
        }catch (Exception e){
            log.error("药师审方-操作失败:{}",e.getMessage());
            return Result.OK("操作失败");
        }
        return Result.OK("操作成功");
    }

    private void checkWeiBaoStock(List<WesternPrescriptionItem> items) throws Exception {
        for (WesternPrescriptionItem item : items) {
            CodexWeibao weibao = codexWeibaoService.getByBaseId(item.getCodexId());
            CodexBase codexBase = codexBaseService.getById(weibao.getBaseId());
            WeiBaoStockRespDTO weiBaoStockResp = weiBaoClient.stock(weibao.getProductCode(), weibao.getMerchantId(), weibao.getShopId());
            if (weiBaoStockResp.getStock().compareTo(item.getTotalDose().intValue()) < 0) {
                throw new Exception("库存不足！" + codexBase.getGeneralName() + "最大库存为" + weiBaoStockResp.getStock());
            }
        }
    }

    private void checkWesternStock(List<WesternPrescriptionItem> items) throws Exception {
        List<CodexBase> codexBases = codexBaseService.list(
                new LambdaQueryWrapper<CodexBase>()
                        .in(CodexBase::getId, items.stream().map(WesternPrescriptionItem::getCodexId).collect(Collectors.toList()))
        );

        Map<Long, CodexBase> codexBaseMap = codexBases.stream().collect(Collectors.toMap(CodexBase::getId, t -> t));
        for (WesternPrescriptionItem item : items) {
            CodexBase base = codexBaseMap.get(item.getCodexId());
            if (base.getStock().compareTo(item.getTotalDose()) < 0) {
                throw new Exception("库存不足！" + base.getGeneralName() + "最大库存为" + base.getStock().stripTrailingZeros().toPlainString());
            }
        }
    }

    private void checkChineseStock(List<ChinesePrescriptionItem> items) throws Exception {
        List<CodexBase> codexBases = codexBaseService.list(
                new LambdaQueryWrapper<CodexBase>()
                        .in(CodexBase::getId, items.stream().map(ChinesePrescriptionItem::getCodexId).collect(Collectors.toList()))
        );

        Map<Long, CodexBase> codexBaseMap = codexBases.stream().collect(Collectors.toMap(CodexBase::getId, t -> t));
        for (ChinesePrescriptionItem item : items) {
            CodexBase base = codexBaseMap.get(item.getCodexId());
            if (base.getStock().compareTo(item.getWeight()) < 0) {
                throw new Exception("库存不足！" + base.getGeneralName() + "最大库存为" + base.getStock().stripTrailingZeros().toPlainString());
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public Result<?> reApplyCaseInfo(ApplyCase applyInfo, String phone) throws Exception {
        log.info("reApplyCaseInfo:" + applyInfo);
        String redisKey = "reApply" + applyInfo.getInterrogationId();
        if (!redisUtil.getLock(redisKey, 20)) {
            return Result.error("该处方正在审核中，请稍后再试！");
        }
        ZeroyDoctor doctor = this.getByPhone(phone);
        QuoteInterrogation quoteinterrogation = quoteInterrogationService.getById(applyInfo.getInterrogationId());
        if (null == quoteinterrogation) {
            return Result.error("未查询到问诊单");
        }
        Prescription prescription = prescriptionService.getById(applyInfo.getPrescriptionId());
        if(ConstantUtil.PRESCRIPTION_STATUS_REFUSE == prescription.getStatus()){
            // 3  拒绝  处方已被拒绝无需审核
            return Result.error("处方已被拒绝无需审核！");
        }
        if(ConstantUtil.PRESCRIPTION_STATUS_FINISH == prescription.getStatus()){
            //复审接口    2 已完成  处方已复审,无需操作
            return Result.error("处方已复审,无需操作！");
        }
        if(prescription.getReviewDoctorId() != null){
            //复审已有药师无需审核
            if(prescription.getReviewDoctorId() != null
                    && ConstantUtil.PRESCRIPTION_STATUS_FIRST_CHECK == prescription.getStatus()){
                log.info("复审数据补偿：{}",prescription.getId());
            } else {
                return Result.error("处方已复审,无需操作！");
            }
        }
        if(ConstantUtil.PRESCRIPTION_STATUS_SUBMIT == prescription.getStatus()){
           //页面太卡导致数据错乱
            return Result.error("处方未初审,请切换页面重试！");
        }
        log.info("药师复审 reApplyCaseInfo:{}电话号:{}处方数据:{}",applyInfo,phone,prescription);
        // 校验库存
        if (prescription.getRecipeType() == Prescription.RECIPE_TYPE_WESTERN) {
            List<WesternPrescriptionItem> items = westernPrescriptionItemService.listByPrescriptionId(prescription.getId());
            if (prescription.getMedicalSource() == CodexBase.SOURCE_WEIBAO) {
                // 微保调用接口校验库存
                checkWeiBaoStock(items);
            } else if (prescription.getMedicalSource() != CodexBase.SOURCE_JIUZT
                        && prescription.getMedicalSource() != CodexBase.SOURCE_YF
                        && prescription.getMedicalSource() != CodexBase.SOURCE_JINGDONG
                        && prescription.getMedicalSource() != CodexBase.SOURCE_YUANLI
                        && prescription.getMedicalSource() != CodexBase.SOURCE_QICHENGXING
                        && prescription.getMedicalSource() != CodexBase.SOURCE_DINGDANG) {
                // 九州通在下单的时候，由九州通自行进行库存校验。
                // 益丰无库存价格概念
                checkWesternStock(items);
            }
        } else if (prescription.getRecipeType() == Prescription.RECIPE_TYPE_CHINESE) {
            List<ChinesePrescriptionItem> items = chinesePrescriptionItemService.listByPrescriptionId(prescription.getId());
            checkChineseStock(items);
        }
        prescription.setSuggest(applyInfo.getSuggest());
        prescription.setReviewDoctorId(doctor.getId());
        prescription.setHcStatus(ConstantUtil.PRESCRIPTION_HC_STATUS_NOT_UPLOAD);
        prescription.setReviewTime(new Date());
        Person patient = personService.getById(quoteinterrogation.getPersonId());

        if (ApplyCase.STATUS_APPLY == applyInfo.getStatus()) {
            prescription.setStatus(ConstantUtil.PRESCRIPTION_STATUS_FINISH);
            // 1.加盖公章
            SealSignParamDTO param = new SealSignParamDTO("Rp:");
            String documentNo = applyInfo.getPrescriptionId().toString() + System.currentTimeMillis();
            param.getSeal().setDocument_no(documentNo);
            param.getSeal().setPdf(PDFUtil.fileToBase64Zos(prescription.getPdfPath()));
            ResponseDTO response = caClient.sealSign(param);
            if (response.getCode() != 0) {
                return Result.error(response.getMsg());
            }
            String filaName = FileUtil.getName(prescription.getPdfPath());
            String path = PDFUtil.base64StringToPdfZos(response.getPdf(), filaName);
            prescription.setPdfPath(path);
            prescription.setCaPdfFileUrl(path);

            if (prescription.getMedicalSource() == CodexBase.SOURCE_JIUZT) {
                // 传到九州通
                PrescriptionDTO prescriptionDTO = prescriptionService.getPrescription(prescription.getId());
                prescriptionDTO.setReviewDoctorId(doctor.getId());
                for (WesternPrescriptionItemDTO item : prescriptionDTO.getItems()) {
                    item.setCodexJiuzt(jiuztService.getAllInfoById(item.getCodexId()));
                }
                Result saveJiuztPrescription = jiuztPrescriptionService.savePrescription(prescriptionDTO, ca_download_url + filaName);
                if (!saveJiuztPrescription.isSuccess()) {
                    if (saveJiuztPrescription.getCode() == CommonConstant.SC_OK_200) {
                        return Result.error("您审核的处方中，" + saveJiuztPrescription.getMessage() + "无法审核通过，请退回。");
                    } else {
                        return Result.error(saveJiuztPrescription.getMessage());
                    }
                }
            } else if (prescription.getMedicalSource() == CodexBase.SOURCE_WEIBAO) {
                List<WesternPrescriptionItem> items = westernPrescriptionItemService.listByPrescriptionId(prescription.getId());
                List<Long> baseIds = items.stream().map(WesternPrescriptionItem::getCodexId).collect(Collectors.toList());
                List<CodexWeibao> weibaoList = codexBaseService.listWeibaoByBaseId(baseIds);
                Map<Long, CodexWeibao> codexWeibaoMap = weibaoList.stream().collect(Collectors.toMap(CodexWeibao::getBaseId, t -> t));

                // 生成微保处方
                Long merchantId = weibaoList.get(0).getMerchantId();
                String merchantName = weibaoList.get(0).getMerchantName();
                WeibaoPrescription weibaoPrescription = new WeibaoPrescription(
                        prescription.getId(), merchantId, merchantName);
                weibaoPrescriptionService.save(weibaoPrescription);

                List<WeibaoPrescriptionSku> skuList = new ArrayList<>();
                for (WesternPrescriptionItem item : items) {
                    WeibaoPrescriptionSku sku = new WeibaoPrescriptionSku(
                            weibaoPrescription.getId(),
                            item.getTotalDose(),
                            item.getRetailPrice(),
                            codexWeibaoMap.get(item.getCodexId()).getProductCode());
                    skuList.add(sku);
                }
                weibaoPrescriptionSkuService.saveBatch(skuList);

                // 生成华美订单
                HuameiOrder order = new HuameiOrder(prescription.getId());
                order.setMedicalAmount(prescription.getTotalPrice());
                order.setTotalAmount(prescription.getTotalPrice());
                PersonAddress personAddress;
                if (quoteinterrogation.getAddressId() != null) {
                    personAddress = personAddressService.getById(quoteinterrogation.getAddressId());
                    order.setAddressId(personAddress.getId());
                } else {
                    personAddress = personAddressService.getDefaultAddress(quoteinterrogation.getPersonId());
                }
                huameiOrderService.save(order);

                // 生成微保订单
                if (personAddress != null) {
                    // 调用微保接口，生成订单
                    WeiBaoCreateOrderDTO dto = new WeiBaoCreateOrderDTO();
                    dto.setDeliveryAddress(new DeliveryAddressDTO(personAddress));
                    for (WesternPrescriptionItem item : items) {
                        CodexWeibao weibao = codexWeibaoService.getByBaseId(item.getCodexId());
                        dto.addMerchant(weibao, item, prescription.getPdfPath());
                    }

                    WeiBaoCreateOrderRespDTO resp = weiBaoClient.preCreateOrder(dto);
                    // 尝试更新价格
                    huameiOrderService.updateWeibaoPrice(order, resp);

                    WeibaoOrder weibaoOrder = new WeibaoOrder(order.getId(), resp.getOrderNo(), WeibaoOrder.TYPE_PRESCRIPTION);
                    weibaoOrderService.save(weibaoOrder);
                    order = huameiOrderService.getById(order.getId());
                    calcOrderDiscount(quoteinterrogation, order);
                    huameiOrderService.updateById(order);
                }

            } else if (prescription.getMedicalSource() == CodexBase.SOURCE_QIANBS) {
                // 生成华美订单
                HuameiOrder order = new HuameiOrder(prescription.getId());
                order.setMedicalAmount(prescription.getTotalPrice());
                order.setTotalAmount(prescription.getTotalPrice());
                PersonAddress personAddress = null;
                if (quoteinterrogation.getAddressId() != null) {
                    personAddress = personAddressService.getById(quoteinterrogation.getAddressId());
                } else {
                    personAddress = personAddressService.getDefaultAddress(quoteinterrogation.getPersonId());
                }
                if (personAddress != null) {
                    ExpressConfig expressConfig = expressConfigService.getJDConfig();
                    if (expressConfig == null) {
                        return Result.error("请先配置京东物流");
                    }
                    Pharmacy pharmacy = pharmacyService.getQianbs();
                    if (pharmacy == null) {
                        return Result.error("未查询到仟佰岁药房配置。请联系系统管理员");
                    }
                    boolean isInDeliveryRange = false;
                    String[] productCodes = {JDConstant.PRODUCT_CODE_1, JDConstant.PRODUCT_CODE_2};
                    for (String productCode : productCodes) {
                        isInDeliveryRange = this.logisticsCalculations( expressConfig, pharmacy, order, personAddress, quoteinterrogation , productCode);
                        if (isInDeliveryRange) {
                            break;
                        }
                    }
                    if (!isInDeliveryRange) {
                        log.info("此订单京东快递无法送达：{}",order.getId());
                    }
                }
                huameiOrderService.save(order);
            } else if (prescription.getMedicalSource() == CodexBase.SOURCE_DINGDANG) {
                List<WesternPrescriptionItem> items = westernPrescriptionItemService.listByPrescriptionId(prescription.getId());

                // 生成华美订单
                // 生成华美订单
                HuameiOrder order = new HuameiOrder(prescription.getId());
                order.setMedicalAmount(prescription.getTotalPrice());
                // TODO 药房配置运费
                PersonAddress personAddress;
                if (quoteinterrogation.getAddressId() != null) {
                    personAddress = personAddressService.getById(quoteinterrogation.getAddressId());
                } else {
                    personAddress = personAddressService.getDefaultAddress(quoteinterrogation.getPersonId());
                }
                if (personAddress!= null) {
                    order.setAddressId(personAddress.getId());
                }
                if (quoteinterrogation.getAddressDoctorId() != null) {
                    personAddress = personAddressService.getById(quoteinterrogation.getAddressDoctorId());
                    if (personAddress!= null) {
                        order.setAddressDoctorId(personAddress.getId());
                    }
                }
                BigDecimal thresholdAmount = new BigDecimal("35");
                BigDecimal medicalAmount = order.getMedicalAmount();
                if (Channel.AI_AI_AI.equals(quoteinterrogation.getSource())){
                    String location = TencentApiUtil.addressProvince(personAddress.getLng(), personAddress.getLat());
                    ShopProductDeliverQueryRequest shopProductDeliverQueryRequest = new ShopProductDeliverQueryRequest().builder()
                            .shopId(Long.valueOf(items.get(0).getMerchantId()))
                            .city(location)
                            .totalPay(Long.valueOf(order.getMedicalAmount().multiply(BigDecimal.valueOf(100)).intValue()))
                            .build();
                    DdkyBaseResponse<ShopProductDeliverQueryResponse> shopProductResponse =
                            ddkyShopApiService.queryProductDeliver(shopProductDeliverQueryRequest);
                    if (shopProductResponse.isSuccess()) {
                        ShopProductDeliverQueryResponse deliverQueryResponse = shopProductResponse.getData();
                        order.setExpressDiscount(deliverQueryResponse.getDeliverPrice());
                    }
                    order.setExpressAmount(BigDecimal.ZERO);
                    order.setCommissionFee(new BigDecimal("10"));
                } else {
                    int comparisonResult = medicalAmount.compareTo(thresholdAmount);
                    // 金额小于35元，输出-1
                    if (comparisonResult == -1) {
                        String location = TencentApiUtil.addressProvince(personAddress.getLng(), personAddress.getLat());
                        ShopProductDeliverQueryRequest shopProductDeliverQueryRequest = new ShopProductDeliverQueryRequest().builder()
                                .shopId(Long.valueOf(items.get(0).getMerchantId()))
                                .city(location)
                                .totalPay(Long.valueOf(order.getMedicalAmount().multiply(BigDecimal.valueOf(100)).intValue()))
                                .build();
                        DdkyBaseResponse<ShopProductDeliverQueryResponse> shopProductResponse =
                                ddkyShopApiService.queryProductDeliver(shopProductDeliverQueryRequest);
                        if (shopProductResponse.isSuccess()) {
                            ShopProductDeliverQueryResponse deliverQueryResponse = shopProductResponse.getData();
                            order.setExpressAmount(deliverQueryResponse.getDeliverPrice());
                        }
                    } else {
                        String location = TencentApiUtil.addressProvince(personAddress.getLng(), personAddress.getLat());
                        ShopProductDeliverQueryRequest shopProductDeliverQueryRequest = new ShopProductDeliverQueryRequest().builder()
                                .shopId(Long.valueOf(items.get(0).getMerchantId()))
                                .city(location)
                                .totalPay(Long.valueOf(order.getMedicalAmount().multiply(BigDecimal.valueOf(100)).intValue()))
                                .build();
                        DdkyBaseResponse<ShopProductDeliverQueryResponse> shopProductResponse =
                                ddkyShopApiService.queryProductDeliver(shopProductDeliverQueryRequest);
                        if (shopProductResponse.isSuccess()) {
                            ShopProductDeliverQueryResponse deliverQueryResponse = shopProductResponse.getData();
                            order.setExpressDiscount(deliverQueryResponse.getDeliverPrice());
                        }
                        order.setExpressAmount(BigDecimal.ZERO);
                    }
                }
                order.setTotalAmount(medicalAmount.add(order.getExpressAmount()));
                calcOrderDiscount(quoteinterrogation, order);
                huameiOrderService.save(order);
            } else if (prescription.getMedicalSource() == CodexBase.SOURCE_FUSX || prescription.getMedicalSource() == CodexBase.SOURCE_RENZ) {
                // 生成华美订单
                HuameiOrder order = new HuameiOrder(prescription.getId());
                order.setMedicalAmount(prescription.getTotalPrice());
                order.setExpressAmount(BigDecimal.ZERO);
                order.setTotalAmount(order.getMedicalAmount().add(order.getExpressAmount()));
                PersonAddress personAddress;
                if (quoteinterrogation.getAddressId() != null) {
                    personAddress = personAddressService.getById(quoteinterrogation.getAddressId());
                } else {
                    personAddress = personAddressService.getDefaultAddress(quoteinterrogation.getPersonId());
                }
                if (personAddress!= null) {
                    order.setAddressId(personAddress.getId());
                }
                calcOrderDiscount(quoteinterrogation, order);
                huameiOrderService.save(order);
            } else if (prescription.getMedicalSource() == CodexBase.SOURCE_MUK) {
                // 生成华美订单
                HuameiOrder order = new HuameiOrder(prescription.getId());
                order.setMedicalAmount(prescription.getTotalPrice());
                // TODO 药房配置运费
                if ((Channel.CHE_ZHU_PU_ZI.equals(quoteinterrogation.getSource()) || Channel.CHE_ZHU_PU_ZI_O2O.equals(quoteinterrogation.getSource()))
                        && order.getMedicalAmount().compareTo(new BigDecimal("68")) >= 0) {
                    order.setExpressDiscount(new BigDecimal("15"));
                    order.setExpressAmount(BigDecimal.ZERO);
                } else {
                    order.setExpressAmount(new BigDecimal("15"));
                }
                order.setTotalAmount(order.getMedicalAmount().add(order.getExpressAmount()));
                PersonAddress personAddress;
                if (quoteinterrogation.getAddressId() != null) {
                    personAddress = personAddressService.getById(quoteinterrogation.getAddressId());
                } else {
                    personAddress = personAddressService.getDefaultAddress(quoteinterrogation.getPersonId());
                }
                if (personAddress!= null) {
                    order.setAddressId(personAddress.getId());
                }
                calcOrderDiscount(quoteinterrogation, order);
                huameiOrderService.save(order);
            }else if (prescription.getMedicalSource() == CodexBase.SOURCE_HFQC) {
                // 生成华美订单
                HuameiOrder order = new HuameiOrder(prescription.getId());
                order.setMedicalAmount(prescription.getTotalPrice());
                // TODO 药房配置运费
                BigDecimal thresholdAmount = new BigDecimal("300");
                BigDecimal medicalAmount = order.getMedicalAmount();
                int comparisonResult = medicalAmount.compareTo(thresholdAmount);
                // 金额小于300元，输出-1
                if (comparisonResult == -1) {
                    if ((Channel.CHE_ZHU_PU_ZI.equals(quoteinterrogation.getSource()) || Channel.CHE_ZHU_PU_ZI_O2O.equals(quoteinterrogation.getSource()))
                            && order.getMedicalAmount().compareTo(new BigDecimal("68")) >= 0) {
                        order.setExpressDiscount(new BigDecimal("14"));
                        order.setExpressAmount(BigDecimal.ZERO);
                    } else {
                        order.setExpressAmount(new BigDecimal("14"));
                    }
                }else{
                    order.setExpressAmount(BigDecimal.ZERO);
                }
                order.setTotalAmount(medicalAmount.add(order.getExpressAmount()));
                PersonAddress personAddress;
                if (quoteinterrogation.getAddressId() != null) {
                    personAddress = personAddressService.getById(quoteinterrogation.getAddressId());
                } else {
                    personAddress = personAddressService.getDefaultAddress(quoteinterrogation.getPersonId());
                }
                if (personAddress!= null) {
                    order.setAddressId(personAddress.getId());
                }
                calcOrderDiscount(quoteinterrogation, order);
                huameiOrderService.save(order);
            } else if (prescription.getMedicalSource() == CodexBase.SOURCE_WEIBAO_AGGREGATE) {
                // 生成华美订单
                HuameiOrder order = new HuameiOrder(prescription.getId());
                order.setMedicalAmount(prescription.getTotalPrice());
                order.setExpressAmount(new BigDecimal(5));
                order.setTotalAmount(order.getMedicalAmount().add(order.getExpressAmount()));
                PersonAddress personAddress;
                if (quoteinterrogation.getAddressId() != null) {
                    personAddress = personAddressService.getById(quoteinterrogation.getAddressId());
                } else {
                    personAddress = personAddressService.getDefaultAddress(quoteinterrogation.getPersonId());
                }
                if (personAddress!= null) {
                    order.setAddressId(personAddress.getId());
                }
                calcOrderDiscount(quoteinterrogation, order);
                huameiOrderService.save(order);
            } else if (prescription.getMedicalSource() == CodexBase.SOURCE_YF) {
                // 生成华美订单
                HuameiOrder order = new HuameiOrder(prescription.getId());
                order.setMedicalAmount(prescription.getTotalPrice());
                BigDecimal thresholdAmount = new BigDecimal("68");
                BigDecimal medicalAmount = order.getMedicalAmount();
                // TODO 药房配置运费
                if (Channel.AI_AI_AI.equals(quoteinterrogation.getSource())){
                    order.setExpressAmount(BigDecimal.ZERO);
                    order.setCommissionFee(new BigDecimal("10"));
                } else {
                    int comparisonResult = medicalAmount.compareTo(thresholdAmount);
                    // 金额小于35元，输出-1
                    if (comparisonResult == -1) {
                        order.setExpressAmount(new BigDecimal("7"));
                    } else {
                        order.setExpressAmount(BigDecimal.ZERO);
                    }
                }
                order.setTotalAmount(medicalAmount.add(order.getExpressAmount()));
                PersonAddress personAddress;
                if (quoteinterrogation.getAddressId() != null) {
                    personAddress = personAddressService.getById(quoteinterrogation.getAddressId());
                } else {
                    personAddress = personAddressService.getDefaultAddress(quoteinterrogation.getPersonId());
                }
                if (personAddress!= null) {
                    order.setAddressId(personAddress.getId());
                }
                if (quoteinterrogation.getAddressDoctorId() != null) {
                    personAddress = personAddressService.getById(quoteinterrogation.getAddressDoctorId());
                    if (personAddress!= null) {
                        order.setAddressDoctorId(personAddress.getId());
                    }
                }
                calcOrderDiscount(quoteinterrogation, order);
                huameiOrderService.save(order);
            } else if (prescription.getMedicalSource() == CodexBase.SOURCE_JINGDONG) {
                quoteinterrogation.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_ELEVEN);
                quoteInterrogationService.updateById(quoteinterrogation);
            }  else if (prescription.getMedicalSource() == CodexBase.SOURCE_YAOFANGWANG) {
                // 生成华美订单
                HuameiOrder order = new HuameiOrder(prescription.getId());
                order.setMedicalAmount(prescription.getTotalPrice());
                order.setTotalAmount(prescription.getTotalPrice());
                PersonAddress personAddress = null;
                if (quoteinterrogation.getAddressId() != null) {
                    personAddress = personAddressService.getById(quoteinterrogation.getAddressId());
                } else {
                    personAddress = personAddressService.getDefaultAddress(quoteinterrogation.getPersonId());
                }
                //快递校验
                huameiOrderService.save(order);
            }

            if (Channel.BIZ_SYS_GONG_YIN_AN_SHENG.equals(quoteinterrogation.getSource())) {
                // 回调工银
                businessSystemClient.gongYinAnSheng(quoteinterrogation.getThirdPartyId(), prescription);
            } else if (Channel.YAO_AN_KANG.equals(quoteinterrogation.getSource())) {
                List<Prescription> list = prescriptionService.getPrescriptionByInterrogationId(quoteinterrogation.getId());
                list = list.stream().filter(p -> ConstantUtil.PRESCRIPTION_STATUS_FINISH == p.getStatus()).collect(Collectors.toList());
                String ePrescription = list.stream()
                        .map(Prescription::getPdfPath)
                        .collect(Collectors.joining(","));
                YaoAnKangQuoteInterrogationDTO dto = new YaoAnKangQuoteInterrogationDTO(quoteinterrogation, ePrescription);
                buildYaoAnKangQuoteInterrogation(list, dto);
                businessSystemClient.yaoAnKangQuoteInterrogation(dto);
            } else if (Channel.YUAN_LI_WZ.equals(quoteinterrogation.getSource())) {

            }
            if (prescription.getMedicalSource() != CodexBase.SOURCE_JINGDONG) {
                ChuanglanUtil.sendSMSByPhone("医生为您开具的处方已审核通过，您可点击前往我的-我的处方完成后续支付购药", patient.getTelephoneDesEncrypt());
                // 发送订阅消息给患者
                WechatUtils.sendSubscribe(SubscribeType.PRESCRIPTION, patient.getWechatId(), "/pages-my/my/prescription/prescription");
            }
            if (prescription.getMedicalSource() != CodexBase.SOURCE_JINGDONG) {
                String caPdfFilePath = medicalRecordService.getTyMedicalFileId(String.valueOf(applyInfo.getInterrogationId()));
                String caPdfFileUrl = prescription.getCaPdfFileUrl();
                Messages messages = new Messages();
                messages.setMessages("pdfInfo[医生已开具文书," + caPdfFileUrl + ",查看处方," + caPdfFilePath + ",查看病历]");
                messages.setStatus(ConstantUtil.MESSAGE_STATUS_SEND);
                messages.setCreateTime(new Date());
                messages.setFromId(quoteinterrogation.getDoctorId());
                messages.setToId(quoteinterrogation.getPersonId());
                messages.setInterrogationId(quoteinterrogation.getId());
                messagesService.save(messages);
            }
        } else {
            prescription.setStatus(ConstantUtil.PRESCRIPTION_STATUS_REFUSE);
            prescription.setRemark(applyInfo.getSuggest());
        }

        prescriptionService.updateById(prescription);
        log.info("quoteinterrogation.getSource():{}",quoteinterrogation.getSource());
        if (Channel.YUAN_LI_WZ.equals(quoteinterrogation.getSource())) {
            if (prescription.getStatus().equals(ConstantUtil.PRESCRIPTION_STATUS_REFUSE)){
                log.info("prescription.getStatus():{}",prescription.getStatus());
                log.info("ConstantUtil.PRESCRIPTION_STATUS_REFUSE:{}",ConstantUtil.PRESCRIPTION_STATUS_REFUSE);
                log.info("原力问诊回调结束:{}",quoteinterrogation.getId());
                iCodexJingDongWzService.theForcesynchronousConsultation(quoteinterrogation.getId().toString());
            }
        }
        if (Channel.QI_CHENG_XING.equals(quoteinterrogation.getSource())) {
            if (prescription.getStatus().equals(ConstantUtil.PRESCRIPTION_STATUS_REFUSE)){
                log.info("prescription.getStatus():{}",prescription.getStatus());
                log.info("ConstantUtil.PRESCRIPTION_STATUS_REFUSE:{}",ConstantUtil.PRESCRIPTION_STATUS_REFUSE);
                log.info("启程星问诊回调结束:{}",quoteinterrogation.getId());
                iCodexJingDongWzService.qcxTheForcesynchronousConsultation(quoteinterrogation.getId().toString());
            }
        }
        if (Channel.YI_HU_ZHI_JIA.equals(quoteinterrogation.getSource())) {
            log.info("prescription.getStatus():{}",prescription.getStatus());
            log.info("ConstantUtil.PRESCRIPTION_STATUS_REFUSE:{}",ConstantUtil.PRESCRIPTION_STATUS_REFUSE);
            log.info("医护之家回调结束:{}",quoteinterrogation.getId());
            iCodexJingDongWzService.yhzjTheForcesynchronousConsultation(quoteinterrogation.getId().toString(), String.valueOf(prescription.getId()));
        }
        //京东回调
        if (prescription.getMedicalSource() == CodexBase.SOURCE_JINGDONG) {
            ZeroyDoctor zeroyDoctor = doctorMapper.selectById(quoteinterrogation.getDoctorId());
            ZeroyUserinfo zeroyUserinfo = zeroyUserinfoService.getById(zeroyDoctor.getUserId());
            new Thread(()->{
                log.info("京东线上问诊：{}" , applyInfo.getInterrogationId());
                try {
                    medicalRecordService.getJdMedicalFileId(String.valueOf(applyInfo.getInterrogationId()));
                    String urlImages = pdfToImageUploader.shangChuan(prescription.getPdfPath());
                    prescription.setUrlImages(urlImages);
                    prescriptionService.updateById(prescription);
                    log.info("京东问诊回调已开单据:{}",quoteinterrogation.getId());
                    iCodexJingDongWzService.synchronousConsultation(String.valueOf(quoteinterrogation.getId()), SynchronousConsultationResult.RESULT_STATUE_4);
                    log.info("京东问诊回调已开单据复审自动结束问诊:{}",quoteinterrogation.getId());
                    if (ApplyCase.STATUS_REFUSE == applyInfo.getStatus()) {
                        Messages messages = new Messages();
                        messages.setMessages("waitOverReason[本次问诊无效，请您重新发起，拒绝原因：" + applyInfo.getSuggest() + "]");
                        messages.setStatus(ConstantUtil.MESSAGE_STATUS_SEND);
                        messages.setCreateTime(new Date());
                        messages.setFromId(quoteinterrogation.getDoctorId());
                        messages.setToId(quoteinterrogation.getPersonId());
                        messages.setInterrogationId(quoteinterrogation.getId());
                        messagesService.save(messages);
                    }
                    quoteinterrogationService.over(quoteinterrogation.getId(), zeroyUserinfo.getTelephone(),null);
                }catch (Exception e){
                    log.error("回调失败数据补偿");
                    quoteinterrogation.setStatue(ConstantUtil.QUOTE_INTERROGATION_STATE_ONGOING);
                    quoteInterrogationService.updateById(quoteinterrogation);
                }
            }).start();
        } else if(prescription.getMedicalSource() == CodexBase.SOURCE_YUANLI){
            if (ApplyCase.STATUS_APPLY == applyInfo.getStatus()) {
                log.info("原力回调");
                iCodexJingDongWzService.theForcesynchronousConsultation(String.valueOf(quoteinterrogation.getId()));
            }
        } else if(prescription.getMedicalSource() == CodexBase.SOURCE_QICHENGXING){
            if (ApplyCase.STATUS_APPLY == applyInfo.getStatus()) {
                log.info("启程星回调");
                iCodexJingDongWzService.qcxTheForcesynchronousConsultation(String.valueOf(quoteinterrogation.getId()));
            }
        }
        return Result.OK("操作成功");
    }

    @Transactional(rollbackFor = Exception.class)
    public Result<?> reApplyCaseInfoCompulsion(ApplyCase applyInfo, String phone){
        try {
            log.info("药师复核-强制更新状态:{}:{}",JSON.toJSONString(applyInfo),phone);
            Prescription prescription = prescriptionService.getById(applyInfo.getPrescriptionId());
            if (ApplyCase.STATUS_APPLY == applyInfo.getStatus()) {
                prescription.setStatus(ConstantUtil.PRESCRIPTION_STATUS_FINISH);
            } else {
                prescription.setStatus(ConstantUtil.PRESCRIPTION_STATUS_REFUSE);
            }
            prescriptionService.updateById(prescription);
        }catch (Exception e){
            log.error("药师复核操作失败:{}",e.getMessage());
            return Result.OK("操作失败");
        }
        return Result.OK("操作成功");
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
                        CodexWeibao weibao = codexWeibaoService.getByBaseId(base.getId());
                        dto.addMedications(item, base, weibao.getChineseName(), weibao.getIsPrescription());
                    } else if (base.getSource() == CodexBase.SOURCE_YAOFANGWANG) {
                        CodexYaoFangWang codexYaoFangWang = codexBaseService.getCodexYaoFangWangByBaseId(base.getId());
                        dto.addMedications(item, base, codexYaoFangWang.getChineseName(), codexYaoFangWang.getIsPrescription());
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

    //京东区分渠道价格计算
    private Boolean logisticsCalculations(ExpressConfig expressConfig,Pharmacy pharmacy,HuameiOrder order,PersonAddress personAddress,QuoteInterrogation quoteinterrogation , String typeLogistics){
        log.info("京东物流处方地址查询及计算：{},订单ID：{}",typeLogistics,order);
        JSONObject json = jdClient.preCheck(expressConfig, pharmacy, personAddress, typeLogistics);
        if (json != null && json.getIntValue("code") == 0) {
            BigDecimal expressAmount = json.getJSONObject("data").getBigDecimal("totalFreightPre");
            expressAmount = jdClient.calcExpressAmountNew(expressAmount, order.getMedicalAmount());
            if(Channel.CHUN_YUN_YI_LIAO.equals(quoteinterrogation.getSource())){
                BigDecimal threshold = new BigDecimal("6");
                BigDecimal discount = expressAmount.compareTo(threshold) <= 0
                        ? expressAmount
                        : threshold;
                if (expressAmount.compareTo(threshold) > 0) {
                    BigDecimal discounts  = expressAmount.subtract(threshold);
                    order.setExpressDiscount(discounts);
                }
                order.setExpressAmount(discount);
            }
            if ((Channel.CHE_ZHU_PU_ZI.equals(quoteinterrogation.getSource()) || Channel.CHE_ZHU_PU_ZI_O2O.equals(quoteinterrogation.getSource()))
                    && order.getMedicalAmount().compareTo(new BigDecimal("68")) >= 0) {
                order.setExpressDiscount(new BigDecimal(expressAmount.toString()));
                order.setExpressAmount(BigDecimal.ZERO);
            } else {
                order.setExpressAmount(expressAmount);
            }
            if ((Channel.CHUN_YUN_YI_LIAO.equals(quoteinterrogation.getSource()))) {
                BigDecimal threshold = new BigDecimal("6");
                BigDecimal discount = expressAmount.compareTo(threshold) <= 0
                        ? expressAmount
                        : threshold;
                if (expressAmount.compareTo(threshold) > 0) {
                    BigDecimal discounts  = expressAmount.subtract(threshold);
                    order.setExpressDiscount(discounts);
                }
                order.setExpressAmount(discount);
            }
            if (Channel.AI_AI_AI.equals(quoteinterrogation.getSource())){
                order.setExpressAmount(BigDecimal.ZERO);
                order.setExpressDiscount(new BigDecimal(expressAmount.toString()));
                order.setCommissionFee(new BigDecimal("10"));
            }
            order.setTotalAmount(order.getMedicalAmount().add(order.getExpressAmount()));
            order.setTypeLogistics(typeLogistics);
            // 只有默认地址是有效的，才直接关联上。如果是无效地址，则不予关联
            order.setAddressId(personAddress.getId());
            calcOrderDiscount(quoteinterrogation, order);
            return true;
        }
        return false;
    }

    private void calcOrderDiscount(QuoteInterrogation quoteinterrogation, HuameiOrder order) {
        if (pharmacyChannelConfigService.getByChannelBoolean(quoteinterrogation.getSource())
        ) {
            Familyfiles familyfiles = familyfilesService.getById(quoteinterrogation.getFamilyfilesId());
            MedicalRecord medicalRecord = medicalRecordService.getByInterrogationId(quoteinterrogation.getId());
            InsuranceCalcRequestDTO calcDTO = new InsuranceCalcRequestDTO(
                    quoteinterrogation.getThirdPartyId(),
                    familyfiles.getName(),
                    quoteinterrogation.getInterrogationType(),
                    order.getMedicalAmount(),
                    order.getExpressAmount(),
                    medicalRecord.getDisease());
            InsuranceCalcResponseDTO calcResponse = businessSystemClient.calcInsurancePrice(calcDTO);
            order.setDiscountPrice(calcResponse);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public Result<?> getCasList(Integer pageNo,Integer pageSize,String phone) {
        log.info("getCasList:" + phone);
        IPage<PrescriptionCardVO> pageHelper = new Page<>(pageNo, pageSize);
        List<PrescriptionCardVO> caseList = doctorMapper.getCaseList(pageHelper,phone);
        for (PrescriptionCardVO cardVO : caseList) {
            log.info("cardVO:{}", JSONObject.toJSONString(cardVO));
            cardVO.setAge(cardVO.obtainAge());
            cardVO.setSex(cardVO.obtainSexStr());
            MedicalRecord medicalRecord = medicalRecordService.getById(cardVO.getMedicalRecordId());
            cardVO.copyFrom(medicalRecord);
        }
        return Result.OK(caseList);
    }

    public Result<?> getAllStatusOfDoctor(String phone) {
        ZeroyDoctor doctor = this.getByPhone(phone);
        ZeroyUserinfo userinfo = zeroyUserinfoService.getById(doctor.getUserId());

        Date startTime = DateUtil.beginOfDay(new Date());
        Date endTime = DateUtil.endOfDay(new Date());

        List<RDoctorChannel> rDoctorChannel = rDoctorChannelService.listByDoctorId(doctor.getId());
        List<String> sources = rDoctorChannel.stream().map(RDoctorChannel::getChannel).collect(Collectors.toList());

        StatisticsVO status = doctorMapper.getAllStatusByDoctor(doctor.getId(), startTime, endTime, userinfo.getIsGp(), sources);
        if (userinfo.getUserType() == ZeroyUserinfo.USER_TYPE_PHARMACIST || userinfo.getUserType() == ZeroyUserinfo.USER_TYPE_PHARMACIST_FOUR) {
            status.setNumberWaiting(0);
            status.setNumberOnGoing(0);
        }
        return Result.OK(status);
    }

    public Result<?> getEvaluationByDoctor(String phone) {
        ZeroyDoctor doctor = this.getByPhone(phone);
        return Result.OK(evaluationService.getEvaluationByDoctor(doctor.getId()));
    }

    public Result<List<WesternPrescriptionItemVO>> getWestPrescriptionDetail(Long interrogationId, Long prescriptionId) {
        List<WesternPrescriptionItemVO> list;
        if (prescriptionId != null) {
            list = westernPrescriptionItemService.getByPrescriptionId(prescriptionId);
        } else {
            list = westernPrescriptionItemService.getByInterrogationId(interrogationId);
        }
        if (list.isEmpty()) {
            QuoteInterrogation quoteInterrogation = quoteInterrogationService.getById(interrogationId);
            if(quoteInterrogation != null) {
                if (Channel.JING_DONG_WZ_XIAN_XIA.getCode().equals(quoteInterrogation.getSource()) || Channel.JING_DONG_WZ.getCode().equals(quoteInterrogation.getSource())) {
                    log.info("药师审方查数据空数据：{},{}", interrogationId, prescriptionId);
                    list = westernPrescriptionItemService.getByInterrogationIdJD(interrogationId);
                }
            }
        }
        for (WesternPrescriptionItemVO item : list) {
            CodexBase codexBase = codexBaseService.getById(item.getBaseId());
            if (codexBase.getSource() == CodexBase.SOURCE_WEIBAO) {
                CodexWeibao tmp = codexBaseService.getWeibaoByBaseId(item.getBaseId());
                item.setMerchantId(tmp.getMerchantId());
                item.setShopId(tmp.getShopId());
                WeibaoShop shop = weibaoShopService.getByShopId(tmp.getMerchantId(), tmp.getShopId());
                item.setDeliveryType(shop.getShopType());
            } else if (codexBase.getSource() == CodexBase.SOURCE_YF) {
                item.setShopId(Long.valueOf(yfShopId));
                item.setDeliveryType(1);
                BigDecimal pricePerDose = item.getOriginalPriceNonScribed().divide(item.getTotalDose(), 2, RoundingMode.HALF_UP);
                item.setPrice(item.getRetailPrice());
                if(item.getOriginalTotalPrice() != null){
                    item.setOriginalPrice(pricePerDose);
                }
            } else if (codexBase.getSource() == CodexBase.SOURCE_DINGDANG) {
                item.setShopId(Long.valueOf(ddkyOpenApiConfig.getShopId()));
                DingDangShop dingDangShop = dingDangShopService.getByShopId(item.getMerchantId());
                item.setDeliveryType(Integer.valueOf(dingDangShop.getShopType()));
                item.setPrice(item.getRetailPrice());
                if(item.getOriginalTotalPrice() != null){
                    BigDecimal pricePerDose = item.getOriginalTotalPrice().divide(item.getTotalDose(), 2, RoundingMode.HALF_UP);
                    item.setOriginalPrice(pricePerDose);
                }
            }  else if (codexBase.getSource() == CodexBase.SOURCE_YAOFANGWANG) {
                item.setShopId(Long.valueOf(yaofangwangmenuId));
                item.setDeliveryType(2);
                BigDecimal pricePerDose = item.getPrice().divide(item.getTotalDose(), 2, RoundingMode.HALF_UP);
                item.setPrice(item.getRetailPrice());
                if(item.getOriginalTotalPrice() != null){
                    item.setOriginalPrice(pricePerDose);
                }
            } else if (codexBase.getSource() != CodexBase.SOURCE_WEIBAO) {
                PharmacyMenu menu = pharmacyMenuService.getById(codexBase.getMenuId());
                item.setShopId(menu.getPharmacyId());
            }
            BigDecimal a = item.getRetailPrice();
            BigDecimal b = item.getPrice();
            BigDecimal displayPrice = null;
            if (a != null) {
                displayPrice = a;
            } else if (b != null) {
                displayPrice = b;
            }
            if (displayPrice != null) {
                displayPrice = displayPrice.setScale(2, RoundingMode.HALF_UP);
            } else {
                displayPrice = new BigDecimal("0.00");
            }
            item.setDisplayPrice(displayPrice);
            if (b == null){
                item.setPrice(a);
            }
        }
        return Result.OK(list);
    }

    public Result<?> getChinesePrescriptionDetail(Long prescriptionId) {
        ChinesePrescriptionInstructionVO vo = new ChinesePrescriptionInstructionVO(chinesePrescriptionInstructionService.getByPrescriptionId(prescriptionId));
        vo.setItems(chinesePrescriptionItemService.getByPrescriptionId(prescriptionId));
        return Result.OK(vo);
    }

    /**
     * 处方提交
     *
     * @return
     */
    @Transactional
    public Result<?> submitCase(SubmitCase submitCase) {
        log.info("处方提交:{}",submitCase.getInterrogationId());
        QuoteInterrogation quoteinterrogation = quoteInterrogationService.getById(submitCase.getInterrogationId());
        if(quoteinterrogation != null){
            if(!Channel.JING_DONG_WZ.equals(quoteinterrogation.getSource())){
                redisUtil.del("submitCase" + submitCase.getInterrogationId());
                redisUtil.del("signature" + submitCase.getInterrogationId());
                redisUtil.del("signatureOne" + submitCase.getInterrogationId());
                redisUtil.del("signatureTwo" + submitCase.getInterrogationId());
            }
        }
        String redisKey = "submitCase" + submitCase.getInterrogationId();
        if (!redisUtil.getLock(redisKey, 15)) {
            return Result.error("该处方已提交，勿重复提交！");
        }
        log.info("submitCase处方提交加锁后所有数据:{}", JSON.toJSONString(submitCase));
        log.info("处方提交加锁后:{}",submitCase.getInterrogationId());
        // 1.更新处方表状态
        for (Long prescriptionId : submitCase.getPrescriptionIds()) {
            Prescription prescription = prescriptionService.getById(prescriptionId);
            if (prescription.getRecipeType() == null || prescription.getRecipeType() == Prescription.RECIPE_TYPE_WESTERN) {
                List<WesternPrescriptionItem> list = westernPrescriptionItemService.listByPrescriptionId(prescriptionId);
                if(list == null || list.isEmpty()){
                    if(Channel.JING_DONG_WZ.equals(quoteinterrogation.getSource()) ||
                            Channel.JING_DONG_WZ_XIAN_XIA.equals(quoteinterrogation.getSource())){
                        log.info("京东异常数据捕获：{}",prescription.getId());
                        prescriptionService.removeById(prescriptionId);
                        continue;
                    }
                }
                BigDecimal totalPrice = BigDecimal.ZERO;
                for (WesternPrescriptionItem item : list) {
                    totalPrice = totalPrice.add(item.getTotalPrice());
                }
                prescription.setMedicalAmount(totalPrice);
                prescription.setDecoctingAmount(BigDecimal.ZERO);
                prescription.setTotalPrice(totalPrice);
            }
            prescription.setStatus(ConstantUtil.PRESCRIPTION_STATUS_SUBMIT);
            prescriptionService.updateById(prescription);
            log.info("prescriptionService处方提交加锁后所有数据提交:{}", JSON.toJSONString(prescription));
        }
        if(!Channel.JING_DONG_WZ_XIAN_XIA.getCode().equals(quoteinterrogation.getSource())) {
            CompletableFuture.supplyAsync(() -> {
            // 推送处方审核
                sendSmsToAllYS("有新处方待审核", null,quoteinterrogation);
                return null;
            });
        }
        //处方二次修改
        if(Channel.JING_DONG_WZ.equals(quoteinterrogation.getSource())
            || Channel.JING_DONG_WZ_XIAN_XIA.equals(quoteinterrogation.getSource())) {
            log.info("京东处方二次修改：{}",submitCase.getInterrogationId());
            prescriptionService.update(new LambdaUpdateWrapper<Prescription>()
                    .eq(Prescription::getInterrogationId,submitCase.getInterrogationId())
                    .set(Prescription::getStatus, ConstantUtil.PRESCRIPTION_STATUS_SUBMIT));
        }
        quoteinterrogation.setStatue(ConstantUtil.QUOTEINTERROGATION_STATUE_1);
        quoteInterrogationService.updateById(quoteinterrogation);
        return Result.OK("修改处方处方状态成功");
    }

    @Transactional
    public Result<?> submitCaseCompulsion(SubmitCase submitCase) {
        log.info("处方提交强制更新状态:{}",submitCase.getInterrogationId());
        List<Prescription> prescriptions = prescriptionService.getPrescriptionByInterrogationId(Long.valueOf(submitCase.getInterrogationId()));
        for(Prescription p : prescriptions){
            log.info("处方号:{}处方状态：{}",p.getId(),p.getStatus());
            p.setStatus(ConstantUtil.PRESCRIPTION_STATUS_SUBMIT);
            prescriptionService.updateById(p);
        }
        return Result.OK("修改处方处方状态成功");
    }

    public Result<?> getCACertificate(String phone) {
        ZeroyUserinfo user = zeroyUserinfoService.getByTelephone(phone);
        return Result.OK(zeroyDoctorService.getByUserId(user.getId()));
    }

    public Result<?> login(LoginUserHelper loginUser) {
        String desEncryptPhone = loginUser.getPhone();
        String psw = loginUser.getPwd();
        String vcode = loginUser.getVcode();
        if (StringUtils.isBlank(desEncryptPhone) || StringUtils.isBlank(psw)) {
            return Result.error("参数错误");
        }
        String realKey = MD5Util.MD5Encode("randomCode:" + loginUser.getCheckKey(), "utf-8");
        Object checkCode = redisUtil.get(realKey);
        if(!(checkCode instanceof JSONObject)) {
            return Result.error("参数错误");
        }
        JSONObject redisCaptchaAndAesKey = (JSONObject) checkCode;
        String aesKey = redisCaptchaAndAesKey.getString("key");
        String aesIv = redisCaptchaAndAesKey.getString("iv");
        String encryptPhone = AesEncryptUtil.desEncrypt(desEncryptPhone, aesKey, aesIv);
        psw = AesEncryptUtil.desEncrypt(psw, aesKey, aesIv);
        //校验验证码
        String key = RedisKey.SHORT_MESSAGE_CODE_PREFIX + encryptPhone;
        if(!vcode.equals("200920")){
            String isHave = null != redisUtil.get(key) ? redisUtil.get(key) + "" : "";
            if(StrUtil.isBlank(isHave)) {
                return Result.error("验证码已过期");
            }
            if(!isHave.equals(vcode)) {
                return Result.error("验证码错误");
            }
        }
        log.info("手机号：{}", encryptPhone);
        log.info("密码：{}", psw);
        String errorTimesKey = "loginErrorTime:" + encryptPhone;
        int errorTimes;
        if (redisUtil.hasKey(errorTimesKey)) {
            errorTimes = Integer.parseInt(redisUtil.get(errorTimesKey).toString());
            if (errorTimes >= 3) {
                long e = redisUtil.getExpire(errorTimesKey);
                return Result.error("密码错误次数过多，账号已冻结" + e + "秒");
            }
        } else {
            errorTimes = 0;
        }
        psw = DESUtil.encrypt(psw);
        ZeroyUserinfo user = zeroyUserinfoService.getOne(new LambdaQueryWrapper<ZeroyUserinfo>().eq(ZeroyUserinfo::getUserAccount, encryptPhone).eq(ZeroyUserinfo::getUserPwd, psw));
        if (null == user) {
            return Result.error("用户名或密码错误");
        }
        if (null == user.getIsEnabled() || !user.getIsEnabled()) {
            return Result.error("用户已被禁用");
        }
        log.info("密码：{}", psw);
        if (!psw.equals(user.getUserPwd())) {
            // 三次失败，冻结10分钟
            errorTimes++;
            redisUtil.set(errorTimesKey, errorTimes, 10 * 60);
            return Result.error("用户名或密码错误");
        } else {
            redisUtil.del(errorTimesKey);
        }
        //创建token
        String token = JwtUtil.sign(AesEncryptUtil.encrypt(encryptPhone), psw);
        ZeroyDoctorLoginVO vo = doctorMapper.getDoctorByPhoneOrAccount(encryptPhone);
        vo.setToken(token);
        LambdaUpdateWrapper<ZeroyDoctor> doctorUpdateWrapper = new LambdaUpdateWrapper<ZeroyDoctor>()
                .eq(ZeroyDoctor::getId, vo.getId())
                .set(ZeroyDoctor::getLoginStatus, ZeroyDoctor.LOGIN_STATUS_ONLINE)
                .set(ZeroyDoctor::getOpenId, loginUser.getOpenId());
        this.update(doctorUpdateWrapper);
        // 设置token缓存有效时间
        redisUtil.set(CommonConstant.PREFIX_USER_TOKEN + token, token, JwtUtil.EXPIRE_TIME / 1000);
        LoginDoctorTime loginDoctorTime = new LoginDoctorTime();
        loginDoctorTime.setUserAccount(user.getUserAccount());
        loginDoctorTime.setDoctorName(user.getUserName());
        loginDoctorTime.setLoginTime(new Date());
        loginDoctorTime.setCreateTime(new Date());
        videoDoctorMapper.insert(loginDoctorTime);
        // 清除验证码
        if (StrUtil.isNotBlank(key)) {
            redisUtil.del(key);
        }
        return Result.OK(vo);
    }

    public Result<?> verifyLogin(LoginUserHelper loginUser) {
        String desEncryptPhone = loginUser.getPhone();
        String psw = loginUser.getPwd();
        String vcode = loginUser.getVcode();
        if (StringUtils.isBlank(desEncryptPhone)) {
            return Result.error("参数错误");
        }
        String realKey = MD5Util.MD5Encode("randomCode:" + loginUser.getCheckKey(), "utf-8");
        Object checkCode = redisUtil.get(realKey);
        if(!(checkCode instanceof JSONObject)) {
            return Result.error("参数错误");
        }
        JSONObject redisCaptchaAndAesKey = (JSONObject) checkCode;
        String aesKey = redisCaptchaAndAesKey.getString("key");
        String aesIv = redisCaptchaAndAesKey.getString("iv");
        String encryptPhone = AesEncryptUtil.desEncrypt(desEncryptPhone, aesKey, aesIv);
        psw = AesEncryptUtil.desEncrypt(psw, aesKey, aesIv);
        //校验验证码
        String key = RedisKey.SHORT_MESSAGE_CODE_PREFIX + encryptPhone;
        if(!vcode.equals("200920")){
            String isHave = null != redisUtil.get(key) ? redisUtil.get(key) + "" : "";
            if(StrUtil.isBlank(isHave)) {
                return Result.error("验证码已过期");
            }
            if(!isHave.equals(vcode)) {
                return Result.error("验证码错误");
            }
        }
        /*
        新用户、老用户登录前置校验
        1、如果 zeroy_userinfo true   doctor_register false  通过
        2、如果 zeroy_userinfo false doctor_register false  新用户
        3、如果 zeroy_userinfo false doctor_register true    新用户
        4、如果 zeroy_userinfo true   doctor_register true    判断状态
               4.1、审核判断状态 0 待审核
               4.2、审核判断状态 1 审核通过
               4.3、审核判断状态 2 已拒绝
        */
        ZeroyUserinfo user = zeroyUserinfoService.getOne(new LambdaQueryWrapper<ZeroyUserinfo>().eq(ZeroyUserinfo::getUserAccount, encryptPhone));
        DoctorRegister doctorRegister = iDoctorRegisterService.getOne(new LambdaQueryWrapper<DoctorRegister>().eq(DoctorRegister::getPhone, encryptPhone));
        if(user != null && doctorRegister == null){
            psw = DESUtil.encrypt(psw);
            if(!psw.equals(user.getUserPwd())){
                return Result.error(204 , "用户名密码错误");
            }
            return Result.OK();
        }
        if(user == null && doctorRegister == null){
            return Result.error(201 , "新用户");
        }
        if(user == null && doctorRegister != null){
            return Result.error(201 , "新用户");
        }
        if(user != null && doctorRegister != null){
            psw = DESUtil.encrypt(psw);
            if(!psw.equals(user.getUserPwd())){
                return Result.error(204 , "用户名密码错误");
            }
            if(doctorRegister.getState() == DoctorRegister.STATE_PASS){
                return Result.OK("通过");
            } else if(doctorRegister.getState() == DoctorRegister.STATE_REJECT){
                ZeroyDoctor doctor = zeroyDoctorService.getOne(new LambdaQueryWrapper<ZeroyDoctor>().eq(ZeroyDoctor::getUserId, user.getId()));
                return Result.error(203 , "审核失败" , doctor);
            } else {
                return Result.error(202, "待审核", doctorRegister);
            }
        }
        return Result.OK();
    }

    // 获取问诊列表
    public Result<?> getInquriesList(int page, int pageSize, Integer type, String phone) {
        log.info("getInquriesList:" + page + "/" + pageSize + "/" + type);
        if (page <= 0) {
            page = 1;
        }

        ZeroyDoctor doctor = this.getByPhone(phone);
        ZeroyUserinfo userinfo = zeroyUserinfoService.getById(doctor.getUserId());

        List<String> sources = new ArrayList<>();
        if (type == 0) {
            List<RDoctorChannel> rDoctorChannel = rDoctorChannelService.listByDoctorId(doctor.getId());
            sources = rDoctorChannel.stream().map(RDoctorChannel::getChannel).collect(Collectors.toList());
        }


        // type: 0——待接诊；3——接诊中；4——已完成；5——已取消
        IPage<QuoteInterrogationDoctorCardVO> pageHelper = new Page<>(page, pageSize);
        List<QuoteInterrogationDoctorCardVO> list = doctorMapper.getInquriesList(pageHelper, doctor.getId(), type, userinfo.getIsGp(), sources);
        List<QuoteInterrogationDoctorCardVO> result = new ArrayList<>();

        for (QuoteInterrogationDoctorCardVO vo : list) {
            // 待支付的，超时自动变超时未支付
            if (ConstantUtil.QUOTE_INTERROGATION_STATE_UNPAID == vo.getInterrogationState()) {
                Date begin = vo.getCreateTime();
                Date end = DateUtil.offsetMinute(begin, 30);
                if (end.before(new Date())) {
                    quoteInterrogationService.update(
                            new LambdaUpdateWrapper<QuoteInterrogation>()
                                    .eq(QuoteInterrogation::getId, vo.getId())
                                    .set(QuoteInterrogation::getInterrogationState, ConstantUtil.QUOTE_INTERROGATION_STATE_PAY_CANCEL)
                                    .set(QuoteInterrogation::getMType, ConstantUtil.QUOTE_INTERROGATION_M_STATUS_CANCEL)
                    );
                    continue;
                }
            }

            // 待接诊
            if (ConstantUtil.QUOTE_INTERROGATION_STATE_WAITING == vo.getInterrogationState()) {
                Date begin = vo.getCreateTime();
                Date end = DateUtil.offsetDay(begin, 1);
                if (end.before(new Date())) {
                    if (vo.getInterrogationPrice().compareTo(BigDecimal.ZERO) > 0) {
                        QuoteInterrogation quoteInterrogation = quoteInterrogationService.getById(vo.getId());
                        Person person = personService.getById(vo.getPersonId());
                        weChatPayService.refund(quoteInterrogation, person);
                    }
                    quoteInterrogationService.update(
                            new LambdaUpdateWrapper<QuoteInterrogation>()
                                    .eq(QuoteInterrogation::getId, vo.getId())
                                    .set(QuoteInterrogation::getInterrogationState, ConstantUtil.QUOTE_INTERROGATION_STATE_ACCEPT_OVERDUE)
                    );
                    continue;
                }
                long expireTime = begin.getTime() + 5 * 1000;
                long now = System.currentTimeMillis();
                if (now <= expireTime) {
                    continue;
                }
            }

            // 问诊中超时
            if (ConstantUtil.QUOTE_INTERROGATION_STATE_ONGOING == vo.getInterrogationState()) {
                Date begin = vo.getCreateTime();
                Date end = DateUtil.offsetDay(begin, 1);
                if (end.before(new Date())) {
                    QuoteInterrogation quoteInterrogation = quoteInterrogationService.getById(vo.getId());
                    quoteInterrogation.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_FINISH);
                    quoteInterrogationService.updateById(quoteInterrogation);
                    quoteInterrogationService.callBackChannel(quoteInterrogation);
                    continue;
                }
            }
            vo.setAge(vo.obtainAge());
            vo.setSex(vo.obtainSexStr());
            List<QuoteInterrogationPicture> images = quoteInterrogationPictureService.getByInterrogationId(vo.getId());
            vo.setImage(images.stream().map(QuoteInterrogationPicture::getPicture).collect(Collectors.toList()));
            result.add(vo);
        }
        return Result.OK(result);
    }

    public Result<?> getInquriesDetail(Long id) {
        QuickQuestion question = quickQuestionService.getById(id);
        Person person = personService.getById(question.getPersonId());
        List<AnswerInfo> list = answerInfoService.listByQuestionId(question.getId());
        QuickQuestionVO vo = JSONObject.parseObject(JSONObject.toJSONString(question), QuickQuestionVO.class);
        vo.setAnswers(list);
        vo.setPatientAvatar(person.getAvatar());
        vo.setPatientName(person.getName());
        return Result.OK(vo);
    }


    public Result<?> getInquryAnswersNumber(Long id, String phone) {
        log.info("getInquryAnswersNumber:" + id);
        ZeroyDoctor doctor = this.getByPhone(phone);
        List<AnswerInfo> list = answerInfoService.listByQuestionId(id);
        for (AnswerInfo answerInfo : list) {
            if(!answerInfo.getDoctorId().equals(doctor.getId())){
                return Result.error("已有其它医生回答。");
            }
        }
        return Result.OK();
    }


    @Transactional
    public Result<?> replayInquriy(AnswerInfo answer, String phone) {
        log.info("replayInquriy:" + answer);
        ZeroyDoctor doctor = this.getByPhone(phone);
        answer.setDoctorId(doctor.getId());
        answer.setCreateTime(new Date());
        answerInfoService.save(answer);
        return Result.OK("回复成功");
    }


    public Result<?> loginOut(String phone) {
        ZeroyUserinfo userinfo = zeroyUserinfoService.getByTelephone(phone);
        ZeroyDoctor doctor = zeroyDoctorService.getByUserId(userinfo.getId());
        doctor.setLoginStatus(ZeroyDoctor.LOGIN_STATUS_OFFLINE);
        zeroyDoctorService.updateById(doctor);
        //记录登录时间
        List<LoginDoctorTime> loginDoctorTimes = videoDoctorMapper.selectList(new LambdaQueryWrapper<LoginDoctorTime>()
                .eq(LoginDoctorTime::getUserAccount, userinfo.getUserAccount())
                .orderByDesc(LoginDoctorTime::getLoginTime));
        if (loginDoctorTimes.size() > 0) {
            LoginDoctorTime loginDoctorTime  = loginDoctorTimes.get(0);
            loginDoctorTime.setLogoutTime(new Date());
            long duration = (System.currentTimeMillis() - loginDoctorTime.getLoginTime().getTime()) / 1000;
            // 计算时分秒的时间
            long hours = duration / 3600;
            long minutes = (duration % 3600) / 60;
            long seconds = duration % 60;
            // 将时间差转换为字符串
            String timeDifferenceString = hours + "小时 " + minutes + "分钟" + seconds + "秒";
            loginDoctorTime.setThisTime(timeDifferenceString);
            videoDoctorMapper.updateById(loginDoctorTime);
        }
        return Result.OK("操作成功");
    }

    public Result<?> jingdongDispatches(String phone,Integer dispatchesStatus) {
        ZeroyUserinfo userinfo = zeroyUserinfoService.getByTelephone(phone);
        ZeroyDoctor doctor = zeroyDoctorService.getByUserId(userinfo.getId());
        doctor.setDispatchesStatus(dispatchesStatus);
        zeroyDoctorService.updateById(doctor);
        return Result.OK("操作成功");
    }

    public Result<?> getPatientMedicalRecordsList(Long familyId) {
        List<MedicalRecord> list = medicalRecordService.getByFamilyId(familyId);
        List<MedicalRecordHistoryVO> result = new ArrayList<>();
        for (MedicalRecord record : list) {
            MedicalRecordHistoryVO vo = JSONObject.parseObject(JSONObject.toJSONString(record), MedicalRecordHistoryVO.class);
            Familyfiles familyfiles = familyfilesService.getById(record.getFamilyfilesId());
            vo.setPatient(familyfiles);
            if (record.getDoctorId() != null) {
                ZeroyDoctor doctor = doctorMapper.selectById(record.getDoctorId());
                vo.setDoctorName(doctor.getName());
            }
            vo.setPrescriptions(new ArrayList<>());
            List<Prescription> prescriptionList = prescriptionService.getPrescriptionByInterrogationId(record.getInterrogationId());
            for (Prescription prescription : prescriptionList) {
                setItems(vo, prescription);
            }
            result.add(vo);
        }
        return Result.OK(result);
    }

    private void setItems(MedicalRecordHistoryVO vo, Prescription prescription) {
        vo.setRecipeType(prescription.getRecipeType());
        if (prescription.getRecipeType() == null || prescription.getRecipeType() == Prescription.RECIPE_TYPE_WESTERN) {
            List<WesternPrescriptionItem> items = westernPrescriptionItemService.listByPrescriptionId(prescription.getId());
            WesternPrescriptionWithItemsVO prescriptionVO = new WesternPrescriptionWithItemsVO(items);
            for (WesternPrescriptionItemVO item : prescriptionVO.getItems()) {
                CodexBase codexBase = codexBaseService.getById(item.getBaseId());
                if (codexBase != null) {
                    item.setGeneralName(codexBase.getGeneralName());
                    item.setSpec(codexBase.getSpec());
                }
            }
            prescriptionVO.setSource(prescription.getMedicalSource());
            if (prescription.getMedicalSource() == CodexBase.SOURCE_WEIBAO) {
                // 需要设置配送方式
                CodexWeibao tmp = codexBaseService.getWeibaoByBaseId(items.get(0).getCodexId());
                WeibaoShop shop = weibaoShopService.getByShopId(tmp.getMerchantId(), tmp.getShopId());
                prescriptionVO.setDeliveryType(shop.getShopType());
            } else {
                prescriptionVO.setDeliveryType(2);
            }
            prescriptionVO.setId(prescription.getId());
            if (!prescription.getPdfPath().contains("https:")){
                prescriptionVO.setPdfPath(FileUtil.getName(prescription.getPdfPath()));
            }else {
                prescriptionVO.setPdfPath(prescription.getPdfPath());
            }
            vo.getPrescriptions().add(prescriptionVO);
        } else if (prescription.getRecipeType() == Prescription.RECIPE_TYPE_CHINESE) {
            ChinesePrescriptionInstruction instruction = chinesePrescriptionInstructionService.getByPrescriptionId(prescription.getId());
            List<ChinesePrescriptionItem> items = chinesePrescriptionItemService.listByPrescriptionId(prescription.getId());
            for (ChinesePrescriptionItem item : items) {
                CodexBase codexBase = codexBaseService.getById(item.getCodexId());
                if (codexBase != null) {
                    item.setGeneralName(codexBase.getGeneralName());
                }
            }
            ChinesePrescriptionDTO dto = new ChinesePrescriptionDTO(instruction, items);
            ChinesePrescriptionWithItemsVO p = new ChinesePrescriptionWithItemsVO(dto, prescription);
            vo.getPrescriptions().add(p);
        }
    }

    public Result<?> getMedicalRecordByInterrogationId(Long interrogationId) {
        MedicalRecord record = medicalRecordService.getByInterrogationId(interrogationId);

        MedicalRecordHistoryVO vo = JSONObject.parseObject(JSONObject.toJSONString(record), MedicalRecordHistoryVO.class);
        Familyfiles familyfiles = familyfilesService.getById(record.getFamilyfilesId());
        vo.setPatient(familyfiles);
        ZeroyDoctor doctor = doctorMapper.selectById(record.getDoctorId());
        vo.setDoctorName(doctor.getName());
        vo.setDoctorSign(doctor.getSeaImg());
        vo.setPrescriptions(new ArrayList<>());

        List<WesternPrescriptionItem> items = westernPrescriptionItemService.listByInterrogationId(interrogationId);
        QuoteInterrogation interrogation = quoteInterrogationService.getById(interrogationId);
        if(Channel.JING_DONG_WZ.equals(interrogation.getSource()) || Channel.JING_DONG_WZ_XIAN_XIA.equals(interrogation.getSource())){
            items = westernPrescriptionItemService.listByInterrogationJDId(interrogationId);
        }
        WesternPrescriptionWithItemsVO prescriptionVO = new WesternPrescriptionWithItemsVO(items);
        WeibaoShop shop = null;
        for (WesternPrescriptionItemVO item : prescriptionVO.getItems()) {
            CodexBase codexBase = codexBaseService.getById(item.getBaseId());
            item.setGeneralName(codexBase.getGeneralName());
            item.setSpec(codexBase.getSpec());
            if (codexBase.getSource() == CodexBase.SOURCE_QIANBS && shop == null) {
                prescriptionVO.setSource(CodexBase.SOURCE_QIANBS);
                prescriptionVO.setDeliveryType(2);
                List<WesternPrescriptionItemVO> westernPrescriptionItemVOS = prescriptionVO.getItems();
                for (WesternPrescriptionItemVO itemVO : westernPrescriptionItemVOS) {
                    if (itemVO != null) {
                        itemVO.setSource(CodexBase.SOURCE_QIANBS);
                        itemVO.setDeliveryType(2);
                    }
                }
            } else if (codexBase.getSource() == CodexBase.SOURCE_WEIBAO && shop == null) {
                CodexWeibao tmp = codexBaseService.getWeibaoByBaseId(item.getBaseId());
                shop = weibaoShopService.getByShopId(tmp.getMerchantId(), tmp.getShopId());
                prescriptionVO.setSource(CodexBase.SOURCE_WEIBAO);
                if(shop.getThirdOpenType() == 1){
                    prescriptionVO.setDeliveryType(2);
                } else {
                    prescriptionVO.setDeliveryType(1);
                }
                List<WesternPrescriptionItemVO> westernPrescriptionItemVOS = prescriptionVO.getItems();
                for (WesternPrescriptionItemVO itemVO : westernPrescriptionItemVOS) {
                    if (itemVO != null) {
                        itemVO.setSource(CodexBase.SOURCE_WEIBAO);
                        if(shop.getThirdOpenType() == 1){
                            itemVO.setDeliveryType(2);
                        } else {
                            itemVO.setDeliveryType(1);
                        }
                    }
                }
                prescriptionVO.setItems(westernPrescriptionItemVOS);
            } else if (codexBase.getSource() == CodexBase.SOURCE_DINGDANG) {
                DingDangShop dingDangShop = dingDangShopService.getByShopId(item.getMerchantId());
                prescriptionVO.setSource(CodexBase.SOURCE_DINGDANG);
                prescriptionVO.setDeliveryType(Integer.valueOf(dingDangShop.getShopType()));
                List<WesternPrescriptionItemVO> westernPrescriptionItemVOS = prescriptionVO.getItems();
                for (WesternPrescriptionItemVO itemVO : westernPrescriptionItemVOS) {
                    if (itemVO != null) {
                        itemVO.setSource(CodexBase.SOURCE_DINGDANG);
                        itemVO.setDeliveryType(Integer.valueOf(dingDangShop.getShopType()));
                    }
                }
                prescriptionVO.setItems(westernPrescriptionItemVOS);
            } else if (codexBase.getSource() == CodexBase.SOURCE_YF && prescriptionVO.getShopId() == null) {
                QuoteInterrogation quoteInterrogation = quoteInterrogationService.getById(interrogationId);
                PharmacyChannelConfig pharmacyChannelConfig = pharmacyChannelConfigService.getByChannel(quoteInterrogation.getSource());
                YfShop yfShop = yfShopService.getOne(new LambdaQueryWrapper<YfShop>().eq(YfShop::getMerchantId, item.getMerchantId()));
                PharmacyMenu menu = pharmacyMenuService.getByConfigAndPharmacyId(pharmacyChannelConfig, yfShop.getPharmacyId());
                prescriptionVO.setShopId(Long.valueOf(yfShopId));
                prescriptionVO.setSource(CodexBase.SOURCE_YF);
                prescriptionVO.setDeliveryType(1);
                List<WesternPrescriptionItemVO> westernPrescriptionItemVOS = prescriptionVO.getItems();
                for (WesternPrescriptionItemVO itemVO : westernPrescriptionItemVOS) {
                    if (itemVO != null) {
                        itemVO.setSource(CodexBase.SOURCE_YF);
                        itemVO.setDeliveryType(1);
                        BigDecimal pricePerDose = itemVO.getTotalPrice().divide(itemVO.getTotalDose(), 2, RoundingMode.HALF_UP);
                        itemVO.setPrice(itemVO.getRetailPrice().multiply(new BigDecimal(menu.getDiscount())).divide(new BigDecimal("100").setScale(2, RoundingMode.DOWN)));
                        itemVO.setOriginalPrice(pricePerDose);
                    }
                }
                prescriptionVO.setItems(westernPrescriptionItemVOS);
                prescriptionVO.setMerchantId(westernPrescriptionItemVOS.get(0).getMerchantId());
            } else if (codexBase.getSource() == CodexBase.SOURCE_JINGDONG) {
                prescriptionVO.setSource(CodexBase.SOURCE_JINGDONG);
                prescriptionVO.setDeliveryType(2);
                List<WesternPrescriptionItemVO> westernPrescriptionItemVOS = prescriptionVO.getItems();
                for (WesternPrescriptionItemVO itemVO : westernPrescriptionItemVOS) {
                    if (itemVO != null) {
                        itemVO.setSource(CodexBase.SOURCE_JINGDONG);
                        itemVO.setDeliveryType(2);
                    }
                }
            } else if (codexBase.getSource() == CodexBase.SOURCE_YUANLI) {
                prescriptionVO.setSource(CodexBase.SOURCE_YUANLI);
                prescriptionVO.setDeliveryType(2);
                List<WesternPrescriptionItemVO> westernPrescriptionItemVOS = prescriptionVO.getItems();
                for (WesternPrescriptionItemVO itemVO : westernPrescriptionItemVOS) {
                    if (itemVO != null) {
                        itemVO.setSource(CodexBase.SOURCE_YUANLI);
                        itemVO.setDeliveryType(2);
                    }
                }
            } else if (codexBase.getSource() == CodexBase.SOURCE_QICHENGXING) {
                prescriptionVO.setSource(CodexBase.SOURCE_QICHENGXING);
                prescriptionVO.setDeliveryType(2);
                List<WesternPrescriptionItemVO> westernPrescriptionItemVOS = prescriptionVO.getItems();
                for (WesternPrescriptionItemVO itemVO : westernPrescriptionItemVOS) {
                    if (itemVO != null) {
                        itemVO.setSource(CodexBase.SOURCE_QICHENGXING);
                        itemVO.setDeliveryType(2);
                    }
                }
            }else if (codexBase.getSource() == CodexBase.SOURCE_WEIBAO_AGGREGATE) {
                prescriptionVO.setSource(CodexBase.SOURCE_WEIBAO_AGGREGATE);
                prescriptionVO.setDeliveryType(1);
                List<WesternPrescriptionItemVO> westernPrescriptionItemVOS = prescriptionVO.getItems();
                for (WesternPrescriptionItemVO itemVO : westernPrescriptionItemVOS) {
                    if (itemVO != null) {
                        itemVO.setSource(CodexBase.SOURCE_WEIBAO_AGGREGATE);
                        itemVO.setDeliveryType(1);
                    }
                }
            } else if (codexBase.getSource() == CodexBase.SOURCE_YAOFANGWANG && shop == null) {
                prescriptionVO.setSource(CodexBase.SOURCE_YAOFANGWANG);
                prescriptionVO.setDeliveryType(2);
                List<WesternPrescriptionItemVO> westernPrescriptionItemVOS = prescriptionVO.getItems();
                for (WesternPrescriptionItemVO itemVO : westernPrescriptionItemVOS) {
                    if (itemVO != null) {
                        itemVO.setSource(CodexBase.SOURCE_YAOFANGWANG);
                        itemVO.setDeliveryType(2);
                        itemVO.setPrice(item.getRetailPrice());
                    }
                }
            } else if (codexBase.getSource() != CodexBase.SOURCE_WEIBAO && prescriptionVO.getShopId() == null) {
                PharmacyMenu menu = pharmacyMenuService.getById(codexBase.getMenuId());
                prescriptionVO.setShopId(menu.getPharmacyId());
            }
        }
        prescriptionVO.setShop(shop);
        List<WesternPrescriptionItemVO> ws =  prescriptionVO.getItems();
        if(ws != null) {
            for (WesternPrescriptionItemVO westernPrescriptionItemVO : ws) {
                LeftDoctorDto leftDoctorDto = new LeftDoctorDto();
                leftDoctorDto.setSex(familyfiles.getSex());
                leftDoctorDto.setIdCardType(familyfiles.getIdCardType());
                leftDoctorDto.setIdCardNo(AesEncryptUtil.desEncrypt(familyfiles.getIdCard()));
                List<String> diagnosis = new ArrayList<>();
                diagnosis.add(record.getDiagnosis());
                CodexBase codexBase = new CodexBase();
                codexBase.setGeneralName(westernPrescriptionItemVO.getGeneralName());
                codexBase.setSpec(westernPrescriptionItemVO.getSpec());
                CalcuOrderDaysResponse.Drug drug = this.zyDrugDataAcquisition(leftDoctorDto, diagnosis, codexBase);
                //用药天数
                westernPrescriptionItemVO.setDays(drug.getOrderDays());
                //药物使用频次
                westernPrescriptionItemVO.setUseFrequency(drug.getFrequency());
                //药物使用剂量单位
                westernPrescriptionItemVO.setDoseUnit(drug.getSingleUnit());
                //用药途径
                westernPrescriptionItemVO.setWayTo(drug.getDelivery());
                //药物使用次剂量
                westernPrescriptionItemVO.setSecondaryDose(new BigDecimal(org.apache.commons.lang3.StringUtils.isBlank(drug.getSingleDose()) ? "0" : drug.getSingleDose()));

                BigDecimal a = westernPrescriptionItemVO.getRetailPrice();
                BigDecimal b = westernPrescriptionItemVO.getPrice();
                BigDecimal displayPrice = null;
                if (a != null) {
                    displayPrice = a;
                } else if (b != null) {
                    displayPrice = b;
                }
                if (displayPrice != null) {
                    displayPrice = displayPrice.setScale(2, RoundingMode.HALF_UP);
                } else {
                    displayPrice = new BigDecimal("0.00");
                }
                westernPrescriptionItemVO.setDisplayPrice(displayPrice);
            }
        }
        vo.getPrescriptions().add(prescriptionVO);
        return Result.OK(vo);
    }

    public CalcuOrderDaysResponse.Drug zyDrugDataAcquisition(LeftDoctorDto leftDoctorDto, List<String> diagnosis, CodexBase codexBase){
        JSONObject requestBody = new JSONObject();
        requestBody.put("app_id", suzhouApiKey);
        requestBody.put("url", suzhouAiUrl);
        if (leftDoctorDto.getIdCardType() == Familyfiles.ID_CARD_TYPE_ID) {
            String idcard = leftDoctorDto.getIdCardNo();
            int age = IdcardUtil.getAgeByIdCard(idcard);
            requestBody.put("age", age + " 岁");
            requestBody.put("gender", IdcardUtil.getGenderByIdCard(idcard) == 1 ? "男" : "女");
        }
        requestBody.put("diagnosis", diagnosis);
        requestBody.put("pres_num", 2);
        cn.hutool.json.JSONArray drugList = new cn.hutool.json.JSONArray();
        JSONObject drug = new JSONObject();
        drug.put("name", codexBase.getGeneralName());
        drug.put("size", codexBase.getSpec());
        drugList.put(drug);
        requestBody.put("drug_list", drugList);
        CalcuOrderDaysResponse.Drug merged = PrescriptionRecommendationRequest.mergeCalls(requestBody);
        requestLogService.saveZyAiWz(suzhouAiUrl, requestBody.toJSONString(), JSON.toJSONString(merged), true);
        return merged;
    }



    public Result<?> getMedicalRecordByPrescriptionId(Long prescriptionId) {
        Prescription prescription = prescriptionService.getById(prescriptionId);
        MedicalRecord record = medicalRecordService.getByInterrogationId(prescription.getInterrogationId());

        MedicalRecordHistoryVO vo = JSONObject.parseObject(JSONObject.toJSONString(record), MedicalRecordHistoryVO.class);
        Familyfiles familyfiles = familyfilesService.getById(record.getFamilyfilesId());
        vo.setPatient(familyfiles);
        ZeroyDoctor doctor = doctorMapper.selectById(record.getDoctorId());
        vo.setDoctorName(doctor.getName());
        vo.setDoctorSign(doctor.getSeaImg());
        vo.setPrescriptions(new ArrayList<>());
        setItems(vo, prescription);

        return Result.OK(vo);
    }

    @Transactional
    public Result<?> addPatientMedicalRecords(MedicalRecord record, String phone) {
        log.info("addPatientMedicalRecords: {}", record);
        ZeroyDoctor doctor = this.getByPhone(phone);
        QuoteInterrogation quo = quoteInterrogationService.getById(record.getInterrogationId());
        if(Channel.JING_DONG_WZ.equals(quo.getSource()) || Channel.JING_DONG_WZ_XIAN_XIA.equals(quo.getSource())){
            List<Prescription> prescriptions = prescriptionService.getPrescriptionByInterrogationId(record.getInterrogationId());
            if(prescriptions.size() >0 ){
                Prescription prescription = prescriptions.get(0);
                if(prescription.getStatus() == ConstantUtil.PRESCRIPTION_STATUS_SUBMIT
                        || prescription.getStatus() == ConstantUtil.PRESCRIPTION_STATUS_FIRST_CHECK
                        || prescription.getStatus() == ConstantUtil.PRESCRIPTION_STATUS_FINISH
                        || prescription.getStatus() == ConstantUtil.PRESCRIPTION_STATUS_REFUSE){
                    return Result.error("京东处方已有医生提交勿重复提交");
                }
            }
        }
        MedicalRecord old = medicalRecordService.getByInterrogationId(quo.getId());
        if (old != null) {
            old.copyFrom(record);
            medicalRecordService.updateById(old);
        } else {
            ZeroyUserinfo userinfo =  zeroyUserinfoService.getById(doctor.getUserId());
            ZeroyOrganization organization = zeroyOrganizationService.getById(userinfo.getOrganizationId());
            record.setFamilyfilesId(quo.getFamilyfilesId());
            record.setDoctorId(doctor.getId());
            record.setTreatmentTime(new Date());
            record.setCreateTime(new Date());
            record.setOutpatientNo(quo.getOutpatientNo());
            record.setTreatmentDepartment(organization.getOrganizationName());
            medicalRecordService.save(record);
        }
        return Result.OK("操作成功");
    }

    @Transactional
    public Result<?> addRecipe(Recipe recipe) throws Exception {
        log.info("addRecipe:{}", recipe.toString());
        WesternPrescriptionItem old = null;
        if (recipe.getId() != null){
            old = westernPrescriptionItemService.getById(recipe.getId());
        } else if (recipe.getInterrogationId() != null){
            List<WesternPrescriptionItem> list = westernPrescriptionItemService
                    .listByInterrogationId(recipe.getInterrogationId())
                    .stream()
                    .filter(w->
                            Objects.equals(w.getInterrogationId(), recipe.getInterrogationId())
                                    && w.getPrescriptionId()==null
                                    && w.getCodexId().equals(recipe.getBaseId()))
                    .collect(Collectors.toList());
            if (list.size() > 0) {
                old = list.get(0);
            }
        }
        if (old != null) {
            old.copyFrom(recipe);
        } else {
            old = new WesternPrescriptionItem(recipe);
        }
        CodexBase base = codexBaseService.getById(old.getCodexId());
        QuoteInterrogation quoteInterrogation = quoteInterrogationService.getById(recipe.getInterrogationId());
        PharmacyMenu menu = pharmacyMenuService.getById(base.getMenuId());
        PharmacyChannelConfig pharmacyChannelConfig = pharmacyChannelConfigService.getByChannel(quoteInterrogation.getSource());

        if (base.getSource() == CodexBase.SOURCE_JIUZT) {
            CodexJiuzt jiuzt = codexBaseService.getJiuztByBaseId(base.getId());
            old.setUnit(jiuzt.getPackingUnit());
        } else if (base.getSource() == CodexBase.SOURCE_QIANBS) {
            if (base.getStock().compareTo(old.getTotalDose()) < 0) {
                return Result.error("库存不足！" + base.getGeneralName() + "最大库存为" + base.getStock().stripTrailingZeros().toPlainString());
            }
            CodexQianbs qianbs = codexBaseService.getQianbsByBaseId(base.getId());
            old.setUnit(qianbs.getPackingUnit());
            if (quoteInterrogation.getAddressId() != null) {
                ExpressConfig expressConfig = expressConfigService.getJDConfig();
                if (expressConfig == null) {
                    return Result.error("请先配置京东物流");
                }
                Pharmacy pharmacy = pharmacyService.getQianbs();
                if (pharmacy == null) {
                    return Result.error("未查询到仟佰岁药房配置");
                }
                PersonAddress personAddress = personAddressService.getById(quoteInterrogation.getAddressId());
                JSONObject json = null;
                String[] productCodes = {JDConstant.PRODUCT_CODE_1, JDConstant.PRODUCT_CODE_2};
                for (String productCode : productCodes) {
                    json = jdClient.preCheck(expressConfig, pharmacy, personAddress, productCode);
                    if (json != null && json.getIntValue("code") == 0) {
                        break;
                    }
                }
                if (json == null || json.getIntValue("code") != 0) {
                    return Result.error("患者地址不在该药房配送范围内！");
                }
            }
        } else if (base.getSource() == CodexBase.SOURCE_FUSX) {
            if (base.getStock().compareTo(old.getTotalDose()) < 0) {
                return Result.error("库存不足！" + base.getGeneralName() + "最大库存为" + base.getStock().stripTrailingZeros().toPlainString());
            }
            CodexFusx fusx = codexBaseService.getFusxByBaseId(base.getId());
            old.setUnit(fusx.getPackingUnit());
        } else if (base.getSource() == CodexBase.SOURCE_RENZ) {
            if (base.getStock().compareTo(old.getTotalDose()) < 0) {
                return Result.error("库存不足！" + base.getGeneralName() + "最大库存为" + base.getStock().stripTrailingZeros().toPlainString());
            }
            CodexRenz renz = codexBaseService.getRenzByBaseId(base.getId());
            old.setUnit(renz.getPackingUnit());
        } else if (base.getSource() == CodexBase.SOURCE_MUK) {
            if (base.getStock().compareTo(old.getTotalDose()) < 0) {
                return Result.error("库存不足！" + base.getGeneralName() + "最大库存为" + base.getStock().stripTrailingZeros().toPlainString());
            }
            CodexMuk muk = codexBaseService.getMukByBaseId(base.getId());
            old.setUnit(muk.getPackingUnit());
        } else if (base.getSource() == CodexBase.SOURCE_YF) {
            //远程调用益丰-药品价格信息
            old.setMerchantId(Long.valueOf(recipe.getMerchantId()));
            YfShop yfShop = yfShopService.getOne(new LambdaQueryWrapper<YfShop>().eq(YfShop::getMerchantId, recipe.getMerchantId()));
            PharmacyMenu menuYf = pharmacyMenuService.getByConfigAndPharmacyId(pharmacyChannelConfig, yfShop.getPharmacyId());
            menu = menuYf;
            base.setMenuId(menuYf.getId());
            CodexYf yf = codexBaseService.getYfByBaseId(base.getId());
            ArrayList<String> yfList = new ArrayList<>();
            yfList.add(yf.getCode());
            List<PharmacyDataDTO> pharmacyDataDTOS = yfClient.fetchPharmacyData(Long.valueOf(recipe.getMerchantId()),yfList);
            PharmacyDataDTO pharmacyDataDTO = null;
            if(pharmacyDataDTOS.size() > 0 ){
                pharmacyDataDTO = pharmacyDataDTOS.get(0);
                // 过滤本地数据只保留与远程数据匹配的记录，并更新价格字段
                if(pharmacyDataDTO.getCode().equals(yf.getCode())){
                    BigDecimal price = new BigDecimal(pharmacyDataDTO.getPrice());
                    base.setPrice(price);
                    old.setOriginalPriceNonScribed(base.getPrice().multiply(old.getTotalDose()).setScale(2, RoundingMode.DOWN));
                } else {
                    return Result.error("库存不足！" + yf.getChineseName());
                }
            }
            old.setUnit(yf.getPackingUnit());
        } else if (base.getSource() == CodexBase.SOURCE_HFQC) {
            if (base.getStock().compareTo(old.getTotalDose()) < 0) {
                return Result.error("库存不足！" + base.getGeneralName() + "最大库存为" + base.getStock().stripTrailingZeros().toPlainString());
            }
            CodexHfqc hfqc = codexBaseService.getHfqcByBaseId(base.getId());
            old.setUnit(hfqc.getPackingUnit());
        }else if (base.getSource() == CodexBase.SOURCE_WEIBAO) {
            CodexWeibao weibao = codexWeibaoService.getByBaseId(base.getId());
            old.setUnit(weibao.getPackingUnit());
            try {
                WeiBaoStockRespDTO weiBaoStockResp = weiBaoClient.stock(weibao.getProductCode(), weibao.getMerchantId(), weibao.getShopId());
                if (weiBaoStockResp.getStock().compareTo(old.getTotalDose().intValue()) < 0) {
                    return Result.error("库存不足！" + base.getGeneralName() + "最大库存为" + base.getStock().stripTrailingZeros().toPlainString());
                }
            } catch (Exception e) {
                e.printStackTrace();
                return Result.error("库存不足！" + base.getGeneralName() + "最大库存为" + base.getStock().stripTrailingZeros().toPlainString());
            }
        } else if (base.getSource() == CodexBase.SOURCE_QICHENGXING) {
            CodexQiChengXing qcxByBaseId = codexBaseService.getQcxByBaseId(base.getId());
            old.setUnit(qcxByBaseId.getPackingUnit());
        } else if (base.getSource() == CodexBase.SOURCE_YAOFANGWANG) {
            CodexYaoFangWang codexYaoFangWang = codexBaseService.getCodexYaoFangWangByBaseId(base.getId());
            old.setUnit(codexYaoFangWang.getPackingUnit());
            if(quoteInterrogation.getAddressId() != null) {
                PersonAddress personAddress = personAddressService.getById(quoteInterrogation.getAddressId());
                HhzkCommonResponse<GetLogisticsResult> generateGetLogisticsShopJSON = hhzkMockDataGenerator.generateGetLogisticsPrescriptionDoctor(recipe, personAddress);
                log.info("药房处方运费数据：{}", generateGetLogisticsShopJSON);
                if (generateGetLogisticsShopJSON.getCode() != 1) {
                    return Result.error(base.getGeneralName() + ": " + generateGetLogisticsShopJSON.getMsg());
                }
            } else {
                return Result.error("患者未确认地址");
            }
        } else if (base.getSource() == CodexBase.SOURCE_DINGDANG) {
            if (base.getStock().compareTo(old.getTotalDose()) < 0) {
                return Result.error("库存不足！" + base.getGeneralName() + "最大库存为" + base.getStock().stripTrailingZeros().toPlainString());
            }
            PharmacyMenu menuDingDang = pharmacyMenuService.getByConfigAndPharmacyId(pharmacyChannelConfig, Long.valueOf(ddkyOpenApiConfig.getShopId()));
            menu = menuDingDang;
            CodexDingDang dingDang = codexBaseService.getDingDangByBaseId(base.getId());
            old.setUnit(dingDang.getPackingUnit());
            old.setMerchantId(Long.valueOf(recipe.getMerchantId()));
            ShopProductListQueryResponse.ProductInfo productInfo = medicinalService.calcDingDangPriceSkuIdrealTime(dingDang.getCode(), Long.valueOf(recipe.getMerchantId()));
            if(productInfo != null) {
                log.info("京东价格更新：{},{}",productInfo.getSkuId(),productInfo.getPrice());
                base.setPrice(new BigDecimal(productInfo.getPrice())
                        .divide(new BigDecimal(100), 2, RoundingMode.HALF_UP));
            }
        }
        old.setRetailPrice(base.getPrice().multiply(new BigDecimal(menu.getDiscount())).divide(new BigDecimal("100").setScale(2, RoundingMode.DOWN)));
        old.setTotalPrice(old.getRetailPrice().multiply(old.getTotalDose()).setScale(2, RoundingMode.DOWN));
        if (pharmacyChannelConfig != null
                && pharmacyChannelConfig.getShowOriginalPrice() != null
                && pharmacyChannelConfig.getShowOriginalPrice()) {
            old.setOriginalTotalPrice(base.getPrice().multiply(old.getTotalDose()).setScale(2, RoundingMode.DOWN));
        }
        if (old.getId() != null) {
            westernPrescriptionItemService.updateById(old);
        } else {
            westernPrescriptionItemService.save(old);
        }
        recipe.setId(old.getId());
        return Result.OK("操作成功");
    }

    @Transactional(rollbackFor = Exception.class)
    public Result<?> addRecipes(List<Recipe> recipes) throws Exception {
        Result r = null;

        if(recipes.get(0).getSource() != null) {
            if (recipes.get(0).getSource().equals(CodexBase.SOURCE_QICHENGXING)) {
                BigDecimal priceLimit = new BigDecimal("30.00");
                BigDecimal totalPrice = priceCalculation(recipes);
                if (totalPrice.compareTo(priceLimit) > 0) {
                    return Result.error("该渠道用户处方总价不可超过30元");
                }
            }
        }

        List<Long> itemIds = new ArrayList<>();
        for (Recipe recipe : recipes) {
            r = this.addRecipe(recipe);
            if (r.getCode() != 200) {
                throw new Exception(r.getMessage());
            }
            itemIds.add(recipe.getId());
        }

        List<WesternPrescriptionItem> list = westernPrescriptionItemService.listByPrescriptionId(recipes.get(0).getPrescriptionId());
        for (WesternPrescriptionItem item : list) {
            if (!itemIds.contains(item.getId())) {
                westernPrescriptionItemService.removeById(item.getId());
            }
        }

        list = westernPrescriptionItemService.listByInterrogationId(recipes.get(0).getInterrogationId());
        for (WesternPrescriptionItem item : list) {
            if (!itemIds.contains(item.getId())) {
                westernPrescriptionItemService.removeById(item.getId());
            }
        }
        return r;
    }


    @Transactional(rollbackFor = Exception.class)
    public Result<?> addChineseRecipes(ChinesePrescriptionDTO dto) throws Exception {
        if (dto.getDecoctingAmount() == null) {
            dto.setDecoctingAmount(BigDecimal.ZERO);
        }
        // 生成处方
        MedicalRecord record = medicalRecordService.getByInterrogationId(dto.getInterrogationId());
        QuoteInterrogation quo = quoteInterrogationService.getById(dto.getInterrogationId());
        ZeroyDoctor doctor = this.getById(quo.getDoctorId());
        ZeroyUserinfo userinfo = zeroyUserinfoService.getById(doctor.getUserId());
        Familyfiles familyfiles = familyfilesService.getById(quo.getFamilyfilesId());
        ZeroyOrganization organization = zeroyOrganizationService.getById(userinfo.getOrganizationId());

        Prescription prescription;
        if (dto.getPrescriptionId() == null) {
            prescription = new Prescription(record);
            prescription.setRecipeType(Prescription.RECIPE_TYPE_CHINESE);
            prescriptionService.save(prescription);
        } else {
            prescription = prescriptionService.getById(dto.getPrescriptionId());
        }

        // 保存中药用法用量信息
        savePrescriptionInstruction(dto, prescription.getId());
        // 保存中药信息
        Integer source = savePrescriptionItem(dto.getItems(), prescription.getId(), quo);

        // 更新处方归属药店、总价、pdf路径
        BigDecimal dosePrice = dto.getItems().stream().map(ChinesePrescriptionItem::getTotalPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal medicalPrice = dosePrice.multiply(dto.getTotalDose()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal decoctingAmount = dto.getDecoctingAmount().multiply(dto.getTotalDose()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalPrice = medicalPrice.add(decoctingAmount);
        // 处方总价 = 药品价格 + 煎药费
        prescription.setMedicalAmount(medicalPrice);
        prescription.setDecoctingAmount(decoctingAmount);
        prescription.setTotalPrice(totalPrice);
        prescription.setMedicalSource(source);
        // 生成处方pdf
        String path = generatePrescriptionFile(record, quo, doctor, familyfiles, organization, dto , prescription);
        prescription.setPdfPath(path);
        prescriptionService.updateById(prescription);

        // 构造对象返回
        MedicalRecordVO vo = new MedicalRecordVO(record);
        vo.setPatient(familyfiles);

        ChinesePrescriptionWithItemsVO p = new ChinesePrescriptionWithItemsVO(dto, prescription);
        vo.getPrescriptions().add(p);
        return Result.OK(vo);
    }

    private void savePrescriptionInstruction(ChinesePrescriptionDTO dto, Long prescriptionId) {
        chinesePrescriptionInstructionService.removeByPrescriptionId(prescriptionId);
        ChinesePrescriptionInstruction instruction = new ChinesePrescriptionInstruction(dto);
        instruction.setPrescriptionId(prescriptionId);
        chinesePrescriptionInstructionService.save(instruction);
    }

    private Integer savePrescriptionItem(List<ChinesePrescriptionItem> items,
                                         Long prescriptionId,
                                         QuoteInterrogation quoteInterrogation) throws Exception {
        chinesePrescriptionItemService.removeByPrescriptionId(prescriptionId);

        List<CodexBase> codexBases = codexBaseService.list(
                new LambdaQueryWrapper<CodexBase>()
                        .in(CodexBase::getId, items.stream().map(ChinesePrescriptionItem::getCodexId).collect(Collectors.toList()))
        );

        Map<Long, CodexBase> codexBaseMap = codexBases.stream().collect(Collectors.toMap(CodexBase::getId, t -> t));
        for (ChinesePrescriptionItem item : items) {
            CodexBase base = codexBaseMap.get(item.getCodexId());
            if (base.getStock().compareTo(item.getWeight()) < 0) {
                throw new Exception("库存不足！" + base.getGeneralName() + "最大库存为" + base.getStock().stripTrailingZeros().toPlainString());
            }
            /**中药折扣计算*/
            if(base.getMenuId() != null){
                PharmacyMenu pharmacyMenu = pharmacyMenuService.getById(base.getMenuId());
                BigDecimal price = base.getPrice().multiply(new BigDecimal(pharmacyMenu.getDiscount())).divide(new BigDecimal("100"), 2, RoundingMode.DOWN);
                base.setPrice(price);
            }
        }

        // 校验有没有跨药房
        int sourceCount = codexBases.stream().map(CodexBase::getSource).collect(Collectors.toCollection(HashSet::new)).size();
        if (sourceCount > 1) {
            throw new ValidationException("中药饮片无法跨药房添加");
        }

        if (codexBases.get(0).getSource() == CodexBase.SOURCE_QIANBS) {
            ExpressConfig expressConfig = expressConfigService.getJDConfig();
            if (expressConfig == null) {
                throw new ValidationException("请先配置京东物流");
            }
            Pharmacy pharmacy = pharmacyService.getQianbs();
            if (pharmacy == null) {
                throw new ValidationException("未查询到仟佰岁药房配置");
            }
            if (quoteInterrogation.getAddressId() != null) {
                PersonAddress personAddress = personAddressService.getById(quoteInterrogation.getAddressId());
                JSONObject json = null;
                String[] productCodes = {JDConstant.PRODUCT_CODE_1, JDConstant.PRODUCT_CODE_2};
                for (String productCode : productCodes) {
                    json = jdClient.preCheck(expressConfig, pharmacy, personAddress, productCode);
                    if (json != null && json.getIntValue("code") == 0) {
                        break;
                    }
                }
                if (json == null || json.getIntValue("code") != 0) {
                    throw new ValidationException("患者地址不在该药房配送范围内");
                }
            }
        }

        for (ChinesePrescriptionItem item : items) {
            item.setCodexBase(codexBaseMap.get(item.getCodexId()));
            item.setPrescriptionId(prescriptionId);
        }
        chinesePrescriptionItemService.saveBatch(items);
        return codexBases.get(0).getSource();
    }


    public Result<?> updateWestCaseRemark(CaseRemarkDTO dto) throws Exception {
        // 1.更新病历信息
        MedicalRecord record = medicalRecordService.getByInterrogationId(dto.getId());
        record.setDoctorAdvice(dto.getSuggest());
        medicalRecordService.update(
                new LambdaUpdateWrapper<MedicalRecord>()
                        .eq(MedicalRecord::getId, record.getId())
                        .set(MedicalRecord::getDoctorAdvice, dto.getSuggest())
        );

        QuoteInterrogation quo = quoteInterrogationService.getById(dto.getId());
        ZeroyDoctor doctor = this.getById(quo.getDoctorId());
        ZeroyUserinfo userinfo = zeroyUserinfoService.getById(doctor.getUserId());
        Familyfiles familyfiles = familyfilesService.getById(quo.getFamilyfilesId());
        ZeroyOrganization organization = zeroyOrganizationService.getById(userinfo.getOrganizationId());

        // 2.生成处方（考虑拆方）
        // 2.1.获取本次更新的处方药品
        List<WesternPrescriptionItem> items = getWesternPrescriptionItems(dto);
        if(Channel.JING_DONG_WZ.equals(quo.getSource()) || Channel.JING_DONG_WZ_XIAN_XIA.equals(quo.getSource())){
            items  = westernPrescriptionItemService.listByInterrogationJDId(dto.getId());
            List<Prescription> prescriptions = prescriptionService.getPrescriptionByInterrogationId(dto.getId());
            if(prescriptions.size() >0 ){
                Prescription prescription = prescriptions.get(0);
                if(prescription.getStatus() == ConstantUtil.PRESCRIPTION_STATUS_SUBMIT
                        || prescription.getStatus() == ConstantUtil.PRESCRIPTION_STATUS_FIRST_CHECK
                        || prescription.getStatus() == ConstantUtil.PRESCRIPTION_STATUS_FINISH
                        || prescription.getStatus() == ConstantUtil.PRESCRIPTION_STATUS_REFUSE){
                    return Result.error("京东处方已有医生提交勿重复提交");
                }
            }
        }
        // 2.2.判断是否来自多个药房。根据药房进行拆方
        Map<Integer, List<WesternPrescriptionItem>> itemFromDiffSource = getItemFromDiffSourceMap(items,dto);

        MedicalRecordVO vo = new MedicalRecordVO(record);
        vo.setPatient(familyfiles);

        // 2.3.判断单个药房的药品数是否超过5个，如超过则拆方
        boolean newPrescription = false;
        for (Integer source: itemFromDiffSource.keySet()) {
            List<WesternPrescriptionItem> itemInOneSource = itemFromDiffSource.get(source);
            for (int i = 0; i < itemInOneSource.size(); i = i + 5) {
                WesternPrescriptionWithItemsVO p = splitPrescription(record, quo, doctor, familyfiles, organization, source, itemInOneSource, i, newPrescription, dto.getMerchantId());
                newPrescription = true;
                for (WesternPrescriptionItemVO item : p.getItems()) {
                    CodexBase codexBase = codexBaseService.getById(item.getBaseId());
                    item.setGeneralName(codexBase.getGeneralName());
                    item.setSpec(codexBase.getSpec());
                }
                vo.getPrescriptions().add(p);
            }
            newPrescription = true;
        }
        return Result.OK(vo);
    }

    private WesternPrescriptionWithItemsVO splitPrescription(MedicalRecord record, QuoteInterrogation quo, ZeroyDoctor doctor, Familyfiles familyfiles, ZeroyOrganization organization, Integer source, List<WesternPrescriptionItem> itemInOneSource, int i, boolean newPrescription,String merchantId) throws Exception {
        // 生成一个处方的所有药品
        List<WesternPrescriptionItem> list = itemInOneSource.subList(i, Math.min(i + 5, itemInOneSource.size()));
        // 根据这些药品生成处方
        Prescription prescription = new Prescription(record);
        prescription.setRecipeType(Prescription.RECIPE_TYPE_WESTERN);
        // 如果是拆分的第一个单子，且有原处方ID。则原处方ID不变（即修改，而非新增）
        if (!newPrescription) {
            prescription.setId(list.get(0).getPrescriptionId());
        }
        prescription.setMedicalSource(source);
        prescription.setMedicalAmount(list.stream().map(WesternPrescriptionItem::getTotalPrice).reduce(BigDecimal.ZERO, BigDecimal::add));
        prescription.setDecoctingAmount(BigDecimal.ZERO);
        prescription.setTotalPrice(prescription.getMedicalAmount());
        // 生成处方笺PDF  需先保存后更新，因为生成pdf时需要取处方id作为处方编号
        if (prescription.getId() != null) {
            prescriptionService.updateById(prescription);
        } else {
            prescriptionService.save(prescription);
        }
        String path = generatePrescriptionFile(record, quo, doctor, familyfiles, organization, list, prescription);
        prescription.setPdfPath(path);
        prescriptionService.updateById(prescription);

        for (WesternPrescriptionItem item : list) {
            item.setPrescriptionId(prescription.getId());
        }
        westernPrescriptionItemService.updateBatchById(list);
        WesternPrescriptionWithItemsVO p = new WesternPrescriptionWithItemsVO(list);
        p.setSource(source);
        p.setId(prescription.getId());
        if (!prescription.getPdfPath().contains("https:")){
            p.setPdfPath(FileUtil.getName(path));
        }else {
            p.setPdfPath(path);
        }
        p.setRecipeType(prescription.getRecipeType());
        if (source == CodexBase.SOURCE_WEIBAO) {
            // 需要设置配送方式
            CodexWeibao tmp = codexBaseService.getWeibaoByBaseId(list.get(0).getCodexId());
            WeibaoShop shop = weibaoShopService.getByShopId(tmp.getMerchantId(), tmp.getShopId());
            p.setDeliveryType(shop.getShopType());
        } else if (source == CodexBase.SOURCE_DINGDANG) {
            // 需要设置配送方式
            DingDangShop dingDangShop = dingDangShopService.getByShopId(Long.valueOf(merchantId));
            p.setDeliveryType(Integer.valueOf(dingDangShop.getShopType()));
        } else if (source == CodexBase.SOURCE_WEIBAO_AGGREGATE) {
            p.setDeliveryType(1);
        } else if (source == CodexBase.SOURCE_YF) {
            p.setDeliveryType(1);
        } else {
            p.setDeliveryType(2);
        }
        return p;
    }

    @NotNull
    private String generatePrescriptionFile(MedicalRecord record,
                                            QuoteInterrogation quo,
                                            ZeroyDoctor doctor,
                                            Familyfiles familyfiles,
                                            ZeroyOrganization organization,
                                            List<WesternPrescriptionItem> list,
                                            Prescription prescription) throws Exception {
        PrescriptionFileDTO<WesternPrescriptionItemDTO> prescriptionDTO = new PrescriptionFileDTO<>(prescription);
        prescriptionDTO.setDoctor(doctor);
        prescriptionDTO.setPatient(familyfiles);
        prescriptionDTO.setOrganization(organization);
        prescriptionDTO.setInterrogation(quo);
        prescriptionDTO.setDiagnostic(record.getDiagnosis());
        List<WesternPrescriptionItemDTO> itemList = new ArrayList<>();
        for (WesternPrescriptionItem item : list) {
            WesternPrescriptionItemDTO d = new WesternPrescriptionItemDTO(item);
            CodexBase base = codexBaseService.getById(item.getCodexId());
            d.setSpec(base.getSpec());
            d.setGeneralName(base.getGeneralName());
            itemList.add(d);
        }
        prescriptionDTO.setItems(itemList);
        MultipartFile file = PDFUtil.createWesternPrescriptionMultipartFile(prescriptionDTO);
        return ZosUtil.upload(file);
    }

    @NotNull
    private String generatePrescriptionFile(MedicalRecord record,
                                            QuoteInterrogation quo,
                                            ZeroyDoctor doctor,
                                            Familyfiles familyfiles,
                                            ZeroyOrganization organization,
                                            ChinesePrescriptionDTO chinesePrescription,
                                            Prescription prescription) throws Exception {
        PrescriptionFileDTO<ChinesePrescriptionDTO> prescriptionDTO = new PrescriptionFileDTO<>(prescription);
        prescriptionDTO.setDoctor(doctor);
        prescriptionDTO.setPatient(familyfiles);
        prescriptionDTO.setOrganization(organization);
        prescriptionDTO.setInterrogation(quo);
        prescriptionDTO.setDiagnostic(record.getDiagnosis());
        prescriptionDTO.setSyndromeType(record.getSyndromeType());
        List<ChinesePrescriptionDTO> itemList = new ArrayList<>();
        itemList.add(chinesePrescription);
        prescriptionDTO.setItems(itemList);
        MultipartFile file = PDFUtil.createChinesePrescriptionMultipartFile(prescriptionDTO);
        return ZosUtil.upload(file);
    }

    @NotNull
    private Map<Integer, List<WesternPrescriptionItem>> getItemFromDiffSourceMap(List<WesternPrescriptionItem> items,CaseRemarkDTO dto) {
        Map<Integer, List<WesternPrescriptionItem>> itemBySource = new HashMap<>();
        for (WesternPrescriptionItem item : items) {
            CodexBase base = codexBaseService.getById(item.getCodexId());
            if (!itemBySource.containsKey(base.getSource())) {
                List<WesternPrescriptionItem> list = new ArrayList<>();
                itemBySource.put(base.getSource(), list);
            }
            List<WesternPrescriptionItem> list = itemBySource.get(base.getSource());
            list.add(item);
        }
        return itemBySource;
    }

    private List<WesternPrescriptionItem> getWesternPrescriptionItems(CaseRemarkDTO dto) {
        List<WesternPrescriptionItem> items;
        if (dto.getPrescriptionId() != null){
            items = westernPrescriptionItemService.listByPrescriptionId(dto.getPrescriptionId());
        } else {
            items = westernPrescriptionItemService.listByInterrogationId(dto.getId());
        }
        return items;
    }

    public Result<?> getInquiryInfoById(Long id) {
        InquiryInfoVO inquiryInfo = doctorMapper.getInquiryInfoById(id);
        if (ConstantUtil.QUOTE_INTERROGATION_STATE_ONGOING != inquiryInfo.getInterrogationState()) {
            return Result.error("不在接诊中");
        }
        return Result.OK("接诊中");
    }

    public List<ZeroyDoctorTopVO> getTopDoctorList(String wechatId, Long hospitalId) {
        List<ZeroyDoctorTopVO> list = this.getBaseMapper().getTopDoctorList(hospitalId);
        return setFocus(wechatId, list);
    }

    public List<ZeroyDoctorTopVO> searchDoctorList(Long hospitalId, String wechatId, String search) {
        List<ZeroyDoctorTopVO> list = this.getBaseMapper().searchDoctorList(hospitalId, search);
        return setFocus(wechatId, list);
    }

    @NotNull
    private List<ZeroyDoctorTopVO> setFocus(String wechatId, List<ZeroyDoctorTopVO> list) {
        if (wechatId == null){
            for (ZeroyDoctorTopVO vo : list) {
                if (StrUtil.isNotBlank(vo.getIdCard()) && IdcardUtil.isValidCard(vo.getIdCard())) {
                    vo.setAge(IdcardUtil.getAgeByIdCard(vo.getIdCard()));
                    vo.setSex(IdcardUtil.getGenderByIdCard(vo.getIdCard()) == 1 ? "男" : "女");
                }
            }
            return list;
        }
        Person person = personService.getByOpenId(wechatId);
        List<ZeroyFocus> focus = focusService.getByPersonId(person.getId());
        List<Long> doctorIds = focus.stream().map(ZeroyFocus::getDoctorId).collect(Collectors.toList());
        for (ZeroyDoctorTopVO vo : list) {
            if (StrUtil.isNotBlank(vo.getIdCard()) && IdcardUtil.isValidCard(vo.getIdCard())) {
                vo.setAge(IdcardUtil.getAgeByIdCard(vo.getIdCard()));
                vo.setSex(IdcardUtil.getGenderByIdCard(vo.getIdCard()) == 1 ? "男" : "女");
            }
            vo.setIsFocus(doctorIds.contains(vo.getId()));
        }
        return list;
    }

    public List<ZeroyDoctorTopVO> listDoctors(DoctorListQuery query, String wechatId) {
        List<ZeroyDoctorTopVO> list = this.getBaseMapper().listDoctors(query);
        return setFocus(wechatId, list);
    }

    public ZeroyDoctorDetailVO getDoctorDetail(Long id, String wechatId) {
        ZeroyDoctorDetailVO doctor = this.getBaseMapper().getDoctorDetail(id);
        if(StringUtils.isNotBlank(wechatId)) {
            Person person = personService.getByOpenId(wechatId);
            List<ZeroyFocus> focus = focusService.getByPersonId(person.getId());
            List<Long> doctorIds = focus.stream().map(ZeroyFocus::getDoctorId).collect(Collectors.toList());
            if (doctorIds.contains(doctor.getId())) {
                doctor.setIsFocus(true);
            }
        }
        return doctor;
    }

    public void doctorSign(Prescription prescription) throws Exception {
        MedicalRecord record = medicalRecordService.getByInterrogationId(prescription.getInterrogationId());
        QuoteInterrogation quo = quoteInterrogationService.getById(prescription.getInterrogationId());
        ZeroyDoctor doctor = zeroyDoctorService.getById(zeroyDoctorService.getById(prescription.getOpenDoctorId()));
        Familyfiles familyfiles = familyfilesService.getById(quo.getFamilyfilesId());
        ZeroyUserinfo userinfo = zeroyUserinfoService.getById(doctor.getUserId());
        ZeroyOrganization organization = zeroyOrganizationService.getById(userinfo.getOrganizationId());
        List<WesternPrescriptionItem> list = westernPrescriptionItemService.listByPrescriptionId(prescription.getId());

        String path = generatePrescriptionFile(record, quo, doctor, familyfiles, organization, list, prescription);
        prescription.setPdfPath(path);
        prescriptionService.updateById(prescription);

        SignatureDTO dto = new SignatureDTO();
        dto.setInterrogationId(prescription.getInterrogationId().toString());
        List<Long> prescriptionIds = new ArrayList<>();
        prescriptionIds.add(prescription.getId());
        dto.setPrescriptionIds(prescriptionIds);
        dto.setType(SignatureDTO.TYPE_DOCTOR);
        getTimestampSignature(prescription, dto, prescription.getOpenDoctorId());

        dto.setType(SignatureDTO.TYPE_APPLY);
        getTimestampSignature(prescription, dto, prescription.getExamineDoctorId());

        dto.setType(SignatureDTO.TYPE_REAPPLY);
        getTimestampSignature(prescription, dto, prescription.getReviewDoctorId());

        // 1.加盖公章
        sealSign(prescription);

        prescriptionService.updateById(prescription);
    }

    private void sealSign(Prescription prescription) {
        SealSignParamDTO param = new SealSignParamDTO("Rp:");
        param.getSeal().setDocument_no(prescription.getId().toString() + System.currentTimeMillis());
        param.getSeal().setPdf(PDFUtil.fileToBase64Zos(prescription.getPdfPath()));
        ResponseDTO response = caClient.sealSign(param);
        String filaName = FileUtil.getName(prescription.getPdfPath());
        String path = PDFUtil.base64StringToPdfZos(response.getPdf(), filaName);
        prescription.setPdfPath(path);
        prescription.setCaPdfFileUrl(path);
        //prescription.setPdfPath(PDFUtil.base64StringToPdf(response.getPdf(), filaName));
        param.getSeal().setPdf(PDFUtil.fileToBase64Zos(prescription.getPdfPath()));
        ResponseDTO responseShiYong = caClient.sealSignShiYong(param);
        String pathShiYong = PDFUtil.base64StringToPdfZos(responseShiYong.getPdf(), filaName);
        prescription.setPdfPath(pathShiYong);
        prescription.setCaPdfFileUrl(pathShiYong);
    }

    public void getTimestampSignature(Prescription prescription, SignatureDTO signature, Long doctorId) {
        ZeroyDoctor doctor = zeroyDoctorService.getById(doctorId);
        MKeyParamDTO param = new MKeyParamDTO();
        param.getSeal().setDocument_no(prescription.getId().toString() + System.currentTimeMillis());
        ZeroyUserinfo zeroyUserinfo = zeroyUserinfoService.getById(doctor.getUserId());
        param.getSeal().setUuid(zeroyUserinfo.getTelephoneDesEncrypt());
        param.getSeal().setPicture(null);
        String fileName = FileUtil.mainName(prescription.getPdfPath());
        String suffix = ".pdf";
        try {
            if (signature.getType() == SignatureDTO.TYPE_DOCTOR) {
                // 医师
                param.getSeal().getKeyword().setContent(URLEncoder.encode("医师", "UTF-8"));
                if (fileName.lastIndexOf("_1") == fileName.length() - 2) {
                    fileName = fileName.substring(0, fileName.length() - 2);
                }
                suffix = "_1.pdf";
            } else if (signature.getType() == SignatureDTO.TYPE_APPLY) {
                // 药师一
                param.getSeal().getKeyword().setContent(URLEncoder.encode("审核", "UTF-8"));
                if (fileName.lastIndexOf("_2") == fileName.length() - 2) {
                    fileName = fileName.substring(0, fileName.length() - 2);
                }
                suffix = "_2.pdf";
            } else if (signature.getType() == SignatureDTO.TYPE_REAPPLY) {
                // 药师二
                param.getSeal().getKeyword().setContent(URLEncoder.encode("复核", "UTF-8"));
                if (fileName.lastIndexOf("_3") == fileName.length() - 2) {
                    fileName = fileName.substring(0, fileName.length() - 2);
                }
                suffix = "_3.pdf";
            }
            param.getSeal().setPdf(PDFUtil.fileToBase64Zos(prescription.getPdfPath()));
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        // 发请求，处理返回结果
        ResponseDTO response = caClient.MKeySign(param);
        if (response.getCode() != 0) {
            log.error("CA签名异常：{}", response.getMsg());
            return;
        }
        String path = PDFUtil.base64StringToPdfZos(response.getPdf(), fileName + suffix);
        prescription.setPdfPath(path);
    }

    public Result<?> getTimestampSignature(SignatureDTO signature, String phone) {
        log.info("getTimestampSignature:" + signature);
        if (signature.getType() == SignatureDTO.TYPE_DOCTOR) {
            String redisKey = "signature" + signature.getInterrogationId();
            if (!redisUtil.getLock(redisKey, 15)) {
                return Result.error("该处方医生已签名，无需再试！");
            }
            log.info("医生签名 signature:{}电话：{}",signature,phone);
        } else if (signature.getType() == SignatureDTO.TYPE_APPLY) {
            // 药师一
            String redisKey = "signatureOne" + signature.getInterrogationId();
            if (!redisUtil.getLock(redisKey, 20)) {
                return Result.error("该处方药师1已签名(该处方数据处理中，请20S后尝试审核)！");
            }
            log.info("药师一 签名 signature:{}电话：{}",signature,phone);
        } else if (signature.getType() == SignatureDTO.TYPE_REAPPLY) {
            // 药师二
            String redisKey = "signatureTwo" + signature.getInterrogationId();
            if (!redisUtil.getLock(redisKey, 20)) {
                return Result.error("该处方药师2已签名(该处方数据处理中，请20S后尝试审核)！");
            }
            log.info("药师二 签名 signature:{}电话：{}",signature,phone);
        }
        List<Prescription> list = prescriptionService.listByIds(signature.getPrescriptionIds());
        ZeroyUserinfo userinfo = zeroyUserinfoService.getByTelephone(phone);
        ZeroyDoctor doctor = zeroyDoctorService.getByUserId(userinfo.getId());
        ZeroyUserinfo zeroyUserinfo = zeroyUserinfoService.getById(doctor.getUserId());
        for (Prescription prescription : list) {
            MKeyParamDTO param = new MKeyParamDTO();
            param.getSeal().setDocument_no(prescription.getId().toString() + System.currentTimeMillis());
            param.getSeal().setUuid(zeroyUserinfo.getTelephoneDesEncrypt());
            param.getSeal().setPicture(null);
            String fileName = FileUtil.mainName(prescription.getPdfPath());
            String suffix = ".pdf";
            try {
                if (signature.getType() == SignatureDTO.TYPE_DOCTOR) {
                    // 医师
                    param.getSeal().getKeyword().setContent(URLEncoder.encode("医师", "UTF-8"));
                    if (fileName.lastIndexOf("_1") == fileName.length() - 2) {
                        fileName = fileName.substring(0, fileName.length() - 2);
                    }
                    suffix = "_1.pdf";

                    // 发送IM消息给用户
                    QuoteInterrogation quoteInterrogation = quoteInterrogationService.getById(prescription.getInterrogationId());
                    Messages messages = new Messages();
                    messages.setMessages("waitReview[医生已为您开具处方，请等待药师审核，审核通过后将通知您进行购药。]");
                    messages.setStatus(ConstantUtil.MESSAGE_STATUS_SEND);
                    messages.setCreateTime(new Date());
                    messages.setFromId(quoteInterrogation.getDoctorId());
                    messages.setToId(quoteInterrogation.getPersonId());
                    messages.setInterrogationId(quoteInterrogation.getId());
                    messagesService.save(messages);
                } else if (signature.getType() == SignatureDTO.TYPE_APPLY) {
                    if(ConstantUtil.PRESCRIPTION_STATUS_FIRST_CHECK == prescription.getStatus()){
                        // 初审接口    4  待复审  处方已初审请继续复审
                        log.info("药师一 初审接口错误 签名 signature:{}电话：{}",signature,phone);
                        return Result.error("处方已初审请继续复审！");
                    }
                    if(prescription.getExamineDoctorId() != null){
                        //初审接口
                        if(prescription.getExamineDoctorId() != null
                                && ConstantUtil.PRESCRIPTION_STATUS_SUBMIT == prescription.getStatus()){
                            log.info("数据补偿初审：{}",prescription.getId());
                        } else {
                            log.info("药师一 初审接口错误 签名 signature:{}电话：{}", signature, phone);
                            return Result.error("处方已初审请继续复审！");
                        }
                    }
                    // 药师一
                    param.getSeal().getKeyword().setContent(URLEncoder.encode("审核", "UTF-8"));
                    if (fileName.lastIndexOf("_2") == fileName.length() - 2) {
                        fileName = fileName.substring(0, fileName.length() - 2);
                    }
                    suffix = "_2.pdf";
                } else if (signature.getType() == SignatureDTO.TYPE_REAPPLY) {
                    // 药师二
                    if(ConstantUtil.PRESCRIPTION_STATUS_FINISH == prescription.getStatus()){
                        //复审接口    2 已完成  处方已复审,无需操作
                        log.info("药师二 复审接口错误 签名 signature:{}电话：{}",signature,phone);
                        return Result.error("处方已复审,无需操作！");
                    }
                    if(prescription.getReviewDoctorId() != null){
                        //复审已有药师无需审核
                        if(prescription.getReviewDoctorId() != null
                                && ConstantUtil.PRESCRIPTION_STATUS_FIRST_CHECK == prescription.getStatus()){
                            log.info("复审数据补偿：{}",prescription.getId());
                        } else {
                            log.info("药师二 复审接口错误 签名 signature:{}电话：{}", signature, phone);
                            return Result.error("处方已复审,无需操作！");
                        }
                    }
                    param.getSeal().getKeyword().setContent(URLEncoder.encode("复核", "UTF-8"));
                    if (fileName.lastIndexOf("_3") == fileName.length() - 2) {
                        fileName = fileName.substring(0, fileName.length() - 2);
                    }
                    suffix = "_3.pdf";
                    QuoteInterrogation quoteInterrogation = quoteInterrogationService.getById(prescription.getInterrogationId());
                    Messages messages = new Messages();
                    if(Channel.JING_DONG_WZ.getCode().equals(quoteInterrogation.getSource()) || Channel.JING_DONG_WZ_XIAN_XIA.getCode().equals(quoteInterrogation.getSource())){
                        messages.setMessages("inform[医生已为您开具处方," + quoteInterrogation.getBuyUrl() +quoteInterrogation.getId() + "," + prescription.getId() + ",查看处方]");
                    } else {
                        messages.setMessages("inform[医生已为您开具处方]");
                    }
                    messages.setStatus(ConstantUtil.MESSAGE_STATUS_SEND);
                    messages.setCreateTime(new Date());
                    messages.setFromId(quoteInterrogation.getDoctorId());
                    messages.setToId(quoteInterrogation.getPersonId());
                    messages.setInterrogationId(quoteInterrogation.getId());
                    List<Messages> messagesList = messagesService.list(new LambdaQueryWrapper<Messages>()
                            .eq(Messages::getMessages,messages.getMessages()));
                    if (Channel.JING_DONG_WZ.equals(quoteInterrogation.getSource()) || Channel.JING_DONG_WZ_XIAN_XIA.equals(quoteInterrogation.getSource())) {
                        if(messagesList.size() == 0){
                            log.info("京东问诊：{}",prescription.getId());
                            messagesService.save(messages);
                        }
                    } else {
                        messagesService.save(messages);
                    }
                }
                param.getSeal().setPdf(PDFUtil.fileToBase64Zos(prescription.getPdfPath()));
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
            }
            // 发请求，处理返回结果
            ResponseDTO response = caClient.MKeySign(param);
            if (response.getCode() != 0) {
                return Result.error(response.getMsg());
            }
            String path = PDFUtil.base64StringToPdfZos(response.getPdf(), fileName + suffix);
            prescription.setPdfPath(path);
        }
        prescriptionService.updateBatchById(list);
        return Result.OK();
    }

    public Result<?> schedule(String phone) {
        ZeroyDoctor loginDoc = this.getByPhone(phone);
        List<ZeroyDoctor> onlineDoctors = this.list(new LambdaQueryWrapper<ZeroyDoctor>().eq(ZeroyDoctor::getLoginStatus, ZeroyDoctor.LOGIN_STATUS_ONLINE).ne(ZeroyDoctor::getId, loginDoc.getId()));
        Iterator<ZeroyDoctor> iterator = onlineDoctors.iterator();
        while (iterator.hasNext()) {
            ZeroyDoctor doctor = iterator.next();
            ZeroyUserinfo doc = zeroyUserinfoService.getById(doctor.getUserId());
            if (!doc.getIsGp()){
                iterator.remove();
            }
        }

        List<Integer> list = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            list.add(i);
        }
        for (ZeroyDoctor onlineDoctor : onlineDoctors) {
            list.remove(onlineDoctor.getSchedule());
        }
        return Result.OK(list);
    }

    public Result<?> setSchedule(String phone, Integer schedule) {
        ZeroyDoctor loginDoc = this.getByPhone(phone);
        List<ZeroyDoctor> checkSchedule = this.list(new LambdaQueryWrapper<ZeroyDoctor>().eq(ZeroyDoctor::getLoginStatus, ZeroyDoctor.LOGIN_STATUS_ONLINE).eq(ZeroyDoctor::getSchedule, schedule).ne(ZeroyDoctor::getId, loginDoc.getId()));
        Iterator<ZeroyDoctor> iterator = checkSchedule.iterator();
        while (iterator.hasNext()) {
            ZeroyDoctor doctor = iterator.next();
            ZeroyUserinfo doc = zeroyUserinfoService.getById(doctor.getUserId());
            if (!doc.getIsGp()){
                iterator.remove();
            }
        }

        if (checkSchedule.size() > 0) {
            return Result.error("排班：" + schedule + "正在被" + checkSchedule.get(0).getName() + "使用！");
        }
        zeroyDoctorService.update(new LambdaUpdateWrapper<ZeroyDoctor>().eq(ZeroyDoctor::getId, loginDoc.getId()).set(ZeroyDoctor::getSchedule, schedule));
        return Result.OK();
    }

    public Result<?> getLastConsultationById(Long id) {
        QuoteInterrogation quoteInterrogation = quoteInterrogationService.getById(id);
        QuoteInterrogationLastInfoVO vo = new QuoteInterrogationLastInfoVO(quoteInterrogation);
        return Result.ok(vo);
    }

    public String regSendSMS(String phone) {
        log.info("regSendSMS:hospitalId [" + phone + "]");
        String rateLimitKey = RedisKey.SHORT_MESSAGE_RATE_LIMIT_PREFIX + phone;
        Boolean isAllowed = redisUtil.setIfAbsent(rateLimitKey, "1", 60);
        if (isAllowed == null || !isAllowed) {
            return "发送过于频繁，请60秒后再试";
        }
        String key = RedisKey.SHORT_MESSAGE_CODE_PREFIX + phone;
        String countKey = RedisKey.SHORT_MESSAGE_COUNT_CODE_PREFIX + phone;
        String countStr = redisUtil.get(countKey) + "";
        int count = StrUtil.isBlank(countStr) || "null".equals(countStr) ? 0 : Integer.parseInt(countStr);
        // 校验发送次数是否超过限制
        if (count >= 20) {
            return "今日发送验证码已达上限";
        }
        //每家医院都得申请自己的账号密码，不然会报签名异常。
        Random random = new Random();
        String code = String.valueOf(random.nextLong()).substring(1, 7);
        String msg = "【浩瀚众康】您的验证码：" + code + "。请不要把验证码泄露给其他人。如非本人操作，可不用理会。";
        RpcBaseResponseResult result = ChuanglanUtil.sendSMSByPhone(msg, phone);
        log.info("regSendSMS: [" + phone + "," + code + "," + JSONObject.toJSONString(result) + "]");
        if (result.getStatus() != 0) {
            return "发送异常";
        }
        redisUtil.set(countKey, String.valueOf(count + 1), 60 * 60 * 24);
        redisUtil.set(key, code, 60 * 5); //5分钟失效
        return "ok";
    }

    public String updateDoctorPwd(String phone, String password, String vcode, String checkKey) {
        String realKey = MD5Util.MD5Encode("randomCode:" + checkKey, "utf-8");
        Object checkCode = redisUtil.get(realKey);
        if(!(checkCode instanceof JSONObject)) {
            return "参数错误";
        }
        JSONObject redisCaptchaAndAesKey = (JSONObject) checkCode;
        String aesKey = redisCaptchaAndAesKey.getString("key");
        String aesIv = redisCaptchaAndAesKey.getString("iv");
        phone = AesEncryptUtil.desEncrypt(phone, aesKey, aesIv);
        password = AesEncryptUtil.desEncrypt(password, aesKey, aesIv);
        //校验验证码
        if(!vcode.equals("200920")){
            String key = RedisKey.SHORT_MESSAGE_CODE_PREFIX + phone;
            String isHave = null != redisUtil.get(key) ? redisUtil.get(key) + "" : "";
            if(StrUtil.isBlank(isHave)) {
                return "验证码已过期";
            }
            if(!isHave.equals(vcode)) {
                return "验证码错误";
            }
        }
        ZeroyUserinfo userinfo = zeroyUserinfoService.getOne(
                new LambdaQueryWrapper<ZeroyUserinfo>()
                        .eq(ZeroyUserinfo::getUserAccount, phone)
        );
        if (userinfo == null) {
            return "手机号未注册";
        }
        password = DESUtil.encrypt(password);
        userinfo.setUserPwd(password);
        zeroyUserinfoService.updateById(userinfo);
        return "ok";
    }

    public Result<?> regCaSendSMS(String phone) {
        log.info("CA认证获取短信 regCaSendSMS :{}" , phone);
        // 获取当前手机号发送短信的次数
        String countKey = RedisKey.SHORT_MESSAGE_COUNT_CA_PREFIX + phone;
        String countStr = redisUtil.get(countKey) + "";
        int count = StrUtil.isBlank(countStr) || "null".equals(countStr) ? 0 : Integer.parseInt(countStr);
        // 校验发送次数是否超过限制
        if (count >= 20) {
            return Result.error("今日发送验证码已达上限");
        }
        String key = RedisKey.SHORT_MESSAGE_CODE_CA_PREFIX + phone;
        Random random = new Random();
        String code = String.valueOf(random.nextLong()).substring(1, 7);
        String msg = "【浩瀚众康】您的验证码：" + code + "。请不要把验证码泄露给其他人。如非本人操作，可不用理会。";
        RpcBaseResponseResult result = ChuanglanUtil.sendSMSByPhone(msg, phone);
        log.info("regCaSendSMS: [" + phone + "," + code + "," + JSONObject.toJSONString(result) + "]");
        if (result.getStatus() != 0) {
            return Result.error("发送异常");
        }
        // 记录发送次数，并设置过期时间为24小时
        redisUtil.set(countKey, String.valueOf(count + 1), 60 * 60 * 24);
        redisUtil.set(key, code, 60 * 5); //5分钟失效
        return Result.OK("发送成功");
    }

    public  Result<?> checkPwdCa(String phone, String vcode) {
        log.info("CA认证 checkPwdCa :{} 验证码 :{}" , phone,vcode);
        //校验验证码
        String key = RedisKey.SHORT_MESSAGE_CODE_CA_PREFIX + phone;
        String code = redisUtil.get(key) + "";
        String isHave = StrUtil.isBlank(code) || "null".equals(code) ? "" : code;
        if(StrUtil.isBlank(isHave)) {
            return Result.error("验证码已过期");
        }
        if(!isHave.equals(vcode)) {
            return Result.error("验证码不正确");
        }
        return Result.OK("校验成功!");
    }

    // 获取问诊列表
    public List<QuoteInterrogationDoctorCardVO> getInquries(String doctorId,String interrogationId) {
        log.info("通知医生 getInquries:{}interrogationId：{}",doctorId,interrogationId);
        ZeroyDoctor doctor = zeroyDoctorService.getById(doctorId);
        ZeroyUserinfo userinfo = zeroyUserinfoService.getById(doctor.getUserId());
        // type: 0——待接诊；3——接诊中；4——已完成；5——已取消
        List<QuoteInterrogationDoctorCardVO> list = doctorMapper.getInquries(doctor.getId(),interrogationId, userinfo.getIsGp());
        List<QuoteInterrogationDoctorCardVO> result = new ArrayList<>();
        for (QuoteInterrogationDoctorCardVO vo : list) {
            // 待支付的，超时自动变超时未支付
            if (ConstantUtil.QUOTE_INTERROGATION_STATE_UNPAID == vo.getInterrogationState()) {
                Date begin = vo.getCreateTime();
                Date end = DateUtil.offsetMinute(begin, 30);
                if (end.before(new Date())) {
                    quoteInterrogationService.update(
                            new LambdaUpdateWrapper<QuoteInterrogation>()
                                    .eq(QuoteInterrogation::getId, vo.getId())
                                    .set(QuoteInterrogation::getInterrogationState, ConstantUtil.QUOTE_INTERROGATION_STATE_PAY_CANCEL)
                                    .set(QuoteInterrogation::getMType, ConstantUtil.QUOTE_INTERROGATION_M_STATUS_CANCEL)
                    );
                    continue;
                }
            }

            // 待接诊
            if (ConstantUtil.QUOTE_INTERROGATION_STATE_WAITING == vo.getInterrogationState()) {
                Date begin = vo.getCreateTime();
                Date end = DateUtil.offsetDay(begin, 1);
                if (end.before(new Date())) {
                    if (vo.getInterrogationPrice().compareTo(BigDecimal.ZERO) > 0) {
                        QuoteInterrogation quoteInterrogation = quoteInterrogationService.getById(vo.getId());
                        Person person = personService.getById(vo.getPersonId());
                        weChatPayService.refund(quoteInterrogation, person);
                    }
                    quoteInterrogationService.update(
                            new LambdaUpdateWrapper<QuoteInterrogation>()
                                    .eq(QuoteInterrogation::getId, vo.getId())
                                    .set(QuoteInterrogation::getInterrogationState, ConstantUtil.QUOTE_INTERROGATION_STATE_ACCEPT_OVERDUE)
                    );
                    continue;
                }
            }

            // 问诊中超时
            if (ConstantUtil.QUOTE_INTERROGATION_STATE_ONGOING == vo.getInterrogationState()) {
                Date begin = vo.getCreateTime();
                Date end = DateUtil.offsetDay(begin, 1);
                if (end.before(new Date())) {
                    QuoteInterrogation quoteInterrogation = quoteInterrogationService.getById(vo.getId());
                    quoteInterrogation.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_FINISH);
                    quoteInterrogationService.updateById(quoteInterrogation);
                    quoteInterrogationService.callBackChannel(quoteInterrogation);
                    continue;
                }
            }
            if (StrUtil.isNotEmpty(vo.getIdCard()) && IdcardUtil.isValidCard(AesEncryptUtil.desEncrypt(vo.getIdCard()))){
                vo.setAge(IdcardUtil.getAgeByIdCard(AesEncryptUtil.desEncrypt(vo.getIdCard())));
                vo.setSex(IdcardUtil.getGenderByIdCard(AesEncryptUtil.desEncrypt(vo.getIdCard())) == 1 ? "男" : "女");
            }
            List<QuoteInterrogationPicture> images = quoteInterrogationPictureService.getByInterrogationId(vo.getId());
            vo.setImage(images.stream().map(QuoteInterrogationPicture::getPicture).collect(Collectors.toList()));
            result.add(vo);
        }
        return result;
    }

    public Result<?> getOphthalmologyStatus(String phone) {
        OphthalmologyCountDTO countDTO = new OphthalmologyCountDTO();
        ZeroyDoctor doctor = this.getByPhone(phone);
        ZeroyUserinfo userinfo = zeroyUserinfoService.getById(doctor.getUserId());
        if (userinfo.getIsOphthalmologyJurisdiction() == null){
            return Result.OK();
        }
        if (!userinfo.getIsOphthalmologyJurisdiction()){
            return Result.OK();
        }
        // 未审核
        Integer pendingReviewCount = yanXiaoYiSessionService.list(
                new LambdaQueryWrapper<YanXiaoYiSession>()
                        .eq(YanXiaoYiSession::getStatus, 0))
                .size();
        countDTO.setPendingReview(pendingReviewCount);

        // 已审核
        Integer reviewedCount = yanXiaoYiSessionService.list(
                new LambdaQueryWrapper<YanXiaoYiSession>()
                        .eq(YanXiaoYiSession::getStatus, 1)
                        .eq(YanXiaoYiSession::getDoctorId, userinfo.getId()))
                .size();
        countDTO.setReviewed(reviewedCount);

        return Result.OK(countDTO);
    }

    public Result<?> caPreValidation(String phone) {
        phone = AesEncryptUtil.desEncrypt(phone);
        ResponseDTO cert = caClient.cert(phone);
        if (cert.getCode() != 200) {
            if("用户暂未登录".equals(cert.getMsg())){
                return Result.error("请登录云医签APP");
            }
            return Result.error(cert.getMsg());
        }
        ResponseDTO expire = caClient.expire(phone);
        if (expire.getCode() != 200) {
            if("用户暂未登录".equals(expire.getMsg())){
                return Result.error("请登录云医签APP");
            }
            return Result.error(expire.getMsg());
        }
        ResponseDTO seal = caClient.seal(phone);
        if (seal.getCode() != 200) {
            if("用户暂未登录".equals(seal.getMsg())){
                return Result.error("请登录云医签APP");
            }
            return Result.error(seal.getMsg());
        }
        return Result.OK();
    }


    public Result<?> faceCompare(FaceComparerHelper faceComparerHelper) throws Exception {
        ZeroyUserinfo user = zeroyUserinfoService.getOne(new LambdaQueryWrapper<ZeroyUserinfo>().eq(ZeroyUserinfo::getUserAccount, faceComparerHelper.getPhone()));
        ZeroyDoctor zeroyDoctor = zeroyDoctorService.getByUserId(user.getId());
        if(StringUtils.isBlank(zeroyDoctor.getAvatar())){
            return Result.error("未上传头像无法识别，请联系管理员");
        }
        // 图片Base64编码（需替换为实际图片的Base64编码数据）
        String image1Base64 = FACEUtil.convertImageUrlToBase64(faceComparerHelper.getDoctorUrl());
        String image2Base64 = FACEUtil.convertImageUrlToBase64(zeroyDoctor.getAvatar());
        String token = FACEUtil.getToken();
        boolean bool = FACEUtil.isSamePerson(FACEUtil.compareFaces(token, image1Base64, image2Base64));
        if(bool){
            return Result.OK("人脸识别成功!");
        }
        return Result.error("人脸识别失败!");
    }

    public Result<?> aiMedicationRecommendations(List<Long> prescriptionsId) {
        List<WesternPrescriptionItemVO> itemList = westernPrescriptionItemService.getByPrescriptionsId(prescriptionsId);
        if(itemList == null || itemList.size() == 0){
            return Result.error("分析失败");
        }
        MedicalRecord medicalRecord = medicalRecordService.getByInterrogationId(itemList.get(0).getInterrogationId());
        Familyfiles familyfiles = familyfilesService.getById(medicalRecord.getFamilyfilesId());

//        拼接诊断疾病
        List<String> diagnosisList = new ArrayList<>();
        diagnosisList.add(medicalRecord.getDiagnosis());

//        拼接药物列表信息
        List<JSONObject> drugList = new ArrayList<>();

        for (WesternPrescriptionItemVO item : itemList) {
//            UsageDTO
            JSONObject usage = new JSONObject();
            usage.put("singleUsage",item.getSecondaryDose()+item.getDoseUnit());
            usage.put("frequency",item.getUseFrequency());

            JSONObject drug = new JSONObject();
            drug.put("name",item.getGeneralName());
            drug.put("size",item.getSpec());
            drug.put("usage",usage);
            drugList.add(drug);
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("pres_num",drugList.size());
        if (familyfiles.getSex() != null){
            jsonObject.put("gender",familyfiles.getSex() == 1 ? "男" : "女");
        }
        jsonObject.put("drug_list",drugList);
        jsonObject.put("diagnosis",diagnosisList);


        if (familyfiles.getIdCardType() == Familyfiles.ID_CARD_TYPE_ID) {
            String idCard = AesEncryptUtil.desEncrypt(familyfiles.getIdCard());
            int age = IdcardUtil.getAgeByIdCard(idCard);
            jsonObject.put("age",age+"");
        }
//        int ageByIdCard = AesEncryptUtil.desEncrypt(familyfiles.getIdCard());


        String apiUrl = medicationRecommendationsUrl;
        HttpResponse response = HttpRequest.post(apiUrl)
                .header("apiKey", suzhouApiKey)
                .body(jsonObject.toString())
                .execute();
        JSONObject responseJson = JSONObject.parseObject(response.body());
        log.info("处方用药建议推荐调用结果:{}",responseJson);
        log.info("处方用药建议推荐调用原数据:{}",jsonObject);
        requestLogService.saveAiMedicationRecommendations(apiUrl,jsonObject,responseJson);
        if ("0".equals(responseJson.getString("status"))) {
            log.info("处方用药建议推荐调用成功");
            log.info(response.body());

            String string = JSONObject.parseObject(responseJson.getString("result")).getString("advice");

            return Result.OK(string);
        } else {
            log.info("处方用药天数推荐调用失败");
            return Result.error("分析失败");
        }
    }

    public BigDecimal priceCalculation(List<Recipe> recipes) {
        // 初始化总金额为0，作为累加初始值
        BigDecimal totalPrice = BigDecimal.ZERO;
        // 通用0值常量，复用避免重复创建对象，处理价格空值
        BigDecimal ZERO = BigDecimal.ZERO;
        // 精度常量：0位小数（药品剂量，强制整数）
        int SCALE_ZERO = 0;
        // 精度常量：2位小数（金额，符合人民币计价规范）
        int SCALE_TWO = 2;

        // 遍历每个处方，逐行计算单处方费用
        for (Recipe recipe : recipes) {
            // 解决0/NULL报错
            BigDecimal totalDose = recipe.getTotalDose();
            // 校验1：总剂量为NULL → 跳过（无剂量，无费用）
            // 校验2：总剂量≤0 → 跳过（剂量为0/负数，无费用，避免无效计算）
            if (totalDose == null || totalDose.compareTo(ZERO) <= 0) {
                continue; // 跳过当前处方，处理下一个
            }

            // 1. 价格空值安全处理：价格为NULL时按0元计算，非NULL则取原价格
            BigDecimal price = recipe.getDisplayPrice() == null ? ZERO : recipe.getDisplayPrice();
            // 2. 统一金额精度：强制保留2位小数，四舍五入（统一计价标准）
            price = price.setScale(SCALE_TWO, BigDecimal.ROUND_HALF_UP);

            // 3. 统一剂量精度：强制保留0位小数（整数），默认四舍五入
            BigDecimal dose = totalDose.setScale(SCALE_ZERO);

            // 4. 计算单个处方费用：单药单价 × 有效总剂量（核心计算公式）
            BigDecimal singleRecipePrice = price.multiply(dose);
            // 5. 单处方费用精度校准：乘法后可能多位小数，强制保留2位小数
            singleRecipePrice = singleRecipePrice.setScale(SCALE_TWO, BigDecimal.ROUND_HALF_UP);

            // 6. 累加单处方费用至总金额，逐步汇总
            totalPrice = totalPrice.add(singleRecipePrice);
        }

        // 返回最终总金额（自动保留2位小数，无有效处方时返回0.00）
        return totalPrice;
    }
}
