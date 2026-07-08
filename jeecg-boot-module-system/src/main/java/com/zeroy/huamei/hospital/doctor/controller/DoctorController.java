package com.zeroy.huamei.hospital.doctor.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.zeroy.huamei.common.huaweiyun.bos.template.HuaweiyunBOSTemplate;
import com.zeroy.huamei.common.wx.WeChatBizType;
import com.zeroy.huamei.common.wx.WechatUtils;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.resp.SynchronousConsultationResult;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.codex.entity.CodexWeibao;
import com.zeroy.huamei.hospital.codex.entity.CodexWeibaoTemp;
import com.zeroy.huamei.hospital.codex.service.ICodexJingDongWzService;
import com.zeroy.huamei.hospital.codex.service.ICodexWeibaoTempService;
import com.zeroy.huamei.hospital.common.service.QuoteInterrogationService;
import com.zeroy.huamei.hospital.doctor.dto.ChinesePrescriptionDTO;
import com.zeroy.huamei.hospital.doctor.dto.SignatureDTO;
import com.zeroy.huamei.hospital.doctor.entity.ApplyCase;
import com.zeroy.huamei.hospital.doctor.entity.Recipe;
import com.zeroy.huamei.hospital.doctor.entity.SubmitCase;
import com.zeroy.huamei.hospital.doctor.query.DoctorListQuery;
import com.zeroy.huamei.hospital.doctor.query.IcdQuery;
import com.zeroy.huamei.hospital.doctor.service.DoctorService;
import com.zeroy.huamei.hospital.doctor.service.IDoctorRegisterFileService;
import com.zeroy.huamei.hospital.doctor.service.MedicinalService;
import com.zeroy.huamei.hospital.doctor.vo.MedicinalVO;
import com.zeroy.huamei.hospital.medicalRecord.dto.MedicalRecordDTO;
import com.zeroy.huamei.hospital.medicalRecord.entity.MedicalRecord;
import com.zeroy.huamei.hospital.medicalRecord.service.IMedicalRecordService;
import com.zeroy.huamei.hospital.patient.service.WeChatPayService;
import com.zeroy.huamei.hospital.prescription.dto.CaseRemarkDTO;
import com.zeroy.huamei.hospital.prscriptionauditopinion.entity.Prscriptionauditopinion;
import com.zeroy.huamei.hospital.prscriptionauditopinion.service.IPrscriptionauditopinionService;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.AnswerInfo;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
import com.zeroy.huamei.hospital.quoteinterrogation.vo.QuoteInterrogationDoctorCardVO;
import com.zeroy.huamei.hospital.rpc.webao.WeiBaoClient;
import com.zeroy.huamei.hospital.sign.entity.Cert;
import com.zeroy.huamei.hospital.sign.service.ICertService;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.ZeroyDoctor;
import com.zeroy.huamei.hospital.zeroyDoctor.service.IDoctorService;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.FaceComparerHelper;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.LoginUserHelper;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import com.zeroy.huamei.shop.entity.ShopOrder;
import com.zeroy.huamei.shop.service.IShopOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.util.JwtUtil;
import org.jeecg.common.util.RedisUtil;
import org.jeecg.common.util.oConvertUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.validation.ValidationException;
import java.util.Date;
import java.util.List;

/**
 * 医生端相关处理接口
 *
 * @author Zeroy
 */
@RestController
@RequestMapping("/doctor")
@Slf4j
@RequiredArgsConstructor
public class DoctorController {

    private final IDoctorService zeroyDoctorService;
    private final DoctorService doctorService;
    private final QuoteInterrogationService quoteinterrogationService;
    private final IQuoteInterrogationService interrogationService;
    private final IZeroyUserinfoService zeroyUserinfoService;
    private final IPrscriptionauditopinionService prscriptionauditopinionService;
    private final ICertService certService;
    private final IDoctorRegisterFileService fileService;
    private final WeiBaoClient weiBaoClient;
    private final ICodexWeibaoTempService codexWeibaoTempService;
    private final MedicinalService medicinalService;
    private final IMedicalRecordService iMedicalRecordService;
    private final ICodexJingDongWzService iCodexJingDongWzService;
    private final RedisUtil redisUtil;
    private final IQuoteInterrogationService quoteInterrogationService;
    @Autowired
    private HuaweiyunBOSTemplate huaweiyunBOSTemplate;

    @Value("${suzhouAi.apiKey}")
    private String suzhouApiKey = "71D3E5C723EE22CF807266490FBB60D307E46F98A04D4FAE717F5E673E371B975A76830BC2187ED633CD5208E6CB08AF";

    @Value("${suzhouAi.url}")
    private String suzhouAiUrl = "https://tmedapi.ehealthnow.net/search/zy-replica";

    /**
     * 获取医生详情信息
     *
     * @param req
     * @return
     */
    @GetMapping(value = "/getDoctorDetails")
    public Result<?> getDoctorDetails(HttpServletRequest req) {
        String phone = JwtUtil.getUserNameByToken(req);
        return doctorService.getDoctorDetails(phone);
    }

    /**
     * 根据问诊ID查询填写的上次问诊信息
     */
    @GetMapping(value = "/getLastConsultationById")
    public Result<?> getLastConsultationById(@RequestParam("id")Long id) {
        return doctorService.getLastConsultationById(id);
    }

    /**
     * 医生忘记密码发送短信验证码
     * @return
     */
    @RequestMapping("/regSendSMS")
    public Result<?> regSendSMS(@RequestParam("phone") String phone){
        String back = doctorService.regSendSMS(phone);
        if(!"ok".equals(back)) {
            return Result.error( back);
        }
        return Result.OK("发送成功");
    }

    @RequestMapping("/updateDoctorPwd")
    public Result<?> updateDoctorPwd(@RequestParam(value = "phone")String phone,
                                     @RequestParam(value = "password")String password,
                                     @RequestParam(value = "vcode") String vcode,
                                     @RequestParam(value = "checkKey") String checkKey){
        String back = doctorService.updateDoctorPwd(phone, password, vcode, checkKey);
        if(!"ok".equals(back)) {
            return Result.error(back);
        }
        return Result.OK("修改成功");
    }

    /**
     * 医生忘记CA密码发送短信验证码
     * @return
     */
    @RequestMapping("/regCaSendSMS")
    public Result<?> regCaSendSMS(@RequestParam("phone") String phone){
        return doctorService.regCaSendSMS(phone);
    }

    /**
     * 医生忘记CA密码发送短信验证码提交检验
     * @return
     */
    @RequestMapping("/checkPwdCa")
    public Result<?> checkPwdCa(@RequestParam(value = "phone")String phone,
                                @RequestParam(value = "vcode") String vcode){
        return doctorService.checkPwdCa(phone, vcode);
    }

    /**
     * 前端搜索诊断内容
     *
     * @param search
     * @return
     */
    @GetMapping(value = "/getIcdByText")
    public Result<?> getIcdByText(@RequestParam(value = "search") String search) {
        if (StringUtils.isBlank(search))
            return Result.error("参数错误");
        return doctorService.getIcdByText(search);
    }

    /**
     * 前端搜索诊断内容
     */
    @PostMapping(value = "/getIcdByDisease")
    public Result<?> getIcdByText(@RequestBody IcdQuery query) {
        if (StringUtils.isBlank(query.getSearch())
                || query.getQuoteInterrogationId() == null
                || query.getDisease() == null
                || query.getDisease().size() == 0) {
            return Result.error("参数错误");
        }
        return doctorService.getIcdByDisease(query.getSearch(), query.getQuoteInterrogationId(), query.getDisease());
    }

    /**
     * 前端搜索证型内容
     *
     * @param search
     * @param req
     * @return
     */
    @GetMapping(value = "/getSyndromeByText")
    public Result<?> getSyndromeByText(@RequestParam(value = "search") String search, HttpServletRequest req) {
        if (StringUtils.isBlank(search))
            return Result.error("参数错误");
        return doctorService.getSyndromeByText(search, req);
    }


    @PostMapping(value = "/updateDoctorInfo")
    public Result<?> updateDoctorInfo(ZeroyDoctor doctor, HttpServletRequest req) {
        if (null == doctor)
            return Result.error("参数错误");
        String phone = JwtUtil.getUserNameByToken(req);
        ZeroyDoctor oldDoctor = zeroyDoctorService.getByPhone(phone);
        if (null == oldDoctor)
            return Result.error("参数错误");
        oldDoctor.setBriefIntroduction(doctor.getBriefIntroduction());
        oldDoctor.setSpecialty(doctor.getSpecialty());
        oldDoctor.setAvatar(doctor.getAvatar());
        zeroyDoctorService.updateById(oldDoctor);
        return Result.OK("保存成功");
    }

    /**
     * 获取本医院未接诊的免费问诊列表
     *
     * @param page
     * @param pageSize
     * @param req
     * @return
     */
    @GetMapping(value = "/getInterrogations")
    public Result<?> getInterrogations(int page, int pageSize, HttpServletRequest req) {
        String phone = JwtUtil.getUserNameByToken(req);
        return interrogationService.getInterrogations(page, pageSize, phone);
    }

    /**
     * 待审核和已经审核的处方列表
     *
     * @param status 1已提交未审核2.已审核 3.已拒绝 0.全部
     * @param req
     * @return
     */
    @GetMapping(value = "/getCaseUnreviewedList")
    public Result<?> getCaseUnreviewedList(Integer status, HttpServletRequest req) {
        String phone = JwtUtil.getUserNameByToken(req);
        return doctorService.getCaseUnreviewedList(phone, status);
    }

    /**
     * 已完成已拒绝处方列表
     *
     * @param status 1已提交未审核2.已审核 3.已拒绝 0.全部
     * @param req
     * @return
     */
    @GetMapping(value = "/getCaseUnreviewedViewList")
    public Result<?> getCaseUnreviewedViewList(int page, int pageSize, Integer status, HttpServletRequest req) {
        String phone = JwtUtil.getUserNameByToken(req);
        return doctorService.getCaseUnreviewedViewList(page, pageSize, phone, status);
    }


    /**
     * 待审核和已经审核的处方列表
     *
     * @param status 1已提交未审核2.已审核 3.已拒绝 0.全部
     * @param req
     * @return
     */
    @GetMapping(value = "/getCaseUnreviewedCount")
    public Result<?> getCaseUnreviewedCount( HttpServletRequest req) {
        String phone = JwtUtil.getUserNameByToken(req);
        return doctorService.getCaseUnreviewedCount(phone);
    }

    /**
     * 药师审方
     *
     * @param applyInfo
     * @return
     */
    @PostMapping(value = "/applyCaseInfo")
    public Result<?> applyCaseInfo(@RequestBody ApplyCase applyInfo, HttpServletRequest req) throws Exception {
        String phone = JwtUtil.getUserNameByToken(req);
        return doctorService.applyCaseInfo(applyInfo, phone);
    }

    /**
     * 药师复核
     *
     * @param applyInfo
     * @return
     */
    @PostMapping(value = "/reApplyCaseInfo")
    public Result<?> reApplyCaseInfo(@RequestBody ApplyCase applyInfo, HttpServletRequest req) throws Exception {
        String phone = JwtUtil.getUserNameByToken(req);
        return doctorService.reApplyCaseInfo(applyInfo, phone);
    }

    /**
     * 药师审方-强制更新状态
     *
     * @param applyInfo
     * @return
     */
    @PostMapping(value = "/applyCaseInfoCompulsion")
    public Result<?> applyCaseInfoCompulsion(@RequestBody ApplyCase applyInfo, HttpServletRequest req){
        String phone = JwtUtil.getUserNameByToken(req);
        return doctorService.applyCaseInfoCompulsion(applyInfo, phone);
    }

    /**
     * 药师复核-强制更新状态
     *
     * @param applyInfo
     * @return
     */
    @PostMapping(value = "/reApplyCaseInfoCompulsion")
    public Result<?> reApplyCaseInfoCompulsion(@RequestBody ApplyCase applyInfo, HttpServletRequest req){
        String phone = JwtUtil.getUserNameByToken(req);
        return doctorService.reApplyCaseInfoCompulsion(applyInfo, phone);
    }

    /**
     * 查询医生的所有处方
     *
     * @param req
     * @return
     */
    @GetMapping(value = "/getCaseList")
    public Result<?> getCaseList(@RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
                                 @RequestParam(value = "pageSize", defaultValue = "30") Integer pageSize,
                                 HttpServletRequest req) {
        String phone = JwtUtil.getUserNameByToken(req);
        return doctorService.getCasList(pageNo,pageSize,phone);
    }

    /**
     * 今日接诊，累计接诊，审核状态 等各业务数据的数字
     *
     * @param req
     * @return
     */
    @GetMapping(value = "/getAllStatusOfDoctor")
    public Result<?> getAllStatusOfDoctor(HttpServletRequest req) {
        String phone = JwtUtil.getUserNameByToken(req);
        return doctorService.getAllStatusOfDoctor(phone);
    }

    @PostMapping(value = "/verifyLogin")
    public Result<?> verifyLogin(@RequestBody @Validated LoginUserHelper loginUser, BindingResult result) throws ValidationException {
        if (result.hasErrors()) {
            throw new ValidationException(result.getFieldError().getDefaultMessage());
        }
        return doctorService.verifyLogin(loginUser);
    }

    @PostMapping(value = "/login")
    public Result<?> login(@RequestBody @Validated LoginUserHelper loginUser, BindingResult result) throws ValidationException {
        if (result.hasErrors()) {
            throw new ValidationException(result.getFieldError().getDefaultMessage());
        }
        return doctorService.login(loginUser);
    }

    /**
     * 获取问诊列表
     *
     * @param page
     * @param pageSize
     * @param type
     * @param req
     * @return
     */
    @GetMapping(value = "/getInquriesList")
    public Result<?> getInquriesList(int page, int pageSize, Integer type, HttpServletRequest req) {
        String phone = JwtUtil.getUserNameByToken(req);
        return doctorService.getInquriesList(page, pageSize, type, phone);
    }

    /**
     * 获取问诊详情
     */
    @GetMapping(value = "/getInquriesDetail")
    public Result<?> getInquriesDetail(@RequestParam("id") Long id) {
        return doctorService.getInquriesDetail(id);
    }

    /**
     * 获取问诊的回复数据
     *
     * @param id
     * @param req
     * @return
     */
    @GetMapping(value = "/getInquryAnswersNumber")
    public Result<?> getInquryAnswersNumber(@RequestParam("id") Long id, HttpServletRequest req) {
        String phone = JwtUtil.getUserNameByToken(req);
        return doctorService.getInquryAnswersNumber(id, phone);
    }

    /**
     * 回复图文问诊等消息
     *
     * @param answer
     * @param req
     * @return
     */
    @PostMapping(value = "/replayInquriy")
    public Result<?> replayInquriy(AnswerInfo answer, HttpServletRequest req) {
        String phone = JwtUtil.getUserNameByToken(req);
        return doctorService.replayInquriy(answer, phone);
    }

    @PostMapping(value = "/loginOut")
    public Result<?> loginOut(HttpServletRequest req) {
        String phone = JwtUtil.getUserNameByToken(req);
        return doctorService.loginOut(phone);
    }

    @GetMapping(value = "/jingdongDispatches")
    public Result<?> jingdongDispatches(@RequestParam("dispatchesStatus") Integer dispatchesStatus, HttpServletRequest req) {
        String phone = JwtUtil.getUserNameByToken(req);
        return doctorService.jingdongDispatches(phone,dispatchesStatus);
    }

    /**
     * 获取医生评价
     */
    @GetMapping(value = "/getEvaluationByDoctor")
    public Result<?> getEvaluationByDoctor(HttpServletRequest req) {
        String phone = JwtUtil.getUserNameByToken(req);
        return doctorService.getEvaluationByDoctor(phone);
    }

    /**
     * 获取CA签章
     */
    @GetMapping(value = "/getCACertificate")
    public Result<?> getCACertificate(HttpServletRequest req) {
        String phone = JwtUtil.getUserNameByToken(req);
        return doctorService.getCACertificate(phone);
    }

    @PostMapping(value = "/submitCase")
    public Result<?> submitCase(@RequestBody SubmitCase submitCase) {
        if (null == submitCase.getInterrogationId()
                || submitCase.getPrescriptionIds() == null
                || submitCase.getPrescriptionIds().size() == 0) {
            return Result.error("参数错误");
        }
        return doctorService.submitCase(submitCase);
    }

    //医生提交处方强制更新状态
    @PostMapping(value = "/submitCaseCompulsion")
    public Result<?> submitCaseCompulsion(@RequestBody SubmitCase submitCase) {
        if (null == submitCase.getInterrogationId()
                || submitCase.getPrescriptionIds() == null
                || submitCase.getPrescriptionIds().size() == 0) {
            return Result.error("参数错误");
        }
        return doctorService.submitCaseCompulsion(submitCase);
    }

    //京东非药品病例提交
    @PostMapping(value = "/jdFYMedicalFileId")
    public Result<?> jdFYMedicalFileId(@RequestBody SubmitCase submitCase) throws Exception {
        if (null == submitCase.getInterrogationId()) {
            return Result.error("参数错误");
        }
        log.info("京东非药品病例提交:{}",submitCase.getInterrogationId());
        String redisKey = "jdFYMedicalFileId" + submitCase.getInterrogationId();
        if (!redisUtil.getLock(redisKey, 600)) {
            return Result.error("该病例已提交，勿重复提交！");
        }
        log.info("京东非药品病例提交加锁后:{}",submitCase.getInterrogationId());
        Result<?>  result = iMedicalRecordService.getJDFYMedicalFileId(submitCase.getInterrogationId());
        log.info("京东问诊回调病例生成:{}",submitCase.getInterrogationId());
        iCodexJingDongWzService.synchronousConsultation(String.valueOf(submitCase.getInterrogationId()), SynchronousConsultationResult.RESULT_STATUE_4);
        log.info("京东问诊回调病例生成自动结束问诊:{}",submitCase.getInterrogationId());
        QuoteInterrogation quoteInterrogation = quoteInterrogationService.getById(submitCase.getInterrogationId());
        ZeroyDoctor zeroyDoctor = doctorService.getById(quoteInterrogation.getDoctorId());
        ZeroyUserinfo zeroyUserinfo = zeroyUserinfoService.getById(zeroyDoctor.getUserId());
        quoteinterrogationService.over(Long.valueOf(submitCase.getInterrogationId()), zeroyUserinfo.getTelephone(),null);
        return result;
    }


    /**
     * 获取处方详情
     */
    @GetMapping(value = "/getWestPrescriptionDetail")
    public Result<?> getWestPrescriptionDetail(@RequestParam(value = "interrogationId", required = false) Long interrogationId,
                                               @RequestParam(value = "prescriptionId",required = false) Long prescriptionId) {
        return doctorService.getWestPrescriptionDetail(interrogationId, prescriptionId);
    }

    /**
     * 获取处方详情
     */
    @GetMapping(value = "/getChinesePrescriptionDetail")
    public Result<?> getChinesePrescriptionDetail(@RequestParam(value = "prescriptionId") Long prescriptionId) {
        return doctorService.getChinesePrescriptionDetail(prescriptionId);
    }

    /**
     * 拒绝接诊
     *
     * @param id
     * @param req
     * @return
     */
    @GetMapping(value = "/refuseInterrogation")
    public Result<?> refuseInterrogation(Long id, HttpServletRequest req) {
        if (id==null){
            return Result.error("参数错误");
        }
        String phone = JwtUtil.getUserNameByToken(req);
        return quoteinterrogationService.refuse(id, phone);
    }

    /**
     * 确认接诊
     */
    @PostMapping(value = "/acceptInterrogation")
    public Result<?> acceptInterrogation(@RequestBody QuoteInterrogation quoteInterrogation, HttpServletRequest req) {
        if (quoteInterrogation.getId() == null) {
            return Result.error("缺少必要参数");
        }
        String doctorPhone = JwtUtil.getUserNameByToken(req);
        return quoteinterrogationService.accept(quoteInterrogation.getId(), doctorPhone);
    }

    /**
     * 结束问诊
     */
    @PostMapping(value = "/overInterrogation")
    public Result<?> overInterrogation(@RequestBody QuoteInterrogation quoteInterrogation, HttpServletRequest req) throws Exception {
        if (quoteInterrogation.getId() == null) {
            return Result.error("缺少必要参数");
        }
        String doctorPhone = JwtUtil.getUserNameByToken(req);
        return quoteinterrogationService.over(quoteInterrogation.getId(), doctorPhone,quoteInterrogation.getReasonRejection());
    }

    /**
     * JD结束问诊前置校验
     */
    @PostMapping(value = "/overJDInterrogation")
    public Result<?> overJDInterrogation(@RequestBody QuoteInterrogation quoteInterrogation, HttpServletRequest req) throws Exception {
        if (quoteInterrogation.getId() == null) {
            return Result.error("缺少必要参数");
        }
        return quoteinterrogationService.overJDInterrogation(quoteInterrogation.getId());
    }

    /**
     * 根据问诊人，获取病历列表
     */
    @GetMapping(value = "/getPatientMedicalRecordsList")
    public Result<?> getPatientMedicalRecordsList(@RequestParam("familyId") Long familyId) {
        return doctorService.getPatientMedicalRecordsList(familyId);
    }

    /**
     * 根据处方ID，获取病历
     */
    @GetMapping(value = "/getMedicalRecordByInterrogationId")
    public Result<?> getMedicalRecordByInterrogationId(@RequestParam("interrogationId") Long interrogationId) {
        return doctorService.getMedicalRecordByInterrogationId(interrogationId);
    }

    /**
     * 根据处方ID，获取病历
     */
    @GetMapping(value = "/getMedicalRecordByPrescriptionId")
    public Result<?> getMedicalRecordByPrescriptionId(@RequestParam("prescriptionId") Long prescriptionId) {
        return doctorService.getMedicalRecordByPrescriptionId(prescriptionId);
    }

    @PostMapping(value = "/addPatientMedicalRecords")
    public Result<?> addPatientMedicalRecords(@RequestBody MedicalRecordDTO dto, HttpServletRequest req) {
        MedicalRecord record = new MedicalRecord(dto);
        if (null == record.getInterrogationId()) {
            return Result.error("参数错误");
        }
        String phone = JwtUtil.getUserNameByToken(req);
        return doctorService.addPatientMedicalRecords(record, phone);
    }

    /**
     * 西药处方-添加药品
     */
    //@PostMapping(value = "/addRecipe")
    //public Result<?> addRecipe(@RequestBody Recipe prescription) {
    //    return doctorService.addRecipe(prescription);
    //}

    /**
     * 西药处方-添加药品前，处理微保药品。
     */
    @PostMapping(value = "/addRecipePre/{quoteId}")
    public Result<?> addRecipePre(@PathVariable("quoteId") Long quoteId, @RequestBody MedicinalVO vo) throws Exception {
        if (vo.getSource() != CodexBase.SOURCE_WEIBAO) {
            return Result.OK(vo);
        }
        QuoteInterrogation quoteInterrogation = interrogationService.getById(quoteId);
        CodexWeibaoTemp temp = codexWeibaoTempService.getById(vo.getId());
        CodexWeibao weibao = weiBaoClient.detail(temp.getProductCode(), temp.getMerchantId(), temp.getShopId(), quoteInterrogation.getSource());
        return Result.OK(medicinalService.calcWeiBaoPrice(new MedicinalVO(weibao), quoteInterrogation.getSource()));
    }

    /**
     * 西药处方-添加药品
     */
    @PostMapping(value = "/addRecipes")
    public Result<?> addRecipe(@RequestBody List<Recipe> prescriptions) throws Exception {
        return doctorService.addRecipes(prescriptions);
    }

    /**
     * 西药处方-计算价格
     * @param prescriptions
     * @return
     */
    @PostMapping(value = "/priceCalculation")
    public Result<?> priceCalculation(@RequestBody List<Recipe> prescriptions){
        return Result.OK(doctorService.priceCalculation(prescriptions));
    }

    @PostMapping(value = "/aiMedicationRecommendations")
    public Result<?> aiMedicationRecommendations(@RequestParam List<Long> prescriptionsId){
        return doctorService.aiMedicationRecommendations(prescriptionsId);
    }

    /**
     * 西药医嘱修改
     */
    @PostMapping(value = "/updateWestCaseRemark")
    public Result<?> updateWestCaseRemark(@RequestBody CaseRemarkDTO quo) throws Exception {
        if (quo.getId() == null) {
            return Result.error("参数错误");
        }
        return doctorService.updateWestCaseRemark(quo);
    }

    /**
     * 中药处方-添加药品
     */
    @PostMapping(value = "/addChineseRecipes")
    public Result<?> addChineseRecipes(@RequestBody @Validated ChinesePrescriptionDTO prescriptions) throws Exception {
        return doctorService.addChineseRecipes(prescriptions);
    }

    /**
     * 获取机构内常用审核意见列表
     *
     * @param hospitalCode
     * @param req
     * @return
     */
    @GetMapping(value = "/getAuditOpinionList")
    public Result<?> getAuditOpinionList(String hospitalCode, HttpServletRequest req) {
        if (StringUtils.isBlank(hospitalCode))
            return Result.error("参数错误");
        return Result.OK(prscriptionauditopinionService.list(new LambdaQueryWrapper<Prscriptionauditopinion>().eq(Prscriptionauditopinion::getSysOrgCode, hospitalCode)));
    }

    /**
     * 开方时判断接诊状态
     */
    @GetMapping(value = "/getInquiryInfoById")
    public Result<?> getInquiryInfoById(Long id) {
        if (id==null){
            return Result.error("参数错误");
        }
        return doctorService.getInquiryInfoById(id);
    }

    @GetMapping(value = "/getOpenId")
    public Result<?> getOpenId(@RequestParam(value = "code") String code) throws Exception {
        return Result.OK(WechatUtils.codeToOpenId(code, WeChatBizType.DOCTOR));
    }

    @PostMapping(value = "/saveCA")
    public Result<?> saveCA(@RequestBody Cert cert, HttpServletRequest req) {
        String phone = JwtUtil.getUserNameByToken(req);
        ZeroyUserinfo user = zeroyUserinfoService.getByTelephone(phone);
        certService.update(
                new LambdaUpdateWrapper<Cert>()
                        .eq(Cert::getUserId, user.getId())
                        .set(Cert::getIsEnabled, false)
        );
        cert.setIsEnabled(true);
        cert.setCreateTime(new Date());
        cert.setUserId(user.getId());
        certService.save(cert);
        return Result.OK();
    }

    @PostMapping(value = "/removeCA")
    public Result<?> saveCA(HttpServletRequest req) {
        String phone = JwtUtil.getUserNameByToken(req);
        ZeroyUserinfo user = zeroyUserinfoService.getByTelephone(phone);
        certService.update(new LambdaUpdateWrapper<Cert>().eq(Cert::getUserId, user.getId()).set(Cert::getIsEnabled, false));
        return Result.OK();
    }

    /**
     * 医生手写签名图片上传
     */
    @PostMapping(value = "/uploadSignImage")
    public Result<?> uploadSignImage(MultipartFile file, HttpServletRequest req) {
        if (file == null) {
            return Result.error("缺少必要参数！");
        }
        String phone = JwtUtil.getUserNameByToken(req);
        if (phone == null) {
            return Result.error("请先登录！");
        }
        String filePath = fileService.uploadSignImage(file);
        ZeroyUserinfo user = zeroyUserinfoService.getByTelephone(phone);
        zeroyDoctorService.update(
                new LambdaUpdateWrapper<ZeroyDoctor>()
                        .eq(ZeroyDoctor::getUserId, user.getId())
                        .set(ZeroyDoctor::getSeaImg, filePath)
        );
        if (filePath != null) {
            return Result.OK("上传成功", filePath);
        } else {
            return Result.error("上传失败");
        }
    }

    /**
     * 处方CA签名-最新版前置校验
     *
     * @param req
     * @return
     */
    @PostMapping(value = "/caPreValidation")
    public Result<?> caPreValidation(HttpServletRequest req) {
        String phone = JwtUtil.getUserNameByToken(req);
        return doctorService.caPreValidation(phone);
    }
    /**
     * 处方CA签名
     *
     * @param req
     * @return
     */
    @PostMapping(value = "/getTimestampSignature")
    public Result<?> getTimestampSignature(@RequestBody SignatureDTO signature, HttpServletRequest req) {
        String phone = JwtUtil.getUserNameByToken(req);
        return doctorService.getTimestampSignature(signature, phone);
    }

    @GetMapping(value = "/schedules")
    public Result<?> schedule(HttpServletRequest req) {
        String phone = JwtUtil.getUserNameByToken(req);
        return doctorService.schedule(phone);
    }

    @PatchMapping(value = "/schedule/{schedule}")
    public Result<?> schedule(@PathVariable("schedule")Integer schedule, HttpServletRequest req) {
        String phone = JwtUtil.getUserNameByToken(req);
        return doctorService.setSchedule(phone,schedule);
    }

    @GetMapping(value = "/getTopDoctorList")
    public Result<?> getTopDoctorList(@RequestParam(value = "hospitalId") Long hospitalId, HttpServletRequest req) {
        String accessToken = req.getHeader("X-Access-Token");
        String wechatId = JwtUtil.getUsername(accessToken);
        return Result.OK(doctorService.getTopDoctorList(wechatId, hospitalId));
    }


    /**
     * 搜索医生
     * @param hospitalId
     * @param search
     * @return
     */
    @GetMapping(value = "/searchDoctorList")
    public Result<?> searchDoctorList(@RequestParam(value = "hospitalId") Long hospitalId,
                                      @RequestParam(value = "search") String search,
                                      HttpServletRequest req){
        if(StrUtil.isBlank(search)) {
            return Result.error(null);
        }
        String wechatId = JwtUtil.getUserNameByToken(req);
        return Result.OK(doctorService.searchDoctorList(hospitalId, wechatId, search));
    }

    /**
     * 获取所有医生
     */
    @GetMapping("/listDoctors")
    public Result<?> listDoctors(DoctorListQuery query, HttpServletRequest req){
        String wechatId = JwtUtil.getUserNameByToken(req);
        return Result.OK(doctorService.listDoctors(query, wechatId));
    }

    /**
     * 获取医生详情信息
     * @param id	医生ID
     * @param req
     * @return
     */
    @GetMapping(value = "/getDoctorDetail")
    public Result<?> getDoctorDetail(@RequestParam(value = "id") Long id ,
                                     @RequestParam(value = "wechatId") String wechatId ,
                                     HttpServletRequest req) {
        //String wechatId = JwtUtil.getUserNameByToken(req);
        return Result.OK(doctorService.getDoctorDetail(id, wechatId));
    }

    /**
     * 获取医生二维码图片
     */
    @GetMapping(value = "/getQrcode")
    public byte[] getQrcode(@RequestParam(value = "page") String page,
                                 @RequestParam("scene")String scene) throws Exception {
        return WechatUtils.getQrcode(page, scene, WeChatBizType.PATIENT);
    }

    ///**
    // * 通过接口查询该问诊是否绑定地址
    // */
    //@GetMapping(value = "/checkQuoteInterrogationAddress")
    //public Result<?> checkQuoteInterrogationAddress(@RequestParam(value = "quoteInterrogationId") Long quoteInterrogationId) {
    //    return Result.OK(quoteinterrogationService.checkQuoteInterrogationAddress(quoteInterrogationId));
    //}

    /**
     * 查询保险涵盖的疾病及诊断
     */
    @GetMapping(value = "/getOutpatientInsuranceIcd")
    public Result<?> getOutpatientInsuranceIcd(@RequestParam(value = "quoteInterrogationId") Long quoteInterrogationId,
                                               @RequestParam(value = "keyword") String keyword) {
        return Result.OK(quoteinterrogationService.getOutpatientInsuranceIcd(quoteInterrogationId, keyword));
    }



    /**
     * 医生通知获取问诊列表
     *
     * @param doctorId
     * @param interrogationId
     * @return
     */
    @GetMapping(value = "/getInquries")
    public List<QuoteInterrogationDoctorCardVO> getInquries(String doctorId, String interrogationId) {
        return doctorService.getInquries(doctorId,interrogationId);
    }


    /**
     * 眼科：医生端首页  待审核、已审核数量
     *
     * @param req
     * @return
     */
    @GetMapping(value = "/getOphthalmologyStatus")
    public Result<?> getOphthalmologyStatus(HttpServletRequest req) {
        String phone = JwtUtil.getUserNameByToken(req);
        return doctorService.getOphthalmologyStatus(phone);
    }


    /**
     *眼科:检测是否有医生正在审核中
     * @return Result<?>
     */
    @PostMapping("/detectionDoctorInReview")
    public Result<?> detectionDoctorInReview(@RequestParam String sessionId){

        if (redisUtil.get(ZeroyDoctor.YAN_XIAO_YI_REDIS_PREFIX+sessionId) != null){
            return Result.error("已有医生在审核中");
        }
        redisUtil.set(ZeroyDoctor.YAN_XIAO_YI_REDIS_PREFIX+sessionId,sessionId,1800);
        return Result.OK();
    }

    /**
     * 眼科：删除已有的sessionID
     * @return Result<?>
     */
    @PostMapping("/delSessionId")
    public Result<?> delSessionId(@RequestParam String sessionId){
        if (redisUtil.get(ZeroyDoctor.YAN_XIAO_YI_REDIS_PREFIX+sessionId) != null){
            redisUtil.del(ZeroyDoctor.YAN_XIAO_YI_REDIS_PREFIX+sessionId);
            return Result.OK();
        }
        return Result.error("未找到sessionId值");
    }

    /**
     * 医生人脸识别
     *
     * @param faceComparerHelper
     * @return
     */
    @PostMapping(value = "/faceCompare")
    public Result<?> faceCompare(@RequestBody @Validated FaceComparerHelper faceComparerHelper) throws Exception {
        return doctorService.faceCompare(faceComparerHelper);
    }

    /**
     * 医生人脸识别文件上传
     * @return
     */
    @PostMapping(value = "/upload")
    public Result<?> upload(MultipartFile file) {
        Result<?> result = new Result<>();
        String savePath = huaweiyunBOSTemplate.huaweixunbos(file);
        if(oConvertUtils.isNotEmpty(savePath)){
            result.setMessage(savePath);
            result.setSuccess(true);
        }else {
            result.setMessage("上传失败！");
            result.setSuccess(false);
        }
        return result;
    }

}
