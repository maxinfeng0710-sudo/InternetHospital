package com.zeroy.huamei.hospital.codex.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.HashUtil;
import cn.hutool.core.util.IdcardUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.common.HttpUtil;
import com.zeroy.huamei.common.RedisKey;
import com.zeroy.huamei.common.TencentApiUtil;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.dto.*;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.resp.*;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.util.AesUtil;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.util.JdSignUtil;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.util.PrescriptionRecommendationRequest;
import com.zeroy.huamei.hospital.codex.entity.*;
import com.zeroy.huamei.hospital.codex.excel.CodexUpdateExcel;
import com.zeroy.huamei.hospital.codex.mapper.CodexJingDongWzMapper;
import com.zeroy.huamei.hospital.codex.query.CodexQuery;
import com.zeroy.huamei.hospital.codex.service.*;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import com.zeroy.huamei.hospital.familyfiles.service.IFamilyfilesService;
import com.zeroy.huamei.hospital.medicalRecord.entity.MedicalRecord;
import com.zeroy.huamei.hospital.medicalRecord.service.IMedicalRecordService;
import com.zeroy.huamei.hospital.patient.service.PatientService;
import com.zeroy.huamei.hospital.person.entity.Person;
import com.zeroy.huamei.hospital.person.service.IPersonService;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.prescription.entity.WesternPrescriptionItem;
import com.zeroy.huamei.hospital.prescription.service.IPrescriptionService;
import com.zeroy.huamei.hospital.prescription.service.IWesternPrescriptionItemService;
import com.zeroy.huamei.hospital.prescription.vo.WesternPrescriptionItemForOutpatientVO;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
import com.zeroy.huamei.hospital.quoteinterrogation.vo.OutpatientPrescriptionVO;
import com.zeroy.huamei.hospital.quoteinterrogation.vo.QuoteInterrogationIMVO;
import com.zeroy.huamei.hospital.rpc.jiuzt.service.IRequestLogService;
import com.zeroy.huamei.hospital.thirdParty.Channel;
import com.zeroy.huamei.hospital.zeroyOrganization.entity.ZeroyOrganization;
import com.zeroy.huamei.hospital.zeroyOrganization.service.IZeroyOrganizationService;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import com.zeroy.huamei.hospital.zeroyUserinfo.mapper.ZeroyUserinfoMapper;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.constant.CommonConstant;
import org.jeecg.common.system.util.JwtUtil;
import org.jeecg.common.util.RedisUtil;
import org.jeecg.common.util.encryption.AesEncryptUtil;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @Description: 京东药品信息表
 * @Author: lty
 * @Date: 2025-01-09
 */
@Service
@DS("hmService")
@RequiredArgsConstructor
@Slf4j
public class CodexJingDongWzServiceImpl extends ServiceImpl<CodexJingDongWzMapper, CodexJingDongWz> implements ICodexJingDongWzService {

    private final ICodexBaseService codexBaseService;
    private final ICodexBaseFileService codexBaseFileService;
    private final IPersonService personService;
    private final IFamilyfilesService familyfilesService;
    private final PatientService patientService;
    private final RedisUtil redisUtil;
    private final IQuoteInterrogationService quoteinterrogationService;
    private final IZeroyUserinfoService zeroyUserinfoService;
    private final IZeroyOrganizationService organizationService;
    private final IMedicalRecordService iMedicalRecordService;
    private final IPrescriptionService prescriptionService;
    private final IRequestLogService requestLogService;
    private final ZeroyUserinfoMapper userinfoMapper;
    @Autowired
    private ICodexYuanLiService codexYuanLiService;
    private final ICodexQiChengXingService codexQiChengXingService;
    @Autowired
    private ICodexQianbsService codexQianbsService;
    @Autowired
    private ICodexWeibaoService codexWeibaoService;
    @Autowired
    private ICodexYfService codexYfService;
    @Autowired
    private ICodexYaoFangWangService codexYaoFangWangService;

    @Value("${jingdongylj.url}")
    private String yljUrl;

    @Value("${jingdongylj.saltValue}")
    private String SALT_VALUE = "b0a40b24bbf0256b54b1695e8eaf381a";

    @Value("${jingdongylj.key}")
    private String key = "4c3fa70c3c112f92ee7ec4fda38fcabf";

    @Value("${jingdongylj.ivStr}")
    private String ivStr = "179a6527f6311019";

    @Value("${jingdongylj.channelNo}")
    private String channelNo = "15168030830592017";

    @Value("${jingdongylj.menuId}")
    private Integer menuId = 51;

    @Value("${jingdongylj.jdUrl}")
    private String jdUrl = "https://jqk-api-pre.jd.com/open/api/bbc/medical/putDiagDetail";

    @Value("${yf.pdf-url}")
    private String PDF_URL = "https://app.hmhlwyy.com/downPrescription/";

    @Value("${yuan-li.business-system-host}")
    private String businessSystemHost = "https://hmhl.ehealthnowsolutions.com/jeecg-boot/yuanli/getUrl";

    @Value("${qi-cheng-xing.business-system-host}")
    private String qcxBusinessSystemHost = "https://hmhl.ehealthnowsolutions.com/jeecg-boot/qcx/getUrl";

    @Value("${yi-hu-zhi-jia.business-system-host}")
    private String yhzjBusinessSystemHost = "https://hmhl.ehealthnowsolutions.com/jeecg-boot/yhzj/yiHuZhiJiaCallback";

    @Autowired
    private IWesternPrescriptionItemService westernPrescriptionItemService;

    @Value("${suzhouAi.apiKey}")
    private String suzhouApiKey = "71D3E5C723EE22CF807266490FBB60D307E46F98A04D4FAE717F5E673E371B975A76830BC2187ED633CD5208E6CB08AF";

    @Value("${suzhouAi.url}")
    private String suzhouAiUrl = "https://tmedapi.ehealthnow.net/search/zy-replica";

    @Override
    public IPage<CodexJingDongWz> queryPageList(CodexQuery codexQuery) {
        IPage<CodexJingDongWz> page = new Page<>(codexQuery.getPageNo(), codexQuery.getPageSize());
        IPage<CodexJingDongWz> result = this.getBaseMapper().queryPageList(codexQuery, page);
        if (result.getRecords().size() == 0) {
            return result;
        }
        List<CodexBaseFile> files = codexBaseFileService.listByBaseIds(page.getRecords().stream().map(CodexJingDongWz::getBaseId).collect(Collectors.toList()));
        for (CodexJingDongWz record : result.getRecords()) {
            record.setFiles(files.stream().filter(a->a.getBaseId().equals(record.getBaseId())).map(CodexBaseFile::getFilePath).collect(Collectors.toList()));
        }
        return result;
    }


    @Override
    public List<CodexBase> importPharmaceuticals(List<JingDongPharmaceuticalsDTO> jingDongPharmaceuticalsDTOS) {
        List<CodexBase> baseSaveList = new ArrayList<>();;
        List<CodexJingDongWz> jingDongSaveList = new ArrayList<>();;
        List<CodexBase> baseUpdateList = new ArrayList<>();;
        List<CodexJingDongWz> jingDongUpdateList = new ArrayList<>();;
        for (JingDongPharmaceuticalsDTO jingDongPharmaceuticalsDTO : jingDongPharmaceuticalsDTOS) {
            CodexJingDongWz CodexJingDongWz = new CodexJingDongWz(jingDongPharmaceuticalsDTO);
            CodexJingDongWz old = this.getByCodeAndMenuId(CodexJingDongWz.getCode(), menuId);
            if (old == null) {
                CodexBase base = new CodexBase(jingDongPharmaceuticalsDTO);
                base.setMenuId(menuId);
                base.setEachDose(CodexJingDongWz.getEachDose());
                baseSaveList.add(base);
                CodexJingDongWz.setBaseId(base.getId());
                jingDongSaveList.add(CodexJingDongWz);
            } else {
                CodexBase base = new CodexBase(jingDongPharmaceuticalsDTO);
                base.setCreateTime(old.getCreateTime());
                base.setUpdateTime(new Date());
                base.setId(old.getBaseId());
                base.setMenuId(old.getMenuId());
                base.setEachDose(CodexJingDongWz.getEachDose());
                baseUpdateList.add(base);
                CodexJingDongWz.setBaseId(base.getId());
                CodexJingDongWz.setId(old.getId());
                jingDongUpdateList.add(CodexJingDongWz);
            }
        }
        if (baseSaveList.size() > 0) {
            this.codexBaseService.saveBatch(baseSaveList);
            this.getBaseMapper().saveJingDongList(jingDongSaveList);
            return baseSaveList;
        }
        if (baseUpdateList.size() > 0) {
            this.codexBaseService.updateBatchById(baseUpdateList);
            this.updateBatchById(jingDongUpdateList);
            return baseUpdateList;
        }
        return null;
    }

    private CodexJingDongWz getByCodeAndMenuId(String code, Integer menuId) {
        return this.getBaseMapper().getByCodeAndMenuId(code, menuId);
    }

    @Override
    public List<CodexJingDongWz> getAllInfoUnUpload() {
        return this.getBaseMapper().getAllInfoUnUpload();
    }

    @Override
    public CodexJingDongWz getAllInfoById(Long codexId) {
        return this.getBaseMapper().getAllInfoById(codexId);
    }

    @Override
    public CodexJingDongWz getAllInfoById(String codexId) {
        return this.getBaseMapper().getAllInfoById(codexId);
    }

    @Override
    public Result<?> updateExcel(MultipartFile file, Integer menuId) {
        if (file.isEmpty()) {
            return Result.error("文件为空，请重新上传！");
        }
        if (menuId == null) {
            return Result.error("目录标识不能为空！");
        }
        InputStream inputstream;
        List<CodexBase> baseUpdateList = new ArrayList<>();;
        try {
            inputstream = file.getInputStream();
            List<CodexUpdateExcel> excelList = ExcelImportUtil.importExcel(inputstream, CodexUpdateExcel.class, new ImportParams());
            for (CodexUpdateExcel updateExcel : excelList) {
                if (!updateExcel.existAllInfo()) {
                    continue;
                }
                List<CodexJingDongWz> list = this.list(new LambdaQueryWrapper<CodexJingDongWz>().eq(CodexJingDongWz::getCode, updateExcel.getCode()));
                if(list.size() == 0 ){
                    continue;
                }
                List<CodexBase> codexBases = codexBaseService.list(new LambdaQueryWrapper<CodexBase>().eq(CodexBase::getMenuId, menuId).in(CodexBase::getId, list.stream().map(CodexJingDongWz::getBaseId).collect(Collectors.toList())));
                if(codexBases.size() == 0 ){
                    continue;
                }
                CodexBase codexBase = codexBases.get(0);
                codexBase.setStock(updateExcel.getStock());
                codexBase.setUpdateTime(new Date());
                baseUpdateList.add(codexBase);
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return Result.error("文件导入失败:" + e.getMessage());
        } finally {
            try {
                file.getInputStream().close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        if (baseUpdateList.size() > 0) {
            this.codexBaseService.updateBatchById(baseUpdateList);
        }
        return Result.ok("文件导入成功！数据行数：" + (baseUpdateList.size()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApiJDResult interviewData(String data, int ongoingCountUtmost) {
        try {
            Boolean flag = JdSignUtil.checkSign( JSON.parseObject(data), SALT_VALUE);
            if(!flag){
                return ApiJDResult.fail( ApiJDResult.CodeEnum.YANQIAN_ERROR);
            }
            log.info("验签成功：{}", data);
            /**就诊人登录**/
            SplJdReqDTO splJdDataDTO = JSONObject.parseObject(data, SplJdReqDTO.class);
            InterviewDataDTO dto =new InterviewDataDTO(splJdDataDTO.getData(),key,ivStr);
            int age;
            if (dto.getIdCardType() == Familyfiles.ID_CARD_TYPE_ID) {
                LambdaQueryWrapper<Familyfiles> wrapper = new LambdaQueryWrapper<Familyfiles>()
                        .eq(Familyfiles::getIdCard, AesEncryptUtil.encrypt(dto.getIdCard()))
                        .eq(Familyfiles::getName,dto.getName());
                List<Familyfiles> list = familyfilesService.list(wrapper);
                if(list.size() == 0) {
                    String back = TencentApiUtil.checkUserIdCard(dto.getName(), dto.getIdCard());
                    if (!"ok".equals(back)) {
                        return ApiJDResult.fail(ApiJDResult.CodeEnum.SHIMING_ERROR);
                    }
                }
                age = IdcardUtil.getAgeByIdCard(dto.getIdCard());
            } else {
                age = DateUtil.ageOfNow(dto.getBirthday());
            }
            if(age < 6 && (StrUtil.isBlank(dto.getSupervisionIdCard()) || StrUtil.isBlank(dto.getSupervisionName()))){
                return ApiJDResult.fail( ApiJDResult.CodeEnum.FAMILYFILES_ERROR);
            }
            List<Person> persons = personService.getByOpenIdList(AesEncryptUtil.encrypt("JDWZ" + dto.getTelephone()));
            Person person = null;
            if (persons.size() == 0) {
                try {
                    person = new Person(dto);
                    personService.save(person);
                } catch (DuplicateKeyException e) {
                    return ApiJDResult.fail(ApiJDResult.CodeEnum.CAOZUOPINFAN_ERROR);
                }
            } else {
                person = persons.get(0);
            }
            log.info("用户登录通过------：{}",dto.getTelephone());
            LambdaQueryWrapper<Familyfiles> wrapper = new LambdaQueryWrapper<Familyfiles>()
                    .eq(Familyfiles::getPersonId, person.getId()).eq(Familyfiles::getIdCard, AesEncryptUtil.encrypt(dto.getIdCard()));
            List<Familyfiles> list = familyfilesService.list(wrapper);
            Familyfiles familyfiles = null;
            if(list.size() > 0 ){
                familyfiles = list.get(0);
            } else {
                familyfiles = familyfilesService.addJDFamily(dto);
            }
            log.info("用户就诊人添加------：{}",dto.getTelephone());
            String token = JwtUtil.sign(person.getWechatId(), person.getPassword());
            // 设置token缓存有效时间
            redisUtil.set(CommonConstant.PREFIX_USER_TOKEN + token, token, JwtUtil.EXPIRE_TIME / 1000);
            redisUtil.set("jdtoken:" + token, "pending", JwtUtil.EXPIRE_TIME / 1000);
            /**药品数据添加**/
            List<CodexBase> codexBases = this.importPharmaceuticals(dto.getPharmaceuticals());
            codexBases = this.importPharmaceuticals(dto.getPharmaceuticals());
            List<WesternPrescriptionItemForOutpatientVO> wes = new ArrayList<>();
            if(codexBases != null) {
                for (CodexBase codexBase : codexBases) {
                    WesternPrescriptionItemForOutpatientVO westernPrescriptionItemForOutpatientVO = new WesternPrescriptionItemForOutpatientVO();
                    westernPrescriptionItemForOutpatientVO.setId(codexBase.getId());
                    westernPrescriptionItemForOutpatientVO.setTotalDose(new BigDecimal(codexBase.getEachDose()));
                    if(splJdDataDTO.getData().getPatientInfo().getIdCardType() == Familyfiles.ID_CARD_TYPE_ID) {
                        CalcuOrderDaysResponse.Drug drug = this.zyDrugDataAcquisition(splJdDataDTO.getData(), dto.getDiagnosis(), codexBase);
                        if (drug != null) {
                            //用药天数
                            westernPrescriptionItemForOutpatientVO.setDays(drug.getOrderDays());
                            //药物使用频次
                            westernPrescriptionItemForOutpatientVO.setUseFrequency(drug.getFrequency());
                            //药物使用剂量单位
                            westernPrescriptionItemForOutpatientVO.setDoseUnit(drug.getSingleUnit());
                            //用药途径
                            westernPrescriptionItemForOutpatientVO.setWayTo(drug.getDelivery());
                            //药物使用次剂量
                            westernPrescriptionItemForOutpatientVO.setSecondaryDose(new BigDecimal( StringUtils.isBlank(drug.getSingleDose()) ? "0" : drug.getSingleDose()));
                        }
                    }
                    wes.add(westernPrescriptionItemForOutpatientVO);
                }
            }
            OutpatientPrescriptionVO outpatientPrescriptionVO = new OutpatientPrescriptionVO();
            outpatientPrescriptionVO.setAddressTmpId(2);
            outpatientPrescriptionVO.setDiagnosis(dto.getDiagnosis());
            outpatientPrescriptionVO.setDiagnosisCode(dto.getDiagnosisCode());
            outpatientPrescriptionVO.setFamilyfilesId(familyfiles.getId());
            outpatientPrescriptionVO.setMedicals(wes);
            outpatientPrescriptionVO.setRenalIssues(dto.getRenalIssues());
            outpatientPrescriptionVO.setAllergyHistory(dto.getAllergyHistory());
            outpatientPrescriptionVO.setSource(Channel.JING_DONG_WZ.getCode());
            outpatientPrescriptionVO.setSuggest(dto.getSuggest());
            outpatientPrescriptionVO.setMainStatement(dto.getMainStatement());
            outpatientPrescriptionVO.setHistoryOfPresentIllness(dto.getHistoryOfPresentIllness());
            outpatientPrescriptionVO.setBuyUrl(dto.getBuyUrl());
            //发起问诊
            QuoteInterrogation quoteInterrogation = patientService.outpatientJDPrescription(outpatientPrescriptionVO);
            log.info("发起问诊:{}", JSON.toJSONString(quoteInterrogation));
            //获取就诊类型
            QuoteInterrogationIMVO quoteInterrogationIMVO = patientService.getTypeByJDInterrogationId(quoteInterrogation.getId());
            log.info("获取就诊类型:{}", JSON.toJSONString(quoteInterrogationIMVO));
            //获取房间信息
            this.patientAlive(quoteInterrogation.getId());
            //患者ID
            Long mine = quoteInterrogation.getPersonId();
            //问诊ID
            Long channel = quoteInterrogation.getId();
            //问诊ID
            Long wzid = quoteInterrogation.getId();
            //ishidden
            Integer ishidden = quoteInterrogation.getInterrogationState();
            //token
            String tokenNew = token;
/*            if(quoteInterrogation.getDoctorId() != null){
                return ApiJDResult.fail( ApiJDResult.CodeEnum.WZ_ERROR);
            }*/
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
                        int ongoingCount = quoteinterrogationService.count(
                                new LambdaQueryWrapper<QuoteInterrogation>()
                                        .eq(QuoteInterrogation::getDoctorId, zeroyUserinfo.getDoctorId())
                                        .eq(QuoteInterrogation::getInterrogationState, ConstantUtil.QUOTE_INTERROGATION_STATE_ONGOING)
                        );
                        if (ongoingCount >= ongoingCountUtmost) {
                            log.info("已大于三单：{}",zeroyUserinfo.getDoctorId());
                            continue;
                        }
                        // 计数器+1
                        Long count = redisUtil.increment(counterKey);
                        if (count != null && count <= ongoingCountUtmost) {
                            log.info("医生[{}]当前并发接单数为：{}，准备接单", doctorId, count);
                            // 接单逻辑
                            quoteinterrogationService.accept(quoteInterrogation.getId(), zeroyUserinfo.getTelephone());
                            this.synchronousConsultation(
                                    String.valueOf(quoteInterrogation.getId()),
                                    SynchronousConsultationResult.RESULT_STATUE_1
                            );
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
            QuoteInterrogation quoteInterrogationNew  = quoteinterrogationService.getById(wzid);
            String friend = quoteInterrogationNew.getDoctorId() != null ? String.valueOf(quoteInterrogationNew.getDoctorId()) : "";
            String url = yljUrl +
                    "&mine=" + mine +
                    "&friend="+ friend +
                    "&type=1" +
                    "&channel="+channel +
                    "&tel=" +
                    "&usertype=1" +
                    "&illness=" +
                    "&otherinfo=||NaN" +
                    "&wzid=" + wzid +
                    "&ishidden=" + ishidden +
                    "&source=" +
                    "&inquirySource=124" +
                    "&token=" + tokenNew;
            log.info("url:{}",url);
            //未分配医生消息推送
            if(quoteInterrogationNew.getDoctorId() == null){
                outpatientPrescriptionVO.setQuoteInterrogationId(wzid);
                List<ZeroyUserinfo> zeroyUserinfosNo = userinfoMapper.selectByDoctorPaiDanIdNo();
                patientService.notadmitted(outpatientPrescriptionVO,zeroyUserinfosNo);
            } else {
                outpatientPrescriptionVO.setQuoteInterrogationId(wzid);
                outpatientPrescriptionVO.setDoctorId(quoteInterrogationNew.getDoctorId());
                //已分配医生消息推送
                patientService.doctorAssigned(outpatientPrescriptionVO);
            }

            return ApiJDResult.success(url, String.valueOf(wzid));
        } catch (Exception e) {
            log.info("系统异常请联系管理员：{}",e.getMessage());
            return ApiJDResult.fail();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> loginParam(String loginParam) {
        String newLoginParam =AesUtil.decrypt(loginParam,key,ivStr);
        log.info("解密成功：{}", newLoginParam);
        /**就诊人登录**/
        JdLoginParamDTO jdLoginParamDTO = JSONObject.parseObject(newLoginParam, JdLoginParamDTO.class);
        try {
            String timestamp = jdLoginParamDTO.getTimestamp();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date timestampDate = sdf.parse(timestamp);
            Date currentDate = new Date();
            long timeDifference = currentDate.getTime() - timestampDate.getTime();
            if (timeDifference > TimeUnit.MINUTES.toMillis(10)) {
                String userId = jdLoginParamDTO.getUserId(); // 或者其他唯一标识符
                Object token = redisUtil.get("session:" + userId);
                if(token == null){
                    return Result.error("时间戳已过期，请重新登录。");
                } else {
                    log.info("未过期继续登录，{}",jdLoginParamDTO);
                    String tokenOld = "tokenForUser-" + userId; // 示例令牌生成
                    jdLoginParamDTO.setToken(tokenOld);
                    return Result.OK(jdLoginParamDTO);
                }
            }
            // 登录成功，创建一个有效期为 12 小时的会话或令牌
            // 创建一个有效期为 12 小时的会话或 JWT 令牌
            log.info("京东线上问诊第一次登录，{}",jdLoginParamDTO);
            String token = createLoginToken(jdLoginParamDTO);
            jdLoginParamDTO.setToken(token);
            return Result.OK(jdLoginParamDTO);
        } catch (Exception e) {
            log.error("登录过程中出错", e);
            return Result.error("登录失败，发生错误。");
        }
    }

    // 辅助方法用于创建登录令牌（有效期为 12 小时）
    private String createLoginToken(JdLoginParamDTO jdLoginParamDTO) {
        String userId = jdLoginParamDTO.getUserId(); // 或者其他唯一标识符
        String token = "tokenForUser-" + userId; // 示例令牌生成
        Object tokenOld = redisUtil.get("jdtoken:" + token);
        if(tokenOld == null) {
            // 使用 Redis 存储该令牌，并设置过期时间为 12 小时
            redisUtil.setHOURS("session:" + userId, token, 12);
            redisUtil.set("jdtoken:" + token, "pending", JwtUtil.EXPIRE_TIME / 1000);
        }
        return token;
    }

    public CalcuOrderDaysResponse.Drug zyDrugDataAcquisition(SplJdDataDTO splJdDataDTO,List<String> diagnosis,CodexBase codexBase){
        JSONObject requestBody = new JSONObject();
        requestBody.put("app_id", suzhouApiKey);
        requestBody.put("url", suzhouAiUrl);
        requestBody.put("gender", splJdDataDTO.getPatientInfo().getSex() == 1 ? "男" : "女");
        if (splJdDataDTO.getPatientInfo().getIdCardType() == Familyfiles.ID_CARD_TYPE_ID) {
            String idcard = AesUtil.decrypt(splJdDataDTO.getPatientInfo().getIdCardNo(),key,ivStr);
            int age = IdcardUtil.getAgeByIdCard(idcard);
            requestBody.put("age", age + " 岁");
        }
        requestBody.put("diagnosis", diagnosis);
        requestBody.put("pres_num", 2);
        JSONArray drugList = new JSONArray();
        JSONObject drug = new JSONObject();
        drug.put("name", codexBase.getGeneralName());
        drug.put("size", codexBase.getSpec());
        drugList.put(drug);
        requestBody.put("drug_list", drugList);
        CalcuOrderDaysResponse.Drug merged =PrescriptionRecommendationRequest.mergeCalls(requestBody);
        requestLogService.saveZyAiWz(suzhouAiUrl, requestBody.toJSONString(), JSON.toJSONString(merged), true);
        return merged;
    }

    public static void main(String[] args) {
        System.out.printf("" + IdcardUtil.getAgeByIdCard("230123199511180634"));
    }

    @Override
    public ApiJDXiangQingResult consultationDetails(String data)  {
        Boolean flag = JdSignUtil.checkSign(JSON.parseObject(data), SALT_VALUE);
        if(!flag){
            return ApiJDXiangQingResult.fail(ApiJDXiangQingResult.CodeEnum.YANQIAN_ERROR);
        }
        log.info("验签成功：{}", data);
        SplJdReqDTO splJdDataDTO = JSONObject.parseObject(data, SplJdReqDTO.class);
        QuoteInterrogation quoteinterrogation = quoteinterrogationService.getById(splJdDataDTO.getData().getDiagId());
        ConsultationDetailsResult consultationDetailsResult = new ConsultationDetailsResult();
        if (quoteinterrogation.getInterrogationState() == ConstantUtil.QUOTE_INTERROGATION_STATE_WAITING) {
            //待接诊
            consultationDetailsResult.setStatus(1);
        } else if(quoteinterrogation.getInterrogationState() == ConstantUtil.QUOTE_INTERROGATION_STATE_ONGOING ||
                quoteinterrogation.getInterrogationState() == ConstantUtil.QUOTE_INTERROGATION_STATE_ELEVEN){
            //接诊中 = 进行中
            consultationDetailsResult.setStatus(1);
        } else if(quoteinterrogation.getInterrogationState() == ConstantUtil.QUOTE_INTERROGATION_STATE_FINISH){
            // 已完成
            consultationDetailsResult.setStatus(2);
        } else{
            // 已取消
            consultationDetailsResult.setStatus(2);
        }
        consultationDetailsResult.setHospitalName("银川浩瀚众康互联网医院");
        if(quoteinterrogation.getDoctorId() != null) {
            ZeroyUserinfo userinfo = zeroyUserinfoService.getUserInfoByDoctorId(quoteinterrogation.getDoctorId());
            consultationDetailsResult.setDoctorName(userinfo.getUserName());
            ZeroyOrganization organization = organizationService.getById(userinfo.getOrganizationId());
            consultationDetailsResult.setDepartment(organization.getOrganizationName());
            consultationDetailsResult.setDoctorHospital("银川浩瀚众康互联网医院");
        }
        MedicalRecord medicalRecord = iMedicalRecordService.getOne(
                new LambdaQueryWrapper<MedicalRecord>()
                        .eq(MedicalRecord::getInterrogationId,quoteinterrogation.getId())
        );
        //病例
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        if(StringUtils.isNoneBlank(medicalRecord.getUrlImages())) {
            consultationDetailsResult.setMedicalRecordPic(medicalRecord.getUrlImages());
            consultationDetailsResult.setMedicalRecordId(String.valueOf(medicalRecord.getId()));
            Date medicalRecordTime = medicalRecord.getUpdateTime();
            if(medicalRecordTime != null) {
                LocalDateTime localDateTime = medicalRecordTime.toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDateTime();
                String rxTime = localDateTime.format(formatter);
                consultationDetailsResult.setMedicalRecordTime(rxTime);
            }
        }
        List<Prescription> prescriptions = prescriptionService.getPrescriptionByInterrogationId(quoteinterrogation.getId());
        if(prescriptions.size() > 0 ){
            Prescription prescription = prescriptions.get(0);
            if(StringUtils.isNoneBlank(prescription.getUrlImages())) {
                consultationDetailsResult.setRxPic(prescription.getUrlImages());
                consultationDetailsResult.setRxId(String.valueOf(prescription.getId()));
            }
            Date reviewTime = prescription.getReviewTime();
            if(reviewTime != null) {
                LocalDateTime localDateTime = reviewTime.toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDateTime();
                String rxTime = localDateTime.format(formatter);
                consultationDetailsResult.setRxTime(rxTime);
            }
        }
        Date updateTime = quoteinterrogation.getUpdateTime();
        if(updateTime != null && quoteinterrogation.getInterrogationState() == ConstantUtil.QUOTE_INTERROGATION_STATE_FINISH) {
            LocalDateTime localDateTime = updateTime.toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime();
            String medicalRecordTime = localDateTime.format(formatter);
            consultationDetailsResult.setDiagEndTime(medicalRecordTime);
        }
        //问诊开始时间
        Date receiveTime = quoteinterrogation.getReceiveTime();
        if(receiveTime != null) {
            LocalDateTime diagStartTime = receiveTime.toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime();
            String diagStartTimeNew = diagStartTime.format(formatter);
            consultationDetailsResult.setDiagStartTime(diagStartTimeNew);
        }
        return ApiJDXiangQingResult.success(consultationDetailsResult);
    }

    @Override
    public void synchronousConsultation(String interrogationId,Integer status)  {
        SynchronousConsultationResult synchronousConsultationResult = new SynchronousConsultationResult();
        QuoteInterrogation quoteinterrogation = quoteinterrogationService.getById(interrogationId);
        synchronousConsultationResult.setDiagId(interrogationId);
        synchronousConsultationResult.setStatus(status);
        synchronousConsultationResult.setHospitalName("银川浩瀚众康互联网医院");
        ZeroyUserinfo userinfo = zeroyUserinfoService.getUserInfoByDoctorId(quoteinterrogation.getDoctorId());
        synchronousConsultationResult.setDoctorName(userinfo.getUserName());
        ZeroyOrganization organization = organizationService.getById(userinfo.getOrganizationId());
        synchronousConsultationResult.setDepartment(organization.getOrganizationName());
        synchronousConsultationResult.setDoctorHospital("银川浩瀚众康互联网医院");
        List<Prescription> list = prescriptionService.getPrescriptionByInterrogationId(quoteinterrogation.getId());
        if (list.size() > 0) {
            Prescription prescription = list.get(0);
            if (prescription.getStatus() == ConstantUtil.PRESCRIPTION_STATUS_REFUSE) {
                synchronousConsultationResult.setDescription(prescription.getRemark());
            }
        } else {
            synchronousConsultationResult.setDescription(quoteinterrogation.getReasonRejection());
        }
        MedicalRecord medicalRecord = iMedicalRecordService.getOne(
                new LambdaQueryWrapper<MedicalRecord>()
                        .eq(MedicalRecord::getInterrogationId,quoteinterrogation.getId())
        );
        //病例
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        if(StringUtils.isNoneBlank(medicalRecord.getUrlImages())) {
            synchronousConsultationResult.setMedicalRecordPic(medicalRecord.getUrlImages());
            synchronousConsultationResult.setMedicalRecordId(String.valueOf(medicalRecord.getId()));
            Date medicalRecordTime = medicalRecord.getUpdateTime();
            if(medicalRecordTime != null) {
                LocalDateTime localDateTime = medicalRecordTime.toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDateTime();
                String rxTime = localDateTime.format(formatter);
                synchronousConsultationResult.setMedicalRecordTime(rxTime);
            }
        }
        List<Prescription> prescriptions = prescriptionService.getPrescriptionByInterrogationId(quoteinterrogation.getId());
        if(prescriptions.size() > 0 ){
            Prescription prescription = prescriptions.get(0);
            if(StringUtils.isNoneBlank(prescription.getUrlImages())) {
                synchronousConsultationResult.setRxPic(prescription.getUrlImages());
                synchronousConsultationResult.setRxId(String.valueOf(prescription.getId()));
            }
            Date reviewTime = prescription.getReviewTime();
            if(reviewTime != null) {
                LocalDateTime localDateTime = reviewTime.toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDateTime();
                String rxTime = localDateTime.format(formatter);
                synchronousConsultationResult.setRxTime(rxTime);
            }
        }
        Date updateTime = quoteinterrogation.getUpdateTime();
        if(updateTime != null && quoteinterrogation.getInterrogationState() == ConstantUtil.QUOTE_INTERROGATION_STATE_FINISH) {
            LocalDateTime localDateTime = updateTime.toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime();
            String medicalRecordTime = localDateTime.format(formatter);
            synchronousConsultationResult.setDiagEndTime(medicalRecordTime);
        }
        //问诊开始时间
        Date receiveTime = quoteinterrogation.getReceiveTime();
        if(receiveTime != null) {
            LocalDateTime diagStartTime = receiveTime.toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime();
            String diagStartTimeNew = diagStartTime.format(formatter);
            synchronousConsultationResult.setDiagStartTime(diagStartTimeNew);
        }
        //模拟接口请求参数
        TreeMap<String, Object> treeMap = new TreeMap<>();
        //生成签名前，data需要先转成有序的json字符串!!! 有序的json字符串!!! 有序的json字符串!!!
        String jsonString = JSONObject.toJSONString(synchronousConsultationResult);
        JSONObject data = JSONObject.parseObject(jsonString);
        treeMap.put("data", JSON.toJSONString(data, SerializerFeature.MapSortField));
        treeMap.put("requestId", UUID.randomUUID().toString());
        treeMap.put("timestamp", System.currentTimeMillis());
        treeMap.put("channelNo", channelNo);
        //生成签名 saltValue 盐值（联系对接研发获取）
        String sign = JdSignUtil.sign(treeMap, SALT_VALUE);
        treeMap.put("sign", sign);
        treeMap.put("data", data);
        log.info("请求参数: " + JSON.toJSONString(treeMap));
        JSONObject response = null;
        try {
            response = HttpUtil.post(jdUrl, JSON.toJSONString(treeMap));
            log.info("数据集返回：{}",response);
        } catch (Exception e){
            log.error("京东请求返回错误：{}",e.getMessage());
        } finally {
            requestLogService.saveJdWz(jdUrl, JSON.toJSONString(treeMap), response == null ? "" : response.toJSONString(), true);
        }
    }


    @Override
    public void theForcesynchronousConsultation(String interrogationId)  {
        QuoteInterrogation quoteinterrogation = quoteinterrogationService.getById(interrogationId);
        List<Prescription> prescriptions = prescriptionService.list(new LambdaQueryWrapper<Prescription>()
                .eq(Prescription::getInterrogationId, interrogationId));
        MedicalRecord medicalRecord = iMedicalRecordService.getOne(
                new LambdaQueryWrapper<MedicalRecord>()
                        .eq(MedicalRecord::getInterrogationId,quoteinterrogation.getId())
        );
        Prescription prescription =null;
        if(prescriptions.size() > 0 ) {
            prescription = prescriptions.get(0);
        }
        // 创建主对象
        YuanLiPharmaceuticalsResult result = new YuanLiPharmaceuticalsResult();
        result.setCommand("buyDrugInformation");
        result.setMsgTimestamp(String.valueOf(System.currentTimeMillis()));
        result.setSource("yilian");
        Person people = personService.getById(quoteinterrogation.getPersonId());
        String codeUserId = AesEncryptUtil.desEncrypt(people.getWechatId());
        codeUserId = codeUserId.substring(2);
        result.setUid(codeUserId);
        Date createTime = prescription.getCreateTime();
        Date reviewTime = prescription.getReviewTime();
        long diffMillis = 0;
        if (prescription.getReviewTime() == null){
            diffMillis = System.currentTimeMillis() - createTime.getTime();
        }else {
            diffMillis = reviewTime.getTime() - createTime.getTime();
        }
        long diffSeconds = diffMillis / 1000;
        String diffStr = String.valueOf(diffSeconds);
        result.setVideoTime(diffStr);

        // 创建Body对象
        Familyfiles familyfiles =  familyfilesService.getById(quoteinterrogation.getFamilyfilesId());
        YuanLiPharmaceuticalsResult.Body body = new YuanLiPharmaceuticalsResult.Body();
        body.setAge("");
        body.setBirthday(null);
        body.setName(familyfiles.getName());
        body.setOrderId(interrogationId);
        body.setSex("");

        // 创建MedicRecord对象
        YuanLiPharmaceuticalsResult.MedicRecord medicRecord = new YuanLiPharmaceuticalsResult.MedicRecord();
        medicRecord.setCreateTime(String.valueOf(quoteinterrogation.getReceiveTime().getTime()));
        medicRecord.setMedicRecordId(String.valueOf(quoteinterrogation.getId()));

        // 医生信息
        ZeroyUserinfo userinfo = zeroyUserinfoService.getUserInfoByDoctorId(quoteinterrogation.getDoctorId());
        ZeroyOrganization organization = organizationService.getById(userinfo.getOrganizationId());
        YuanLiPharmaceuticalsResult.MedicRecordDoctorData doctorData = new YuanLiPharmaceuticalsResult.MedicRecordDoctorData();
        doctorData.setDept(organization.getOrganizationName());
        doctorData.setHospitalName("银川浩瀚众康互联网医院");
        doctorData.setName(userinfo.getUserName());
        ZeroyUserinfo userinfoFh = zeroyUserinfoService.getUserInfoByDoctorId(prescription.getReviewDoctorId());
        if (userinfoFh == null){
            doctorData.setPharmacistName("");
        }else {
            doctorData.setPharmacistName(userinfoFh.getUserName());
        }
        medicRecord.setMedicRecordDoctorData(doctorData);

        // 问诊摘要
        YuanLiPharmaceuticalsResult.MedicRecordSummaryData summaryData = new YuanLiPharmaceuticalsResult.MedicRecordSummaryData();
        summaryData.setDiseaseDescn(medicalRecord.getHistoryOfPresentIllness());
        summaryData.setMainSuit(medicalRecord.getMainStatement());

        // 过敏史
        YuanLiPharmaceuticalsResult.Allergy allergy = new YuanLiPharmaceuticalsResult.Allergy();
        allergy.setCode("-1");
        allergy.setName(medicalRecord.getAllergyHistory());
        List<YuanLiPharmaceuticalsResult.Allergy> allergys = new ArrayList<>();
        allergys.add(allergy);
        YuanLiPharmaceuticalsResult.PastHis pastHis = new YuanLiPharmaceuticalsResult.PastHis();
        pastHis.setAllergiesHistory(allergys);
        summaryData.setPastHis(JSONObject.toJSONString(pastHis));

        summaryData.setPrescriptionUrl(prescription.getPdfPath());

        if (prescription.getStatus().equals(ConstantUtil.PRESCRIPTION_STATUS_REFUSE)){
            summaryData.setSummary(prescription.getRemark());
        }else {
            summaryData.setSummary(medicalRecord.getSuggest());
        }
        medicRecord.setMedicRecordSummaryData(summaryData);

        // 药品信息
        List<YuanLiPharmaceuticalsResult.Medication> medications = new ArrayList<>();
        for (Prescription prescription1 : prescriptions) {
            if(ConstantUtil.PRESCRIPTION_STATUS_FINISH == prescription1.getStatus()){
                List<WesternPrescriptionItem> items = westernPrescriptionItemService.list(
                        new LambdaQueryWrapper<WesternPrescriptionItem>()
                                .eq(WesternPrescriptionItem::getPrescriptionId, prescription1.getId())
                );
                for (WesternPrescriptionItem cc : items) {
                    CodexYuanLi mds = codexYuanLiService.getAllInfoById(cc.getCodexId());
                    YuanLiPharmaceuticalsResult.Medication medication = new YuanLiPharmaceuticalsResult.Medication();
                    medication.setCount(cc.getTotalDose().intValue());
                    medication.setDrugName(mds.getChineseName());
                    medication.setDrugNo(mds.getCode());
                    medication.setRemark(cc.getUseFrequency()+cc.getWayTo());
                    Boolean boolValue = mds.getIsPrescription();
                    Integer intValue = boolValue != null ? (boolValue ? 1 : 0) : null;
                    medication.setRx(intValue);
                    medication.setSpec(mds.getSpec());
                    medications.add(medication);
                }
            }
        }
        medicRecord.setMedications(medications);

        List<YuanLiPharmaceuticalsResult.MedicRecord> medicRecords = new ArrayList<>();
        medicRecords.add(medicRecord);
        // 加入 medicRecords 列表
        body.setMedicrecords(medicRecords);

        // 设置 body 到主对象
        result.setBody(body);

        log.info("请求参数: " + JSON.toJSONString(result));
        JSONObject response = null;
        //补充业务系统相关回调信息
        try {
            response = HttpUtil.post(businessSystemHost, JSON.toJSONString(result));
            log.info("数据集返回：{}",response);
        } catch (Exception e){
            log.error("请求原力业务系统返回错误：{}",e.getMessage());
        } finally {
            requestLogService.saveJdWz(businessSystemHost, JSON.toJSONString(result), response == null ? "" : response.toJSONString(), true);
        }
    }

    @Override
    public void theForcesynchronousConsultationOver(String interrogationId,String reasonRejection)  {
        QuoteInterrogation quoteinterrogation = quoteinterrogationService.getById(interrogationId);
        List<Prescription> prescriptions = prescriptionService.list(new LambdaQueryWrapper<Prescription>()
                .eq(Prescription::getInterrogationId, interrogationId));
        MedicalRecord medicalRecord = iMedicalRecordService.getOne(
                new LambdaQueryWrapper<MedicalRecord>()
                        .eq(MedicalRecord::getInterrogationId,quoteinterrogation.getId())
        );
        Prescription prescription =null;
        if(prescriptions.size() > 0 ) {
            prescription = prescriptions.get(0);
        }
        // 创建主对象
        YuanLiPharmaceuticalsResult result = new YuanLiPharmaceuticalsResult();
        result.setCommand("buyDrugInformation");
        result.setMsgTimestamp(String.valueOf(System.currentTimeMillis()));
        result.setSource("yilian");
        Person people = personService.getById(quoteinterrogation.getPersonId());
        String codeUserId = AesEncryptUtil.desEncrypt(people.getWechatId());
        codeUserId = codeUserId.substring(2);
        result.setUid(codeUserId);
        result.setVideoTime("");
        // 创建Body对象
        Familyfiles familyfiles =  familyfilesService.getById(quoteinterrogation.getFamilyfilesId());
        YuanLiPharmaceuticalsResult.Body body = new YuanLiPharmaceuticalsResult.Body();
        body.setAge("");
        body.setBirthday(null);
        body.setName(familyfiles.getName());
        body.setOrderId(interrogationId);
        body.setSex("");
        // 创建MedicRecord对象
        YuanLiPharmaceuticalsResult.MedicRecord medicRecord = new YuanLiPharmaceuticalsResult.MedicRecord();
        medicRecord.setCreateTime(String.valueOf(quoteinterrogation.getReceiveTime().getTime()));
        medicRecord.setMedicRecordId(String.valueOf(quoteinterrogation.getId()));
        // 医生信息
        ZeroyUserinfo userinfo = zeroyUserinfoService.getUserInfoByDoctorId(quoteinterrogation.getDoctorId());
        ZeroyOrganization organization = organizationService.getById(userinfo.getOrganizationId());
        YuanLiPharmaceuticalsResult.MedicRecordDoctorData doctorData = new YuanLiPharmaceuticalsResult.MedicRecordDoctorData();
        doctorData.setDept(organization.getOrganizationName());
        doctorData.setHospitalName("银川浩瀚众康互联网医院");
        doctorData.setName(userinfo.getUserName());
        doctorData.setPharmacistName("");
        medicRecord.setMedicRecordDoctorData(doctorData);
        // 问诊摘要
        YuanLiPharmaceuticalsResult.MedicRecordSummaryData summaryData = new YuanLiPharmaceuticalsResult.MedicRecordSummaryData();
        summaryData.setDiseaseDescn(medicalRecord.getHistoryOfPresentIllness());
        summaryData.setMainSuit(medicalRecord.getMainStatement());
        // 过敏史
        YuanLiPharmaceuticalsResult.Allergy allergy = new YuanLiPharmaceuticalsResult.Allergy();
        allergy.setCode("-1");
        allergy.setName(medicalRecord.getAllergyHistory());
        List<YuanLiPharmaceuticalsResult.Allergy> allergys = new ArrayList<>();
        allergys.add(allergy);
        YuanLiPharmaceuticalsResult.PastHis pastHis = new YuanLiPharmaceuticalsResult.PastHis();
        pastHis.setAllergiesHistory(allergys);
        summaryData.setPastHis(JSONObject.toJSONString(pastHis));
        summaryData.setPrescriptionUrl(null);
        summaryData.setSummary(reasonRejection);
        medicRecord.setMedicRecordSummaryData(summaryData);
        // 药品信息
        List<YuanLiPharmaceuticalsResult.Medication> medications = new ArrayList<>();
        for (Prescription prescription1 : prescriptions) {
            if(ConstantUtil.PRESCRIPTION_STATUS_FINISH == prescription1.getStatus()){
                List<WesternPrescriptionItem> items = westernPrescriptionItemService.list(
                        new LambdaQueryWrapper<WesternPrescriptionItem>()
                                .eq(WesternPrescriptionItem::getPrescriptionId, prescription1.getId())
                );
                for (WesternPrescriptionItem cc : items) {
                    CodexYuanLi mds = codexYuanLiService.getAllInfoById(cc.getCodexId());
                    YuanLiPharmaceuticalsResult.Medication medication = new YuanLiPharmaceuticalsResult.Medication();
                    medication.setCount(cc.getTotalDose().intValue());
                    medication.setDrugName(mds.getChineseName());
                    medication.setDrugNo(mds.getCode());
                    medication.setRemark(cc.getUseFrequency()+cc.getWayTo());
                    Boolean boolValue = mds.getIsPrescription();
                    Integer intValue = boolValue != null ? (boolValue ? 1 : 0) : null;
                    medication.setRx(intValue);
                    medication.setSpec(mds.getSpec());
                    medications.add(medication);
                }
            }
        }
        medicRecord.setMedications(medications);

        List<YuanLiPharmaceuticalsResult.MedicRecord> medicRecords = new ArrayList<>();
        medicRecords.add(medicRecord);
        // 加入 medicRecords 列表
        body.setMedicrecords(medicRecords);

        // 设置 body 到主对象
        result.setBody(body);

        log.info("请求参数: " + JSON.toJSONString(result));
        JSONObject response = null;
        //补充业务系统相关回调信息
        try {
            response = HttpUtil.post(businessSystemHost, JSON.toJSONString(result));
            log.info("数据集返回：{}",response);
        } catch (Exception e){
            log.error("请求原力业务系统返回错误：{}",e.getMessage());
        } finally {
            requestLogService.saveJdWz(businessSystemHost, JSON.toJSONString(result), response == null ? "" : response.toJSONString(), true);
        }
    }


    public Object patientAlive(Long interrogationId){
        if (redisUtil.hasKey(RedisKey.ROOM_KEY + interrogationId)) {
            return redisUtil.get(RedisKey.ROOM_KEY + interrogationId);
        }
        int random = HashUtil.identityHashCode(interrogationId);
        redisUtil.set(RedisKey.ROOM_KEY + interrogationId, random, 86400);
        return random;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApiJDResult theForceinterviewData(String data) {
        try {
            Boolean flag = JdSignUtil.checkSign( JSON.parseObject(data), SALT_VALUE);
            if(!flag){
                return ApiJDResult.fail( ApiJDResult.CodeEnum.YANQIAN_ERROR);
            }
            log.info("验签成功：{}", data);
            /**就诊人登录**/
            SplYlReqDTO splYlReqDTO = JSONObject.parseObject(data, SplYlReqDTO.class);
            InterviewDataDTO dto =new InterviewDataDTO(splYlReqDTO.getData(),key,ivStr);
            int age;
            if (dto.getIdCardType() == Familyfiles.ID_CARD_TYPE_ID) {
                String back = TencentApiUtil.checkUserIdCard(dto.getName(), dto.getIdCard());
                if(!"ok".equals(back)) {
                    return ApiJDResult.fail( ApiJDResult.CodeEnum.SHIMING_ERROR);
                }
                age = IdcardUtil.getAgeByIdCard(dto.getIdCard());
            } else {
                age = DateUtil.ageOfNow(dto.getBirthday());
            }
            if(age < 6 && (StrUtil.isBlank(dto.getSupervisionIdCard()) || StrUtil.isBlank(dto.getSupervisionName()) || StrUtil.isBlank(dto.getSupervisionPhone()))){
                return ApiJDResult.fail( ApiJDResult.CodeEnum.FAMILYFILES_ERROR);
            }
            List<Person> persons = personService.getByOpenIdList(AesEncryptUtil.encrypt("YL" + dto.getTelephone()));
            Person person = null;
            if (persons.size() == 0) {
                try {
                    person = new Person(dto,"YL");
                    personService.save(person);
                } catch (DuplicateKeyException e) {
                    return ApiJDResult.fail(ApiJDResult.CodeEnum.CAOZUOPINFAN_ERROR);
                }
            } else {
                person = persons.get(0);
            }
            log.info("用户登录通过------：{}",dto.getTelephone());
            LambdaQueryWrapper<Familyfiles> wrapper = new LambdaQueryWrapper<Familyfiles>()
                    .eq(Familyfiles::getPersonId, person.getId()).eq(Familyfiles::getIdCard, AesEncryptUtil.encrypt(dto.getIdCard()));
            List<Familyfiles> list = familyfilesService.list(wrapper);
            Familyfiles familyfiles = null;
            if(list.size() > 0 ){
                familyfiles = list.get(0);
            } else {
                familyfiles = familyfilesService.addYLFamily(dto);
            }
            log.info("用户就诊人添加------：{}",dto.getTelephone());
            /**药品数据添加**/
            List<WesternPrescriptionItemForOutpatientVO> wes = new ArrayList<>();
            OutpatientPrescriptionVO outpatientPrescriptionVO = new OutpatientPrescriptionVO();
            outpatientPrescriptionVO.setAddressTmpId(2);
            outpatientPrescriptionVO.setDiagnosis(dto.getDiagnosis());
            outpatientPrescriptionVO.setDiagnosisCode(dto.getDiagnosisCode());
            outpatientPrescriptionVO.setFamilyfilesId(familyfiles.getId());
            outpatientPrescriptionVO.setMedicals(wes);
            outpatientPrescriptionVO.setRenalIssues(dto.getRenalIssues());
            outpatientPrescriptionVO.setAllergyHistory(dto.getAllergyHistory());
            outpatientPrescriptionVO.setSource(Channel.YUAN_LI_WZ.getCode());
            outpatientPrescriptionVO.setSuggest(dto.getSuggest());
            outpatientPrescriptionVO.setMainStatement(dto.getMainStatement());
            outpatientPrescriptionVO.setHistoryOfPresentIllness(dto.getHistoryOfPresentIllness());
            outpatientPrescriptionVO.setBuyUrl(dto.getBuyUrl());
            //发起问诊
            QuoteInterrogation quoteInterrogation = patientService.outpatientYLPrescription(outpatientPrescriptionVO);
            log.info("发起问诊:{}", JSON.toJSONString(quoteInterrogation));
            //获取就诊类型
            QuoteInterrogationIMVO quoteInterrogationIMVO = patientService.getTypeByJDInterrogationId(quoteInterrogation.getId());
            log.info("获取就诊类型:{}", JSON.toJSONString(quoteInterrogationIMVO));
            //获取房间信息
            this.patientAlive(quoteInterrogation.getId());
            return ApiJDResult.success(quoteInterrogation.getId().toString());
        } catch (Exception e) {
             log.info("系统异常请联系管理员：{}",e.getMessage());
            return ApiJDResult.fail();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApiJDResult interviewXianXiaData(SplJdDataDTO data, int ongoingCountUtmost) {
        try {
            log.info("验签成功：{}", JSON.toJSONString(data));
            /**就诊人登录**/
            InterviewDataDTO dto =new InterviewDataDTO(data,key,ivStr);
            int age;
            if (dto.getIdCardType() == Familyfiles.ID_CARD_TYPE_ID) {
                LambdaQueryWrapper<Familyfiles> wrapper = new LambdaQueryWrapper<Familyfiles>()
                        .eq(Familyfiles::getIdCard, AesEncryptUtil.encrypt(dto.getIdCard()))
                        .eq(Familyfiles::getName,dto.getName());
                List<Familyfiles> list = familyfilesService.list(wrapper);
                if(list.size() == 0) {
                    String back = TencentApiUtil.checkUserIdCard(dto.getName(), dto.getIdCard());
                    if (!"ok".equals(back)) {
                        return ApiJDResult.fail(ApiJDResult.CodeEnum.SHIMING_ERROR);
                    }
                }
                age = IdcardUtil.getAgeByIdCard(dto.getIdCard());
            } else {
                age = DateUtil.ageOfNow(dto.getBirthday());
            }
            if(age < 6 && (StrUtil.isBlank(dto.getSupervisionIdCard()) || StrUtil.isBlank(dto.getSupervisionName()))){
                return ApiJDResult.fail( ApiJDResult.CodeEnum.FAMILYFILES_ERROR);
            }
            List<Person> persons = personService.getByOpenIdList(AesEncryptUtil.encrypt("JDWZ" + dto.getTelephone()));
            Person person = null;
            if (persons.size() == 0) {
                try {
                    person = new Person(dto);
                    personService.save(person);
                } catch (DuplicateKeyException e) {
                    return ApiJDResult.fail(ApiJDResult.CodeEnum.CAOZUOPINFAN_ERROR);
                }
            } else {
                person = persons.get(0);
            }
            log.info("用户登录通过------：{}",dto.getTelephone());
            LambdaQueryWrapper<Familyfiles> wrapper = new LambdaQueryWrapper<Familyfiles>()
                    .eq(Familyfiles::getPersonId, person.getId()).eq(Familyfiles::getIdCard, AesEncryptUtil.encrypt(dto.getIdCard()));
            List<Familyfiles> list = familyfilesService.list(wrapper);
            Familyfiles familyfiles = null;
            if(list.size() > 0 ){
                familyfiles = list.get(0);
            } else {
                familyfiles = familyfilesService.addJDFamily(dto);
            }
            log.info("用户就诊人添加------：{}",dto.getTelephone());
            String token = JwtUtil.sign(person.getWechatId(), person.getPassword());
            // 设置token缓存有效时间
            redisUtil.set(CommonConstant.PREFIX_USER_TOKEN + token, token, JwtUtil.EXPIRE_TIME / 1000);
            redisUtil.set("jdtoken:" + token, "pending", JwtUtil.EXPIRE_TIME / 1000);
            /**药品数据添加**/
            List<CodexBase> codexBases = this.importPharmaceuticals(dto.getPharmaceuticals());
            codexBases = this.importPharmaceuticals(dto.getPharmaceuticals());
            List<WesternPrescriptionItemForOutpatientVO> wes = new ArrayList<>();
            if(codexBases != null) {
                for (CodexBase codexBase : codexBases) {
                    WesternPrescriptionItemForOutpatientVO westernPrescriptionItemForOutpatientVO = new WesternPrescriptionItemForOutpatientVO();
                    westernPrescriptionItemForOutpatientVO.setId(codexBase.getId());
                    westernPrescriptionItemForOutpatientVO.setTotalDose(new BigDecimal(codexBase.getEachDose()));
                    if(data.getPatientInfo().getIdCardType() == Familyfiles.ID_CARD_TYPE_ID) {
                        CalcuOrderDaysResponse.Drug drug = this.zyDrugDataAcquisition(data, dto.getDiagnosis(), codexBase);
                        if (drug != null) {
                            //用药天数
                            westernPrescriptionItemForOutpatientVO.setDays(drug.getOrderDays());
                            //药物使用频次
                            westernPrescriptionItemForOutpatientVO.setUseFrequency(drug.getFrequency());
                            //药物使用剂量单位
                            westernPrescriptionItemForOutpatientVO.setDoseUnit(drug.getSingleUnit());
                            //用药途径
                            westernPrescriptionItemForOutpatientVO.setWayTo(drug.getDelivery());
                            //药物使用次剂量
                            westernPrescriptionItemForOutpatientVO.setSecondaryDose(new BigDecimal( StringUtils.isBlank(drug.getSingleDose()) ? "0" : drug.getSingleDose()));
                        }
                    }
                    wes.add(westernPrescriptionItemForOutpatientVO);
                }
            }
            OutpatientPrescriptionVO outpatientPrescriptionVO = new OutpatientPrescriptionVO();
            outpatientPrescriptionVO.setAddressTmpId(2);
            outpatientPrescriptionVO.setDiagnosis(dto.getDiagnosis());
            outpatientPrescriptionVO.setDiagnosisCode(dto.getDiagnosisCode());
            outpatientPrescriptionVO.setFamilyfilesId(familyfiles.getId());
            outpatientPrescriptionVO.setMedicals(wes);
            outpatientPrescriptionVO.setRenalIssues(dto.getRenalIssues());
            outpatientPrescriptionVO.setAllergyHistory(dto.getAllergyHistory());
            outpatientPrescriptionVO.setSource(Channel.JING_DONG_WZ_XIAN_XIA.getCode());
            outpatientPrescriptionVO.setSuggest(dto.getSuggest());
            outpatientPrescriptionVO.setMainStatement(dto.getMainStatement());
            outpatientPrescriptionVO.setHistoryOfPresentIllness(dto.getHistoryOfPresentIllness());
            outpatientPrescriptionVO.setBuyUrl(dto.getBuyUrl());
            //发起问诊
            QuoteInterrogation quoteInterrogation = patientService.outpatientJDPrescription(outpatientPrescriptionVO);
            log.info("发起问诊:{}", JSON.toJSONString(quoteInterrogation));
            //获取就诊类型
            QuoteInterrogationIMVO quoteInterrogationIMVO = patientService.getTypeByJDInterrogationId(quoteInterrogation.getId());
            log.info("获取就诊类型:{}", JSON.toJSONString(quoteInterrogationIMVO));
            //获取房间信息
            this.patientAlive(quoteInterrogation.getId());
            //问诊ID
            Long wzid = quoteInterrogation.getId();
            List<ZeroyUserinfo> zeroyUserinfos = userinfoMapper.selectByDoctorPaiDanIdXianXia();
            Collections.shuffle(zeroyUserinfos);
            for (ZeroyUserinfo zeroyUserinfo : zeroyUserinfos) {
                String doctorId = zeroyUserinfo.getDoctorId().toString();
                String lockKey = "doctor_lock:" + doctorId;
                String counterKey = "doctor_order_counter:" + doctorId;
                // 加锁防止并发判断同时成功
                if (redisUtil.getLockJD(lockKey, 5)) {
                    try {
                        // 再次判断当前接单数（关键）
                        int ongoingCount = quoteinterrogationService.count(
                                new LambdaQueryWrapper<QuoteInterrogation>()
                                        .eq(QuoteInterrogation::getDoctorId, zeroyUserinfo.getDoctorId())
                                        .eq(QuoteInterrogation::getInterrogationState, ConstantUtil.QUOTE_INTERROGATION_STATE_ONGOING)
                        );
                        if (ongoingCount >= ongoingCountUtmost) {
                            log.info("已大于三单：{}",zeroyUserinfo.getDoctorId());
                            continue;
                        }
                        // 计数器+1
                        Long count = redisUtil.increment(counterKey);
                        if (count != null && count <= ongoingCountUtmost) {
                            log.info("医生[{}]当前并发接单数为：{}，准备接单", doctorId, count);
                            // 接单逻辑
                            quoteinterrogationService.accept(quoteInterrogation.getId(), zeroyUserinfo.getTelephone());
                            this.synchronousConsultation(
                                    String.valueOf(quoteInterrogation.getId()),
                                    SynchronousConsultationResult.RESULT_STATUE_1
                            );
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
            QuoteInterrogation quoteInterrogationNew  = quoteinterrogationService.getById(wzid);
            //未分配医生消息推送
            if(quoteInterrogationNew.getDoctorId() == null){
                outpatientPrescriptionVO.setQuoteInterrogationId(wzid);
                List<ZeroyUserinfo> zeroyUserinfosNo = userinfoMapper.selectByDoctorPaiDanIdNoXianXia();
                patientService.notadmitted(outpatientPrescriptionVO,zeroyUserinfosNo);
            } else {
                outpatientPrescriptionVO.setQuoteInterrogationId(wzid);
                outpatientPrescriptionVO.setDoctorId(quoteInterrogationNew.getDoctorId());
                //已分配医生消息推送
                patientService.doctorAssigned(outpatientPrescriptionVO);
            }
            return ApiJDResult.success(null, String.valueOf(wzid));
        } catch (Exception e) {
            log.info("系统异常请联系管理员：{}",e.getMessage());
            return ApiJDResult.fail();
        }
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApiJDResult qcxTheForceinterviewData(String data) {
        try {
            Boolean flag = JdSignUtil.checkSign( JSON.parseObject(data), SALT_VALUE);
            if(!flag){
                return ApiJDResult.fail( ApiJDResult.CodeEnum.YANQIAN_ERROR);
            }
            log.info("验签成功：{}", data);
            /**就诊人登录**/
            SplYlReqDTO splYlReqDTO = JSONObject.parseObject(data, SplYlReqDTO.class);
            InterviewDataDTO dto =new InterviewDataDTO(splYlReqDTO.getData(),key,ivStr);
            int age;
            if (dto.getIdCardType() == Familyfiles.ID_CARD_TYPE_ID) {
                String back = TencentApiUtil.checkUserIdCard(dto.getName(), dto.getIdCard());
                if(!"ok".equals(back)) {
                    return ApiJDResult.fail( ApiJDResult.CodeEnum.SHIMING_ERROR);
                }
                age = IdcardUtil.getAgeByIdCard(dto.getIdCard());
            } else {
                age = DateUtil.ageOfNow(dto.getBirthday());
            }
            if(age < 6 && (StrUtil.isBlank(dto.getSupervisionIdCard()) || StrUtil.isBlank(dto.getSupervisionName()) || StrUtil.isBlank(dto.getSupervisionPhone()))){
                return ApiJDResult.fail( ApiJDResult.CodeEnum.FAMILYFILES_ERROR);
            }
            List<Person> persons = personService.getByOpenIdList(AesEncryptUtil.encrypt("YL" + dto.getTelephone()));
            Person person = null;
            if (persons.size() == 0) {
                try {
                    person = new Person(dto,"YL");
                    personService.save(person);
                } catch (DuplicateKeyException e) {
                    return ApiJDResult.fail(ApiJDResult.CodeEnum.CAOZUOPINFAN_ERROR);
                }
            } else {
                person = persons.get(0);
            }
            log.info("用户登录通过------：{}",dto.getTelephone());
            LambdaQueryWrapper<Familyfiles> wrapper = new LambdaQueryWrapper<Familyfiles>()
                    .eq(Familyfiles::getPersonId, person.getId()).eq(Familyfiles::getIdCard, AesEncryptUtil.encrypt(dto.getIdCard()));
            List<Familyfiles> list = familyfilesService.list(wrapper);
            Familyfiles familyfiles = null;
            if(list.size() > 0 ){
                familyfiles = list.get(0);
            } else {
                familyfiles = familyfilesService.addYLFamily(dto);
            }
            log.info("用户就诊人添加------：{}",dto.getTelephone());
            /**药品数据添加**/
            List<WesternPrescriptionItemForOutpatientVO> wes = new ArrayList<>();
            OutpatientPrescriptionVO outpatientPrescriptionVO = new OutpatientPrescriptionVO();
            outpatientPrescriptionVO.setAddressTmpId(2);
            outpatientPrescriptionVO.setDiagnosis(dto.getDiagnosis());
            outpatientPrescriptionVO.setDiagnosisCode(dto.getDiagnosisCode());
            outpatientPrescriptionVO.setFamilyfilesId(familyfiles.getId());
            outpatientPrescriptionVO.setMedicals(wes);
            outpatientPrescriptionVO.setRenalIssues(dto.getRenalIssues());
            outpatientPrescriptionVO.setAllergyHistory(dto.getAllergyHistory());
            outpatientPrescriptionVO.setSource(Channel.QI_CHENG_XING.getCode());
            outpatientPrescriptionVO.setSuggest(dto.getSuggest());
            outpatientPrescriptionVO.setMainStatement(dto.getMainStatement());
            outpatientPrescriptionVO.setHistoryOfPresentIllness(dto.getHistoryOfPresentIllness());
            outpatientPrescriptionVO.setBuyUrl(dto.getBuyUrl());
            //发起问诊
            QuoteInterrogation quoteInterrogation = patientService.outpatientYLPrescription(outpatientPrescriptionVO);
            log.info("发起问诊:{}", JSON.toJSONString(quoteInterrogation));
            //获取就诊类型
            QuoteInterrogationIMVO quoteInterrogationIMVO = patientService.getTypeByJDInterrogationId(quoteInterrogation.getId());
            log.info("获取就诊类型:{}", JSON.toJSONString(quoteInterrogationIMVO));
            //获取房间信息
            this.patientAlive(quoteInterrogation.getId());
            return ApiJDResult.success(quoteInterrogation.getId().toString());
        } catch (Exception e) {
            log.info("系统异常请联系管理员：{}",e.getMessage());
            return ApiJDResult.fail();
        }
    }


    @Override
    public void qcxTheForcesynchronousConsultation(String interrogationId)  {
        try {
            QuoteInterrogation quoteinterrogation = quoteinterrogationService.getById(interrogationId);
            List<Prescription> prescriptions = prescriptionService.list(new LambdaQueryWrapper<Prescription>()
                    .eq(Prescription::getInterrogationId, interrogationId));
            MedicalRecord medicalRecord = iMedicalRecordService.getOne(
                    new LambdaQueryWrapper<MedicalRecord>()
                            .eq(MedicalRecord::getInterrogationId,quoteinterrogation.getId())
            );
            Prescription prescription =null;
            if(!prescriptions.isEmpty()) {
                for (Prescription prescription1 : prescriptions) {
                    if (prescription1.getCallbackStatus() == null){
                      prescription = prescription1;
                        if (!prescription.getStatus().equals(ConstantUtil.PRESCRIPTION_STATUS_REFUSE)){
                            prescription.setCallbackStatus(1);
                        }
                    }else {
                        return;
                    }
                }
            }
            log.info("启程星回传prescription数据:{}",prescription);
            // 创建主对象
            YuanLiPharmaceuticalsResult result = new YuanLiPharmaceuticalsResult();
            result.setCommand("buyDrugInformation");
            result.setMsgTimestamp(String.valueOf(System.currentTimeMillis()));
            result.setSource("qichengxing");
            Person people = personService.getById(quoteinterrogation.getPersonId());
            String codeUserId = AesEncryptUtil.desEncrypt(people.getWechatId());
            codeUserId = codeUserId.substring(2);
            result.setUid(codeUserId);
            Date createTime = prescription.getCreateTime();
            Date reviewTime = prescription.getReviewTime();
            long diffMillis = 0;
            if (prescription.getReviewTime() == null){
                diffMillis = System.currentTimeMillis() - createTime.getTime();
            }else {
                diffMillis = reviewTime.getTime() - createTime.getTime();
            }
            long diffSeconds = diffMillis / 1000;
            String diffStr = String.valueOf(diffSeconds);
            result.setVideoTime(diffStr);

            // 创建Body对象
            Familyfiles familyfiles =  familyfilesService.getById(quoteinterrogation.getFamilyfilesId());
            YuanLiPharmaceuticalsResult.Body body = new YuanLiPharmaceuticalsResult.Body();
            body.setAge("");
            body.setBirthday(null);
            body.setName(familyfiles.getName());
            body.setOrderId(interrogationId);
            body.setSex("");

            // 创建MedicRecord对象
            YuanLiPharmaceuticalsResult.MedicRecord medicRecord = new YuanLiPharmaceuticalsResult.MedicRecord();
            medicRecord.setCreateTime(String.valueOf(quoteinterrogation.getReceiveTime().getTime()));
            medicRecord.setMedicRecordId(String.valueOf(quoteinterrogation.getId()));

            // 医生信息
            ZeroyUserinfo userinfo = zeroyUserinfoService.getUserInfoByDoctorId(quoteinterrogation.getDoctorId());
            ZeroyOrganization organization = organizationService.getById(userinfo.getOrganizationId());
            YuanLiPharmaceuticalsResult.MedicRecordDoctorData doctorData = new YuanLiPharmaceuticalsResult.MedicRecordDoctorData();
            doctorData.setDept(organization.getOrganizationName());
            doctorData.setHospitalName("银川浩瀚众康互联网医院");
            doctorData.setName(userinfo.getUserName());
            ZeroyUserinfo userinfoFh = zeroyUserinfoService.getUserInfoByDoctorId(prescription.getReviewDoctorId());
            if (userinfoFh == null){
                doctorData.setPharmacistName("");
            }else {
                doctorData.setPharmacistName(userinfoFh.getUserName());
            }
            medicRecord.setMedicRecordDoctorData(doctorData);

            // 问诊摘要
            YuanLiPharmaceuticalsResult.MedicRecordSummaryData summaryData = new YuanLiPharmaceuticalsResult.MedicRecordSummaryData();
            summaryData.setDiseaseDescn(medicalRecord.getHistoryOfPresentIllness());
            summaryData.setMainSuit(medicalRecord.getMainStatement());

            // 过敏史
            YuanLiPharmaceuticalsResult.Allergy allergy = new YuanLiPharmaceuticalsResult.Allergy();
            allergy.setCode("-1");
            allergy.setName(medicalRecord.getAllergyHistory());
            List<YuanLiPharmaceuticalsResult.Allergy> allergys = new ArrayList<>();
            allergys.add(allergy);
            YuanLiPharmaceuticalsResult.PastHis pastHis = new YuanLiPharmaceuticalsResult.PastHis();
            pastHis.setAllergiesHistory(allergys);
            summaryData.setPastHis(JSONObject.toJSONString(pastHis));

            summaryData.setPrescriptionUrl(prescription.getPdfPath());

            if (prescription.getStatus().equals(ConstantUtil.PRESCRIPTION_STATUS_REFUSE)){
                summaryData.setSummary(prescription.getRemark());
            }else {
                summaryData.setSummary(medicalRecord.getSuggest());
            }
            medicRecord.setMedicRecordSummaryData(summaryData);

            // 药品信息
            List<YuanLiPharmaceuticalsResult.Medication> medications = new ArrayList<>();
            if(ConstantUtil.PRESCRIPTION_STATUS_FINISH == prescription.getStatus()){
                List<WesternPrescriptionItem> items = westernPrescriptionItemService.list(
                        new LambdaQueryWrapper<WesternPrescriptionItem>()
                                .eq(WesternPrescriptionItem::getPrescriptionId, prescription.getId())
                );
                for (WesternPrescriptionItem cc : items) {
                    log.info("cc:{}",cc.getCodexId());
                    CodexQiChengXing mds = codexQiChengXingService.getAllInfoById(cc.getCodexId());
                    log.info("mds:{}",mds);
                    YuanLiPharmaceuticalsResult.Medication medication = new YuanLiPharmaceuticalsResult.Medication();
                    medication.setCount(cc.getTotalDose().intValue());
                    medication.setDrugName(mds.getChineseName());
                    medication.setDrugNo(mds.getCode());
                    medication.setRemark(cc.getUseFrequency()+cc.getWayTo());
                    Boolean boolValue = mds.getIsPrescription();
                    Integer intValue = boolValue != null ? (boolValue ? 1 : 0) : null;
                    medication.setRx(intValue);
                    medication.setSpec(mds.getSpec());
                    medication.setSellingPrice(mds.getSellingPrice());
                    medications.add(medication);
                }
            }
            medicRecord.setMedications(medications);

            List<YuanLiPharmaceuticalsResult.MedicRecord> medicRecords = new ArrayList<>();
            medicRecords.add(medicRecord);
            // 加入 medicRecords 列表
            body.setMedicrecords(medicRecords);

            // 设置 body 到主对象
            result.setBody(body);

            log.info("请求参数: " + JSON.toJSONString(result));
            JSONObject response = null;
            //补充业务系统相关回调信息
            try {
                response = HttpUtil.post(qcxBusinessSystemHost, JSON.toJSONString(result));
                log.info("数据集返回：{}", response);
            } catch (Exception e) {
                log.error("请求启程星业务系统返回错误，问诊id:{}", interrogationId, e);
            } finally {
                // 保存请求日志，单独捕获异常
                try {
                    requestLogService.saveJdWz(qcxBusinessSystemHost, 
                        JSON.toJSONString(result), 
                        response == null ? "" : response.toJSONString(), 
                        true);
                } catch (Exception e) {
                    log.error("保存请求日志失败，问诊id:{}", interrogationId, e);
                }
                
                // 更新处方状态，增加 null 检查和异常捕获
                if (prescription != null) {
                    try {
                        prescriptionService.updateById(prescription);
                    } catch (Exception e) {
                        log.error("更新处方状态失败，问诊id:{}，处方id:{}", 
                            interrogationId, prescription.getId(), e);
                    }
                } else {
                    log.warn("处方对象为空，无法更新状态，问诊id:{}", interrogationId);
                }
            }
        } catch (Exception e) {
            log.error("强制同步问诊数据异常，问诊id:{}", interrogationId, e);
        }
    }


    @Override
    public void qcxTheForcesynchronousConsultationOver(String interrogationId,String reasonRejection)  {
        try {
            QuoteInterrogation quoteinterrogation = quoteinterrogationService.getById(interrogationId);
            List<Prescription> prescriptions = prescriptionService.list(new LambdaQueryWrapper<Prescription>()
                    .eq(Prescription::getInterrogationId, interrogationId));
            MedicalRecord medicalRecord = iMedicalRecordService.getOne(
                    new LambdaQueryWrapper<MedicalRecord>()
                            .eq(MedicalRecord::getInterrogationId,quoteinterrogation.getId())
            );
            Prescription prescription =null;
            if(!prescriptions.isEmpty()) {
                for (Prescription prescription1 : prescriptions) {
                    if (prescription1.getCallbackStatus() == null){
                        prescription = prescription1;
                        prescription.setCallbackStatus(1);
                    }else {
                        return;
                    }
                }
            }
            log.info("启程星回传prescription数据:{}",prescription);
            // 创建主对象
            YuanLiPharmaceuticalsResult result = new YuanLiPharmaceuticalsResult();
            result.setCommand("buyDrugInformation");
            result.setMsgTimestamp(String.valueOf(System.currentTimeMillis()));
            result.setSource("qichengxing");
            Person people = personService.getById(quoteinterrogation.getPersonId());
            String codeUserId = AesEncryptUtil.desEncrypt(people.getWechatId());
            codeUserId = codeUserId.substring(2);
            result.setUid(codeUserId);
            result.setVideoTime("");
            // 创建Body对象
            Familyfiles familyfiles =  familyfilesService.getById(quoteinterrogation.getFamilyfilesId());
            YuanLiPharmaceuticalsResult.Body body = new YuanLiPharmaceuticalsResult.Body();
            body.setAge("");
            body.setBirthday(null);
            body.setName(familyfiles.getName());
            body.setOrderId(interrogationId);
            body.setSex("");
            // 创建MedicRecord对象
            YuanLiPharmaceuticalsResult.MedicRecord medicRecord = new YuanLiPharmaceuticalsResult.MedicRecord();
            medicRecord.setCreateTime(String.valueOf(quoteinterrogation.getReceiveTime().getTime()));
            medicRecord.setMedicRecordId(String.valueOf(quoteinterrogation.getId()));
            // 医生信息
            ZeroyUserinfo userinfo = zeroyUserinfoService.getUserInfoByDoctorId(quoteinterrogation.getDoctorId());
            ZeroyOrganization organization = organizationService.getById(userinfo.getOrganizationId());
            YuanLiPharmaceuticalsResult.MedicRecordDoctorData doctorData = new YuanLiPharmaceuticalsResult.MedicRecordDoctorData();
            doctorData.setDept(organization.getOrganizationName());
            doctorData.setHospitalName("银川浩瀚众康互联网医院");
            doctorData.setName(userinfo.getUserName());
            doctorData.setPharmacistName("");
            medicRecord.setMedicRecordDoctorData(doctorData);
            // 问诊摘要
            YuanLiPharmaceuticalsResult.MedicRecordSummaryData summaryData = new YuanLiPharmaceuticalsResult.MedicRecordSummaryData();
            summaryData.setDiseaseDescn(medicalRecord.getHistoryOfPresentIllness());
            summaryData.setMainSuit(medicalRecord.getMainStatement());
            // 过敏史
            YuanLiPharmaceuticalsResult.Allergy allergy = new YuanLiPharmaceuticalsResult.Allergy();
            allergy.setCode("-1");
            allergy.setName(medicalRecord.getAllergyHistory());
            List<YuanLiPharmaceuticalsResult.Allergy> allergys = new ArrayList<>();
            allergys.add(allergy);
            YuanLiPharmaceuticalsResult.PastHis pastHis = new YuanLiPharmaceuticalsResult.PastHis();
            pastHis.setAllergiesHistory(allergys);
            summaryData.setPastHis(JSONObject.toJSONString(pastHis));
            summaryData.setPrescriptionUrl(null);
            summaryData.setSummary(reasonRejection);
            medicRecord.setMedicRecordSummaryData(summaryData);
            // 药品信息
            List<YuanLiPharmaceuticalsResult.Medication> medications = new ArrayList<>();
//        修改逻辑原本逻辑:根据PrescriptionList循环查询   导致一次问诊两个处方时会出现第一次处方回传一个药  第二次处方回传第一次处方加第二次处方的药
            if(ConstantUtil.PRESCRIPTION_STATUS_FINISH == prescription.getStatus()){
                List<WesternPrescriptionItem> items = westernPrescriptionItemService.list(
                        new LambdaQueryWrapper<WesternPrescriptionItem>()
                                .eq(WesternPrescriptionItem::getPrescriptionId, prescription.getId())
                );
                for (WesternPrescriptionItem cc : items) {
                    CodexQiChengXing mds = codexQiChengXingService.getAllInfoById(cc.getCodexId());
                    YuanLiPharmaceuticalsResult.Medication medication = new YuanLiPharmaceuticalsResult.Medication();
                    medication.setCount(cc.getTotalDose().intValue());
                    medication.setDrugName(mds.getChineseName());
                    medication.setDrugNo(mds.getCode());
                    medication.setRemark(cc.getUseFrequency()+cc.getWayTo());
                    Boolean boolValue = mds.getIsPrescription();
                    Integer intValue = boolValue != null ? (boolValue ? 1 : 0) : null;
                    medication.setRx(intValue);
                    medication.setSpec(mds.getSpec());
                    medications.add(medication);
                }
            }

            medicRecord.setMedications(medications);

            List<YuanLiPharmaceuticalsResult.MedicRecord> medicRecords = new ArrayList<>();
            medicRecords.add(medicRecord);
            // 加入 medicRecords 列表
            body.setMedicrecords(medicRecords);

            // 设置 body 到主对象
            result.setBody(body);

            log.info("请求参数: " + JSON.toJSONString(result));
            JSONObject response = null;
            //补充业务系统相关回调信息
            try {
                response = HttpUtil.post(qcxBusinessSystemHost, JSON.toJSONString(result));
                log.info("数据集返回：{}", response);
            } catch (Exception e) {
                log.error("请求启程星业务系统返回错误，问诊id:{}", interrogationId, e);
            } finally {
                // 保存请求日志，单独捕获异常
                try {
                    requestLogService.saveJdWz(qcxBusinessSystemHost, 
                        JSON.toJSONString(result), 
                        response == null ? "" : response.toJSONString(), 
                        true);
                } catch (Exception e) {
                    log.error("保存请求日志失败，问诊id:{}", interrogationId, e);
                }
                
                // 更新处方状态，增加 null 检查和异常捕获
                if (prescription != null) {
                    try {
                        prescriptionService.updateById(prescription);
                    } catch (Exception e) {
                        log.error("更新处方状态失败，问诊id:{}，处方id:{}", 
                            interrogationId, prescription.getId(), e);
                    }
                } else {
                    log.warn("处方对象为空，无法更新状态，问诊id:{}", interrogationId);
                }
            }
        } catch (Exception e) {
            log.error("启程星问诊结束强制同步回传异常，问诊ID：{}", interrogationId, e);
        }
    }


    @Override
    public void yhzjTheForcesynchronousConsultation(String interrogationId,String prescriptionId)  {
        QuoteInterrogation quoteinterrogation = quoteinterrogationService.getById(interrogationId);
        Prescription prescription = prescriptionService.getById(prescriptionId);
        MedicalRecord medicalRecord = iMedicalRecordService.getOne(
                new LambdaQueryWrapper<MedicalRecord>()
                        .eq(MedicalRecord::getInterrogationId,quoteinterrogation.getId())
        );
        // 创建主对象
        YuanLiPharmaceuticalsResult result = new YuanLiPharmaceuticalsResult();
        result.setCommand("buyDrugInformation");
        result.setMsgTimestamp(String.valueOf(System.currentTimeMillis()));
        result.setSource("yihuzhijia");
        result.setThirdPartyId(quoteinterrogation.getThirdPartyId());
        Person people = personService.getById(quoteinterrogation.getPersonId());
        String codeUserId = AesEncryptUtil.desEncrypt(people.getWechatId());
        codeUserId = codeUserId.substring(2);
        result.setUid(codeUserId);
        Date createTime = prescription.getCreateTime();
        Date reviewTime = prescription.getReviewTime();
        long diffMillis = 0;
        if (prescription.getReviewTime() == null){
            diffMillis = System.currentTimeMillis() - createTime.getTime();
        }else {
            diffMillis = reviewTime.getTime() - createTime.getTime();
        }
        long diffSeconds = diffMillis / 1000;
        String diffStr = String.valueOf(diffSeconds);
        result.setVideoTime(diffStr);

        // 创建Body对象
        Familyfiles familyfiles =  familyfilesService.getById(quoteinterrogation.getFamilyfilesId());
        YuanLiPharmaceuticalsResult.Body body = new YuanLiPharmaceuticalsResult.Body();
        body.setAge("");
        body.setBirthday(null);
        body.setName(familyfiles.getName());
        body.setOrderId(interrogationId);
        body.setSex("");

        // 创建MedicRecord对象
        YuanLiPharmaceuticalsResult.MedicRecord medicRecord = new YuanLiPharmaceuticalsResult.MedicRecord();
        medicRecord.setCreateTime(String.valueOf(quoteinterrogation.getReceiveTime().getTime()));
        medicRecord.setMedicRecordId(String.valueOf(quoteinterrogation.getId()));

        // 医生信息
        ZeroyUserinfo userinfo = zeroyUserinfoService.getUserInfoByDoctorId(quoteinterrogation.getDoctorId());
        ZeroyOrganization organization = organizationService.getById(userinfo.getOrganizationId());
        YuanLiPharmaceuticalsResult.MedicRecordDoctorData doctorData = new YuanLiPharmaceuticalsResult.MedicRecordDoctorData();
        doctorData.setDept(organization.getOrganizationName());
        doctorData.setHospitalName("银川浩瀚众康互联网医院");
        doctorData.setName(userinfo.getUserName());
        ZeroyUserinfo userinfoFh = zeroyUserinfoService.getUserInfoByDoctorId(prescription.getReviewDoctorId());
        if (userinfoFh == null){
            doctorData.setPharmacistName("");
        }else {
            doctorData.setPharmacistName(userinfoFh.getUserName());
        }
        medicRecord.setMedicRecordDoctorData(doctorData);

        // 问诊摘要
        YuanLiPharmaceuticalsResult.MedicRecordSummaryData summaryData = new YuanLiPharmaceuticalsResult.MedicRecordSummaryData();
        summaryData.setDiseaseDescn(medicalRecord.getHistoryOfPresentIllness());
        summaryData.setMainSuit(medicalRecord.getMainStatement());

        // 过敏史
        YuanLiPharmaceuticalsResult.Allergy allergy = new YuanLiPharmaceuticalsResult.Allergy();
        allergy.setCode("-1");
        allergy.setName(medicalRecord.getAllergyHistory());
        List<YuanLiPharmaceuticalsResult.Allergy> allergys = new ArrayList<>();
        allergys.add(allergy);
        YuanLiPharmaceuticalsResult.PastHis pastHis = new YuanLiPharmaceuticalsResult.PastHis();
        pastHis.setAllergiesHistory(allergys);
        summaryData.setPastHis(JSONObject.toJSONString(pastHis));

        summaryData.setPrescriptionUrl(prescription.getPdfPath());

        if (prescription.getStatus().equals(ConstantUtil.PRESCRIPTION_STATUS_REFUSE)){
            summaryData.setSummary(prescription.getRemark());
        }else {
            summaryData.setSummary(medicalRecord.getSuggest());
        }
        medicRecord.setMedicRecordSummaryData(summaryData);

        // 药品信息
        List<YuanLiPharmaceuticalsResult.Medication> medications = new ArrayList<>();

        if(ConstantUtil.PRESCRIPTION_STATUS_FINISH == prescription.getStatus()){
            List<WesternPrescriptionItem> items = westernPrescriptionItemService.list(
                    new LambdaQueryWrapper<WesternPrescriptionItem>()
                            .eq(WesternPrescriptionItem::getPrescriptionId, prescription.getId())
            );
            for (WesternPrescriptionItem cc : items) {
                log.info("cc:{}",cc.getCodexId());
                YuanLiPharmaceuticalsResult.Medication medication = new YuanLiPharmaceuticalsResult.Medication();
                if (prescription.getMedicalSource() == CodexBase.SOURCE_QIANBS) {
                    CodexQianbs mds = codexQianbsService.getAllInfoById(cc.getCodexId());
                    log.info("mds:{}",mds);
                    medication.setCount(cc.getTotalDose().intValue());
                    medication.setDrugName(mds.getChineseName());
                    medication.setDrugNo(mds.getCode());
                    medication.setRemark(cc.getUseFrequency()+cc.getWayTo());
                    Boolean boolValue = mds.getIsPrescription();
                    Integer intValue = boolValue != null ? (boolValue ? 1 : 0) : null;
                    medication.setRx(intValue);
                    medication.setSpec(mds.getSpec());
                    medication.setSellingPrice(mds.getPrice());
                } else if (prescription.getMedicalSource() == CodexBase.SOURCE_WEIBAO) {
                    CodexWeibao mds = codexWeibaoService.getAllInfoById(cc.getCodexId());
                    log.info("mds:{}",mds);
                    medication.setCount(cc.getTotalDose().intValue());
                    medication.setDrugName(mds.getChineseName());
                    medication.setDrugNo(String.valueOf(mds.getId()));
                    medication.setRemark(cc.getUseFrequency()+cc.getWayTo());
                    Boolean boolValue = mds.getIsPrescription();
                    Integer intValue = boolValue != null ? (boolValue ? 1 : 0) : null;
                    medication.setRx(intValue);
                    medication.setSpec(mds.getSpec());
                    medication.setSellingPrice(mds.getPrice());
                } else if (prescription.getMedicalSource() == CodexBase.SOURCE_YF) {
                    CodexYf mds = codexYfService.getAllInfoById(cc.getCodexId());
                    log.info("mds:{}",mds);
                    medication.setCount(cc.getTotalDose().intValue());
                    medication.setDrugName(mds.getChineseName());
                    medication.setDrugNo(mds.getCode());
                    medication.setRemark(cc.getUseFrequency()+cc.getWayTo());
                    Boolean boolValue = mds.getIsPrescription();
                    Integer intValue = boolValue != null ? (boolValue ? 1 : 0) : null;
                    medication.setRx(intValue);
                    medication.setSpec(mds.getSpec());
                    medication.setSellingPrice(mds.getPrice());
                } else if (prescription.getMedicalSource() == CodexBase.SOURCE_YAOFANGWANG) {
                    CodexYaoFangWang mds = codexYaoFangWangService.getAllInfoById(cc.getCodexId());
                    log.info("mds:{}",mds);
                    medication.setCount(cc.getTotalDose().intValue());
                    medication.setDrugName(mds.getChineseName());
                    medication.setDrugNo(mds.getCode());
                    medication.setRemark(cc.getUseFrequency()+cc.getWayTo());
                    Boolean boolValue = mds.getIsPrescription();
                    Integer intValue = boolValue != null ? (boolValue ? 1 : 0) : null;
                    medication.setRx(intValue);
                    medication.setSpec(mds.getSpec());
                    medication.setSellingPrice(mds.getPrice());
                }
                medications.add(medication);
            }
        }
        medicRecord.setMedications(medications);

        List<YuanLiPharmaceuticalsResult.MedicRecord> medicRecords = new ArrayList<>();
        medicRecords.add(medicRecord);
        // 加入 medicRecords 列表
        body.setMedicrecords(medicRecords);

        // 设置 body 到主对象
        result.setBody(body);

        log.info("请求参数: " + JSON.toJSONString(result));
        JSONObject response = null;
        //补充业务系统相关回调信息
        try {
            response = HttpUtil.post(yhzjBusinessSystemHost, JSON.toJSONString(result));
            log.info("数据集返回：{}",response);
        } catch (Exception e){
            log.error("请求医护之家业务系统返回错误：{}",e.getMessage());
        } finally {
            requestLogService.saveJdWz(yhzjBusinessSystemHost, JSON.toJSONString(result), response == null ? "" : response.toJSONString(), true);
        }
    }


    @Override
    public void yhzjTheForcesynchronousConsultationOver(String interrogationId,String reasonRejection)  {
        QuoteInterrogation quoteinterrogation = quoteinterrogationService.getById(interrogationId);
        List<Prescription> prescriptions = prescriptionService.list(new LambdaQueryWrapper<Prescription>()
                .eq(Prescription::getInterrogationId, interrogationId));
        MedicalRecord medicalRecord = iMedicalRecordService.getOne(
                new LambdaQueryWrapper<MedicalRecord>()
                        .eq(MedicalRecord::getInterrogationId,quoteinterrogation.getId())
        );
        Prescription prescription =null;
        if(prescriptions.size() > 0 ) {
            prescription = prescriptions.get(0);
        }
        // 创建主对象
        YuanLiPharmaceuticalsResult result = new YuanLiPharmaceuticalsResult();
        result.setCommand("buyDrugInformation");
        result.setMsgTimestamp(String.valueOf(System.currentTimeMillis()));
        result.setSource("yihuzhijia");
        result.setThirdPartyId(quoteinterrogation.getThirdPartyId());
        Person people = personService.getById(quoteinterrogation.getPersonId());
        String codeUserId = AesEncryptUtil.desEncrypt(people.getWechatId());
        codeUserId = codeUserId.substring(2);
        result.setUid(codeUserId);
        result.setVideoTime("");
        // 创建Body对象
        Familyfiles familyfiles =  familyfilesService.getById(quoteinterrogation.getFamilyfilesId());
        YuanLiPharmaceuticalsResult.Body body = new YuanLiPharmaceuticalsResult.Body();
        body.setAge("");
        body.setBirthday(null);
        body.setName(familyfiles.getName());
        body.setOrderId(interrogationId);
        body.setSex("");
        // 创建MedicRecord对象
        YuanLiPharmaceuticalsResult.MedicRecord medicRecord = new YuanLiPharmaceuticalsResult.MedicRecord();
        medicRecord.setCreateTime(String.valueOf(quoteinterrogation.getReceiveTime().getTime()));
        medicRecord.setMedicRecordId(String.valueOf(quoteinterrogation.getId()));
        // 医生信息
        ZeroyUserinfo userinfo = zeroyUserinfoService.getUserInfoByDoctorId(quoteinterrogation.getDoctorId());
        ZeroyOrganization organization = organizationService.getById(userinfo.getOrganizationId());
        YuanLiPharmaceuticalsResult.MedicRecordDoctorData doctorData = new YuanLiPharmaceuticalsResult.MedicRecordDoctorData();
        doctorData.setDept(organization.getOrganizationName());
        doctorData.setHospitalName("银川浩瀚众康互联网医院");
        doctorData.setName(userinfo.getUserName());
        doctorData.setPharmacistName("");
        medicRecord.setMedicRecordDoctorData(doctorData);
        // 问诊摘要
        YuanLiPharmaceuticalsResult.MedicRecordSummaryData summaryData = new YuanLiPharmaceuticalsResult.MedicRecordSummaryData();
        summaryData.setDiseaseDescn(medicalRecord.getHistoryOfPresentIllness());
        summaryData.setMainSuit(medicalRecord.getMainStatement());
        // 过敏史
        YuanLiPharmaceuticalsResult.Allergy allergy = new YuanLiPharmaceuticalsResult.Allergy();
        allergy.setCode("-1");
        allergy.setName(medicalRecord.getAllergyHistory());
        List<YuanLiPharmaceuticalsResult.Allergy> allergys = new ArrayList<>();
        allergys.add(allergy);
        YuanLiPharmaceuticalsResult.PastHis pastHis = new YuanLiPharmaceuticalsResult.PastHis();
        pastHis.setAllergiesHistory(allergys);
        summaryData.setPastHis(JSONObject.toJSONString(pastHis));
        summaryData.setPrescriptionUrl(null);
        summaryData.setSummary(reasonRejection);
        medicRecord.setMedicRecordSummaryData(summaryData);
        // 药品信息
        // 药品信息
        List<YuanLiPharmaceuticalsResult.Medication> medications = new ArrayList<>();
        for (Prescription prescription1 : prescriptions) {
            if(ConstantUtil.PRESCRIPTION_STATUS_FINISH == prescription1.getStatus()){
                List<WesternPrescriptionItem> items = westernPrescriptionItemService.list(
                        new LambdaQueryWrapper<WesternPrescriptionItem>()
                                .eq(WesternPrescriptionItem::getPrescriptionId, prescription1.getId())
                );
                for (WesternPrescriptionItem cc : items) {
                    log.info("cc:{}",cc.getCodexId());
                    YuanLiPharmaceuticalsResult.Medication medication = new YuanLiPharmaceuticalsResult.Medication();
                    if (prescription.getMedicalSource() == CodexBase.SOURCE_QIANBS) {
                        CodexQianbs mds = codexQianbsService.getAllInfoById(cc.getCodexId());
                        log.info("mds:{}",mds);
                        medication.setCount(cc.getTotalDose().intValue());
                        medication.setDrugName(mds.getChineseName());
                        medication.setDrugNo(mds.getCode());
                        medication.setRemark(cc.getUseFrequency()+cc.getWayTo());
                        Boolean boolValue = mds.getIsPrescription();
                        Integer intValue = boolValue != null ? (boolValue ? 1 : 0) : null;
                        medication.setRx(intValue);
                        medication.setSpec(mds.getSpec());
                        medication.setSellingPrice(mds.getPrice());
                    } else if (prescription.getMedicalSource() == CodexBase.SOURCE_WEIBAO) {
                        CodexWeibao mds = codexWeibaoService.getAllInfoById(cc.getCodexId());
                        log.info("mds:{}",mds);
                        medication.setCount(cc.getTotalDose().intValue());
                        medication.setDrugName(mds.getChineseName());
                        medication.setDrugNo(String.valueOf(mds.getId()));
                        medication.setRemark(cc.getUseFrequency()+cc.getWayTo());
                        Boolean boolValue = mds.getIsPrescription();
                        Integer intValue = boolValue != null ? (boolValue ? 1 : 0) : null;
                        medication.setRx(intValue);
                        medication.setSpec(mds.getSpec());
                        medication.setSellingPrice(mds.getPrice());
                    } else if (prescription.getMedicalSource() == CodexBase.SOURCE_YF) {
                        CodexYf mds = codexYfService.getAllInfoById(cc.getCodexId());
                        log.info("mds:{}",mds);
                        medication.setCount(cc.getTotalDose().intValue());
                        medication.setDrugName(mds.getChineseName());
                        medication.setDrugNo(mds.getCode());
                        medication.setRemark(cc.getUseFrequency()+cc.getWayTo());
                        Boolean boolValue = mds.getIsPrescription();
                        Integer intValue = boolValue != null ? (boolValue ? 1 : 0) : null;
                        medication.setRx(intValue);
                        medication.setSpec(mds.getSpec());
                        medication.setSellingPrice(mds.getPrice());
                    } else if (prescription.getMedicalSource() == CodexBase.SOURCE_YAOFANGWANG) {
                        CodexYaoFangWang mds = codexYaoFangWangService.getAllInfoById(cc.getCodexId());
                        log.info("mds:{}",mds);
                        medication.setCount(cc.getTotalDose().intValue());
                        medication.setDrugName(mds.getChineseName());
                        medication.setDrugNo(mds.getCode());
                        medication.setRemark(cc.getUseFrequency()+cc.getWayTo());
                        Boolean boolValue = mds.getIsPrescription();
                        Integer intValue = boolValue != null ? (boolValue ? 1 : 0) : null;
                        medication.setRx(intValue);
                        medication.setSpec(mds.getSpec());
                        medication.setSellingPrice(mds.getPrice());
                    }
                    medications.add(medication);
                }
            }
        }
        medicRecord.setMedications(medications);

        List<YuanLiPharmaceuticalsResult.MedicRecord> medicRecords = new ArrayList<>();
        medicRecords.add(medicRecord);
        // 加入 medicRecords 列表
        body.setMedicrecords(medicRecords);

        // 设置 body 到主对象
        result.setBody(body);

        log.info("请求参数: " + JSON.toJSONString(result));
        JSONObject response = null;
        //补充业务系统相关回调信息
        try {
            response = HttpUtil.post(yhzjBusinessSystemHost, JSON.toJSONString(result));
            log.info("数据集返回：{}",response);
        } catch (Exception e){
            log.error("请求医护之家业务系统返回错误：{}",e.getMessage());
        } finally {
            requestLogService.saveJdWz(yhzjBusinessSystemHost, JSON.toJSONString(result), response == null ? "" : response.toJSONString(), true);
        }
    }
}
