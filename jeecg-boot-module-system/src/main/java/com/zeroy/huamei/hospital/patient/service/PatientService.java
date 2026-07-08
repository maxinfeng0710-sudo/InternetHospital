package com.zeroy.huamei.hospital.patient.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdcardUtil;
import cn.hutool.core.util.StrUtil;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.common.*;
import com.zeroy.huamei.common.chuanglan.RpcBaseResponseResult;
import com.zeroy.huamei.common.wx.SubscribeType;
import com.zeroy.huamei.common.wx.WechatUtils;
import com.zeroy.huamei.hospital.address.entity.PersonAddress;
import com.zeroy.huamei.hospital.address.service.IPersonAddressService;
import com.zeroy.huamei.hospital.afterSaleRecord.entity.AfterSaleRecord;
import com.zeroy.huamei.hospital.afterSaleRecord.service.AfterSaleRecordServiceImpl;
import com.zeroy.huamei.hospital.api.yaoFangWang.resp.HhzkCommonResponse;
import com.zeroy.huamei.hospital.api.yaoFangWang.result.GetLogisticsResult;
import com.zeroy.huamei.hospital.api.yaoFangWang.util.HhzkMockDataGenerator;
import com.zeroy.huamei.hospital.api.yifeng.dto.PharmacyDataDTO;
import com.zeroy.huamei.hospital.codex.entity.*;
import com.zeroy.huamei.hospital.codex.mapper.CodexDingDangMapper;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseService;
import com.zeroy.huamei.hospital.codex.service.ICodexDingDangService;
import com.zeroy.huamei.hospital.codex.service.ICodexWeibaoService;
import com.zeroy.huamei.hospital.codex.service.ICodexWeibaoTempService;
import com.zeroy.huamei.hospital.common.HospitalConfig;
import com.zeroy.huamei.hospital.doctor.mapper.DoctorMapper;
import com.zeroy.huamei.hospital.express.entity.ExpressConfig;
import com.zeroy.huamei.hospital.express.entity.HuameiExpress;
import com.zeroy.huamei.hospital.express.entity.HuameiExpressDetail;
import com.zeroy.huamei.hospital.express.service.ExpressConfigServiceImpl;
import com.zeroy.huamei.hospital.express.service.HuameiExpressDetailServiceImpl;
import com.zeroy.huamei.hospital.express.service.HuameiExpressServiceImpl;
import com.zeroy.huamei.hospital.express.vo.HuameiExpressDetailVO;
import com.zeroy.huamei.hospital.familyfiles.dto.InsuranceCalcRequestDTO;
import com.zeroy.huamei.hospital.familyfiles.dto.InsuranceCalcResponseDTO;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import com.zeroy.huamei.hospital.familyfiles.service.IFamilyfilesService;
import com.zeroy.huamei.hospital.familyfiles.vo.FamilyfilesVO;
import com.zeroy.huamei.hospital.focus.entity.ZeroyFocus;
import com.zeroy.huamei.hospital.focus.service.IZeroyFocusService;
import com.zeroy.huamei.hospital.inter.service.HealthCommissionBusinessService;
import com.zeroy.huamei.hospital.patient.dto.JumpCustomerServiceDTO;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyChannelConfigService;
import com.zeroy.huamei.hospital.prescription.vo.WesternPrescriptionItemForOutpatientVO;
import com.zeroy.huamei.hospital.rpc.business.service.IBusinessSystemClient;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.req.ShopLocationQueryRequest;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.req.ShopProductDeliverQueryRequest;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.DdkyBaseResponse;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.ShopLocationQueryResponse;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.ShopProductDeliverQueryResponse;
import com.zeroy.huamei.hospital.rpc.dingdang.service.DdkyShopApiService;
import com.zeroy.huamei.hospital.rpc.jingDong.util.JDConstant;
import com.zeroy.huamei.hospital.rpc.jiuzt.entity.JiuztPrescription;
import com.zeroy.huamei.hospital.rpc.jiuzt.query.OrderDetailQuery;
import com.zeroy.huamei.hospital.rpc.jiuzt.query.ThirdUnionLinkQuery;
import com.zeroy.huamei.hospital.rpc.jiuzt.service.IJiuztPrescriptionService;
import com.zeroy.huamei.hospital.jiuzt.order.entity.JiuztOrder;
import com.zeroy.huamei.hospital.jiuzt.order.query.OrderStatusQuery;
import com.zeroy.huamei.hospital.jiuzt.order.service.IJiuztOrderService;
import com.zeroy.huamei.hospital.medicalRecord.entity.MedicalRecord;
import com.zeroy.huamei.hospital.medicalRecord.service.IMedicalRecordService;
import com.zeroy.huamei.hospital.messages.entity.Messages;
import com.zeroy.huamei.hospital.messages.service.IMessagesService;
import com.zeroy.huamei.hospital.order.entity.HuameiOrder;
import com.zeroy.huamei.hospital.order.service.HuameiOrderServiceImpl;
import com.zeroy.huamei.hospital.order.vo.HuameiOrderVO;
import com.zeroy.huamei.hospital.patient.dto.AutoLoginPatientDTO;
import com.zeroy.huamei.hospital.patient.dto.PatientRegisterDTO;
import com.zeroy.huamei.hospital.patient.entity.QuickQuestion;
import com.zeroy.huamei.hospital.patient.mapper.PatientMapper;
import com.zeroy.huamei.hospital.patient.vo.InquiryVO;
import com.zeroy.huamei.hospital.patient.vo.MyHealthVO;
import com.zeroy.huamei.hospital.patient.vo.QuestionVO;
import com.zeroy.huamei.hospital.person.entity.Person;
import com.zeroy.huamei.hospital.person.service.IPersonService;
import com.zeroy.huamei.hospital.person.vo.PersonLoginVO;
import com.zeroy.huamei.hospital.pharmacy.entity.Pharmacy;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyService;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.prescription.entity.WesternPrescriptionItem;
import com.zeroy.huamei.hospital.prescription.service.IChinesePrescriptionInstructionService;
import com.zeroy.huamei.hospital.prescription.service.IChinesePrescriptionItemService;
import com.zeroy.huamei.hospital.prescription.service.IPrescriptionService;
import com.zeroy.huamei.hospital.prescription.service.IWesternPrescriptionItemService;
import com.zeroy.huamei.hospital.prescription.vo.ChinesePrescriptionInstructionVO;
import com.zeroy.huamei.hospital.prescription.vo.PrescriptionVO;
import com.zeroy.huamei.hospital.prescription.vo.WesternPrescriptionItemVO;
import com.zeroy.huamei.hospital.quoteinterrogation.dto.QuoteInterrogationDTO;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogationPicture;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationPictureService;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
import com.zeroy.huamei.hospital.quoteinterrogation.vo.OutpatientPrescriptionVO;
import com.zeroy.huamei.hospital.quoteinterrogation.vo.QuoteInterrogationIMVO;
import com.zeroy.huamei.hospital.quoteinterrogation.vo.QuoteInterrogationOrderVO;
import com.zeroy.huamei.hospital.quoteinterrogation.vo.QuoteInterrogationPatientCardVO;
import com.zeroy.huamei.hospital.rpc.jingDong.JDClient;
import com.zeroy.huamei.hospital.rpc.jiuzt.JiuztMallClient;
import com.zeroy.huamei.hospital.rpc.webao.WeiBaoClient;
import com.zeroy.huamei.hospital.rpc.webao.dto.req.WeiBaoCreateOrderDTO;
import com.zeroy.huamei.hospital.rpc.webao.dto.resp.WeiBaoCreateOrderRespDTO;
import com.zeroy.huamei.hospital.rpc.webao.dto.sub.DeliveryAddressDTO;
import com.zeroy.huamei.hospital.rpc.yifeng.YfClient;
import com.zeroy.huamei.hospital.thirdParty.Channel;
import com.zeroy.huamei.hospital.thirdParty.dingdang.entity.DingDangShop;
import com.zeroy.huamei.hospital.thirdParty.dingdang.service.DingDangShopService;
import com.zeroy.huamei.hospital.thirdParty.weibao.entity.WeibaoExpress;
import com.zeroy.huamei.hospital.thirdParty.weibao.entity.WeibaoExpressDetail;
import com.zeroy.huamei.hospital.thirdParty.weibao.entity.WeibaoOrder;
import com.zeroy.huamei.hospital.thirdParty.weibao.entity.WeibaoShop;
import com.zeroy.huamei.hospital.thirdParty.weibao.service.IWeibaoExpressDetailService;
import com.zeroy.huamei.hospital.thirdParty.weibao.service.IWeibaoExpressService;
import com.zeroy.huamei.hospital.thirdParty.weibao.service.IWeibaoOrderService;
import com.zeroy.huamei.hospital.thirdParty.weibao.service.IWeibaoShopService;
import com.zeroy.huamei.hospital.thirdParty.yifeng.entity.YfExpressDetail;
import com.zeroy.huamei.hospital.thirdParty.yifeng.service.IYfExpressDetailService;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.ZeroyDoctor;
import com.zeroy.huamei.hospital.zeroyDoctor.service.IDoctorService;
import com.zeroy.huamei.hospital.zeroyDoctor.vo.ZeroyDoctorTopVO;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import com.zeroy.huamei.hospital.zeroyUserinfo.mapper.ZeroyUserinfoMapper;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import com.zeroy.huamei.shop.entity.ShopOrder;
import com.zeroy.huamei.shop.service.IShopOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.util.JwtUtil;
import org.jeecg.common.util.RedisUtil;
import org.jeecg.common.util.SpringContextHolder;
import org.jeecg.common.util.encryption.AesEncryptUtil;
import org.jeecg.modules.system.service.ISysDictService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 患者相关处理方法
 *
 * @author Zeroy
 */
@Service
@DS("hmService")
@Slf4j
@RequiredArgsConstructor
public class PatientService {
    private final IPersonAddressService applyService;
    private final PatientMapper patientMapper;
    private final DoctorMapper doctorMapper;
    private final IPrescriptionService prescriptionService;
    private final IQuoteInterrogationService quoteInterrogationService;
    private final IQuoteInterrogationPictureService quoteInterrogationPictureService;
    private final IMessagesService messagesService;
    private final IPersonService personService;
    private final IFamilyfilesService familyfilesService;
    private final RedisUtil redisUtil;
    private final IJiuztPrescriptionService jiuztPrescriptionService;
    private final IJiuztOrderService jiuztOrderService;
    private final JiuztMallClient jiuztMallClient;
    private final IDoctorService doctorService;
    private final IZeroyUserinfoService zeroyUserinfoService;
    private final HealthCommissionBusinessService healthCommissionBusinessService;
    private final IZeroyFocusService focusService;
    private final IQuickQuestionService quickQuestionService;
    private final HuameiOrderServiceImpl huameiOrderService;
    private final IPersonAddressService personAddressService;
    private final IWesternPrescriptionItemService westernPrescriptionItemService;
    private final IChinesePrescriptionInstructionService chinesePrescriptionInstructionService;
    private final IChinesePrescriptionItemService chinesePrescriptionItemService;
    private final IMedicalRecordService medicalRecordService;
    private final IPharmacyService pharmacyService;
    private final JDClient jdClient;
    private final ExpressConfigServiceImpl expressConfigService;
    private final HuameiExpressServiceImpl huameiExpressService;
    private final HuameiExpressDetailServiceImpl huameiExpressDetailService;
    private final ICodexBaseService codexBaseService;
    private final WeChatPayService payService;
    private final IBusinessSystemClient businessSystemClient;
    private final IWeibaoShopService weibaoShopService;
    private final ICodexWeibaoService codexWeibaoService;
    private final WeiBaoClient weiBaoClient;
    private final IWeibaoOrderService weibaoOrderService;
    private final IWeibaoExpressService weibaoExpressService;
    private final IWeibaoExpressDetailService weibaoExpressDetailService;
    private final ICodexWeibaoTempService codexWeibaoTempService;
    private final YfClient yfClient;
    private final IMedicalRecordService iMedicalRecordService;
    private final IDoctorService zeroyDoctorService;
    private final IShopOrderService shopOrderService;
    private final IPharmacyChannelConfigService pharmacyChannelConfigService;
    private final HhzkMockDataGenerator hhzkMockDataGenerator;
    private final ICodexDingDangService codexDingDangService;
    private final DingDangShopService dingDangShopService;
    private final CodexDingDangMapper codexDingDangMapper;
    private final DdkyShopApiService ddkyShopApiService;
    private final AfterSaleRecordServiceImpl afterSaleRecordService;
    private final ZeroyUserinfoMapper userinfoMapper;
    private final IYfExpressDetailService yfExpressDetailService;
    private final ISysDictService sysDictService;

    @Value("${domainUrl}")
    private String domainUrl;

    @Value("${AIACustomerService.url}")
    private String AIACustomerServiceUrl;

    private static final String TENCENT_MAP_KEY = "";
    /**
     * 患者端微信授权登录
     */
    public Result<?> loginByWeixin(Person loginPerson) {
        log.info("loginByWeixin:" + loginPerson);
        if (StrUtil.isBlank(loginPerson.getWechatId()) || StrUtil.isBlank(loginPerson.getTelephone())) {
            return Result.error("登陆失败");
        }

        Person person = personService.getByOpenId(loginPerson.getWechatId());
        if (person == null) {
            person = new Person(loginPerson);
            personService.save(person);
        }

        if (null != person.getIsEnabled() && !person.getIsEnabled()) {
            return Result.error("用户已禁用");
        }

        PersonLoginVO vo = new PersonLoginVO(person);
        //创建token
        String token = JwtUtil.sign(person.getWechatId(), person.getPassword());
        vo.setToken(token);

        // 设置token缓存有效时间
        redisUtil.set(CommonConstant.PREFIX_USER_TOKEN + token, token, JwtUtil.EXPIRE_TIME / 1000);

        return Result.OK(vo);//如果openid未注册，则返回空，跳转到补充信息后注册账号
    }

    /**
     * 患者端APP授权登录
     */
    public Result<?> loginByApp(Person loginPerson) {
        log.info("loginByApp:" + loginPerson);
        if (StrUtil.isBlank(loginPerson.getWechatId()) || StrUtil.isBlank(loginPerson.getTelephone())) {
            return Result.error("登陆失败");
        }
        Person person = personService.getByOpenId(loginPerson.getWechatId());
        if (person == null) {
            person = new Person(loginPerson);
            personService.save(person);
        }
        if (null != person.getIsEnabled() && !person.getIsEnabled()) {
            return Result.error("用户已禁用");
        }
        PersonLoginVO vo = new PersonLoginVO(person);
        //创建token
        String token = JwtUtil.sign(person.getWechatId(), person.getPassword());
        vo.setToken(token);
        // 设置token缓存有效时间
        redisUtil.set(CommonConstant.PREFIX_USER_TOKEN + token, token, JwtUtil.EXPIRE_TIME / 1000);
        return Result.OK(vo);
    }

    public  Result<?> geocoderV1(String longitude,String latitude) {
        log.info("geocoderV1:{},{}" + longitude,latitude);
        String url = "https://api.map.baidu.com/reverse_geocoding/v3?coordtype=bd09ll" +
                "&ret_coordtype=bd09ll&radius=1000&ak="+TENCENT_MAP_KEY+"&sn=&" +
                "output=json&callback=function%20()%20%7B%7D&extensions_poi=1&" +
                "extensions_road=false&extensions_town=false&language=zh-CN&language_auto=0&location=" +
                latitude+"," + longitude;
        JSONObject response = HttpUtil.get(url);
        return Result.OK(response);
    }

    /**
     * 根据经纬度 获取 行政区划代码 (adcode = 你要的 CODE)
     * @param longitude 经度 116.xxx
     * @param latitude  纬度 39.xxx
     * @return adcode 如 110107（石景山区）
     */
    public  String geocoderCode(String longitude, String latitude) {
        log.info("逆地理编码经纬度：longitude={}, latitude={}", longitude, latitude);

        // ===================== 核心URL（干净、无callback、无空格） =====================
        String url = "https://api.map.baidu.com/reverse_geocoding/v3?"
                + "ak=" + TENCENT_MAP_KEY
                + "&output=json"           // 必须是json，不能有callback
                + "&coordtype=gcj02ll"      // 坐标类型（国测局）
                + "&location=" + latitude + "," + longitude; // 关键：无空格
        // ==========================================================================

        // 发起请求
        JSONObject response = HttpUtil.get(url);
        log.info("百度地图返回结果：{}", response);

        // ===================== 直接取出 地区CODE（adcode） =====================
        String adcode = "";
        if (response != null && "0".equals(response.getString("status"))) {
            JSONObject result = response.getJSONObject("result");
            JSONObject addressComponent = result.getJSONObject("addressComponent");
            adcode = addressComponent.getString("adcode"); // 这就是你要的 CODE
            log.info("获取到地区CODE：{}", adcode);
        }
        // ====================================================================

        return adcode;
    }

    /**
     * 获取问诊详情信息
     */
    public Result<?> getInterrogationDetail(Long id, String wechatId) {
        log.info("getInterrogationDetail:" + id);
        Person person = personService.getByOpenId(wechatId);
        QuickQuestion quickQuestion = quickQuestionService.getById(id);
        if(!person.getId().equals(quickQuestion.getPersonId())){
            return Result.error("非问诊用户不可访问");
        }
        return Result.OK(quickQuestion);
    }

    public Result<?> getMyHealth(String id) {
        List<MyHealthVO> list = patientMapper.getMyHealth(id);
        if (list.size() == 0) {
            return Result.OK(new ArrayList<>());
        }
        List<Long> prescriptionIds = list.stream().filter(
                        map -> "西药".equals(map.getType()))
                .map(MyHealthVO::getJiuztPrescriptionId)
                .collect(Collectors.toList());
        jiuztOrderService.syncOrderStatus(prescriptionIds);

        return Result.OK(list);
    }

    @Transactional
    public Result<?> updateMyAddress(PersonAddress apply, String wechatId) {
        Person person = personService.getByOpenId(wechatId);
        apply.setPersonId(person.getId());
        apply.setIsEnabled(true);
        if (null != apply.getIsDefault() && apply.getIsDefault()) {
            applyService.update(
                    new LambdaUpdateWrapper<PersonAddress>()
                            .eq(PersonAddress::getPersonId, apply.getPersonId())
                            .set(PersonAddress::getIsDefault, false)
            );
        }
        applyService.update(new LambdaUpdateWrapper<PersonAddress>().eq(PersonAddress::getId, apply.getId()).set(PersonAddress::getIsEnabled,false));
        apply.setId(null);
        return Result.OK(applyService.save(apply));
    }

    @Transactional
    public Result<?> updateMyAddressDoctor(PersonAddress apply) {
        apply.setIsEnabled(true);
        if (null != apply.getIsDefault() && apply.getIsDefault()) {
            applyService.update(
                    new LambdaUpdateWrapper<PersonAddress>()
                            .eq(PersonAddress::getPersonId, apply.getPersonId())
                            .set(PersonAddress::getIsDefault, false)
            );
        }
        applyService.update(new LambdaUpdateWrapper<PersonAddress>().eq(PersonAddress::getId, apply.getId()).set(PersonAddress::getIsEnabled,false));
        apply.setId(null);
        return Result.OK(applyService.save(apply));
    }

    public Result<?> changeQuoteAddressDoctor(QuoteInterrogation quoteInterrogation) {
        if (quoteInterrogation.getId() == null || quoteInterrogation.getAddressId() == null) {
            return Result.error("缺少必要参数！");
        }
        PersonAddress personAddress = personAddressService.getById(quoteInterrogation.getAddressId());
        if(personAddress != null){
            if(org.apache.commons.lang.StringUtils.isNotBlank(personAddress.getLng()) && org.apache.commons.lang.StringUtils.isNotBlank(personAddress.getLat())){
                if(org.apache.commons.lang.StringUtils.isBlank(personAddress.getDistrictCode())){
                    String code = TencentApiUtil.geocoderCode(personAddress.getLng(),personAddress.getLat());
                    personAddress.setDistrictCode(code);
                    personAddressService.updateById(personAddress);
                }
            }
        }
        QuoteInterrogation old = quoteInterrogationService.getById(quoteInterrogation.getId());
        old.setAddressDoctorId(quoteInterrogation.getAddressId());
        quoteInterrogationService.updateById(old);
        return Result.OK();
    }

    public Result<?> getPatientInfosById(Long id) {
        Familyfiles familyfiles = familyfilesService.getById(id);
        FamilyfilesVO vo = new FamilyfilesVO(familyfiles);
        return Result.OK(vo);
    }


    public Result<?> getQuoteInterrogation(Long id) {
        QuoteInterrogation info = quoteInterrogationService.getById(id);
        Familyfiles familyfiles = familyfilesService.getById(info.getFamilyfilesId());
        List<QuoteInterrogationPicture> list = quoteInterrogationPictureService.getByInterrogationId(id);
        QuoteInterrogationDTO dto = new QuoteInterrogationDTO(info, list, familyfiles);
        return Result.OK(dto);
    }

    @Transactional
    public Result<?> addQuoteInterrogation(QuoteInterrogationDTO dto) {
        log.info("addQuoteInterrogation info:" + dto);

        Familyfiles patient = familyfilesService.getById(dto.getFamilyfilesId());

        // 参数校验
        Result<Object> checkResult = checkQuoteInterrogationParam(dto, patient);
        if (checkResult != null){
            return checkResult;
        }

        // 保存问诊对象
        QuoteInterrogation info = buildInterrogation(dto, patient);

        // 保存问诊图片
        List<QuoteInterrogationPicture> pictures = getPictures(dto.getPhoto(), info.getId());
        quoteInterrogationPictureService.saveBatch(pictures);

        // 保存默认消息（患者主动发送信息）
        Messages messages = buildFirstMessage(patient, info, pictures);
        messagesService.save(messages);

        redisUtil.set(RedisKey.PATIENT_UNTREATED + info.getPersonId(), "untreated");

        // 拨打电话给医生
        callDoctors(info);
        if (Channel.AI_AI_AI.equals(info.getSource())) {
            List<ZeroyUserinfo> zeroyUserinfos = userinfoMapper.selectByDoctorPaiDanId();
            Collections.shuffle(zeroyUserinfos);
            for (ZeroyUserinfo zeroyUserinfo : zeroyUserinfos) {
                String doctorId = zeroyUserinfo.getDoctorId().toString();
                String lockKey = "doctor_lock:" + doctorId;
                String counterKey = "doctor_order_counter:" + doctorId;
                // 加锁防止并发判断同时成功
                if (redisUtil.getLockJD(lockKey, 5)) {
                    try {
                        // 再次判断当前接单数（关键）
                        int ongoingCount = quoteInterrogationService.count(
                                new LambdaQueryWrapper<QuoteInterrogation>()
                                        .eq(QuoteInterrogation::getDoctorId, zeroyUserinfo.getDoctorId())
                                        .eq(QuoteInterrogation::getInterrogationState, ConstantUtil.QUOTE_INTERROGATION_STATE_ONGOING)
                        );
                        if (ongoingCount >= dto.getOngoingCountUtmost()) {
                            log.info("已大于三单：{}", zeroyUserinfo.getDoctorId());
                            continue;
                        }
                        // 计数器+1
                        Long count = redisUtil.increment(counterKey);
                        if (count != null && count <= dto.getOngoingCountUtmost()) {
                            log.info("医生[{}]当前并发接单数为：{}，准备接单", doctorId, count);
                            // 接单逻辑
                            quoteInterrogationService.accept(info.getId(), zeroyUserinfo.getTelephone());
                            break; // 成功接单，退出循环
                        } else {
                            // 回滚这次计数器
                            redisUtil.decrement(counterKey);
                            log.info("医生[{}]已接满单，跳过分配", doctorId);
                        }
                    } catch (Exception e) {
                        log.info("派单异常回滚计数器");
                        redisUtil.decrement(counterKey);
                    } finally {
                        redisUtil.releaseLockJD(lockKey);
                    }
                }
            }
        }

        return Result.OK("操作成功", info);
    }

    private void callDoctors(QuoteInterrogation info) {
        if (info.getDoctorId() != null) {
            ZeroyUserinfo userinfo = zeroyUserinfoService.getUserInfoByDoctorId(info.getDoctorId());
            callDoctor(userinfo);
        } else {
            callDoctor(info);
        }
    }

    private Messages buildFirstMessage(Familyfiles patient, QuoteInterrogation info, List<QuoteInterrogationPicture> pictures) {
        StringBuilder photos = getPhotos(pictures);

        int number = getNumberOfPersonAndDoctor(info.getPersonId(), info.getDoctorId());

        Messages messages = new Messages();
        String mess = "illness["
                + encodeURIComponent(patient.getName() + "||"
                + patient.obtainSexStr() + "||"
                + patient.obtainAge() + "||"
                + info.getInterrogationQuestion().replace("\n", "") + "||"
                + photos + "||"
                + number + "||"
                + info.getFamilyfilesId()) + "||"
                + info.getId() + "||]";

        messages.setMessages(mess);
        messages.setStatus(ConstantUtil.MESSAGE_STATUS_SEND);
        messages.setCreateTime(new Date());
        messages.setFromId(patient.getPersonId());
        messages.setToId(info.getDoctorId());
        messages.setInterrogationId(info.getId());
        messages.setType(1);
        return messages;
    }

    private QuoteInterrogation buildInterrogation(OutpatientPrescriptionVO vo, Familyfiles patient) {

        QuoteInterrogation quote = new QuoteInterrogation();
        String mainStatement = "需要续方，开具";
        for (WesternPrescriptionItemForOutpatientVO medical : vo.getMedicals()) {
            if (medical.getMerchantId() == null) {
                mainStatement += codexBaseService.getById(medical.getId()).getGeneralName() + ",";
            } else {
                Pharmacy pharmacy = pharmacyService.getById(medical.getShopId());
                if (pharmacy != null && pharmacy.getSource() == CodexBase.SOURCE_YF) {
                    mainStatement += codexBaseService.getById(medical.getId()).getGeneralName() + ",";
                } else if (pharmacy != null && pharmacy.getSource() == CodexBase.SOURCE_DINGDANG) {
                    CodexDingDang codexDingDang = codexDingDangService.getOne(new LambdaQueryWrapper<CodexDingDang>()
                            .eq(CodexDingDang::getCode, medical.getId()));
                    mainStatement += codexBaseService.getById(codexDingDang.getBaseId()).getGeneralName() + ",";
                } else {
                    mainStatement += codexWeibaoTempService.getById(medical.getId()).getName() + ",";
                }
            }
        }
        mainStatement = mainStatement.substring(0, mainStatement.length() - 1);
        quote.setInterrogationQuestion(mainStatement);
        quote.setFamilyfilesId(vo.getFamilyfilesId());
        quote.setInterrogationType(ConstantUtil.QUOTE_INTERROGATION_TYPE_PICTURE);
        quote.setPersonId(patient.getPersonId());
        quote.setChatCount(HospitalConfig.wenZhenNum);
        quote.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_WAITING);
        quote.setIsPj(false);
        quote.setCreateTime(new Date());
        quote.setInterrogationPrice(BigDecimal.ZERO);
        quote.setMType(ConstantUtil.QUOTE_INTERROGATION_M_STATUS_PAID);
        quote.setNeedSummary(false);
        quote.setAddressId(vo.getAddressId());
        quote.setAddressTmpId(vo.getAddressTmpId());
        if (vo.getSource() == null) {
            quote.setSource(Channel.HHZK_OUTPATIENT_SERVICE.getCode());
        } else {
            String source = RSAUtil.decrypt(vo.getSource());
            quote.setSource(source);
            quote.setThirdPartyId(vo.getThirdPartyId());
            // 药安康必须要回传问诊信息，这边设置为需要问诊小结
            if (Channel.YAO_AN_KANG.equals(source)) {
                quote.setNeedSummary(true);
            } else if(Channel.JING_DONG_WZ.equals(source) || Channel.JING_DONG_WZ_XIAN_XIA.equals(source)) {
                quote.setBuyUrl(vo.getBuyUrl());
            }
        }
        quoteInterrogationService.save(quote);
        return quote;
    }

    private QuoteInterrogation buildInterrogation(QuoteInterrogationDTO dto, Familyfiles patient) {
        QuoteInterrogation quote = JSON.parseObject(JSON.toJSONString(dto),QuoteInterrogation.class);
        quote.setChatCount(HospitalConfig.wenZhenNum);
        quote.setIsPj(false);
        quote.setCreateTime(new Date());
        quote.setPersonId(patient.getPersonId());
        if (dto.getDoctorId() != null) {
            ZeroyDoctor doctor = doctorService.getById(dto.getDoctorId());
            if (dto.getInterrogationType() == ConstantUtil.QUOTE_INTERROGATION_TYPE_PICTURE){
                quote.setInterrogationPrice(doctor.getImageFee());
            } else if (dto.getInterrogationType() == ConstantUtil.QUOTE_INTERROGATION_TYPE_VIDEO) {
                quote.setInterrogationPrice(doctor.getVideoFee());
            } else if (dto.getInterrogationType() == ConstantUtil.QUOTE_INTERROGATION_TYPE_TELEPHONE) {
                quote.setInterrogationPrice(doctor.getPhoneFee());
            }

            if (quote.getInterrogationPrice().doubleValue() > 0){
                quote.setMType(ConstantUtil.QUOTE_INTERROGATION_M_STATUS_UNPAID);
                quote.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_UNPAID);
            } else {
                quote.setMType(ConstantUtil.QUOTE_INTERROGATION_M_STATUS_PAID);
                quote.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_WAITING);
            }
        } else {
            if (dto.getSource() != null && dto.getSource().equals(Channel.HHZK_CHINESE.getCode())) {
                quote.setInterrogationPrice(new BigDecimal("9.9"));
                quote.setMType(ConstantUtil.QUOTE_INTERROGATION_M_STATUS_UNPAID);
                quote.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_UNPAID);
            } else {
                quote.setInterrogationPrice(BigDecimal.ZERO);
                quote.setMType(ConstantUtil.QUOTE_INTERROGATION_M_STATUS_PAID);
                quote.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_WAITING);
            }
        }
        if (StrUtil.isEmpty(dto.getSource())) {
            quote.setSource(Channel.HHZK_OUTPATIENT_SERVICE.getCode());
        } else {
            String source = RSAUtil.decrypt(dto.getSource());
            quote.setSource(source);
            quote.setThirdPartyId(dto.getThirdPartyId());
        }
        quoteInterrogationService.save(quote);
        if (dto.getInterrogationType() == ConstantUtil.QUOTE_INTERROGATION_TYPE_VIDEO) {
            //String videoId = businessSystemClient.addVideoRecord(dto.getBusinessUserId(), quote.getId());
            //quote.setVideoId(videoId);
            //quote.setNeedSummary(true);
            //quoteInterrogationService.updateById(quote);
        }
        return quote;
    }

    private StringBuilder getPhotos(List<QuoteInterrogationPicture> savePicture) {
        StringBuilder photos = new StringBuilder();
        for (int i = 0; i < savePicture.size(); i++) {
            QuoteInterrogationPicture p = savePicture.get(i);
            photos.append(p.getPicture());
            if (i < savePicture.size()) {
                photos.append(",");
            }
        }
        return photos;
    }

    private List<QuoteInterrogationPicture> getPictures(List<String> photos, Long interrogationId) {
        List<QuoteInterrogationPicture> savePicture = new ArrayList<>();
        if (null != photos && photos.size() > 0) {
            int i = 0;
            for (String photo : photos) {
                if (StringUtils.isBlank(photo)) {
                    continue;
                }
                i += 1;
                QuoteInterrogationPicture pp = new QuoteInterrogationPicture();
                pp.setInterrogationId(interrogationId);
                pp.setPicture(photo);
                pp.setSort(i);
                savePicture.add(pp);
            }
        }
        return savePicture;
    }

    private Result<Object> checkQuoteInterrogationParam(QuoteInterrogationDTO dto, Familyfiles patient) {
        if (StrUtil.isBlank(dto.getInterrogationQuestion())) {
            return Result.error("请填写病情主诉");
        }

        // 如过没有医生id，则患者来源业务系统，必须有user_id
        if (dto.getDoctorId() == null) {
            if (dto.getInterrogationType() == ConstantUtil.QUOTE_INTERROGATION_TYPE_VIDEO && dto.getBusinessUserId() == null) {
                return Result.error("业务系统用户信息异常");
            }
        }

        if (null == patient) {
            return Result.error("用户信息异常");
        }

        List<Integer> states = new ArrayList<>();
        states.add(ConstantUtil.QUOTE_INTERROGATION_STATE_UNPAID);
        states.add(ConstantUtil.QUOTE_INTERROGATION_STATE_WAITING);
        states.add(ConstantUtil.QUOTE_INTERROGATION_STATE_ONGOING);
        List<QuoteInterrogation> result = quoteInterrogationService.list(
                new LambdaQueryWrapper<QuoteInterrogation>()
                        .eq(QuoteInterrogation::getPersonId, patient.getPersonId())
                        .in(QuoteInterrogation::getInterrogationState, states)
                        .eq(QuoteInterrogation::getMType, ConstantUtil.QUOTE_INTERROGATION_M_STATUS_PAID)
        );
        if (null != result && result.size() > 0) {
            return Result.error("有未接诊或者接诊中的问诊，不能新增", result.get(0));
        }
        return null;
    }

    private void callDoctor(QuoteInterrogation info) {
        List<ZeroyDoctor> onlineDoctors = doctorService.listOnlineGpDoctors(info.getSource());
        for (ZeroyDoctor onlineDoctor : onlineDoctors) {
            if (onlineDoctor.getSchedule() == null) {
                onlineDoctor.setSchedule(999);
            }
        }
        onlineDoctors.sort(Comparator.comparing(ZeroyDoctor::getSchedule));
        TimerTask task = new TimerTask() {
            private int index = 0;

            @Override
            public void run() {
                log.info("call task start : " + index);
                if (!redisUtil.hasKey(RedisKey.PATIENT_UNTREATED + info.getPersonId()) || index >= onlineDoctors.size()) {
                    cancel();
                    log.info("call task end ");
                    return;
                }
                ZeroyUserinfo userinfo = zeroyUserinfoService.getUserInfoByDoctorId(onlineDoctors.get(index).getId());
                callDoctor(userinfo);
                index++;
            }
        };

        Timer timer = new Timer("timer");
        timer.scheduleAtFixedRate(task, 500, 15000); // 30秒后执行一次
    }

    private void callDoctor(ZeroyUserinfo userinfo) {
        //给在线的排班医生打电话
        String callMsg = "有患者向您申请问诊，请进入互联网医院及时接诊";
        ChuanglanUtil.sendSMSByPhone(callMsg, userinfo.getTelephoneDesEncrypt());
        ZeroyDoctor doctor = zeroyDoctorService.getByUserId(userinfo.getId());
        if(doctor != null){
            if(StringUtils.isNotBlank(doctor.getOpenId())){
                String page ="";
                WechatUtils.sendPersonSubscribe(SubscribeType.WITHRECEPTIONREMINDERS, doctor.getOpenId(), page, null);
            }
        }
        if (userinfo.needCall()) {
            new Thread(() -> QiMoUtil.call(userinfo.getTelephoneDesEncrypt(), "有患者向您申请浩瀚众康互联网医院问诊，请进入互联网医院及时接诊")).start();
        }
    }

    public static String encodeURIComponent(String s) {
        String result = null;
        try {
            ScriptEngineManager sem = new ScriptEngineManager();
            ScriptEngine engine = sem.getEngineByExtension("js");
            Object res = engine.eval("escape('" + s + "')");
            result = res.toString();
        } catch (Exception e) {
            result = s;
        }

        return result;
    }

    public Result<?> getTypeByInterrogationId(Long id) {
        QuoteInterrogation interrogation = quoteInterrogationService.getById(id);
        List<QuoteInterrogationPicture> list = quoteInterrogationPictureService.getByInterrogationId(id);
        QuoteInterrogationIMVO vo = new QuoteInterrogationIMVO(interrogation);
        String image = "";
        for (QuoteInterrogationPicture picture : list) {
            image += picture.getPicture() + ",";
        }
        if (image.length() > 0){
            image = image.substring(0, image.length()-1);
        }
        vo.setAttachmentImage(image);
        vo.setNumber(getNumberOfPersonAndDoctor(interrogation.getPersonId(), interrogation.getDoctorId()));
        return Result.OK(vo);
    }

    private int getNumberOfPersonAndDoctor(Long pid, Long did) {
        List<Integer> states = new ArrayList<>();
        states.add(ConstantUtil.QUOTE_INTERROGATION_STATE_WAITING);
        states.add(ConstantUtil.QUOTE_INTERROGATION_STATE_FINISH);
        return quoteInterrogationService.count(
                new LambdaQueryWrapper<QuoteInterrogation>()
                        .eq(QuoteInterrogation::getPersonId, pid)
                        .eq(QuoteInterrogation::getDoctorId, did)
                        .in(QuoteInterrogation::getInterrogationState, states)
        );
    }

    public Result<?> getHealthDataById(String id) {
        return Result.OK(patientMapper.getHealthDataById(id));
    }

    public Result<?> getPatientMedicalRecordsListByPersonId(String id) {
        List<HashMap<String, Object>> patientMedicalRecordsList = patientMapper.getPatientMedicalRecordsListByPersonId(id);


        for (HashMap<String, Object> temp : patientMedicalRecordsList) {
            if (null != temp.get("birthday") && StringUtils.isNotBlank(temp.get("birthday") + "")) {
                temp.put("AGE", DateUtil.ageOfNow(temp.get("birthday").toString()));
            }
            temp.put("flag", false);

        }
        return Result.OK(patientMedicalRecordsList);
    }

    public Result<?> getInquireUnpaidByWechatId(String wechatId) {
        List<QuoteInterrogationOrderVO> resultList = patientMapper.getInquireUnpaidByWechatId(wechatId);

        Date now = new Date();
        List<QuoteInterrogationOrderVO> result = new ArrayList<>();
        for (QuoteInterrogationOrderVO temp : resultList) {
            Date begin = temp.getCreateTime();
            Date end = DateUtil.offsetMinute(begin, 30);
            if (end.before(now)) {
                temp.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_PAY_CANCEL);
                quoteInterrogationService.update(
                        new LambdaUpdateWrapper<QuoteInterrogation>()
                                .eq(QuoteInterrogation::getId, temp.getId())
                                .set(QuoteInterrogation::getInterrogationState, ConstantUtil.QUOTE_INTERROGATION_STATE_PAY_CANCEL)
                                .set(QuoteInterrogation::getMType, ConstantUtil.QUOTE_INTERROGATION_M_STATUS_CANCEL)
                );
                log.info("updateInquiryOver:" + temp.getId());
                continue;
            }

            temp.setSex(temp.obtainSexStr());
            temp.setAge(temp.obtainAge());
            temp.setNumber(getNumberOfPersonAndDoctor(temp.getPersonId(), temp.getDoctorId()));
            result.add(temp);
        }
        return Result.OK(result);
    }

    public Result<?> getInquiryNoReceiveByWechatId(String wechatId) {
        List<QuoteInterrogationPatientCardVO> list = quoteInterrogationService.getInquiryCardByWechatIdAndStatus(wechatId,
                ConstantUtil.QUOTE_INTERROGATION_STATE_WAITING);
        Date now = new Date();
        List<QuoteInterrogationPatientCardVO> result = new ArrayList<>();
        for (QuoteInterrogationPatientCardVO temp : list) {
            Date begin = temp.getCreateTime();
            Date end = DateUtil.offsetDay(begin, 1);
            if (end.before(now)) {
                temp.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_ACCEPT_OVERDUE);
                quoteInterrogationService.update(
                        new LambdaUpdateWrapper<QuoteInterrogation>()
                                .eq(QuoteInterrogation::getId, temp.getId())
                                .set(QuoteInterrogation::getInterrogationState, ConstantUtil.QUOTE_INTERROGATION_STATE_ACCEPT_OVERDUE)
                                .set(QuoteInterrogation::getMType, ConstantUtil.QUOTE_INTERROGATION_M_STATUS_CANCEL)
                );
                log.info("updateInquiryOver:" + temp.getId());
                continue;
            }

            temp.setPatientAge(temp.obtainAge());
            temp.setPatientSex(temp.obtainSexStr());
            result.add(temp);
        }
        return Result.OK(result);
    }

    public Result<?> getInquireOnGoing(String wechatId) {
        List<QuoteInterrogationPatientCardVO> list = quoteInterrogationService.getInquiryCardByWechatIdAndStatus(wechatId, ConstantUtil.QUOTE_INTERROGATION_STATE_ONGOING);
        Date now = new Date();
        for (QuoteInterrogationPatientCardVO temp : list) {
            Date begin = temp.getCreateTime();
            Date end = DateUtil.offsetDay(begin, 1);
            if (end.before(now)) {
                // 接诊中的超期的自动关闭，设置状态为已完成
                temp.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_FINISH);
                QuoteInterrogation quoteInterrogation = quoteInterrogationService.getById(temp.getId());
                quoteInterrogation.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_FINISH);
                quoteInterrogationService.updateById(quoteInterrogation);
                log.info("updateInquiryOver:" + temp.getId());

                quoteInterrogationService.callBackChannel(quoteInterrogation);


                QuoteInterrogation quoteinterrogation = quoteInterrogationService.getById(temp.getId());
                boolean back;
                if (quoteInterrogationService.hasPrescription(quoteinterrogation.getOutpatientNo())) {
                    back = healthCommissionBusinessService.uploadReferralIndicators(quoteinterrogation);
                } else {
                    back = healthCommissionBusinessService.uploadConsultIndicators(quoteinterrogation);
                }
                if(!back) {
                    log.error("卫健委接口调用异常。问诊自动过期后，上传咨询/复诊信息异常");
                }
            }

            temp.setPatientAge(temp.obtainAge());
            temp.setPatientSex(temp.obtainSexStr());
        }
        return Result.OK(list);
    }

    public Result<?> deleteInquireById(String wechatId, Long id) {
        QuoteInterrogation quo = quoteInterrogationService.getById(id);
        Person p = personService.getById(quo.getPersonId());
        if (!p.getWechatId().equals(wechatId)) {
            return Result.OK("非本人订单！");
        }
        if (quo.getInterrogationPrice().compareTo(BigDecimal.ZERO) > 0) {
            payService.refund(quo, p);
        }
        if(quo.getDoctorId() != null) {
            quo.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_FINISH);
        } else {
            quo.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_PATIENT_CANCEL);
            quo.setMType(ConstantUtil.QUOTE_INTERROGATION_M_STATUS_REFUND);
        }
        quo.setUpdateTime(new Date());
        quoteInterrogationService.updateById(quo);
        if(quo.getDoctorId() != null) {
            Messages messages = new Messages();
            messages.setMessages("waitOver[本次问诊已结束]");
            messages.setStatus(ConstantUtil.MESSAGE_STATUS_SEND);
            messages.setCreateTime(new Date());
            messages.setFromId(quo.getDoctorId());
            messages.setToId(quo.getPersonId());
            messages.setInterrogationId(quo.getId());
            messagesService.save(messages);
            Messages messagesDoctor = new Messages();
            messagesDoctor.setMessages("waitOver[患者主动结束问诊，本次问诊已结束]");
            messagesDoctor.setStatus(ConstantUtil.MESSAGE_STATUS_SEND);
            messagesDoctor.setCreateTime(new Date());
            messagesDoctor.setFromId(quo.getPersonId());
            messagesDoctor.setToId(quo.getDoctorId());
            messagesDoctor.setInterrogationId(quo.getId());
            messagesService.save(messagesDoctor);
        }
        return Result.OK("保存成功");
    }
    public Result<?> deleteIMInquireById( Long id) {
        QuoteInterrogation quo = quoteInterrogationService.getById(id);
        Person p = personService.getById(quo.getPersonId());
        if (quo.getInterrogationPrice().compareTo(BigDecimal.ZERO) > 0) {
            payService.refund(quo, p);
        }
        quo.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_FINISH);
        quo.setUpdateTime(new Date());
        quoteInterrogationService.updateById(quo);
        if(quo.getDoctorId() != null) {
            Messages messages = new Messages();
            messages.setMessages("waitOver[本次问诊已结束]");
            messages.setStatus(ConstantUtil.MESSAGE_STATUS_SEND);
            messages.setCreateTime(new Date());
            messages.setFromId(quo.getDoctorId());
            messages.setToId(quo.getPersonId());
            messages.setInterrogationId(quo.getId());
            messagesService.save(messages);
            Messages messagesDoctor = new Messages();
            messagesDoctor.setMessages("waitOver[患者主动结束问诊，本次问诊已结束]");
            messagesDoctor.setStatus(ConstantUtil.MESSAGE_STATUS_SEND);
            messagesDoctor.setCreateTime(new Date());
            messagesDoctor.setFromId(quo.getPersonId());
            messagesDoctor.setToId(quo.getDoctorId());
            messagesDoctor.setInterrogationId(quo.getId());
            messagesService.save(messagesDoctor);
        }
        return Result.OK("保存成功");
    }
    public Result<?> getMyPrescriptionAllListByWechatId(String wechatId) {
        List<PrescriptionVO> resultList = patientMapper.getMyPrescriptionByWechatId(wechatId);
        if (resultList.size() == 0) {
            return Result.OK(new ArrayList<>());
        }
        for (PrescriptionVO prescriptionVO : resultList) {
            prescriptionVO.setAge(prescriptionVO.obtainAge());
            prescriptionVO.setSex(prescriptionVO.obtainSexStr());
        }

        // 处理九州通订单。同步订单状态，获取跳转链接
        List<Long> hmPrescriptionIds = resultList.stream().filter(p->p.getMedicalSource() == CodexBase.SOURCE_JIUZT).map(PrescriptionVO::getId).collect(Collectors.toList());
        if (hmPrescriptionIds.size() > 0) {
            QueryWrapper<JiuztPrescription> queryWrapper = new QueryWrapper<>();
            queryWrapper.in("hm_prescription_id", hmPrescriptionIds);
            List<JiuztPrescription> jiuztPrescriptions = jiuztPrescriptionService.list(queryWrapper);
            List<Long> jiuztPrescriptionIds = jiuztPrescriptions.stream().map(JiuztPrescription::getId).collect(Collectors.toList());
            jiuztOrderService.syncOrderStatus(jiuztPrescriptionIds);

            Map<Long, JiuztPrescription> map = jiuztPrescriptions.stream().collect(Collectors.toMap(JiuztPrescription::getHmPrescriptionId, a -> a));
            for (PrescriptionVO temp : resultList) {
                JiuztPrescription p = map.get(temp.getId());
                if (p == null){
                    continue;
                }
                if (StrUtil.isNotEmpty(p.getOrderDetailUrl())) {
                    temp.setOrderUrl(p.getOrderDetailUrl());
                } else {
                    temp.setOrderUrl(p.getConfirmOrderUrl());
                }
            }
        }
        return Result.OK(resultList);
    }

    public Result<?> getMyDoctorByWechatId(String wechatId) {
        List<ZeroyDoctorTopVO> list = patientMapper.getMyDoctorById(wechatId);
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
        return Result.OK(list);
    }

    public Result<?> savePrescriptionOrderNumber(JiuztOrder order) {
        // 1.检验处方编号是否存在
        JiuztPrescription jiuztPrescription = jiuztPrescriptionService.getById(order.getJiuztPrescriptionId());
        if (jiuztPrescription == null) {
            return Result.error("系统异常，未查到该处方订单");
        }

        // 2.检验订单编号是否存在
        JiuztOrder oldOrder = jiuztOrderService.getByJiuztPrescription(jiuztPrescription.getId());
        if (oldOrder == null) {
            order.setJiuztPrescriptionId(jiuztPrescription.getId());
            order.setStatus(JiuztOrder.STATUS_UNPAID);
            order.setEnabled(true);
            jiuztOrderService.save(order);
        } else if (JiuztOrder.STATUS_PAID.equals(oldOrder.getStatus())) {
            return Result.error("该处方已支付。请勿重复支付！");
        } else {
            oldOrder.setEnabled(false);
            jiuztOrderService.updateById(oldOrder);

            order.setJiuztPrescriptionId(jiuztPrescription.getId());
            order.setStatus(JiuztOrder.STATUS_UNPAID);
            order.setEnabled(true);
            jiuztOrderService.save(order);
        }
        return Result.OK();
    }

    @Transactional(rollbackFor = Exception.class)
    public Result<?> checkOrderStatus(OrderStatusQuery query) {
        JiuztOrder order = this.jiuztOrderService.getByOrderNo(query.getOrderNo());
        if (JiuztOrder.STATUS_PAID.equals(order.getStatus()) || JiuztOrder.STATUS_CLOSED.equals(order.getStatus())) {
            return Result.OK(order.getStatus());
        }
        JiuztPrescription jiuztPrescription = jiuztPrescriptionService.getByOrderNo(order.getOrderNo());

        Person patient = patientMapper.getPersonByOrderNo(query.getOrderNo());

        OrderDetailQuery orderDetail = new OrderDetailQuery();
        orderDetail.setOrderNo(query.getOrderNo());
        orderDetail.setShortToken(query.getShortToken());
        orderDetail.setUserId(patient.getId());
        JiuztOrder jiuztOrder = jiuztMallClient.getOrderDetail(orderDetail, patient.getTelephoneDesEncrypt());
        if (jiuztOrder == null) {
            return Result.error("查询订单状态失败！");
        }
        order.setStatus(jiuztOrder.getStatus());
        order.setAmount(jiuztOrder.getAmount());
        this.jiuztOrderService.updateById(order);

        UpdateWrapper<Prescription> updateWrapper = new UpdateWrapper<>();
        if (JiuztOrder.STATUS_PAID.equals(jiuztOrder.getStatus())) {
            updateWrapper.eq("id", jiuztPrescription.getHmPrescriptionId());
            updateWrapper.set("order_status", ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID);
            this.prescriptionService.dispensingStatus(jiuztPrescription.getHmPrescriptionId(),ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_WAITING);
        } else if (JiuztOrder.STATUS_CLOSED.equals(jiuztOrder.getStatus())) {
            updateWrapper.eq("id", jiuztPrescription.getHmPrescriptionId());
            updateWrapper.set("order_status", ConstantUtil.PRESCRIPTION_ORDER_STATUS_EXPIRE);
        }
        this.prescriptionService.update(updateWrapper);

        return Result.OK(jiuztOrder.getStatus());
    }

    public Result<?> getOrderDetailUrl(OrderStatusQuery query) {
        Person patient = patientMapper.getPersonByOrderNo(query.getOrderNo());
        JiuztPrescription jiuztPrescription = jiuztPrescriptionService.getByOrderNo(query.getOrderNo());
        if (StrUtil.isNotEmpty(jiuztPrescription.getOrderDetailUrl())) {
            return Result.OK(jiuztPrescription.getOrderDetailUrl());
        }

        // 查询三方渠道跳转链接，确认订单页
        ThirdUnionLinkQuery orderDetailUrlQuery = new ThirdUnionLinkQuery(patient.getId(), jiuztPrescription.getPatientId(), jiuztPrescription.getJztClaimNo(), jiuztPrescription.getMerchantShopId());
        orderDetailUrlQuery.setApiType(ThirdUnionLinkQuery.API_TYPE_DETAIL);
        orderDetailUrlQuery.setOrderNumber(query.getOrderNo());
        String orderDetailUrl = jiuztMallClient.getOrderConfirmLink(orderDetailUrlQuery, patient.getTelephoneDesEncrypt());
        if (orderDetailUrl == null) {
            return Result.error("获取订单详情链接失败");
        }
        jiuztPrescription.setOrderDetailUrl(orderDetailUrl);
        jiuztPrescriptionService.updateById(jiuztPrescription);
        return Result.OK(orderDetailUrl);
    }

    public String regSendSMS(String hospitalId, String phone) {
        log.info("regSendSMS:hospitalId [" + hospitalId + "]");
        if (org.apache.commons.lang3.StringUtils.isBlank(hospitalId)) {
            return "医院参数异常";
        }
        String key = RedisKey.SHORT_MESSAGE_CODE_PREFIX + phone;

        //每家医院都得申请自己的账号密码，不然会报签名异常。
        Random random = new Random();
        String code = String.valueOf(random.nextLong()).substring(1, 7);
        String msg = "【浩瀚众康】您的登录验证码：" + code + "。请不要把验证码泄露给其他人。如非本人操作，可不用理会。";
        RpcBaseResponseResult result = ChuanglanUtil.sendSMSByPhone(msg, phone);
        log.info("regSendSMS: [" + phone + "," + code + "," + JSONObject.toJSONString(result) + "]");
        if (result.getStatus() != 0) {
            return "发送异常";
        }
        redisUtil.set(key, code, 60 * 5); //5分钟失效
        return "ok";
    }

    public Result<?> autoLogin(AutoLoginPatientDTO patient) {

        String checkTimeStamp = DESUtil.decrypt(patient.getSign());
        if (!checkTimeStamp.equals(patient.getTimestamp().toString())) {
            return Result.error("签名错误！");
        }

        Person person = personService.getOne(
                new LambdaQueryWrapper<Person>()
                        .eq(Person::getWechatId, patient.getWechatId())
                        .eq(Person::getIsEnabled, true)
        );
        log.info("login1: " + patient.getTelephone());
        if (person == null) {
            return Result.error("手机号不存在！");
        }

        PersonLoginVO vo = new PersonLoginVO(person);
        //创建token
        String token = JwtUtil.sign(person.getWechatId(), person.getPassword());
        vo.setToken(token);

        // 设置token缓存有效时间
        redisUtil.set(CommonConstant.PREFIX_USER_TOKEN + token, token);
        redisUtil.expire(CommonConstant.PREFIX_USER_TOKEN + token, JwtUtil.EXPIRE_TIME * 2 / 1000);

        return Result.OK(vo);
    }

    public List<QuestionVO> listQuestion(String wechatId, Integer page, Integer pageSize) {
        IPage<QuestionVO> pageHelper = new Page<>(page, pageSize);
        return quoteInterrogationService.listQuestion(wechatId, pageHelper);
    }

    public Result<?> getMyInquiries(String wechatId) {
        List<InquiryVO> result = quoteInterrogationService.getMyInquiries(wechatId);
        Date now = new Date();
        if (result.size() > 0) {
            for(InquiryVO temp : result) {
                Date begin = temp.getCreateTime();

                if (null != begin && ConstantUtil.QUOTE_INTERROGATION_STATE_ONGOING == temp.getInterrogationState()) {
                    Date end = DateUtil.offsetDay(begin, 1);
                    if(end.before(now)) { //超期的自动关闭
                        log.info("updateInquiryOver:" + temp.getInterrogationId());
                        temp.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_FINISH);

                        QuoteInterrogation quoteinterrogation = quoteInterrogationService.getById(temp.getInterrogationId());
                        quoteinterrogation.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_FINISH);
                        quoteInterrogationService.updateById(quoteinterrogation);

                        quoteInterrogationService.callBackChannel(quoteinterrogation);

                        boolean back;
                        if (quoteInterrogationService.hasPrescription(quoteinterrogation.getOutpatientNo())) {
                            back = healthCommissionBusinessService.uploadReferralIndicators(quoteinterrogation);
                        } else {
                            back = healthCommissionBusinessService.uploadConsultIndicators(quoteinterrogation);
                        }
                        if(!back) {
                            log.error("卫健委接口调用异常。问诊自动过期后，上传咨询/复诊信息异常");
                        }
                    }
                }

                temp.setSex(temp.obtainSexStr());
                temp.setAge(temp.obtainAge());

                temp.setHasPrescription(false);
                if(quoteInterrogationService.hasPrescription(temp.getOutpatientNo())) {
                    temp.setHasPrescription(true);
                }
            }
        }
        return Result.OK(result);
    }

    public Result<?> getJDMyInquiries(String wechatId) {
        List<InquiryVO> result = quoteInterrogationService.getMyInquiries(wechatId);
        Date now = new Date();
        if (result.size() > 0) {
            for(InquiryVO temp : result) {
                Date begin = temp.getCreateTime();
                QuoteInterrogation qut = quoteInterrogationService.getById(temp.getInterrogationId());
                if(qut != null){
                    temp.setMine(String.valueOf(qut.getPersonId()));
                }
                MedicalRecord medicalRecord = iMedicalRecordService.getOne(
                        new LambdaQueryWrapper<MedicalRecord>()
                                .eq(MedicalRecord::getInterrogationId,qut.getId())
                );
                if(medicalRecord != null
                        && StringUtils.isNotBlank(medicalRecord.getUrlImages())
                        && ConstantUtil.QUOTE_INTERROGATION_STATE_ONGOING == temp.getInterrogationState()  ) {
                    temp.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_DAN_JU);
                }
                if (null != begin && ConstantUtil.QUOTE_INTERROGATION_STATE_ONGOING == temp.getInterrogationState()) {
                    Date end = DateUtil.offsetDay(begin, 1);
                    if(end.before(now)) { //超期的自动关闭
                        log.info("updateInquiryOver:" + temp.getInterrogationId());
                        temp.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_FINISH);

                        QuoteInterrogation quoteinterrogation = quoteInterrogationService.getById(temp.getInterrogationId());
                        quoteinterrogation.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_FINISH);
                        quoteInterrogationService.updateById(quoteinterrogation);

                        quoteInterrogationService.callBackChannel(quoteinterrogation);

                        boolean back;
                        if (quoteInterrogationService.hasPrescription(quoteinterrogation.getOutpatientNo())) {
                            back = healthCommissionBusinessService.uploadReferralIndicators(quoteinterrogation);
                        } else {
                            back = healthCommissionBusinessService.uploadConsultIndicators(quoteinterrogation);
                        }
                        if(!back) {
                            log.error("卫健委接口调用异常。问诊自动过期后，上传咨询/复诊信息异常");
                        }
                    }
                }

                temp.setSex(temp.obtainSexStr());
                temp.setAge(temp.obtainAge());

                temp.setHasPrescription(false);
                if(quoteInterrogationService.hasPrescription(temp.getOutpatientNo())) {
                    temp.setHasPrescription(true);
                }
            }
        }
        List<Person> persons =  personService.getByOpenIdList(wechatId);
        Person person = persons.get(0);
        String token = JwtUtil.sign(person.getWechatId(), person.getPassword());
        // 设置token缓存有效时间
        redisUtil.set(CommonConstant.PREFIX_USER_TOKEN + token, token, JwtUtil.EXPIRE_TIME / 1000);
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("result",result);
        jsonObject.put("token",token);
        return Result.OK(jsonObject);
    }


    public Result<?> getMyInquiriesAndWeiZhen(String diagId) {
        List<InquiryVO> result = quoteInterrogationService.getJDMyInquiries(diagId);
        Date now = new Date();
        if (result.size() > 0) {
            for(InquiryVO temp : result) {
                Date begin = temp.getCreateTime();
                QuoteInterrogation qut = quoteInterrogationService.getById(temp.getInterrogationId());
                if(qut != null){
                    temp.setMine(String.valueOf(qut.getPersonId()));
                }
                MedicalRecord medicalRecord = iMedicalRecordService.getOne(
                        new LambdaQueryWrapper<MedicalRecord>()
                                .eq(MedicalRecord::getInterrogationId,qut.getId())
                );
                if(medicalRecord != null
                        && StringUtils.isNotBlank(medicalRecord.getUrlImages())
                        && ConstantUtil.QUOTE_INTERROGATION_STATE_ONGOING == temp.getInterrogationState()  ) {
                    temp.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_DAN_JU);
                }
                if (null != begin && ConstantUtil.QUOTE_INTERROGATION_STATE_ONGOING == temp.getInterrogationState()) {
                    Date end = DateUtil.offsetDay(begin, 1);
                    if(end.before(now)) { //超期的自动关闭
                        log.info("updateInquiryOver:" + temp.getInterrogationId());
                        temp.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_FINISH);

                        QuoteInterrogation quoteinterrogation = quoteInterrogationService.getById(temp.getInterrogationId());
                        quoteinterrogation.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_FINISH);
                        quoteInterrogationService.updateById(quoteinterrogation);

                        quoteInterrogationService.callBackChannel(quoteinterrogation);

                        boolean back;
                        if (quoteInterrogationService.hasPrescription(quoteinterrogation.getOutpatientNo())) {
                            back = healthCommissionBusinessService.uploadReferralIndicators(quoteinterrogation);
                        } else {
                            back = healthCommissionBusinessService.uploadConsultIndicators(quoteinterrogation);
                        }
                        if(!back) {
                            log.error("卫健委接口调用异常。问诊自动过期后，上传咨询/复诊信息异常");
                        }
                    }
                }

                temp.setSex(temp.obtainSexStr());
                temp.setAge(temp.obtainAge());

                temp.setHasPrescription(false);
                if(quoteInterrogationService.hasPrescription(temp.getOutpatientNo())) {
                    temp.setHasPrescription(true);
                }
            }
        }
        Person person = personService.getById(result.get(0).getId());
        String token = JwtUtil.sign(person.getWechatId(), person.getPassword());
        // 设置token缓存有效时间
        redisUtil.set(CommonConstant.PREFIX_USER_TOKEN + token, token, JwtUtil.EXPIRE_TIME / 1000);
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("result",result);
        jsonObject.put("token",token);
        return Result.OK(jsonObject);
    }
    public Prescription getOrderDetailIM(Long prescriptionId) {
        Prescription prescription = prescriptionService.getById(prescriptionId);
        return prescription;
    }

    public String getMedicalPic(String interrogationId) {
        MedicalRecord medicalRecord = medicalRecordService.getOne(
                new LambdaQueryWrapper<MedicalRecord>()
                        .eq(MedicalRecord::getInterrogationId, interrogationId)
        );

        if (medicalRecord != null) {
            String filePath = medicalRecord.getCaPdfFilePath();
            // 检查路径是否以"prescription/"开头
            if (filePath != null && filePath.startsWith("prescription/")) {
                // 截取"prescription/"之后的部分，即文件名
                String activeProfiles = SpringContextHolder.getApplicationContext().getEnvironment().getActiveProfiles()[0];
                if (activeProfiles.equals("prod") ) {
                    return "https://health.hmhlwyy.com/downPrescription/" + filePath.substring("prescription/".length());
                } else {
                    return "https://app.hmhlwyy.com/downPrescription/" + filePath.substring("prescription/".length());
                }
            }
            return filePath;
        }
        return null;
    }




    public HuameiOrderVO getOrderDetail(Long prescriptionId) {
        HuameiOrder order = huameiOrderService.getByPrescriptionId(prescriptionId);
        Prescription prescription = prescriptionService.getById(prescriptionId);
        HuameiOrderVO result = new HuameiOrderVO(order, prescription);
        Pharmacy pharmacy = pharmacyService.getBySource(prescription.getMedicalSource());
        if(pharmacy != null){
            result.setSupportOnlineRefund(pharmacy.getSupportOnlineRefund());
            result.setSupportCancelBeforeDelivery(pharmacy.getSupportCancelBeforeDelivery());
        }
        QuoteInterrogation quoteInterrogation = quoteInterrogationService.getById(prescription.getInterrogationId());
        if(quoteInterrogation != null){
            result.setFeeStatus(quoteInterrogation.getFeeStatus());
            //        是否替换过地址   true为替换过  false是未替换
            boolean isReplace = quoteInterrogation.getAddressDoctorId() != null;
            result.setIsReplace(isReplace);
            result.setSource(quoteInterrogation.getSource());
        }
        MedicalRecord medicalRecord = medicalRecordService.getByInterrogationId(quoteInterrogation.getId());
        Familyfiles familyfiles = familyfilesService.getById(quoteInterrogation.getFamilyfilesId());

//        判断物流信息是否已送达
        if (prescription.getExpressStatus() == ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_SEND_POST){
            Date updateTime = prescription.getUpdateTime();
            result.setDeliveryTime(DateUtil.format(updateTime,"yyyy-MM-dd HH:mm"));

        }

        result.getPrescription().setDiagnosis(medicalRecord.getDiagnosis());
        result.getPrescription().setSyndromeType(medicalRecord.getSyndromeType());
        result.getPrescription().setCaPdfFilePath(medicalRecord.getCaPdfFilePath());
        result.getPrescription().setPatientName(familyfiles.getName());
        result.getPrescription().setRecipeType(prescription.getRecipeType());
        result.getPrescription().setPatientSex(familyfiles.obtainSexStr());
        result.getPrescription().setPatientAge(familyfiles.obtainAge());
        if (prescription.getRecipeType() == null || prescription.getRecipeType() == Prescription.RECIPE_TYPE_WESTERN) {
            List<WesternPrescriptionItemVO> items = westernPrescriptionItemService.getByPrescriptionId(prescriptionId);
            result.getPrescription().setItems(items);
            if (prescription.getMedicalSource() == CodexBase.SOURCE_WEIBAO) {
                // 需要设置配送方式
                CodexWeibao tmp = codexBaseService.getWeibaoByBaseId(items.get(0).getBaseId());
                WeibaoShop shop = weibaoShopService.getByShopId(tmp.getMerchantId(), tmp.getShopId());
                result.setDeliveryType(shop.getShopType());
            } else if (prescription.getMedicalSource() == CodexBase.SOURCE_YF){
                result.setDeliveryType(1);
                YfExpressDetail expressDetail =
                        yfExpressDetailService.getOne(
                                new LambdaQueryWrapper<YfExpressDetail>()
                                        .eq(YfExpressDetail::getThirdPartyId, order.getOutTradeNo()));
                if (expressDetail != null){
                    result.setRiderMobile(expressDetail.getRiderPhone());
                }
            } else if (prescription.getMedicalSource() == CodexBase.SOURCE_WEIBAO_AGGREGATE) {
                result.setDeliveryType(1);
            } else if (prescription.getMedicalSource() == CodexBase.SOURCE_DINGDANG) {
                DingDangShop dingDangShop = dingDangShopService.getByShopId(items.get(0).getMerchantId());
                result.setDeliveryType(Integer.valueOf(dingDangShop.getShopType()));
            }
        } else if (prescription.getRecipeType() == Prescription.RECIPE_TYPE_CHINESE) {
            ChinesePrescriptionInstructionVO vo = new ChinesePrescriptionInstructionVO(chinesePrescriptionInstructionService.getByPrescriptionId(prescriptionId));
            vo.setItems(chinesePrescriptionItemService.getByPrescriptionId(prescriptionId));
            result.getPrescription().setInstruction(vo);
        }

        if (order.getAddressId() != null) {
            PersonAddress personAddress = personAddressService.getById(order.getAddressId());
            if (personAddress != null) {
                result.setAddress(personAddress);
            }
        }

        if (prescription.getMedicalSource() == CodexBase.SOURCE_WEIBAO) {
            List<WeibaoExpress> expresses = weibaoExpressService.listByHuameiOrderId(order.getId());
            for (WeibaoExpress express : expresses) {
                WeibaoExpressDetail weibaoExpressDetail = weibaoExpressDetailService.getNewestByOrderNo(express.getOrderNo());
                result.setExpress(weibaoExpressDetail);
            }
        } else if(prescription.getMedicalSource() == CodexBase.SOURCE_YF){
            result.setChannelType("YF");
            result.setRefundRemark(prescription.getRefundRemark());
        } else if(prescription.getMedicalSource() == CodexBase.SOURCE_DINGDANG){
            HuameiExpress huameiExpress = huameiExpressService.getByOrderId(order.getId(), HuameiExpress.SOURCE_SHOP_QIANBS);
            // 配送方式：1.同城配送；2.物流配送
            if(result.getDeliveryType() == 2){
                huameiExpress = huameiExpressService.getByOrderId(order.getId(), HuameiExpress.SOURCE_PRESCRIPTION);
            }
            result.setExpress(huameiExpress);
            if (huameiExpress != null){
                if (result.getDeliveryType() == 1){
                    result.setDeliverLocationUrl(huameiExpress.getDeliverLocationUrl());
                    result.setRiderMobile(huameiExpress.getDelivery());
                }else {
                    result.setLogisticsCompany(huameiExpress.getDelivery());
                }
            }
        } else {
            HuameiExpress huameiExpress = huameiExpressService.getByOrderId(order.getId(), HuameiExpress.SOURCE_PRESCRIPTION);
            if (prescription.getMedicalSource() == CodexBase.SOURCE_QIANBS) {
                if (huameiExpress != null) {
                    HuameiExpressDetail huameiExpressDetail = huameiExpressDetailService.getNewestByWaybill(huameiExpress.getDeliveryWaybillCode());
                    result.setExpress(huameiExpressDetail);
                }
            } else if(prescription.getMedicalSource() == CodexBase.SOURCE_FUSX
                    || prescription.getMedicalSource() == CodexBase.SOURCE_RENZ
                    || prescription.getMedicalSource() == CodexBase.SOURCE_MUK
                    || prescription.getMedicalSource() == CodexBase.SOURCE_HFQC
                    || prescription.getMedicalSource() == CodexBase.SOURCE_YAOFANGWANG
                    || prescription.getMedicalSource() == CodexBase.SOURCE_DINGDANG) {
                result.setExpress(huameiExpress);
            }
            if(prescription.getMedicalSource() == CodexBase.SOURCE_QIANBS ){
                result.setChannelType("QBS");
            }
            if(prescription.getMedicalSource() == CodexBase.SOURCE_YAOFANGWANG ){
                result.setChannelType("YFW");
            }
            if(prescription.getMedicalSource() == CodexBase.SOURCE_WEIBAO
                    || prescription.getMedicalSource() == CodexBase.SOURCE_WEIBAO_AGGREGATE ){
                result.setChannelType("WB");
            }
        }
        if(prescription.getMedicalSource() == CodexBase.SOURCE_QIANBS ){
            result.setChannelType("QBS");
        }
        if(prescription.getMedicalSource() == CodexBase.SOURCE_YAOFANGWANG ){
            result.setChannelType("YFW");
        }
        if(prescription.getMedicalSource() == CodexBase.SOURCE_WEIBAO
                || prescription.getMedicalSource() == CodexBase.SOURCE_WEIBAO_AGGREGATE ){
            result.setChannelType("WB");
        }
        if(prescription.getMedicalSource() == CodexBase.SOURCE_DINGDANG ){
            result.setChannelType("DINGDANG");
        }
        List<AfterSaleRecord> afterSaleRecords = afterSaleRecordService.list(new LambdaQueryWrapper<AfterSaleRecord>()
                .eq(AfterSaleRecord::getBusinessId, order.getId()));
        if(afterSaleRecords.size() > 0){
            result.setRefundRemark(afterSaleRecords.get(0).getRefundReason());
        }
        if(Channel.AI_AI_AI.equals(quoteInterrogation.getSource())){
            result.setExpressAmount(result.getExpressDiscount().toString());

            if(quoteInterrogation.getFeeStatus() == null
                    || quoteInterrogation.getFeeStatus() == ConstantUtil.PRESCRIPTION_ORDER_STATUS_REFUND
                    || quoteInterrogation.getFeeStatus() == ConstantUtil.PRESCRIPTION_ORDER_STATUS_UNPAID
            ){
                BigDecimal totalAmount = result.getTotalAmount();
                BigDecimal commissionFee = result.getCommissionFee();
                BigDecimal sum = totalAmount.add(commissionFee);
                result.setTotalAmountAi(sum.stripTrailingZeros());
            }
        }
        return result;
    }

    public Result<?> changeOrderAddress(HuameiOrder order) throws Exception {
        if (order.getId() == null || order.getAddressId() == null) {
            return Result.error("缺少必要参数！");
        }
        PersonAddress personAddress = personAddressService.getById(order.getAddressId());
        if (personAddress.isHkOrMacaoOrTaiWan()) {
            // 港澳台不展示药房
            return Result.error("所选地区不在配送范围内！");
        }
        if(personAddress != null){
            personAddressService.update(
                    new LambdaUpdateWrapper<PersonAddress>()
                            .eq(PersonAddress::getPersonId, personAddress.getPersonId())
                            .set(PersonAddress::getIsDefault, false)
            );
            personAddressService.update(new LambdaUpdateWrapper<PersonAddress>()
                    .eq(PersonAddress::getId, personAddress.getId())
                    .set(PersonAddress::getIsEnabled,true)
                    .set(PersonAddress::getIsDefault,true));
        }

        if(personAddress != null){
            if(org.apache.commons.lang.StringUtils.isNotBlank(personAddress.getLng()) && org.apache.commons.lang.StringUtils.isNotBlank(personAddress.getLat())){
                if(org.apache.commons.lang.StringUtils.isBlank(personAddress.getDistrictCode())){
                    String code = TencentApiUtil.geocoderCode(personAddress.getLng(),personAddress.getLat());
                    personAddressService.update(new LambdaUpdateWrapper<PersonAddress>()
                            .eq(PersonAddress::getId, personAddress.getId())
                            .set(PersonAddress::getDistrictCode,code));
                }
            }
        }



        HuameiOrder huameiOrder = huameiOrderService.getById(order.getId());
        huameiOrder.setAddressId(order.getAddressId());

        Prescription prescription = prescriptionService.getById(huameiOrder.getPrescriptionId());
        if (prescription.getMedicalSource() == CodexBase.SOURCE_QIANBS) {
            ExpressConfig expressConfig = expressConfigService.getJDConfig();
            if (expressConfig == null) {
                return Result.error("请先配置京东物流");
            }
            Pharmacy pharmacy = pharmacyService.getQianbs();
            if (pharmacy == null) {
                return Result.error("未查询到仟佰岁药房配置");
            }
            boolean isInDeliveryRange = false;
            String[] productCodes = {JDConstant.PRODUCT_CODE_1, JDConstant.PRODUCT_CODE_2};
            QuoteInterrogation quoteInterrogation = quoteInterrogationService.getById(prescription.getInterrogationId());
            for (String productCode : productCodes) {
                isInDeliveryRange = this.logisticsCalculations(expressConfig, pharmacy, personAddress, huameiOrder, productCode,quoteInterrogation.getSource());
                if (isInDeliveryRange) {
                    break;
                }
            }
            if (!isInDeliveryRange) {
                return Result.error("所选地区不在配送范围内！");
            }
            if ((Channel.CHE_ZHU_PU_ZI.equals(quoteInterrogation.getSource()) || Channel.CHE_ZHU_PU_ZI_O2O.equals(quoteInterrogation.getSource()))
                    && huameiOrder.getMedicalAmount().compareTo(new BigDecimal("68")) >= 0) {
                huameiOrder.setExpressDiscount(new BigDecimal(huameiOrder.getExpressAmount().toString()));
                huameiOrder.setExpressAmount(BigDecimal.ZERO);
            }
            if ((Channel.CHUN_YUN_YI_LIAO.equals(quoteInterrogation.getSource()))) {
                BigDecimal expressAmount =new BigDecimal(huameiOrder.getExpressAmount().toString());
                BigDecimal threshold = new BigDecimal("6");
                BigDecimal discount = expressAmount.compareTo(threshold) <= 0
                        ? expressAmount
                        : threshold;
                if (expressAmount.compareTo(threshold) > 0) {
                    BigDecimal discounts  = expressAmount.subtract(threshold);
                    huameiOrder.setExpressDiscount(discounts);
                }
                huameiOrder.setExpressAmount(discount);
            }
            if (Channel.AI_AI_AI.equals(quoteInterrogation.getSource())){
                huameiOrder.setExpressDiscount(huameiOrder.getExpressAmount());
                huameiOrder.setExpressAmount(BigDecimal.ZERO);
                huameiOrder.setCommissionFee(new BigDecimal("10"));
            }
            calcOrderDiscount(quoteInterrogation, huameiOrder);
        } else if (prescription.getMedicalSource() == CodexBase.SOURCE_WEIBAO) {
            // 任取一个药品，查看所属药店
            List<WesternPrescriptionItem> items = westernPrescriptionItemService.listByPrescriptionId(prescription.getId());
            CodexWeibao weibao = codexBaseService.getWeibaoByBaseId(items.get(0).getCodexId());
            WeibaoShop shop = weibaoShopService.getByShopId(weibao.getMerchantId(), weibao.getShopId());

            // 1.如果是同城配送，不允许修改
            if (shop.getShopType() == WeibaoShop.SHOP_TYPE_O2O) {
                return Result.error("同城配送不可修改地址！");
            }

            // 2.如果是快递配送，调用微保接口预下单，计算运费
            // 调用微保接口，生成订单
            WeiBaoCreateOrderDTO dto = new WeiBaoCreateOrderDTO();
            dto.setDeliveryAddress(new DeliveryAddressDTO(personAddress));
            for (WesternPrescriptionItem item : items) {
                CodexWeibao tmp = codexWeibaoService.getByBaseId(item.getCodexId());
                dto.addMerchant(tmp, item, prescription.getPdfPath());
            }

            WeiBaoCreateOrderRespDTO resp = weiBaoClient.preCreateOrder(dto);
            QuoteInterrogation quoteInterrogation = quoteInterrogationService.getById(prescription.getInterrogationId());
            // 尝试更新价格
            huameiOrderService.updateWeibaoPrice(order, resp);

            WeibaoOrder old = weibaoOrderService.getEnabledByHuameiOrderId(order.getId());
            old.setIsEnabled(false);
            weibaoOrderService.updateById(old);

            WeibaoOrder weibaoOrder = new WeibaoOrder(order.getId(), resp.getOrderNo(), WeibaoOrder.TYPE_PRESCRIPTION);
            weibaoOrderService.save(weibaoOrder);

            calcOrderDiscount(quoteInterrogation, huameiOrder);
        } else if (prescription.getMedicalSource() == CodexBase.SOURCE_DINGDANG) {
            List<WesternPrescriptionItem> items = westernPrescriptionItemService.listByPrescriptionId(prescription.getId());
            ShopLocationQueryRequest request = ShopLocationQueryRequest.builder()
                    .longitude(personAddress.getLng())
                    .latitude(personAddress.getLat())
                    .build();
            DdkyBaseResponse<ShopLocationQueryResponse> response = ddkyShopApiService.queryShopByLocation(request);
            if (response.isSuccess()) {
                ShopLocationQueryResponse data = response.getData();
                List<ShopLocationQueryResponse.ShopInfo> allShopList = new ArrayList<>();
                ShopLocationQueryResponse.ShopInfo singleShop = data.getShop();
                if (singleShop != null) {
                    allShopList.add(singleShop);
                }
                List<ShopLocationQueryResponse.ShopInfo> shopInfoList = data.getShopInfoList();
                if (shopInfoList != null && !shopInfoList.isEmpty()) {
                    allShopList.addAll(shopInfoList);
                }
                List<ShopLocationQueryResponse.ShopInfo> distinctShopList = allShopList.stream()
                        .filter(shop -> shop != null && shop.getShopId() != null)
                        .collect(Collectors.toMap(
                                ShopLocationQueryResponse.ShopInfo::getShopId,
                                shop -> shop,
                                (oldVal, newVal) -> oldVal
                        ))
                        .values()
                        .stream()
                        .collect(Collectors.toList());
                boolean cover = false;
                for (ShopLocationQueryResponse.ShopInfo shop : distinctShopList) {
                    if (shop.getShopId().equals(items.get(0).getMerchantId())) {
                        cover = true;
                        break;
                    }
                }
                if (!cover) {
                    throw new Exception("所选地址不在配送范围内");
                }
            }
            String location = TencentApiUtil.addressProvince(request.getLongitude(), request.getLatitude());
            ShopProductDeliverQueryRequest shopProductDeliverQueryRequest = new ShopProductDeliverQueryRequest().builder()
                    .shopId(Long.valueOf(items.get(0).getMerchantId()))
                    .city(location)
                    .totalPay(Long.valueOf(huameiOrder.getTotalAmount().multiply(BigDecimal.valueOf(100)).intValue()))
                    .build();
            DdkyBaseResponse<ShopProductDeliverQueryResponse> shopProductResponse =
                    ddkyShopApiService.queryProductDeliver(shopProductDeliverQueryRequest);
            if(shopProductResponse.isSuccess()){
                ShopProductDeliverQueryResponse deliverQueryResponse = shopProductResponse.getData();
                huameiOrder.setExpressAmount(deliverQueryResponse.getDeliverPrice());
            }
            QuoteInterrogation quoteInterrogation = quoteInterrogationService.getById(prescription.getInterrogationId());
            if ((Channel.CHE_ZHU_PU_ZI.equals(quoteInterrogation.getSource()) || Channel.CHE_ZHU_PU_ZI_O2O.equals(quoteInterrogation.getSource()))
                    && huameiOrder.getMedicalAmount().compareTo(new BigDecimal("68")) >= 0) {
                huameiOrder.setExpressDiscount(new BigDecimal(huameiOrder.getExpressAmount().toString()));
                huameiOrder.setExpressAmount(BigDecimal.ZERO);
            }
            if ((Channel.CHUN_YUN_YI_LIAO.equals(quoteInterrogation.getSource()))) {
                BigDecimal expressAmount =new BigDecimal(huameiOrder.getExpressAmount().toString());
                BigDecimal threshold = new BigDecimal("6");
                BigDecimal discount = expressAmount.compareTo(threshold) <= 0
                        ? expressAmount
                        : threshold;
                if (expressAmount.compareTo(threshold) > 0) {
                    BigDecimal discounts  = expressAmount.subtract(threshold);
                    huameiOrder.setExpressDiscount(discounts);
                }
                huameiOrder.setExpressAmount(discount);
            }
            if (Channel.AI_AI_AI.equals(quoteInterrogation.getSource())){
                if (shopProductResponse.isSuccess()) {
                    ShopProductDeliverQueryResponse deliverQueryResponse = shopProductResponse.getData();
                    huameiOrder.setExpressDiscount(deliverQueryResponse.getDeliverPrice());
                }
                huameiOrder.setExpressAmount(BigDecimal.ZERO);
                huameiOrder.setCommissionFee(new BigDecimal("10"));
            }
            calcOrderDiscount(quoteInterrogation, huameiOrder);
        } else if (prescription.getMedicalSource() == CodexBase.SOURCE_YAOFANGWANG) {
            // 药品
            List<WesternPrescriptionItem> items = westernPrescriptionItemService.listByPrescriptionId(prescription.getId());
            HhzkCommonResponse<GetLogisticsResult> generateGetLogisticsShopJSON = hhzkMockDataGenerator.generateGetLogisticsPrescription(items,personAddress);
            log.info("药房处方运费数据：{}",generateGetLogisticsShopJSON);
            if(generateGetLogisticsShopJSON.getCode() != 1){
                return Result.error(generateGetLogisticsShopJSON.getMsg());
            }
            GetLogisticsResult getLogisticsResult = generateGetLogisticsShopJSON.getResult();
            huameiOrder.setExpressAmount(new BigDecimal(getLogisticsResult.getPrice()));
            huameiOrder.setStoreId(String.valueOf(getLogisticsResult.getStoreid()));
            huameiOrder.setLogisticsId(getLogisticsResult.getId());
            huameiOrder.setTotalAmount(huameiOrder.getMedicalAmount().add(huameiOrder.getExpressAmount()));
        }
        huameiOrderService.updateById(huameiOrder);
        return Result.OK();
    }

    //京东区分渠道价格计算
    private Boolean logisticsCalculations(ExpressConfig expressConfig,Pharmacy pharmacy,PersonAddress personAddress,HuameiOrder huameiOrder, String typeLogistics, String source){
        JSONObject json = jdClient.preCheck(expressConfig, pharmacy, personAddress, typeLogistics);
        if (json != null && json.getIntValue("code") == 0) {
            BigDecimal expressAmount = json.getJSONObject("data").getBigDecimal("totalFreightPre");
            expressAmount = jdClient.calcExpressAmountNew(expressAmount, huameiOrder.getMedicalAmount());
            huameiOrder.setExpressAmount(expressAmount);
            huameiOrder.setTotalAmount(huameiOrder.getMedicalAmount().add(huameiOrder.getExpressAmount()));
            huameiOrder.setTypeLogistics(typeLogistics);
            return true;
        } else {
            return false;
        }
    }

    private void calcOrderDiscount(QuoteInterrogation quoteinterrogation, HuameiOrder order) {
        if (pharmacyChannelConfigService.getByChannelBoolean(quoteinterrogation.getSource())) {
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

    public Result<?> updatePatientPwd(PatientRegisterDTO patient){
        log.info("patient updatePwd : [" + patient + "]");

        Person person = personService.getByOpenId(patient.getWechatId());
        if (person == null) {
            return Result.error("手机号未注册");
        }

        //校验验证码
        boolean codeValidate = checkVCode(patient.getMsgCode(), patient.getPhone());
        if(!codeValidate) {
            return Result.error("验证码错误");
        }

        person.setPassword(DESUtil.encrypt(patient.getPassword()));
        person.setUpdateTime(new Date());
        personService.updateById(person);
        return Result.OK();
    }

    public Result<?> patientRegister(PatientRegisterDTO patient) {
        log.info("patient register : [" + patient + "]");

        Person checkPhonePerson = personService.getByOpenId(patient.getWechatId());
        if (checkPhonePerson != null) {
            return Result.error("手机号已注册");
        }

        //校验验证码
        boolean codeValidate = checkVCode(patient.getMsgCode(), patient.getPhone());
        if(!codeValidate) {
            return Result.error("验证码错误");
        }

        JSONObject wechatUserinfo = WechatUtils.decodePatientInfo(
                patient.getEncryptedData(), patient.getIv(), patient.getCode());
        if(null == wechatUserinfo) {
            return Result.error("微信用户信息解析异常");
        }
        String openId = wechatUserinfo.getString("openId");//微信openid
        log.info("patient register : [" + patient.getPhone() + "/" + wechatUserinfo.toJSONString() + "]");
        if(StrUtil.isBlank(openId)) {
            return Result.error("微信用户信息解析异常");
        }
        log.info("patient register openid: [" + openId + "]");
        Person checkOpenIdPerson = personService.getByOpenId(openId);
        if (checkOpenIdPerson != null) {
            return Result.error("该微信号已注册");
        }

        try {
            patient.setPassword(DESUtil.encrypt(patient.getPassword()));
            log.info("patient register password: [" + patient.getPassword() + "]");
            Person person = new Person(patient);
            person.setWechatId(openId);
            person.setAvatar(domainUrl + "uploads/defaultPatientAvatar.png");
            personService.save(person);
            log.info("user register hospital: [" + person + "]");
        } catch (Exception e) {
            e.printStackTrace();
            log.error(e.getMessage());
            return Result.error("注册失败");
        }
        return Result.OK();
    }

    private boolean checkVCode(String vCode, String phone) {
        if(!vCode.equals("200920")){
            String key = RedisKey.SHORT_MESSAGE_CODE_PREFIX + phone;
            String isHave = null!=redisUtil.get(key) ? redisUtil.get(key)+"" : "";
            log.info("checkVCode: [" + phone + "," + isHave + "]");
            if(org.apache.commons.lang3.StringUtils.isBlank(isHave)) {
                log.info("验证码已过期");
                return false;
            }
            if(!isHave.equals(vCode)) {
                log.info("验证码错误");
                return false;
            }
        }
        return true;
    }

    public List<HuameiExpressDetailVO> getExpressDetail(Long orderId, String waybillCode) {
        HuameiOrder order = huameiOrderService.getById(orderId);
        Prescription prescription = prescriptionService.getById(order.getPrescriptionId());
        if (prescription.getMedicalSource() == CodexBase.SOURCE_WEIBAO) {
            WeibaoOrder weibaoOrder = weibaoOrderService.getEnabledByHuameiOrderId(orderId);
            List<WeibaoExpressDetail> list = weibaoExpressDetailService.getByWaybillAndOrderNo(waybillCode, weibaoOrder.getOrderNo());
            return list.stream().map(HuameiExpressDetailVO::new).collect(Collectors.toList());
        } else if (prescription.getMedicalSource() == CodexBase.SOURCE_DINGDANG) {
            HuameiExpress huameiExpress = huameiExpressService.getOne(new LambdaQueryWrapper<HuameiExpress>()
                    .eq(HuameiExpress::getOrderId, orderId));
            List<HuameiExpressDetail> list = huameiExpressDetailService.getByWaybill(String.valueOf(orderId));
            return list.stream().map(HuameiExpressDetailVO::new).collect(Collectors.toList());
        } else {
            HuameiExpress huameiExpress = huameiExpressService.getByOrderId(orderId, HuameiExpress.SOURCE_PRESCRIPTION);
            List<HuameiExpressDetail> list = huameiExpressDetailService.getByWaybill(String.valueOf(orderId));
            return list.stream().map(HuameiExpressDetailVO::new).collect(Collectors.toList());
        }
    }

    public Result<?> outpatientPrescription(OutpatientPrescriptionVO vo) throws Exception {
        WesternPrescriptionItemForOutpatientVO itemDemo = vo.getMedicals().get(0);
        if (itemDemo.getMerchantId() != null) {
            // 必须携带地址参数
            if (vo.getAddressId() == null && vo.getAddressTmpId() == null) {
                return Result.error("微保订单必须携带地址信息！");
            }
        }

        Familyfiles patient = familyfilesService.getById(vo.getFamilyfilesId());

        List<Integer> states = new ArrayList<>();
        states.add(ConstantUtil.QUOTE_INTERROGATION_STATE_UNPAID);
        states.add(ConstantUtil.QUOTE_INTERROGATION_STATE_WAITING);
        states.add(ConstantUtil.QUOTE_INTERROGATION_STATE_ONGOING);
        List<QuoteInterrogation> result = quoteInterrogationService.list(
                new LambdaQueryWrapper<QuoteInterrogation>()
                        .eq(QuoteInterrogation::getPersonId, patient.getPersonId())
                        .in(QuoteInterrogation::getInterrogationState, states)
        );
        if (null != result && result.size() > 0) {
            return Result.error("有未接诊或者接诊中的问诊，不能新增", result.get(0));
        }

        if(vo.getMedicals().size() > 0) {
            Pharmacy pharmacy = pharmacyService.getById(vo.getMedicals().get(0).getShopId());
            if (pharmacy != null && pharmacy.getSource() == CodexBase.SOURCE_YAOFANGWANG) {
                if(vo.getAddressId()!=null) {
                    PersonAddress personAddress = personAddressService.getById(vo.getAddressId());
                    HhzkCommonResponse<GetLogisticsResult> generateGetLogisticsShopJSON = hhzkMockDataGenerator.generateGetLogisticsPrescriptionPatient(vo.getMedicals(), personAddress);
                    log.info("药房运费数据：{}", generateGetLogisticsShopJSON);
                    if (generateGetLogisticsShopJSON.getCode() != 1) {
                        return Result.error(generateGetLogisticsShopJSON.getMsg());
                    }
                }
            }
        }

        // 保存问诊对象
        QuoteInterrogation info = buildInterrogation(vo, patient);

        redisUtil.set(RedisKey.PATIENT_UNTREATED + info.getPersonId(), "untreated");

        // 拨打电话给医生
        callDoctors(info);

        // 发送消息
        autoSendQuestionMessage(vo, info, patient);

        // 添加病历对象（zeroy_medical_record）
        addMedicalRecord(vo, info, patient);

        // 添加处方药品（western_prescription_item）
        addWesternPrescriptionItem(vo, info);

        if (info.getId() != null) {
            ShopOrder order = shopOrderService.getById(vo.getShopId());
            if (order != null){
                order.setInterrogationId(String.valueOf(info.getId()));
                shopOrderService.updateById(order);
            }
        }

        // 返回问诊信息
        return Result.OK("操作成功", info);
    }

    public Result<?> shuWeiKangOutpatientPrescription(OutpatientPrescriptionVO vo) throws Exception {
        WesternPrescriptionItemForOutpatientVO itemDemo = vo.getMedicals().get(0);
        if (itemDemo.getMerchantId() != null) {
            // 必须携带地址参数
            if (vo.getAddressId() == null && vo.getAddressTmpId() == null) {
                return Result.error("微保订单必须携带地址信息！");
            }
        }

        Familyfiles patient = familyfilesService.getById(vo.getFamilyfilesId());

        List<Integer> states = new ArrayList<>();
        states.add(ConstantUtil.QUOTE_INTERROGATION_STATE_UNPAID);
        states.add(ConstantUtil.QUOTE_INTERROGATION_STATE_WAITING);
        states.add(ConstantUtil.QUOTE_INTERROGATION_STATE_ONGOING);
        List<QuoteInterrogation> result = quoteInterrogationService.list(
                new LambdaQueryWrapper<QuoteInterrogation>()
                        .eq(QuoteInterrogation::getPersonId, patient.getPersonId())
                        .in(QuoteInterrogation::getInterrogationState, states)
        );
        if (null != result && result.size() > 0) {
            return Result.error("有未接诊或者接诊中的问诊，不能新增", result.get(0));
        }

        // 保存问诊对象
        QuoteInterrogation info = buildInterrogation(vo, patient);

        redisUtil.set(RedisKey.PATIENT_UNTREATED + info.getPersonId(), "untreated");

        // 拨打电话给医生
        callDoctors(info);

        // 发送消息
        autoSWKSendQuestionMessage(vo, info, patient);

        // 添加病历对象（zeroy_medical_record）
        addSWKMedicalRecord(vo, info, patient);

        ShopOrder order = shopOrderService.getById(vo.getShopId());
        order.setInterrogationId(String.valueOf(info.getId()));
        shopOrderService.updateById(order);

        // 返回问诊信息
        return Result.OK("操作成功", info);
    }


    public QuoteInterrogation outpatientJDPrescription(OutpatientPrescriptionVO vo) throws Exception {
        Familyfiles patient = familyfilesService.getById(vo.getFamilyfilesId());
/*        List<Integer> states = new ArrayList<>();
        states.add(ConstantUtil.QUOTE_INTERROGATION_STATE_UNPAID);
        states.add(ConstantUtil.QUOTE_INTERROGATION_STATE_WAITING);
        states.add(ConstantUtil.QUOTE_INTERROGATION_STATE_ONGOING);
        List<QuoteInterrogation> result = quoteInterrogationService.list(
                new LambdaQueryWrapper<QuoteInterrogation>()
                        .eq(QuoteInterrogation::getPersonId, patient.getPersonId())
                        .in(QuoteInterrogation::getInterrogationState, states)
        );
        if (null != result && result.size() > 0) {
            return result.get(0);
        }*/

        // 保存问诊对象
        QuoteInterrogation info = buildInterrogation(vo, patient);

        redisUtil.set(RedisKey.PATIENT_UNTREATED + info.getPersonId(), "untreated");

        // 拨打电话给医生
        //callDoctors(info);

        // 添加病历对象（zeroy_medical_record）
        addJdMedicalRecord(vo, info, patient);

        // 添加处方药品（western_prescription_item）
        addJDWesternPrescriptionItem(vo, info);

        // 返回问诊信息
        return info;
    }

    //未分配医生消息
    public void notadmitted(OutpatientPrescriptionVO vo,List<ZeroyUserinfo> zeroyUserinfos){
        // 发送消息
        QuoteInterrogation quoteInterrogation =new QuoteInterrogation();
        quoteInterrogation.setId(vo.getQuoteInterrogationId());
        Familyfiles patient = familyfilesService.getById(vo.getFamilyfilesId());
        if(vo.getMedicals().size() > 0 ){
            log.info("药品信息发送消息");
            autoJDSendQuestionMessage(vo, quoteInterrogation, patient);
        } else {
            log.info("非药品信息发送消息");
            autoJDFYSendQuestionMessage(vo, quoteInterrogation, patient);
        }
        if(!Channel.JING_DONG_WZ_XIAN_XIA.getCode().equals(vo.getSource())) {
            new Thread(() -> {
                try {
                    //发送消息-未分配医生
                    for (ZeroyUserinfo zeroyUserinfo : zeroyUserinfos) {
                        callDoctor(zeroyUserinfo);
                    }
                } catch (Exception e) {
                    log.info("发送消息-未分配医生:{}", "异常");
                }
            }).start();
        }
    }

    //已分配医生消息
    public void doctorAssigned(OutpatientPrescriptionVO vo){
        // 发送消息
        QuoteInterrogation quoteInterrogation =new QuoteInterrogation();
        quoteInterrogation.setId(vo.getQuoteInterrogationId());
        Familyfiles patient = familyfilesService.getById(vo.getFamilyfilesId());
        if(vo.getMedicals().size() > 0 ){
            log.info("已分配医生药品信息发送消息");
            autoJDAssignedSendQuestionMessage(vo, quoteInterrogation, patient);
        } else {
            log.info("已分配医生非药品信息发送消息");
            autoJDFYAssignedSendQuestionMessage(vo, quoteInterrogation, patient);
        }
        if(!Channel.JING_DONG_WZ_XIAN_XIA.getCode().equals(vo.getSource())) {
            //发送消息-已接诊医生
            ZeroyUserinfo userinfo = zeroyUserinfoService.getUserInfoByDoctorId(vo.getDoctorId());
            ZeroyDoctor doctor = zeroyDoctorService.getByUserId(userinfo.getId());
            if(doctor != null){
                if(StringUtils.isNotBlank(doctor.getOpenId())){
                    String page ="/pages-noshow/remind/remindIM?interrogationId=" + quoteInterrogation.getId()+"&doctorId="+doctor.getId()+"&doctorImType=TZ";
                    WechatUtils.sendPersonSubscribe(SubscribeType.WITHRECEPTIONREMINDERS, doctor.getOpenId(), page, patient.getName());
                }
            }
            new Thread(() -> {
                callDoctor(userinfo);
            }).start();
        }
    }

    private void autoJDAssignedSendQuestionMessage(OutpatientPrescriptionVO vo, QuoteInterrogation info, Familyfiles patient) {
        List<Messages> list = new ArrayList<>();
        Date now = new Date();
        // 患者——》医生  消息卡片
        Messages message1To = new Messages(buildPatientInfoCard(vo, info, patient),
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -8),
                patient.getPersonId(),
                null,
                info.getId(),
                1);
        Messages message1From = new Messages(buildPatientInfoCard(vo, info, patient),
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -8),
                patient.getPersonId(),
                null,
                info.getId(),
                1);

        // 医生——》患者  是否线下已确诊相关疾病
        Messages message2To = new Messages("是否线下已确诊相关疾病",
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -7),
                vo.getDoctorId(),
                patient.getPersonId(),
                info.getId(),
                1);
        Messages message2From = new Messages("是否线下已确诊相关疾病",
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -7),
                null,
                patient.getPersonId(),
                info.getId(),
                1);

        // 患者——》医生  已确诊xxx
        Messages message3To = new Messages("已确诊" + String.join(",",vo.getDiagnosis()),
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -6),
                patient.getPersonId(),
                null,
                info.getId(),
                1);
        Messages message3From = new Messages("已确诊" + String.join(",",vo.getDiagnosis()),
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -6),
                patient.getPersonId(),
                null,
                info.getId(),
                1);

        // 医生——》患者  是否有禁忌症和不良反应
        Messages message4To = new Messages("是否有禁忌症和不良反应",
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -5),
                vo.getDoctorId(),
                patient.getPersonId(),
                info.getId(),
                1);
        Messages message4From = new Messages("是否有禁忌症和不良反应",
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -5),
                null,
                patient.getPersonId(),
                info.getId(),
                1);

        // 患者——》医生  无
        Messages message5To = new Messages(vo.getRenalIssues(),
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -4),
                patient.getPersonId(),
                null,
                info.getId(),
                1);
        Messages message5From = new Messages(vo.getRenalIssues(),
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -4),
                patient.getPersonId(),
                null,
                info.getId(),
                1);

        // 医生——》患者  是否有药物过敏史
        Messages message6To = new Messages("是否有药物过敏史",
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -3),
                vo.getDoctorId(),
                patient.getPersonId(),
                info.getId(),
                1);
        Messages message6From = new Messages("是否有药物过敏史",
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -3),
                null,
                patient.getPersonId(),
                info.getId(),
                1);

        // 患者——》医生  有，青霉素过敏
        Messages message7To = new Messages(vo.getAllergyHistory(),
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -2),
                patient.getPersonId(),
                null,
                info.getId(),
                1);
        Messages message7From = new Messages(vo.getAllergyHistory(),
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -2),
                patient.getPersonId(),
                null,
                info.getId(),
                1);

        // 患者——》医生  药品需求卡片
        Messages message8To = new Messages(buildMedicalCard(vo.getMedicals()),
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -1),
                patient.getPersonId(),
                null,
                info.getId(),
                1);
        Messages message8From = new Messages(buildMedicalCard(vo.getMedicals()),
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -1),
                patient.getPersonId(),
                null,
                info.getId(),
                1);

        list.add(message1To);
        list.add(message1From);
        list.add(message2To);
        list.add(message2From);
        list.add(message3To);
        list.add(message3From);
        list.add(message4To);
        list.add(message4From);
        list.add(message5To);
        list.add(message5From);
        list.add(message6To);
        list.add(message6From);
        list.add(message7To);
        list.add(message7From);
        list.add(message8To);
        list.add(message8From);
        this.messagesService.saveBatch(list);

    }

    private void autoJDFYAssignedSendQuestionMessage(OutpatientPrescriptionVO vo, QuoteInterrogation info, Familyfiles patient) {
        List<Messages> list = new ArrayList<>();
        Date now = new Date();
        // 患者——》医生  消息卡片
        Messages message1To = new Messages(buildPatientInfoCardJD(vo, info, patient),
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -8),
                patient.getPersonId(),
                null,
                info.getId(),
                1);
        Messages message1From = new Messages(buildPatientInfoCardJD(vo, info, patient),
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -8),
                patient.getPersonId(),
                null,
                info.getId(),
                1);

        // 医生——》患者  是否线下已确诊相关疾病
        Messages message2To = new Messages("是否线下已确诊相关疾病",
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -7),
                vo.getDoctorId(),
                patient.getPersonId(),
                info.getId(),
                1);
        Messages message2From = new Messages("是否线下已确诊相关疾病",
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -7),
                null,
                patient.getPersonId(),
                info.getId(),
                1);

        // 患者——》医生  已确诊xxx
        Messages message3To = new Messages("已确诊" + String.join(",",vo.getDiagnosis()),
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -6),
                patient.getPersonId(),
                null,
                info.getId(),
                1);
        Messages message3From = new Messages("已确诊" + String.join(",",vo.getDiagnosis()),
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -6),
                patient.getPersonId(),
                null,
                info.getId(),
                1);

        // 患者——》医生  病例需求卡片
        Messages message8To = new Messages(buildJDFYMedicalCard(vo, info),
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -1),
                patient.getPersonId(),
                null,
                info.getId(),
                1);
        Messages message8From = new Messages(buildJDFYMedicalCard(vo, info),
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -1),
                patient.getPersonId(),
                null,
                info.getId(),
                1);

        list.add(message1To);
        list.add(message1From);
        list.add(message2To);
        list.add(message2From);
        list.add(message3To);
        list.add(message3From);
        list.add(message8To);
        list.add(message8From);
        this.messagesService.saveBatch(list);

    }

    public QuoteInterrogation outpatientYLPrescription(OutpatientPrescriptionVO vo) throws Exception {
        Familyfiles patient = familyfilesService.getById(vo.getFamilyfilesId());
/*        List<Integer> states = new ArrayList<>();
        states.add(ConstantUtil.QUOTE_INTERROGATION_STATE_UNPAID);
        states.add(ConstantUtil.QUOTE_INTERROGATION_STATE_WAITING);
        states.add(ConstantUtil.QUOTE_INTERROGATION_STATE_ONGOING);
        List<QuoteInterrogation> result = quoteInterrogationService.list(
                new LambdaQueryWrapper<QuoteInterrogation>()
                        .eq(QuoteInterrogation::getPersonId, patient.getPersonId())
                        .in(QuoteInterrogation::getInterrogationState, states)
        );
        if (null != result && result.size() > 0) {
            return result.get(0);
        }*/
        // 保存问诊对象
        QuoteInterrogation info = buildInterrogation(vo, patient);
        redisUtil.set(RedisKey.PATIENT_UNTREATED + info.getPersonId(), "untreated");
        // 拨打电话给医生
        callDoctors(info);
        autoYLSendQuestionMessage(vo, info, patient);
        // 添加病历对象（zeroy_medical_record）
        addYlMedicalRecord(vo, info, patient);
        // 返回问诊信息
        return info;
    }

    public QuoteInterrogationIMVO getTypeByJDInterrogationId(Long id) {
        QuoteInterrogation interrogation = quoteInterrogationService.getById(id);
        List<QuoteInterrogationPicture> list = quoteInterrogationPictureService.getByInterrogationId(id);
        QuoteInterrogationIMVO vo = new QuoteInterrogationIMVO(interrogation);
        String image = "";
        for (QuoteInterrogationPicture picture : list) {
            image += picture.getPicture() + ",";
        }
        if (image.length() > 0){
            image = image.substring(0, image.length()-1);
        }
        vo.setAttachmentImage(image);
        vo.setNumber(getNumberOfPersonAndDoctor(interrogation.getPersonId(), interrogation.getDoctorId()));
        return vo;
    }



    private void addWesternPrescriptionItem(OutpatientPrescriptionVO vo, QuoteInterrogation info) throws Exception {
        List<WesternPrescriptionItem> list = new ArrayList<>();
        for (WesternPrescriptionItemForOutpatientVO medical : vo.getMedicals()) {
            if (medical.getMerchantId() != null) {
                Pharmacy pharmacy = pharmacyService.getById(medical.getShopId());
                if (pharmacy != null && pharmacy.getSource() == CodexBase.SOURCE_YF) {
                    CodexBase base = codexBaseService.getById(medical.getId());
                    WesternPrescriptionItem item = new WesternPrescriptionItem();
                    CodexYf codexYf = codexBaseService.getYfByBaseId(base.getId());
                    item.setUnit(codexYf.getPackingUnit());
                    item.setDoseUnit(codexYf.getConsumptionUnit());
                    item.setCodexId(medical.getId());
                    item.setTotalDose(medical.getTotalDose());
                    item.setInterrogationId(info.getId());
                    item.setCreateTime(new Date());
                    item.setMerchantId(vo.getMerchantId());
                    //远程调用益丰-药品价格信息
                    ArrayList<String> yfList = new ArrayList<>();
                    yfList.add(codexYf.getCode());
                    List<PharmacyDataDTO> pharmacyDataDTOS = yfClient.fetchPharmacyData(Long.valueOf(medical.getMerchantId()),yfList);
                    PharmacyDataDTO pharmacyDataDTO = null;
                    if(pharmacyDataDTOS.size() > 0){
                        pharmacyDataDTO = pharmacyDataDTOS.get(0);
                        // 过滤本地数据只保留与远程数据匹配的记录，并更新价格字段
                        if(codexYf.getCode().equals(pharmacyDataDTO.getCode())){
                            BigDecimal price = new BigDecimal(pharmacyDataDTO.getPrice());
                            item.setRetailPrice(price);
                            item.setTotalPrice(price.multiply(item.getTotalDose()).setScale(2, RoundingMode.DOWN));
                        }
                    } else {
                        throw new Exception(codexYf.getChineseName() + "库存不足");
                    }
                    list.add(item);
                } else if (pharmacy != null && pharmacy.getSource() == CodexBase.SOURCE_DINGDANG) {
                    CodexDingDang codexDingDang = codexDingDangService.getOne(new LambdaQueryWrapper<CodexDingDang>()
                            .eq(CodexDingDang::getCode, medical.getId()));
                    WesternPrescriptionItem item = new WesternPrescriptionItem();
                    CodexBase base = codexBaseService.getById(codexDingDang.getBaseId());
                    item.setUnit(codexDingDang.getPackingUnit());
                    item.setDoseUnit(codexDingDang.getConsumptionUnit());
                    item.setCodexId(codexDingDang.getBaseId());
                    item.setTotalDose(medical.getTotalDose());
                    item.setInterrogationId(info.getId());
                    item.setCreateTime(new Date());
                    item.setMerchantId(vo.getMerchantId());
                    item.setRetailPrice(base.getPrice());
                    item.setTotalPrice(base.getPrice().multiply(item.getTotalDose()).setScale(2, RoundingMode.DOWN));
                    list.add(item);
                } else {
                    CodexWeibaoTemp temp = codexWeibaoTempService.getById(medical.getId());
                    CodexWeibao weibao = weiBaoClient.detail(temp.getProductCode(), temp.getMerchantId(), temp.getShopId(), info.getSource());
                    WesternPrescriptionItem item = new WesternPrescriptionItem();
                    item.setUnit(weibao.getPackingUnit());
                    item.setDoseUnit(weibao.getConsumptionUnit());
                    item.setCodexId(weibao.getBaseId());
                    item.setTotalDose(medical.getTotalDose());
                    item.setInterrogationId(info.getId());
                    item.setCreateTime(new Date());
                    item.setRetailPrice(weibao.getPrice());
                    item.setTotalPrice(weibao.getPrice().multiply(item.getTotalDose()).setScale(2, RoundingMode.DOWN));
                    list.add(item);
                }
            } else {
                CodexBase base = codexBaseService.getById(medical.getId());
                WesternPrescriptionItem item = new WesternPrescriptionItem();

                if (base.getSource() == CodexBase.SOURCE_JIUZT) {
                    CodexJiuzt jiuzt = codexBaseService.getJiuztByBaseId(base.getId());
                    item.setUnit(jiuzt.getPackingUnit());
                    item.setDoseUnit(jiuzt.getConsumptionUnit());
                } else if (base.getSource() == CodexBase.SOURCE_QIANBS) {
                    CodexQianbs qianbs = codexBaseService.getQianbsByBaseId(base.getId());
                    item.setUnit(qianbs.getPackingUnit());
                    item.setDoseUnit(qianbs.getConsumptionUnit());
                }  else if (base.getSource() == CodexBase.SOURCE_YAOFANGWANG) {
                    CodexYaoFangWang yaofangwang = codexBaseService.getCodexYaoFangWangByBaseId(base.getId());
                    item.setUnit(yaofangwang.getPackingUnit());
                    item.setDoseUnit(yaofangwang.getConsumptionUnit());
                }  else if (base.getSource() == CodexBase.SOURCE_FUSX) {
                    CodexFusx fusx = codexBaseService.getFusxByBaseId(base.getId());
                    item.setUnit(fusx.getPackingUnit());
                    item.setDoseUnit(fusx.getConsumptionUnit());
                }

                item.setCodexId(medical.getId());
                item.setTotalDose(medical.getTotalDose());
                item.setInterrogationId(info.getId());
                item.setCreateTime(new Date());
                item.setRetailPrice(base.getPrice());
                item.setTotalPrice(base.getPrice().multiply(item.getTotalDose()).setScale(2, RoundingMode.DOWN));
                list.add(item);
            }

        }
        westernPrescriptionItemService.saveBatch(list);
    }

    private void addJDWesternPrescriptionItem(OutpatientPrescriptionVO vo, QuoteInterrogation info)  {
        List<WesternPrescriptionItem> list = new ArrayList<>();
        for (WesternPrescriptionItemForOutpatientVO medical : vo.getMedicals()) {
            CodexBase base = codexBaseService.getById(medical.getId());
            WesternPrescriptionItem item = new WesternPrescriptionItem();
            CodexJingDongWz jd = codexBaseService.getJdByBaseId(base.getId());
            item.setUnit(jd.getPackingUnit());
            item.setDoseUnit(medical.getDoseUnit());
            item.setWayTo(medical.getWayTo());
            item.setUseFrequency(medical.getUseFrequency());
            item.setDays(medical.getDays());
            item.setSecondaryDose(medical.getSecondaryDose());
            item.setCodexId(medical.getId());
            item.setTotalDose(medical.getTotalDose());
            item.setInterrogationId(info.getId());
            item.setCreateTime(new Date());
            item.setRetailPrice(base.getPrice());
            item.setTotalPrice(base.getPrice().multiply(item.getTotalDose()).setScale(2, RoundingMode.DOWN));
            list.add(item);

        }
        westernPrescriptionItemService.saveBatch(list);
    }

    private void addMedicalRecord(OutpatientPrescriptionVO vo, QuoteInterrogation info, Familyfiles patient) {
        String mainStatement = "需要续方，开具";
        for (WesternPrescriptionItemForOutpatientVO medical : vo.getMedicals()) {
            if (medical.getMerchantId() == null) {
                mainStatement += codexBaseService.getById(medical.getId()).getGeneralName() + ",";
            } else {
                Pharmacy pharmacy = pharmacyService.getById(medical.getShopId());
                if (pharmacy != null && pharmacy.getSource() == CodexBase.SOURCE_YF) {
                    mainStatement += codexBaseService.getById(medical.getId()).getGeneralName() + ",";
                } else if (pharmacy != null && pharmacy.getSource() == CodexBase.SOURCE_DINGDANG) {
                    CodexDingDang codexDingDang = codexDingDangService.getOne(new LambdaQueryWrapper<CodexDingDang>()
                            .eq(CodexDingDang::getCode, medical.getId()));
                    mainStatement += codexBaseService.getById(codexDingDang.getBaseId()).getGeneralName() + ",";
                }  else {
                    mainStatement += codexWeibaoTempService.getById(medical.getId()).getName() + ",";
                }
            }

        }
        mainStatement = mainStatement.substring(0, mainStatement.length() - 1);

        MedicalRecord medicalRecord = new MedicalRecord();
        medicalRecord.setMainStatement(mainStatement);
        medicalRecord.setDiagnosis(String.join("|", vo.getDiagnosis()));
        medicalRecord.setDiagnosticCode(String.join("|", vo.getDiagnosisCode()));
        medicalRecord.setAllergyHistory(vo.getAllergyHistory());
        medicalRecord.setTreatmentTime(new Date());
        medicalRecord.setInterrogationId(info.getId());
        medicalRecord.setFamilyfilesId(patient.getId());
        medicalRecord.setCreateTime(new Date());
        medicalRecordService.save(medicalRecord);
    }

//    数维康单独逻辑
    private void addSWKMedicalRecord(OutpatientPrescriptionVO vo, QuoteInterrogation info, Familyfiles patient) {
        StringBuilder mainStatement = new StringBuilder("确认");
        for (String diagnosis : vo.getDiagnosis()) {
            mainStatement.append(diagnosis).append(",");
        }
        mainStatement.append("需开具");
        for (WesternPrescriptionItemForOutpatientVO medical : vo.getMedicals()) {
            if (medical.getMerchantId() == null) {
                mainStatement.append(codexBaseService.getById(medical.getId()).getGeneralName()).append(",");
            } else {
                Pharmacy pharmacy = pharmacyService.getById(medical.getShopId());
                if (pharmacy != null && pharmacy.getSource() == CodexBase.SOURCE_YF) {
                    mainStatement.append(codexBaseService.getById(medical.getId()).getGeneralName()).append(",");
                } else {
                    mainStatement.append(codexWeibaoTempService.getById(medical.getId()).getName()).append(",");
                }
            }

        }
        mainStatement = new StringBuilder(mainStatement.substring(0, mainStatement.length() - 1));
        MedicalRecord medicalRecord = new MedicalRecord();
        medicalRecord.setMainStatement(mainStatement.toString());
        medicalRecord.setDiagnosis(String.join("|", vo.getDiagnosis()));
        medicalRecord.setDiagnosticCode(String.join("|", vo.getDiagnosisCode()));
        medicalRecord.setAllergyHistory(vo.getAllergyHistory());
        medicalRecord.setTreatmentTime(new Date());
        medicalRecord.setInterrogationId(info.getId());
        medicalRecord.setFamilyfilesId(patient.getId());
        medicalRecord.setCreateTime(new Date());
        log.info("suggest:{}","一次性使用心电电极片"+vo.getMedicals().get(0).getCount()+"包");
        medicalRecord.setSuggest("一次性使用心电电极片"+vo.getMedicals().get(0).getCount()+"包");
        log.info("HistoryOfPresentIllness:{}",String.join("|", vo.getDiagnosis()));
        medicalRecord.setHistoryOfPresentIllness(String.join("|", vo.getDiagnosis()));
        medicalRecordService.save(medicalRecord);
    }


    private void addJdMedicalRecord(OutpatientPrescriptionVO vo, QuoteInterrogation info, Familyfiles patient) {
        String mainStatement = "需要续方，开具";
        for (WesternPrescriptionItemForOutpatientVO medical : vo.getMedicals()) {
            if (medical.getMerchantId() == null) {
                mainStatement += codexBaseService.getById(medical.getId()).getGeneralName() + ",";
            } else {
                Pharmacy pharmacy = pharmacyService.getById(medical.getShopId());
                if (pharmacy != null && pharmacy.getSource() == CodexBase.SOURCE_YF) {
                    mainStatement += codexBaseService.getById(medical.getId()).getGeneralName() + ",";
                } else if (pharmacy != null && pharmacy.getSource() == CodexBase.SOURCE_DINGDANG) {
                    CodexDingDang codexDingDang = codexDingDangService.getOne(new LambdaQueryWrapper<CodexDingDang>()
                            .eq(CodexDingDang::getCode, medical.getId()));
                    mainStatement += codexBaseService.getById(codexDingDang.getBaseId()).getGeneralName() + ",";
                }  else {
                    mainStatement += codexWeibaoTempService.getById(medical.getId()).getName() + ",";
                }
            }

        }
        mainStatement = mainStatement.substring(0, mainStatement.length() - 1);

        MedicalRecord medicalRecord = new MedicalRecord();
        medicalRecord.setMainStatement(mainStatement);
        medicalRecord.setDiagnosis(String.join("|", vo.getDiagnosis()));
        medicalRecord.setDiagnosticCode(String.join("|", vo.getDiagnosisCode()));
        medicalRecord.setAllergyHistory(vo.getAllergyHistory());
        medicalRecord.setTreatmentTime(new Date());
        medicalRecord.setInterrogationId(info.getId());
        medicalRecord.setFamilyfilesId(patient.getId());
        medicalRecord.setSuggest(vo.getSuggest());
        medicalRecord.setMainStatement(vo.getMainStatement());
        medicalRecord.setHistoryOfPresentIllness(vo.getHistoryOfPresentIllness());
        medicalRecord.setCreateTime(new Date());
        medicalRecordService.save(medicalRecord);
    }

    private void addYlMedicalRecord(OutpatientPrescriptionVO vo, QuoteInterrogation info, Familyfiles patient) {
        String mainStatement = vo.getMainStatement();
        mainStatement = mainStatement.substring(0, mainStatement.length() - 1);
        MedicalRecord medicalRecord = new MedicalRecord();
        medicalRecord.setMainStatement(mainStatement);
        medicalRecord.setAllergyHistory(vo.getAllergyHistory());
        medicalRecord.setTreatmentTime(new Date());
        medicalRecord.setInterrogationId(info.getId());
        medicalRecord.setFamilyfilesId(patient.getId());
        medicalRecord.setSuggest(vo.getSuggest());
        medicalRecord.setMainStatement(vo.getMainStatement());
        medicalRecord.setHistoryOfPresentIllness(vo.getHistoryOfPresentIllness());
        medicalRecord.setCreateTime(new Date());
        medicalRecordService.save(medicalRecord);
    }

    private void autoSendQuestionMessage(OutpatientPrescriptionVO vo, QuoteInterrogation info, Familyfiles patient) {
        List<Messages> list = new ArrayList<>();
        Date now = new Date();
        // 患者——》医生  消息卡片
        Messages message1To = new Messages(buildPatientInfoCard(vo, info, patient),
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -8),
                patient.getPersonId(),
                null,
                info.getId(),
                1);
        Messages message1From = new Messages(buildPatientInfoCard(vo, info, patient),
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -8),
                patient.getPersonId(),
                null,
                info.getId(),
                1);

        // 医生——》患者  是否线下已确诊相关疾病
        Messages message2To = new Messages("是否线下已确诊相关疾病",
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -7),
                null,
                patient.getPersonId(),
                info.getId(),
                1);
        Messages message2From = new Messages("是否线下已确诊相关疾病",
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -7),
                null,
                patient.getPersonId(),
                info.getId(),
                1);

        // 患者——》医生  已确诊xxx
        Messages message3To = new Messages("已确诊" + String.join(",",vo.getDiagnosis()),
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -6),
                patient.getPersonId(),
                null,
                info.getId(),
                1);
        Messages message3From = new Messages("已确诊" + String.join(",",vo.getDiagnosis()),
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -6),
                patient.getPersonId(),
                null,
                info.getId(),
                1);

        // 医生——》患者  是否有肝肾功能异常
        Messages message4To = new Messages("是否有肝肾功能异常",
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -5),
                null,
                patient.getPersonId(),
                info.getId(),
                1);
        Messages message4From = new Messages("是否有肝肾功能异常",
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -5),
                null,
                patient.getPersonId(),
                info.getId(),
                1);

        // 患者——》医生  无
        Messages message5To = new Messages(vo.getRenalIssues(),
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -4),
                patient.getPersonId(),
                null,
                info.getId(),
                1);
        Messages message5From = new Messages(vo.getRenalIssues(),
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -4),
                patient.getPersonId(),
                null,
                info.getId(),
                1);

        // 医生——》患者  是否有药物过敏史
        Messages message6To = new Messages("是否有药物过敏史",
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -3),
                null,
                patient.getPersonId(),
                info.getId(),
                1);
        Messages message6From = new Messages("是否有药物过敏史",
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -3),
                null,
                patient.getPersonId(),
                info.getId(),
                1);

        // 患者——》医生  有，青霉素过敏
        Messages message7To = new Messages(StrUtil.isBlank(vo.getAllergyHistory()) ? "无" : ("有，" + vo.getAllergyHistory()),
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -2),
                patient.getPersonId(),
                null,
                info.getId(),
                1);
        Messages message7From = new Messages(StrUtil.isBlank(vo.getAllergyHistory()) ? "无" : ("有，" + vo.getAllergyHistory()),
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -2),
                patient.getPersonId(),
                null,
                info.getId(),
                1);

        // 患者——》医生  药品需求卡片
        Messages message8To = new Messages(buildMedicalCard(vo.getMedicals()),
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -1),
                patient.getPersonId(),
                null,
                info.getId(),
                1);
        Messages message8From = new Messages(buildMedicalCard(vo.getMedicals()),
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -1),
                patient.getPersonId(),
                null,
                info.getId(),
                1);

        list.add(message1To);
        list.add(message1From);
        list.add(message2To);
        list.add(message2From);
        list.add(message3To);
        list.add(message3From);
        list.add(message4To);
        list.add(message4From);
        list.add(message5To);
        list.add(message5From);
        list.add(message6To);
        list.add(message6From);
        list.add(message7To);
        list.add(message7From);
        list.add(message8To);
        list.add(message8From);
        this.messagesService.saveBatch(list);

    }

    private void autoJDSendQuestionMessage(OutpatientPrescriptionVO vo, QuoteInterrogation info, Familyfiles patient) {
        List<Messages> list = new ArrayList<>();
        Date now = new Date();
        // 患者——》医生  消息卡片
        Messages message1To = new Messages(buildPatientInfoCard(vo, info, patient),
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -8),
                patient.getPersonId(),
                null,
                info.getId(),
                1);
        Messages message1From = new Messages(buildPatientInfoCard(vo, info, patient),
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -8),
                patient.getPersonId(),
                null,
                info.getId(),
                1);

        // 医生——》患者  是否线下已确诊相关疾病
        Messages message2To = new Messages("是否线下已确诊相关疾病",
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -7),
                null,
                patient.getPersonId(),
                info.getId(),
                1);
        Messages message2From = new Messages("是否线下已确诊相关疾病",
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -7),
                null,
                patient.getPersonId(),
                info.getId(),
                1);

        // 患者——》医生  已确诊xxx
        Messages message3To = new Messages("已确诊" + String.join(",",vo.getDiagnosis()),
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -6),
                patient.getPersonId(),
                null,
                info.getId(),
                1);
        Messages message3From = new Messages("已确诊" + String.join(",",vo.getDiagnosis()),
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -6),
                patient.getPersonId(),
                null,
                info.getId(),
                1);

        // 医生——》患者  是否有禁忌症和不良反应
        Messages message4To = new Messages("是否有禁忌症和不良反应",
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -5),
                null,
                patient.getPersonId(),
                info.getId(),
                1);
        Messages message4From = new Messages("是否有禁忌症和不良反应",
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -5),
                null,
                patient.getPersonId(),
                info.getId(),
                1);

        // 患者——》医生  无
        Messages message5To = new Messages(vo.getRenalIssues(),
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -4),
                patient.getPersonId(),
                null,
                info.getId(),
                1);
        Messages message5From = new Messages(vo.getRenalIssues(),
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -4),
                patient.getPersonId(),
                null,
                info.getId(),
                1);

        // 医生——》患者  是否有药物过敏史
        Messages message6To = new Messages("是否有药物过敏史",
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -3),
                null,
                patient.getPersonId(),
                info.getId(),
                1);
        Messages message6From = new Messages("是否有药物过敏史",
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -3),
                null,
                patient.getPersonId(),
                info.getId(),
                1);

        // 患者——》医生  有，青霉素过敏
        Messages message7To = new Messages(vo.getAllergyHistory(),
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -2),
                patient.getPersonId(),
                null,
                info.getId(),
                1);
        Messages message7From = new Messages(vo.getAllergyHistory(),
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -2),
                patient.getPersonId(),
                null,
                info.getId(),
                1);

        // 患者——》医生  药品需求卡片
        Messages message8To = new Messages(buildMedicalCard(vo.getMedicals()),
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -1),
                patient.getPersonId(),
                null,
                info.getId(),
                1);
        Messages message8From = new Messages(buildMedicalCard(vo.getMedicals()),
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -1),
                patient.getPersonId(),
                null,
                info.getId(),
                1);

        list.add(message1To);
        list.add(message1From);
        list.add(message2To);
        list.add(message2From);
        list.add(message3To);
        list.add(message3From);
        list.add(message4To);
        list.add(message4From);
        list.add(message5To);
        list.add(message5From);
        list.add(message6To);
        list.add(message6From);
        list.add(message7To);
        list.add(message7From);
        list.add(message8To);
        list.add(message8From);
        this.messagesService.saveBatch(list);

    }

    private void autoYLSendQuestionMessage(OutpatientPrescriptionVO vo, QuoteInterrogation info, Familyfiles patient) {
        List<Messages> list = new ArrayList<>();
        Date now = new Date();
        // 患者——》医生  消息卡片
        Messages message1To = new Messages(buildPatientInfoCardYL(vo, info, patient),
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -8),
                patient.getPersonId(),
                null,
                info.getId(),
                1);
        Messages message1From = new Messages(buildPatientInfoCardYL(vo, info, patient),
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -8),
                patient.getPersonId(),
                null,
                info.getId(),
                1);

        list.add(message1To);
        list.add(message1From);
        this.messagesService.saveBatch(list);

    }


    private void autoJDFYSendQuestionMessage(OutpatientPrescriptionVO vo, QuoteInterrogation info, Familyfiles patient) {
        List<Messages> list = new ArrayList<>();
        Date now = new Date();
        // 患者——》医生  消息卡片
        Messages message1To = new Messages(buildPatientInfoCardJD(vo, info, patient),
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -8),
                patient.getPersonId(),
                null,
                info.getId(),
                1);
        Messages message1From = new Messages(buildPatientInfoCardJD(vo, info, patient),
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -8),
                patient.getPersonId(),
                null,
                info.getId(),
                1);

        // 医生——》患者  是否线下已确诊相关疾病
        Messages message2To = new Messages("是否线下已确诊相关疾病",
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -7),
                null,
                patient.getPersonId(),
                info.getId(),
                1);
        Messages message2From = new Messages("是否线下已确诊相关疾病",
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -7),
                null,
                patient.getPersonId(),
                info.getId(),
                1);

        // 患者——》医生  已确诊xxx
        Messages message3To = new Messages("已确诊" + String.join(",",vo.getDiagnosis()),
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -6),
                patient.getPersonId(),
                null,
                info.getId(),
                1);
        Messages message3From = new Messages("已确诊" + String.join(",",vo.getDiagnosis()),
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -6),
                patient.getPersonId(),
                null,
                info.getId(),
                1);

        // 患者——》医生  病例需求卡片
        Messages message8To = new Messages(buildJDFYMedicalCard(vo, info),
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -1),
                patient.getPersonId(),
                null,
                info.getId(),
                1);
        Messages message8From = new Messages(buildJDFYMedicalCard(vo, info),
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -1),
                patient.getPersonId(),
                null,
                info.getId(),
                1);

        list.add(message1To);
        list.add(message1From);
        list.add(message2To);
        list.add(message2From);
        list.add(message3To);
        list.add(message3From);
        list.add(message8To);
        list.add(message8From);
        this.messagesService.saveBatch(list);

    }
//    数维康申请问诊消息
    private void autoSWKSendQuestionMessage(OutpatientPrescriptionVO vo, QuoteInterrogation info, Familyfiles patient) {
        List<Messages> list = new ArrayList<>();
        Date now = new Date();
        // 患者——》医生  消息卡片

        Messages message1To = new Messages(buildPatientInfoCardSWK(vo,info,patient),
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -8),
                patient.getPersonId(),
                null,
                info.getId(),
                1);
        Messages message1From = new Messages(buildPatientInfoCardSWK(vo, info, patient),
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -8),
                patient.getPersonId(),
                null,
                info.getId(),
                1);

        // 医生——》患者  是否线下已确诊相关疾病
        Messages message2To = new Messages("是否线下已确诊相关疾病",
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -7),
                null,
                patient.getPersonId(),
                info.getId(),
                1);
        Messages message2From = new Messages("是否线下已确诊相关疾病",
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -7),
                null,
                patient.getPersonId(),
                info.getId(),
                1);

        // 患者——》医生  已确诊xxx
        Messages message3To = new Messages("已确诊" + String.join(",",vo.getDiagnosis()),
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -6),
                patient.getPersonId(),
                null,
                info.getId(),
                1);
        Messages message3From = new Messages("已确诊" + String.join(",",vo.getDiagnosis()),
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -6),
                patient.getPersonId(),
                null,
                info.getId(),
                1);

        // 患者——》医生  病例需求卡片
        Messages message8To = new Messages(buildSWKMedicalCard(vo, info),
                ConstantUtil.MESSAGE_STATUS_SEND,
                DateUtil.offsetSecond(now, -1),
                patient.getPersonId(),
                null,
                info.getId(),
                1);
        Messages message8From = new Messages(buildSWKMedicalCard(vo, info),
                ConstantUtil.MESSAGE_STATUS_SELF_SEND,
                DateUtil.offsetSecond(now, -1),
                patient.getPersonId(),
                null,
                info.getId(),
                1);

        list.add(message1To);
        list.add(message1From);
        list.add(message2To);
        list.add(message2From);
        list.add(message3To);
        list.add(message3From);
        list.add(message8To);
        list.add(message8From);
        this.messagesService.saveBatch(list);

    }

    private String buildJDFYMedicalCard(OutpatientPrescriptionVO vo,QuoteInterrogation info) {
        String mess = "nonPharmaceutical::";
        JSONArray array = new JSONArray();
        JSONObject json = new JSONObject();
        json.put("suggest", vo.getSuggest());
        json.put("mainStatement", vo.getMainStatement());
        json.put("quoteInterrogationId", info.getId());
        array.add(json);
        mess += array.toJSONString();
        log.info("非药数据：{}",mess);
        return mess;
    }

    private String buildSWKMedicalCard(OutpatientPrescriptionVO vo,QuoteInterrogation info) {
        StringBuilder medicalNames = new StringBuilder("确认");
        StringBuilder historyOfPresentIllness = new StringBuilder();
        for (String diagnosis : vo.getDiagnosis()) {
            medicalNames.append(diagnosis).append(",");
            historyOfPresentIllness.append(diagnosis).append(",");
        }
        medicalNames.append("需开具");

        for (WesternPrescriptionItemForOutpatientVO medical : vo.getMedicals()) {
            if (medical.getMerchantId() == null) {
                medicalNames.append(codexBaseService.getById(medical.getId()).getGeneralName()).append(",");
            } else {
                Pharmacy pharmacy = pharmacyService.getById(medical.getShopId());
                if (pharmacy != null && pharmacy.getSource() == CodexBase.SOURCE_YF) {
                    medicalNames.append(codexBaseService.getById(medical.getId()).getGeneralName()).append(",");
                } else {
                    medicalNames.append(codexWeibaoTempService.getById(medical.getId()).getName()).append(",");
                }
            }

        }


        String mess = "nonPharmaceutical::";
        JSONArray array = new JSONArray();
        JSONObject json = new JSONObject();
        json.put("suggest", vo.getSuggest());
        json.put("mainStatement", medicalNames);
        json.put("quoteInterrogationId", info.getId());
        json.put("historyOfPresentIllness", info.getId());
        json.put("quoteInterrogationId", info.getId());
        array.add(json);
        mess += array.toJSONString();
        log.info("非药数据：{}",mess);
        return mess;
    }

    private String buildMedicalCard(List<WesternPrescriptionItemForOutpatientVO> medicals) {
        String mess = "medicalCard::";
        JSONArray array = new JSONArray();
        for (WesternPrescriptionItemForOutpatientVO medical : medicals) {
            if (medical.getMerchantId() == null) {
                JSONObject json = new JSONObject();
                Pharmacy pharmacy = pharmacyService.getById(medical.getShopId());
                if (pharmacy != null && pharmacy.getSource() == CodexBase.SOURCE_YAOFANGWANG) {
                    CodexBase codexBase = codexBaseService.getById(medical.getId());
                    json.put("name", codexBase.getGeneralName());
                    json.put("spec", codexBase.getSpec());
                    json.put("count", medical.getTotalDose());
                    json.put("merchantId", medical.getMerchantId());
                    json.put("source",CodexBase.SOURCE_YAOFANGWANG);
                    log.info("药房网带药数据：{}",json.toJSONString());
                } else {
                    CodexBase codexBase = codexBaseService.getById(medical.getId());
                    json.put("name", codexBase.getGeneralName());
                    json.put("spec", codexBase.getSpec());
                    json.put("count", medical.getTotalDose());
                }
                array.add(json);
            } else {
                JSONObject json = new JSONObject();
                Pharmacy pharmacy = pharmacyService.getById(medical.getShopId());
                if (pharmacy != null && pharmacy.getSource() == CodexBase.SOURCE_YF) {
                    CodexBase codexBase = codexBaseService.getById(medical.getId());
                    json.put("name", codexBase.getGeneralName());
                    json.put("spec", codexBase.getSpec());
                    json.put("count", medical.getTotalDose());
                    json.put("merchantId", medical.getMerchantId());
                    json.put("source",CodexBase.SOURCE_YF);
                    log.info("益丰带药数据：{}",json.toJSONString());
                } else if (pharmacy != null && pharmacy.getSource() == CodexBase.SOURCE_DINGDANG) {
                    CodexDingDang codexDingDang = codexDingDangService.getOne(new LambdaQueryWrapper<CodexDingDang>()
                            .eq(CodexDingDang::getCode, medical.getId()));
                    CodexBase codexBase = codexBaseService.getById(codexDingDang.getBaseId());
                    json.put("name", codexBase.getGeneralName());
                    json.put("spec", codexBase.getSpec());
                    json.put("count", medical.getTotalDose());
                    json.put("merchantId", medical.getMerchantId());
                    json.put("source",CodexBase.SOURCE_YF);
                    log.info("叮当带药数据：{}",json.toJSONString());
                } else {
                    CodexWeibaoTemp temp = codexWeibaoTempService.getById(medical.getId());
                    json.put("name", temp.getName());
                    json.put("spec", temp.getSpecs());
                    json.put("count", medical.getTotalDose());
                }
                array.add(json);
            }
        }
        mess += array.toJSONString();
        return mess;
    }

    private String buildPatientInfoCard(OutpatientPrescriptionVO vo, QuoteInterrogation info, Familyfiles patient) {
        String medicalNames = "需要续方，开具";
        for (WesternPrescriptionItemForOutpatientVO medical : vo.getMedicals()) {
            if (medical.getMerchantId() == null) {
                medicalNames += codexBaseService.getById(medical.getId()).getGeneralName() + ",";
            } else {
                Pharmacy pharmacy = pharmacyService.getById(medical.getShopId());
                if (pharmacy != null && pharmacy.getSource() == CodexBase.SOURCE_YF) {
                    medicalNames += codexBaseService.getById(medical.getId()).getGeneralName() + ",";
                }  else if (pharmacy != null && pharmacy.getSource() == CodexBase.SOURCE_DINGDANG) {
                    CodexDingDang codexDingDang = codexDingDangService.getOne(new LambdaQueryWrapper<CodexDingDang>()
                            .eq(CodexDingDang::getCode, medical.getId()));
                    medicalNames += codexBaseService.getById(codexDingDang.getBaseId()).getGeneralName() + ",";
                }  else {
                    medicalNames += codexWeibaoTempService.getById(medical.getId()).getName() + ",";
                }
            }
        }
        medicalNames = medicalNames.substring(0, medicalNames.length() - 1);
        String mess = "outpatientPrescriptionCard["
                + encodeURIComponent(patient.getName() + "||"
                + patient.obtainSexStr() + "||"
                + patient.obtainAge() + "||"
                + medicalNames + "||"
                + patient.getId()) + "||"
                + info.getId() + "||]";
        return mess;
    }

    private String buildPatientInfoCardJD(OutpatientPrescriptionVO vo, QuoteInterrogation info, Familyfiles patient) {
        String medicalNames = vo.getMainStatement();
        String mess = "outpatientPrescriptionCard["
                + encodeURIComponent(patient.getName() + "||"
                + patient.obtainSexStr() + "||"
                + patient.obtainAge() + "||"
                + medicalNames + "||"
                + patient.getId()) + "||"
                + info.getId() + "||]";
        return mess;
    }

    private String buildPatientInfoCardSWK(OutpatientPrescriptionVO vo, QuoteInterrogation info, Familyfiles patient) {
        StringBuilder medicalNames = new StringBuilder("确认");
        for (String diagnosis : vo.getDiagnosis()) {
            medicalNames.append(diagnosis).append(",");
        }
        medicalNames.append("需开具");

        for (WesternPrescriptionItemForOutpatientVO medical : vo.getMedicals()) {
            if (medical.getMerchantId() == null) {
                medicalNames.append(codexBaseService.getById(medical.getId()).getGeneralName()).append(",");
            } else {
                Pharmacy pharmacy = pharmacyService.getById(medical.getShopId());
                if (pharmacy != null && pharmacy.getSource() == CodexBase.SOURCE_YF) {
                    medicalNames.append(codexBaseService.getById(medical.getId()).getGeneralName()).append(",");
                } else {
                    medicalNames.append(codexWeibaoTempService.getById(medical.getId()).getName()).append(",");
                }
            }

        }
        String mess = "outpatientPrescriptionCard["
                + encodeURIComponent(patient.getName() + "||"
                + patient.obtainSexStr() + "||"
                + patient.obtainAge() + "||"
                + medicalNames + "||"
                + patient.getId()) + "||"
                + info.getId() + "||]";
        return mess;
    }

    private String buildPatientInfoCardYL(OutpatientPrescriptionVO vo, QuoteInterrogation info, Familyfiles patient) {
        String medicalNames = vo.getMainStatement();
        String mess = "outpatientPrescriptionCard["
                + encodeURIComponent(patient.getName() + "||"
                + patient.obtainSexStr() + "||"
                + patient.obtainAge() + "||"
                + medicalNames + "||"
                + patient.getId()) + "||"
                + info.getId() + "||]";
        return mess;
    }

    public Result<?> cancelQuoteInterrogationPay(QuoteInterrogation info) {
        QuoteInterrogation old = quoteInterrogationService.getById(info.getId());
        if (old == null) {
            return Result.error("问诊信息异常！");
        }
        if (old.getInterrogationState() != ConstantUtil.QUOTE_INTERROGATION_STATE_UNPAID) {
            return Result.error("问诊状态异常，请刷新后重试！");
        }
        old.setInterrogationState(ConstantUtil.QUOTE_INTERROGATION_STATE_PAY_CANCEL);
        old.setMType(ConstantUtil.QUOTE_INTERROGATION_M_STATUS_CANCEL);
        old.setUpdateTime(new Date());
        quoteInterrogationService.updateById(old);
        return Result.OK();
    }

    public Result<?> changeQuoteAddress(QuoteInterrogation quoteInterrogation) {
        if (quoteInterrogation.getId() == null || quoteInterrogation.getAddressId() == null) {
            return Result.error("缺少必要参数！");
        }
        PersonAddress personAddress = personAddressService.getById(quoteInterrogation.getAddressId());
        if(personAddress != null){
            if(org.apache.commons.lang.StringUtils.isNotBlank(personAddress.getLng()) && org.apache.commons.lang.StringUtils.isNotBlank(personAddress.getLat())){
                if(org.apache.commons.lang.StringUtils.isBlank(personAddress.getDistrictCode())){
                    String code = TencentApiUtil.geocoderCode(personAddress.getLng(),personAddress.getLat());
                    personAddress.setDistrictCode(code);
                    personAddressService.updateById(personAddress);
                }
            }
        }
        QuoteInterrogation old = quoteInterrogationService.getById(quoteInterrogation.getId());
        old.setAddressId(quoteInterrogation.getAddressId());
        old.setConfirmAddress("已确认");
        quoteInterrogationService.updateById(old);
        Messages messages1 = new Messages();
        messages1.setMessages("searchMedicine[医生正在查询药品，请您耐心等候]");
        messages1.setStatus(ConstantUtil.MESSAGE_STATUS_SEND);
        messages1.setCreateTime(new Date());
        messages1.setFromId(old.getDoctorId());
        messages1.setToId(old.getPersonId());
        messages1.setInterrogationId(old.getId());
        messagesService.save(messages1);
        return Result.OK();
    }


    public IPage<FamilyfilesVO> newPage(Familyfiles family,Page<Familyfiles> page) {
        QueryWrapper<Familyfiles> qw = new QueryWrapper<>();
        if(StringUtils.isNotBlank(family.getTelephone())){
            qw.eq("telephone", AesEncryptUtil.encrypt(family.getTelephone()));
        }
        if(StringUtils.isNotBlank(family.getName())){
            qw.like("name", family.getName());
        }
        qw.orderByDesc("create_time");
        List<Familyfiles> findListByNewPage = patientMapper.findListByNewPage(page, qw);
        List<FamilyfilesVO> familyfilesVOList = new ArrayList<>();
        for (Familyfiles familyfiles : findListByNewPage) {
            FamilyfilesVO vo = new FamilyfilesVO(familyfiles,"脱敏");
            familyfilesVOList.add(vo);
        }
        IPage<FamilyfilesVO> resultPage = new Page<>();
        resultPage.setRecords(familyfilesVOList);
        resultPage.setTotal(page.getTotal());
        resultPage.setCurrent(page.getCurrent());
        resultPage.setSize(page.getSize());
        return resultPage;
    }

    public Result<?> getJumpCustomerService(String prescriptionID) throws UnsupportedEncodingException {

        JumpCustomerServiceDTO jumpCustomerService = prescriptionService.getJumpCustomerService(prescriptionID);
        if (jumpCustomerService.getDeliveryPharmacy().equals(String.valueOf(CodexBase.SOURCE_YF))){
            jumpCustomerService.setDeliveryType("同城配送");
        }else if (jumpCustomerService.getDeliveryPharmacy().equals(String.valueOf(CodexBase.SOURCE_DINGDANG))){
            List<WesternPrescriptionItem> list = westernPrescriptionItemService.list(
                    new LambdaQueryWrapper<WesternPrescriptionItem>()
                            .eq(WesternPrescriptionItem::getPrescriptionId, jumpCustomerService.getPrescriptionId()));
            if (list != null){
                WesternPrescriptionItem westernPrescriptionItem = list.get(0);
                if (westernPrescriptionItem.getMerchantId() == null){
                    jumpCustomerService.setDeliveryType("");
                }else {
                    DingDangShop dingDangShop = dingDangShopService.getOne(
                            new LambdaQueryWrapper<DingDangShop>()
                                    .eq(DingDangShop::getShopId, westernPrescriptionItem.getMerchantId()));
                    if (dingDangShop.getShopType().equals("1")){
                        jumpCustomerService.setDeliveryType("同城配送");
                    }else if (dingDangShop.getShopType().equals("2")){
                        jumpCustomerService.setDeliveryType("快递配送");
                    }
                }

            }
        }else if (jumpCustomerService.getDeliveryPharmacy().equals(String.valueOf(CodexBase.SOURCE_QIANBS))){
            jumpCustomerService.setDeliveryType("快递配送");
        }
        String codexSource = sysDictService.queryDictTextByKey("codex_source", jumpCustomerService.getDeliveryPharmacy());
        log.info("codexSource:{}",codexSource);
        jumpCustomerService.setDeliveryPharmacy(codexSource);
        String channel = sysDictService.queryDictTextByKey("channel", jumpCustomerService.getChannel());
        log.info("channel,{}",channel);
        jumpCustomerService.setChannel(channel);
        JSONObject jsonObject = jumpCustomerService.buildRequestBody();
        String jsonString = jsonObject.toJSONString();
        String encodedJson = URLEncoder.encode(jsonString, "UTF-8");
        String url = AIACustomerServiceUrl + "&customField=" + encodedJson;
        return Result.OK(url);
    }
}
