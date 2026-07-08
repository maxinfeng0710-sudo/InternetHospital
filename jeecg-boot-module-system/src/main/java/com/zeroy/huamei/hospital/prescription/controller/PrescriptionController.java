package com.zeroy.huamei.hospital.prescription.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseService;
import com.zeroy.huamei.hospital.doctor.common.DoctorHelper;
import com.zeroy.huamei.hospital.doctor.dto.ChinesePrescriptionDTO;
import com.zeroy.huamei.hospital.doctor.service.DoctorService;
import com.zeroy.huamei.hospital.express.entity.HuameiExpress;
import com.zeroy.huamei.hospital.express.service.HuameiExpressServiceImpl;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import com.zeroy.huamei.hospital.familyfiles.service.IFamilyfilesService;
import com.zeroy.huamei.hospital.inter.service.HealthCommissionBusinessService;
import com.zeroy.huamei.hospital.inter.service.HealthCommissionCommonService;
import com.zeroy.huamei.hospital.inter.util.RegulatoryPlatformClient;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyMenu;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyMenuService;
import com.zeroy.huamei.hospital.prescription.req.PrescriptionQueryReq;
import com.zeroy.huamei.hospital.rpc.business.dto.ZhongYouCallBackDTO;
import com.zeroy.huamei.hospital.rpc.business.dto.cheZhuPuZi.CheZhuPuZiExpressStatusDTO;
import com.zeroy.huamei.hospital.rpc.business.dto.yaoAnKang.YaoAnKangOrderStatusDTO;
import com.zeroy.huamei.hospital.rpc.business.service.IBusinessSystemClient;
import com.zeroy.huamei.hospital.medicalRecord.entity.MedicalRecord;
import com.zeroy.huamei.hospital.medicalRecord.service.IMedicalRecordService;
import com.zeroy.huamei.hospital.order.entity.HuameiOrder;
import com.zeroy.huamei.hospital.order.service.HuameiOrderServiceImpl;
import com.zeroy.huamei.hospital.prescription.entity.ChinesePrescriptionInstruction;
import com.zeroy.huamei.hospital.prescription.entity.ChinesePrescriptionItem;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.prescription.entity.WesternPrescriptionItem;
import com.zeroy.huamei.hospital.prescription.query.PrescriptionQuery;
import com.zeroy.huamei.hospital.prescription.service.IChinesePrescriptionInstructionService;
import com.zeroy.huamei.hospital.prescription.service.IChinesePrescriptionItemService;
import com.zeroy.huamei.hospital.prescription.service.IPrescriptionService;
import com.zeroy.huamei.hospital.prescription.service.IWesternPrescriptionItemService;
import com.zeroy.huamei.hospital.prescription.vo.PrescriptionDetailVO;
import com.zeroy.huamei.hospital.prescription.vo.PrescriptionListAllVO;
import com.zeroy.huamei.hospital.prescription.vo.PrescriptionListVO;
import com.zeroy.huamei.hospital.prescription.vo.PrescriptionUpdateVO;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
import com.zeroy.huamei.hospital.thirdParty.Channel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Description: 西药处方明细
 * @Author: zeroy-cloud
 * @Date: 2021-07-12
 * @Version: V1.0
 */
@Slf4j
@Api(tags = "西药处方明细")
@RestController
@RequiredArgsConstructor
@RequestMapping("/prescription")
public class PrescriptionController extends JeecgController<Prescription, IPrescriptionService> {

    private final IPrescriptionService prescriptionService;
	private final IQuoteInterrogationService quoteInterrogationService;
	private final IFamilyfilesService familyfilesService;
	private final IMedicalRecordService medicalRecordService;
    private final HealthCommissionBusinessService businessService;
    private final IWesternPrescriptionItemService westernPrescriptionItemService;
    private final IChinesePrescriptionInstructionService chinesePrescriptionInstructionService;
    private final IChinesePrescriptionItemService chinesePrescriptionItemService;
    private final HuameiExpressServiceImpl huameiExpressService;
    private final HuameiOrderServiceImpl huameiOrderService;
    private final HealthCommissionCommonService commonService;
    private final ICodexBaseService codexBaseService;
    private final DoctorService doctorService;
    private final IBusinessSystemClient businessSystemClient;
    private final IPharmacyMenuService pharmacyMenuService;
    @Autowired
    private RegulatoryPlatformClient regulatoryClient;

    @PostMapping("/calcPrice")
    public Result<?> calcPrice(@RequestBody ChinesePrescriptionDTO dto){
        if (dto.getDecoctingAmount() == null) {
            dto.setDecoctingAmount(BigDecimal.ZERO);
        }
        if (dto.getTotalDose() == null) {
            dto.setTotalDose(BigDecimal.ZERO);
        }
        if (dto.getItems().size() > 0) {
            List<CodexBase> codexBases = codexBaseService.list(
                    new LambdaQueryWrapper<CodexBase>()
                            .in(CodexBase::getId, dto.getItems().stream().map(ChinesePrescriptionItem::getCodexId).collect(Collectors.toList()))
            );
            Map<Long, CodexBase> codexBaseMap = codexBases.stream().collect(Collectors.toMap(CodexBase::getId, t -> t));
            for (ChinesePrescriptionItem item : dto.getItems()) {
                /**中药折扣计算*/
                CodexBase codexBase = codexBaseMap.get(item.getCodexId());
                if(codexBase.getMenuId() != null){
                    PharmacyMenu pharmacyMenu = pharmacyMenuService.getById(codexBase.getMenuId());
                    BigDecimal price = codexBase.getPrice().multiply(new BigDecimal(pharmacyMenu.getDiscount())).divide(new BigDecimal("100"), 2, RoundingMode.DOWN);
                    codexBase.setPrice(price);
                }
                item.setCodexBase(codexBase);
            }
            BigDecimal dosePrice = dto.getItems().stream().map(ChinesePrescriptionItem::getTotalPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal medicalPrice = dosePrice.multiply(dto.getTotalDose());
            return Result.OK(medicalPrice.add(dto.getDecoctingAmount().multiply(dto.getTotalDose())).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString());
        } else {
            return Result.OK(dto.getDecoctingAmount().multiply(dto.getTotalDose()).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString());
        }
    }

    /**
     * 分页列表查询——查询所有数据
     *
     * @param query
     * @param pageNo
     * @param pageSize
     * @return
     */
    @AutoLog(value = "处方明细-分页列表查询")
    @ApiOperation(value = "处方明细-分页列表查询", notes = "处方明细-分页列表查询")
    @GetMapping(value = "/listAll")
    public Result<?> listAll(PrescriptionQueryReq prescriptionQueryReq,
                             @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                             @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Page<PrescriptionListAllVO> page = new Page<>(pageNo, pageSize);
        PrescriptionQuery query = new PrescriptionQuery();
        BeanUtil.copyProperties(prescriptionQueryReq, query);
        IPage<PrescriptionListAllVO> pageList = prescriptionService.listAll(query, page);
        return Result.OK(pageList);
    }


    /**
     * 导出excel
     *
     * @param prescriptionQueryReq
     * @param pageNo
     * @param pageSize
     * @param req
     */
    @RequestMapping(value = "/newExportXls")
    public ModelAndView newExportXls(PrescriptionQueryReq prescriptionQueryReq, @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                    @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize, HttpServletRequest req) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        Page<PrescriptionListAllVO> page = new Page<>(pageNo, 100000);
        PrescriptionQuery query = new PrescriptionQuery();
        BeanUtil.copyProperties(prescriptionQueryReq, query);
        IPage<PrescriptionListAllVO> pageList = prescriptionService.listAll(query, page);
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "处方明细");
        mv.addObject(NormalExcelConstants.CLASS, PrescriptionListAllVO.class);
        ExportParams exportParams = new ExportParams("处方明细报表", "导出人:" + sysUser.getRealname(),"处方明细");
        mv.addObject(NormalExcelConstants.PARAMS, exportParams);
        mv.addObject(NormalExcelConstants.DATA_LIST, pageList.getRecords());
        return mv;
    }

    /**
     * PDF文件重传监管
     */
    @AutoLog(value = "处方明细-PDF文件重传监管")
    @ApiOperation(value = "处方明细-PDF文件重传监管", notes = "处方明细-PDF文件重传监管")
    @PutMapping(value = "/pdfFileUpload/{id}")
    public Result<?> pdfFileUpload(@PathVariable("id") Long id) throws Exception {
        Prescription prescription = this.prescriptionService.getById(id);
        // 如果没有处方，先生成处方pdf
        doctorService.doctorSign(prescription);
        // 上传到监管接口返回文件id
        String fileHcId = commonService.uploadFile(prescription.getPdfPath());
        prescription = this.prescriptionService.getById(id);
        prescription.setPdfFileHcId(fileHcId);
        //新平台
        String fileId = regulatoryClient.uploadFile(prescription.getPdfPath());
        prescription.setPdfFileHcNewId(fileId);
        this.prescriptionService.updateById(prescription);
        return Result.OK();
    }

    /**
     * 病历文件重传监管
     */
    @AutoLog(value = "处方明细-病历文件重传监管")
    @ApiOperation(value = "处方明细-病历文件重传监管", notes = "处方明细-病历文件重传监管")
    @PutMapping(value = "/medicalFileUpload/{id}")
    public Result<?> medicalFileUpload(@PathVariable("id") Long id) throws Exception {
        Prescription prescription = this.prescriptionService.getById(id);
        if (StrUtil.isNotBlank(prescription.getMedicalFileHcId()) && StrUtil.isNotBlank(prescription.getMedicalFileHcNewId())) {
            return Result.OK();
        }
        // 上传到监管接口返回文件id
        MedicalRecord medicalFileId = medicalRecordService.getMedicalFileId(prescription.getInterrogationId());
        prescription.setMedicalFileHcId(medicalFileId.getCaFlowId());
        prescription.setMedicalFileHcNewId(medicalFileId.getCaFlowNewId());
        this.prescriptionService.updateById(prescription);
        return Result.OK();
    }

    /**
     * 病历文件重传监管
     */
    @AutoLog(value = "处方明细-病历文件重传监管")
    @ApiOperation(value = "处方明细-病历文件重传监管", notes = "处方明细-病历文件重传监管")
    @PutMapping(value = "/hcUpload/{id}")
    public Result<?> hcUpload(@PathVariable("id") Long id) throws Exception {
        Prescription prescription = this.prescriptionService.getById(id);
        // 上传到监管接口返回文件id
        boolean back = businessService.uploadRecipeIndicators(prescription, prescription.getPdfFileHcId(), prescription.getMedicalFileHcId(), prescription.getPdfFileHcNewId(), prescription.getMedicalFileHcNewId());
        if (!back) {
            return Result.error("上传监管失败");
        }
        prescription.setHcStatus(ConstantUtil.PRESCRIPTION_HC_STATUS_UPLOAD);
        this.prescriptionService.updateById(prescription);
        return Result.OK();
    }

    /**
     * PDF文件重传监管
     */
    @AutoLog(value = "处方明细-PDF文件重传监管")
    @ApiOperation(value = "处方明细-PDF文件重传监管", notes = "处方明细-PDF文件重传监管")
    @PutMapping(value = "/pdfFileUploadNew")
    public Result<?> pdfFileUpload() throws Exception {
        LambdaQueryWrapper<Prescription> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Prescription::getHcStatus, 0);
        queryWrapper.eq(Prescription::getOrderStatus, 9);
        List<Prescription> prescriptions = this.prescriptionService.list(queryWrapper);
        log.info("数据汇总");
        for(Prescription prescription : prescriptions) {
            try {
                // 如果没有处方，先生成处方pdf
                doctorService.doctorSign(prescription);
                // 上传到监管接口返回文件id
                String fileHcId = commonService.uploadFile(prescription.getPdfPath());
                prescription = this.prescriptionService.getById(prescription.getId());
                prescription.setPdfFileHcId(fileHcId);
                //新平台
                String fileId = regulatoryClient.uploadFile(prescription.getPdfPath());
                prescription.setPdfFileHcNewId(fileId);
                this.prescriptionService.updateById(prescription);
                //上传
                medicalFileUploadNew(prescription.getId());
                //上传
                hcUploadNew(prescription.getId());
            }catch (Exception e){
                continue;
            }
        }
        return Result.OK();
    }

    /**
     * 病历文件重传监管
     */
    public void medicalFileUploadNew(Long id) throws Exception {
        Prescription prescription = this.prescriptionService.getById(id);
        if (StrUtil.isNotBlank(prescription.getMedicalFileHcId()) && StrUtil.isNotBlank(prescription.getMedicalFileHcNewId())) {
            return;
        }
        // 上传到监管接口返回文件id
        MedicalRecord medicalFileId = medicalRecordService.getMedicalFileId(prescription.getInterrogationId());
        prescription.setMedicalFileHcId(medicalFileId.getCaFlowId());
        prescription.setMedicalFileHcNewId(medicalFileId.getCaFlowNewId());
        this.prescriptionService.updateById(prescription);
    }

    /**
     * 病历文件重传监管
     */
    public Result<?> hcUploadNew(Long id) throws Exception {
        Prescription prescription = this.prescriptionService.getById(id);
        // 上传到监管接口返回文件id
        boolean back = businessService.uploadRecipeIndicators(prescription, prescription.getPdfFileHcId(), prescription.getMedicalFileHcId(), prescription.getPdfFileHcNewId(), prescription.getMedicalFileHcNewId());
        if (!back) {
            return Result.error("上传监管失败");
        }
        prescription.setHcStatus(ConstantUtil.PRESCRIPTION_HC_STATUS_UPLOAD);
        this.prescriptionService.updateById(prescription);
        return Result.OK();
    }






    /**
     * 分页列表查询——只查询已通过药师复审的数据
     *
     * @param query
     * @param pageNo
     * @param pageSize
     * @return
     */
    @AutoLog(value = "处方明细-分页列表查询")
    @ApiOperation(value = "处方明细-分页列表查询", notes = "处方明细-分页列表查询")
    @GetMapping(value = "/list")
    public Result<?> queryPageList(PrescriptionQuery query,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Page<PrescriptionListVO> page = new Page<>(pageNo, pageSize);
        IPage<PrescriptionListVO> pageList = prescriptionService.queryPage(query, page);
        return Result.OK(pageList);
    }


    /**
     * 分页列表查询——只查询已通过药师复审的数据 -待支付、已过期的数据不展示
     *
     * @param query
     * @param pageNo
     * @param pageSize
     * @return
     */
    @AutoLog(value = "处方明细-分页列表查询")
    @ApiOperation(value = "处方明细-分页列表查询", notes = "处方明细-分页列表查询")
    @GetMapping(value = "/listQianBaiSui")
    public Result<?> queryQianBaiSuiPageList(PrescriptionQuery query,
                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Page<PrescriptionListVO> page = new Page<>(pageNo, pageSize);
        IPage<PrescriptionListVO> pageList = prescriptionService.queryQianBaiSuiPageList(query, page);
        return Result.OK(pageList);
    }

    /**
     * 导出excel
     */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(PrescriptionQuery query) {
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        List<PrescriptionListVO> list = prescriptionService.queryList(query);
        ModelAndView mv = new ModelAndView(new JeecgEntityExcelView());
        mv.addObject(NormalExcelConstants.FILE_NAME, "处方明细");
        mv.addObject(NormalExcelConstants.CLASS, PrescriptionListVO.class);
        ExportParams exportParams = new ExportParams("处方明细报表", "导出人:" + sysUser.getRealname(),"处方明细");
        mv.addObject(NormalExcelConstants.PARAMS, exportParams);
        mv.addObject(NormalExcelConstants.DATA_LIST, list);
        return mv;
    }

    @AutoLog(value = "处方明细-分页列表查询")
    @ApiOperation(value = "处方明细-分页列表查询", notes = "处方明细-分页列表查询")
    @GetMapping(value = "/{id}")
    public Result<?> queryById(@PathVariable("id") Long id) {
        Prescription prescription = prescriptionService.getById(id);
        QuoteInterrogation quoteInterrogation = quoteInterrogationService.getById(prescription.getInterrogationId());
        MedicalRecord medicalRecord = medicalRecordService.getByInterrogationId(quoteInterrogation.getId());
        Familyfiles familyfiles = familyfilesService.getById(quoteInterrogation.getFamilyfilesId());
        PrescriptionDetailVO vo = new PrescriptionDetailVO();
        vo.setPatient(familyfiles);
        vo.setDisease(medicalRecord.getDisease());
        vo.setDiagnosis(medicalRecord.getDiagnosis());
        vo.setInterrogationDate(quoteInterrogation.getCreateTime());
        vo.setOrganizationName(DoctorHelper.getOrganizationNameByDoctorId(quoteInterrogation.getDoctorId()));
        vo.setDoctorName(DoctorHelper.getDoctorNameById(quoteInterrogation.getDoctorId()));
        vo.setPdfPath(prescription.getPdfPath());
        vo.setMedicalRecordPath(medicalRecord.getCaPdfFilePath());
        vo.setSyndromeType(medicalRecord.getSyndromeType());
        if (prescription.getRecipeType() == null || prescription.getRecipeType() == Prescription.RECIPE_TYPE_WESTERN) {
            vo.setItems(westernPrescriptionItemService.getByPrescriptionId(id));
        } else if (prescription.getRecipeType() == Prescription.RECIPE_TYPE_CHINESE) {
            ChinesePrescriptionInstruction instruction = chinesePrescriptionInstructionService.getByPrescriptionId(prescription.getId());
            List<ChinesePrescriptionItem> items = chinesePrescriptionItemService.listByPrescriptionId(prescription.getId());
            for (ChinesePrescriptionItem item : items) {
                item.setGeneralName(codexBaseService.getById(item.getCodexId()).getGeneralName());
            }
            ChinesePrescriptionDTO dto = new ChinesePrescriptionDTO(instruction, items);
            vo.setInstruction(dto);
        }

        return Result.OK(vo);
    }

    @AutoLog(value = "处方明细-修改处方状态")
    @ApiOperation(value = "处方明细-修改处方状态", notes = "处方明细-修改处方状态")
    @PutMapping(value = "/{id}")
    public Result<?> updateById(@PathVariable("id") Long id, @RequestBody PrescriptionUpdateVO updateVO) {
        Prescription prescription = prescriptionService.getById(id);
        if (prescription.getMedicalSource() != CodexBase.SOURCE_FUSX
                && prescription.getMedicalSource() != CodexBase.SOURCE_QIANBS
                && prescription.getMedicalSource() != CodexBase.SOURCE_YAOFANGWANG
                && prescription.getMedicalSource() != CodexBase.SOURCE_MUK
                && prescription.getMedicalSource() != CodexBase.SOURCE_HFQC
                && prescription.getMedicalSource() != CodexBase.SOURCE_WEIBAO_AGGREGATE
                && prescription.getMedicalSource() != CodexBase.SOURCE_YF) {
            return Result.error("不可修改！");
        }
        HuameiOrder order = huameiOrderService.getByPrescriptionId(prescription.getId());
        LambdaUpdateWrapper<HuameiOrder> huameiOrderLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        huameiOrderLambdaUpdateWrapper.eq(HuameiOrder::getId, order.getId());
        if (updateVO.getStatus() == 1) {
            prescription.setOrderStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_UNPAID);
            huameiOrderLambdaUpdateWrapper.set(HuameiOrder::getStatus, ConstantUtil.PRESCRIPTION_ORDER_STATUS_UNPAID);
            huameiOrderLambdaUpdateWrapper.set(HuameiOrder::getPayTime, null);
        } else if (updateVO.getStatus() == 2) {
            prescription.setOrderStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID);
            prescription.setExpressStatus(ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_WAITING);
            huameiOrderLambdaUpdateWrapper.set(HuameiOrder::getStatus, ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID);
            huameiOrderLambdaUpdateWrapper.set(HuameiOrder::getPayTime, new Date());

            // 回调中邮
            QuoteInterrogation interrogation = quoteInterrogationService.getById(prescription.getInterrogationId());
            if (Channel.ZHONG_YOU.equals(interrogation.getSource())) {
                List<CodexBase> codexBaseList = new ArrayList<>();
                if (prescription.getRecipeType() == Prescription.RECIPE_TYPE_CHINESE) {
                    List<ChinesePrescriptionItem> items = chinesePrescriptionItemService.listByPrescriptionId(prescription.getId());
                    codexBaseList = codexBaseService.listByIds(items.stream().map(ChinesePrescriptionItem::getCodexId).collect(Collectors.toList()));
                } else if (prescription.getRecipeType() == Prescription.RECIPE_TYPE_WESTERN) {
                    List<WesternPrescriptionItem> items = westernPrescriptionItemService.listByPrescriptionId(prescription.getId());
                    codexBaseList = codexBaseService.listByIds(items.stream().map(WesternPrescriptionItem::getCodexId).collect(Collectors.toList()));
                }

                // 回调接口
                ZhongYouCallBackDTO dto = new ZhongYouCallBackDTO(interrogation, order, codexBaseList, null);
                businessSystemClient.zhongYouCallBack(dto, interrogation.getId());
            } else if (Channel.BIZ_SYS_GONG_YIN_AN_SHENG.equals(interrogation.getSource())) {
                // 回调工银
                businessSystemClient.gongYinAnSheng(interrogation.getThirdPartyId(), prescription);
            } else if (Channel.YAO_AN_KANG.equals(interrogation.getSource())) {
                YaoAnKangOrderStatusDTO dto = new YaoAnKangOrderStatusDTO(interrogation, order, prescription.getId(), 11);
                businessSystemClient.yaoAnKangOrderStatus(dto);
            } else if (Channel.CHE_ZHU_PU_ZI.equals(interrogation.getSource()) || Channel.CHE_ZHU_PU_ZI_O2O.equals(interrogation.getSource())) {
                CheZhuPuZiExpressStatusDTO dto = new CheZhuPuZiExpressStatusDTO(interrogation.getThirdPartyId(), order.getId(), 0);
                businessSystemClient.cheZhuPuZiExpressStatus(dto);
            } else if (Channel.CHE_ZHU_PU_ZI_SAN_QI.equals(interrogation.getSource())) {
                CheZhuPuZiExpressStatusDTO dto = new CheZhuPuZiExpressStatusDTO(interrogation.getThirdPartyId(), order.getId(), 0);
                businessSystemClient.cheZhuPuZiExpressStatusThree(dto);
            }
        } else if (updateVO.getStatus() == 3) {
            prescription.setOrderStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID);
            prescription.setExpressStatus(ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_DISPENSING);
            huameiOrderLambdaUpdateWrapper.set(HuameiOrder::getStatus, ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID);
            huameiOrderLambdaUpdateWrapper.set(HuameiOrder::getPayTime, new Date());

            QuoteInterrogation interrogation = quoteInterrogationService.getById(prescription.getInterrogationId());
            if (Channel.BIZ_SYS_GONG_YIN_AN_SHENG.equals(interrogation.getSource())) {
                // 回调工银
                businessSystemClient.gongYinAnSheng(interrogation.getThirdPartyId(), prescription);
            } else if (Channel.YAO_AN_KANG.equals(interrogation.getSource())) {
                YaoAnKangOrderStatusDTO dto = new YaoAnKangOrderStatusDTO(interrogation, order, prescription.getId(), 11);
                businessSystemClient.yaoAnKangOrderStatus(dto);
            } else if (Channel.CHE_ZHU_PU_ZI.equals(interrogation.getSource()) || Channel.CHE_ZHU_PU_ZI_O2O.equals(interrogation.getSource())) {
                CheZhuPuZiExpressStatusDTO dto = new CheZhuPuZiExpressStatusDTO(interrogation.getThirdPartyId(), order.getId(), 1);
                businessSystemClient.cheZhuPuZiExpressStatus(dto);
            } else if (Channel.CHE_ZHU_PU_ZI_SAN_QI.equals(interrogation.getSource())) {
                CheZhuPuZiExpressStatusDTO dto = new CheZhuPuZiExpressStatusDTO(interrogation.getThirdPartyId(), order.getId(), 1);
                businessSystemClient.cheZhuPuZiExpressStatusThree(dto);
            }
        } else if (updateVO.getStatus() == 8) {
            prescription.setOrderStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID);
            prescription.setExpressStatus(ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_SEND_POST);
            huameiOrderLambdaUpdateWrapper.set(HuameiOrder::getStatus, ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID);
            huameiOrderLambdaUpdateWrapper.set(HuameiOrder::getPayTime, new Date());

            // 回调中邮
            QuoteInterrogation interrogation = quoteInterrogationService.getById(prescription.getInterrogationId());
            if (Channel.ZHONG_YOU.equals(interrogation.getSource())) {
                List<CodexBase> codexBaseList = new ArrayList<>();
                if (prescription.getRecipeType() == Prescription.RECIPE_TYPE_CHINESE) {
                    List<ChinesePrescriptionItem> items = chinesePrescriptionItemService.listByPrescriptionId(prescription.getId());
                    codexBaseList = codexBaseService.listByIds(items.stream().map(ChinesePrescriptionItem::getCodexId).collect(Collectors.toList()));
                } else if (prescription.getRecipeType() == Prescription.RECIPE_TYPE_WESTERN) {
                    List<WesternPrescriptionItem> items = westernPrescriptionItemService.listByPrescriptionId(prescription.getId());
                    codexBaseList = codexBaseService.listByIds(items.stream().map(WesternPrescriptionItem::getCodexId).collect(Collectors.toList()));
                }

                // 回调接口
                ZhongYouCallBackDTO dto = new ZhongYouCallBackDTO(interrogation, order, codexBaseList, new Date());
                businessSystemClient.zhongYouCallBack(dto, interrogation.getId());
            } else if (Channel.BIZ_SYS_GONG_YIN_AN_SHENG.equals(interrogation.getSource())) {
                // 回调工银
                businessSystemClient.gongYinAnSheng(interrogation.getThirdPartyId(), prescription);
            } else if (Channel.YAO_AN_KANG.equals(interrogation.getSource())) {
                YaoAnKangOrderStatusDTO dto = new YaoAnKangOrderStatusDTO(interrogation, order, prescription.getId(), 20);
                businessSystemClient.yaoAnKangOrderStatus(dto);
            } else if (Channel.CHE_ZHU_PU_ZI.equals(interrogation.getSource()) || Channel.CHE_ZHU_PU_ZI_O2O.equals(interrogation.getSource())) {
                CheZhuPuZiExpressStatusDTO dto = new CheZhuPuZiExpressStatusDTO(interrogation.getThirdPartyId(), order.getId(), 3);
                businessSystemClient.cheZhuPuZiExpressStatus(dto);
            } else if (Channel.CHE_ZHU_PU_ZI_SAN_QI.equals(interrogation.getSource())) {
                CheZhuPuZiExpressStatusDTO dto = new CheZhuPuZiExpressStatusDTO(interrogation.getThirdPartyId(), order.getId(), 3);
                businessSystemClient.cheZhuPuZiExpressStatusThree(dto);
            }

        }
        prescriptionService.updateById(prescription);
        huameiOrderService.update(huameiOrderLambdaUpdateWrapper);

        if (prescription.getMedicalSource() == CodexBase.SOURCE_FUSX
            || prescription.getMedicalSource() == CodexBase.SOURCE_MUK
            || prescription.getMedicalSource() == CodexBase.SOURCE_HFQC
            || prescription.getMedicalSource() == CodexBase.SOURCE_YF) {
            HuameiExpress express = huameiExpressService.getByOrderId(order.getId(), HuameiExpress.SOURCE_PRESCRIPTION);
            if (express != null) {
                express.setDeliveryWaybillCode(updateVO.getDeliveryWaybillCode());
                express.setDelivery(updateVO.getDelivery());
                huameiExpressService.updateById(express);
            }
        }
        return Result.OK("修改成功");
    }


    //@GetMapping(value = "/doctorlist")
    //public Result<?> doctorlist(Prescription westernprescription,
    //							@RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
    //							@RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
    //							HttpServletRequest req) {
    //	QueryWrapper<Prescription> queryWrapper = QueryGenerator.initQueryWrapper(westernprescription, req.getParameterMap());
    //
    //	String[] outNumber = req.getParameterValues("outNumber");
    //	if(null!=outNumber && outNumber.length>0) {
    //		queryWrapper.eq("outpatientnumber", outNumber[0]);
    //	}else {
    //		return Result.error("参数错误");
    //	}
    //
    //	if(queryWrapper.getExpression().getOrderBy().size()>0)queryWrapper.getExpression().getOrderBy().remove(0); //去掉createtime排序
    //	queryWrapper.orderByDesc("prescriptionnumber");
    //
    //	Page<Prescription> page = new Page<Prescription>(pageNo, pageSize);
    //	IPage<Prescription> pageList = prescriptionService.page(page, queryWrapper);
    //	return Result.OK(pageList);
    //}
    //
    ///**
    // *   添加
    // *
    // * @param westernprescription
    // * @return
    // */
    //@AutoLog(value = "西药处方明细-添加")
    //@ApiOperation(value="西药处方明细-添加", notes="西药处方明细-添加")
    //@PostMapping(value = "/add")
    //public Result<?> add(@RequestBody Prescription westernprescription) {
    //	prescriptionService.save(westernprescription);
    //	return Result.OK("添加成功！");
    //}
    //
    ///**
    // *  编辑
    // *
    // * @param westernprescription
    // * @return
    // */
    //@AutoLog(value = "西药处方明细-编辑")
    //@ApiOperation(value="西药处方明细-编辑", notes="西药处方明细-编辑")
    //@PutMapping(value = "/edit")
    //public Result<?> edit(@RequestBody Prescription westernprescription) {
    //	prescriptionService.updateById(westernprescription);
    //	return Result.OK("编辑成功!");
    //}
    //
    ///**
    // *   通过id删除
    // *
    // * @param id
    // * @return
    // */
    //@AutoLog(value = "西药处方明细-通过id删除")
    //@ApiOperation(value="西药处方明细-通过id删除", notes="西药处方明细-通过id删除")
    //@DeleteMapping(value = "/delete")
    //public Result<?> delete(@RequestParam(name="id",required=true) String id) {
    //	prescriptionService.removeById(id);
    //	return Result.OK("删除成功!");
    //}
    //
    ///**
    // *  批量删除
    // *
    // * @param ids
    // * @return
    // */
    //@AutoLog(value = "西药处方明细-批量删除")
    //@ApiOperation(value="西药处方明细-批量删除", notes="西药处方明细-批量删除")
    //@DeleteMapping(value = "/deleteBatch")
    //public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
    //	this.prescriptionService.removeByIds(Arrays.asList(ids.split(",")));
    //	return Result.OK("批量删除成功!");
    //}
    //
    ///**
    // * 通过id查询
    // *
    // * @param id
    // * @return
    // */
    //@AutoLog(value = "西药处方明细-通过id查询")
    //@ApiOperation(value="西药处方明细-通过id查询", notes="西药处方明细-通过id查询")
    //@GetMapping(value = "/queryById")
    //public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
    //	Prescription westernprescription = prescriptionService.getById(id);
    //	if(westernprescription==null) {
    //		return Result.error("未找到对应数据");
    //	}
    //	return Result.OK(westernprescription);
    //}

    ///**
    //  * 通过excel导入数据
    //*
    //* @param request
    //* @param response
    //* @return
    //*/
    //@RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    //public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
    //    return super.importExcel(request, response, Prescription.class);
    //}
    //
    ///**
    // * 西药发药
    // * @param request
    // * @return
    // */
    //@PostMapping(value = "/sendMedical")
    //public Result<?> sendMedical(HttpServletRequest request, @RequestBody Westernprescription westernprescription){
    //	//本地测试，测试完后删除
    //	/**String ba = caService.buildCACasePdf("", westernprescription.getPrescriptionnumber());
    //	if("".equals(ba)) {
    //		return Result.error("系统异常");
    //	}**/
    //
    //	ZeroyUserinfo user;
    //	try {
    //		user = zeroyUserinfoService.getUserInfoBySystemid();
    //	} catch (Exception e) {
    //		// TODO Auto-generated catch block
    //		e.printStackTrace();
    //		return Result.error("系统异常");
    //	}
    //	//获取处方
    //	QueryWrapper<Westernprescription> updateWrapper = new QueryWrapper<Westernprescription>();
    //	updateWrapper.eq("prescriptionnumber", westernprescription.getPrescriptionnumber());
    //
    //	westernprescription.setMStatus(ConstantUtil.PRESCRIPTION_M_STATUS_PAY_ONLINE); //已支付
    //	westernprescription.setIsfayao(1);//已发药
    //	westernprescription.setFayaouserid(user.getUserId());
    //	westernprescription.setFayaodatetime(new Date());
    //	westernprescription.setSenduserid(user.getUserId());
    //	westernprescription.setSendtime(new Date());
    //
    //
    //	List<Westernprescription> westernprescriptions = westernprescriptionService.list(updateWrapper);
    //	if(null!=westernprescriptions && westernprescriptions.size()>0) {
    //
    //		westernprescriptionService.update(westernprescription, updateWrapper);
    //		westernprescriptions = westernprescriptionService.list(updateWrapper);
    //		//boolean back = healthCommissionBusinessService.uploadRecipeVerificationIndicators(westernprescriptions.get(0), null, "");
    //		//if(!back) {
    //		//	return Result.error("卫健委接口调用异常");
    //		//}
    //	}else {
    //		return Result.error("卫健委接口调用异常");
    //	}
    //
    //
    //
    //	return Result.OK("处理成功");
    //}

}
