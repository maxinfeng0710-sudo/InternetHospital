package com.zeroy.huamei.hospital.doctor.controller;

import cn.hutool.core.util.IdcardUtil;
import cn.hutool.json.JSONArray;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.resp.CalcuOrderDaysResponse;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.util.PrescriptionRecommendationRequest;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.codex.entity.CodexWeibaoTemp;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseService;
import com.zeroy.huamei.hospital.doctor.dto.LeftDoctorDto;
import com.zeroy.huamei.hospital.doctor.service.MedicinalService;
import com.zeroy.huamei.hospital.doctor.vo.MedicinalVO;
import com.zeroy.huamei.hospital.doctor.vo.QueryAddressWhenPrescribeVO;
import com.zeroy.huamei.hospital.doctor.vo.ShopVO;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import com.zeroy.huamei.hospital.familyfiles.service.IFamilyfilesService;
import com.zeroy.huamei.hospital.medicalRecord.entity.MedicalRecord;
import com.zeroy.huamei.hospital.medicalRecord.service.IMedicalRecordService;
import com.zeroy.huamei.hospital.pharmacy.entity.Pharmacy;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacyService;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.ShopProductListQueryResponse;
import com.zeroy.huamei.hospital.rpc.jiuzt.service.IRequestLogService;
import com.zeroy.huamei.hospital.rpc.webao.WeiBaoClient;
import com.zeroy.huamei.hospital.zeroyDrugControl.entity.ZeroyDrugControl;
import com.zeroy.huamei.hospital.zeroyDrugControl.service.IZeroyDrugControlService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.util.encryption.AesEncryptUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author lty
 */
@RestController
@RequestMapping("/medicinal")
@Slf4j
@RequiredArgsConstructor
public class MedicinalController {

    private final MedicinalService medicinalService;
    private final WeiBaoClient weiBaoClient;
    private final IQuoteInterrogationService quoteInterrogationService;
    private final ICodexBaseService codexBaseService;
    private final IPharmacyService pharmacyService;
    private final IRequestLogService requestLogService;
    private final IMedicalRecordService iMedicalRecordService;
    @Autowired
    private IFamilyfilesService familyfilesService;

    private final IZeroyDrugControlService zeroyDrugControlService;

    @Value("${jingdongylj.key}")
    private String key = "4c3fa70c3c112f92ee7ec4fda38fcabf";

    @Value("${jingdongylj.ivStr}")
    private String ivStr = "179a6527f6311019";

    @Value("${suzhouAi.apiKey}")
    private String suzhouApiKey = "71D3E5C723EE22CF807266490FBB60D307E46F98A04D4FAE717F5E673E371B975A76830BC2187ED633CD5208E6CB08AF";

    @Value("${suzhouAi.url}")
    private String suzhouAiUrl = "https://tmedapi.ehealthnow.net/search/zy-replica";

    /**
     * 医生开药时查询所有药店
     *
     * @param id           问诊id
     * @param deliveryType 1-同城；2-快递
     * @return
     */
    @GetMapping("/shops")
    public Result<List<ShopVO>> getShops(@RequestParam("id") String id,
                                         @RequestParam("deliveryType") Integer deliveryType) throws Exception {
        return Result.OK(medicinalService.getShops(id, deliveryType));
    }


    /**
     * 医生开药时查询地址
     *
     * @param id           问诊id
     * @param deliveryType 1-同城；2-快递
     * @return
     */
    @GetMapping("/queryAddressWhenPrescribe")
    public Result<QueryAddressWhenPrescribeVO> queryAddressWhenPrescribe(@RequestParam("id") String id) throws Exception {
        return Result.OK(medicinalService.queryAddressWhenPrescribe(id));
    }

    /**
     * 医生开药时查询地址还原
     *
     * @param id           问诊id
     * @return
     */
    @GetMapping("/queryAddressWhenPrescribeRestore")
    public Result<QueryAddressWhenPrescribeVO> queryAddressWhenPrescribeRestore(@RequestParam("id") String id) throws Exception {
        return Result.OK(medicinalService.queryAddressWhenPrescribeRestore(id));
    }

    /**
     * 获取全部药品 中药
     *
     * @param quoteInterrogationId       问诊id
     * @param name     药品名
     * @param pageNo   页码
     * @param pageSize 每页条数
     * @return
     */
    @GetMapping("/getChineseMedicinals/{quoteInterrogationId}")
    public Result<List<MedicinalVO>> getChineseMedicinals(@PathVariable("quoteInterrogationId") Long quoteInterrogationId,
                                                          @RequestParam(value = "name", required = false) String name,
                                                          @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
                                                          @RequestParam(value = "pageSize", defaultValue = "30") Integer pageSize) {
        return Result.OK(medicinalService.getChineseMedicinals(quoteInterrogationId, name, pageNo, pageSize));
    }

    /**
     * 获取全部药品 西药
     * @param quoteInterrogationId 问诊id
     * @param name 药品名
     * @param id 商店id
     * @param merchantId 店铺id（如传该字段，则表明为微保药店，自有药房没有该字段）
     * @param pageNo 页码
     * @param pageSize 每页条数
     */
    @GetMapping("/getWesternMedicinals/{quoteInterrogationId}")
    public Result<List<MedicinalVO>> getWesternMedicinals(@PathVariable("quoteInterrogationId") Long quoteInterrogationId,
                                                          @RequestParam(value = "name", required = false) String name,
                                                          @RequestParam("id") Long id,
                                                          @RequestParam(value = "merchantId",required = false) Long merchantId,
                                                          @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
                                                          @RequestParam(value = "pageSize", defaultValue = "30") Integer pageSize) throws Exception {
        List<MedicinalVO> result =null;
        codexBaseService.controlCategory(name);
        if (merchantId == null) {
            Pharmacy pharmacy = pharmacyService.getById(id);
            if (pharmacy != null && pharmacy.getSource() == CodexBase.SOURCE_YAOFANGWANG) {
                Page<MedicinalVO> page = new Page<>(pageNo, pageSize);
                result = medicinalService.getWesternMedicinalsYFW(quoteInterrogationId, name, id, page);
            } else {
                Page<MedicinalVO> page = new Page<>(pageNo, pageSize);
                result = medicinalService.getWesternMedicinals(quoteInterrogationId, name, id, page,merchantId);
            }
        } else {
            Pharmacy pharmacy = pharmacyService.getById(id);
            if (pharmacy != null && pharmacy.getSource() == CodexBase.SOURCE_YF) {
                Page<MedicinalVO> page = new Page<>(pageNo, pageSize);
                result = medicinalService.getWesternMedicinalsYf(quoteInterrogationId, name, id, page, merchantId);
            } else if (pharmacy != null && pharmacy.getSource() == CodexBase.SOURCE_DINGDANG) {
                result = new ArrayList<>();
                medicinalService.calcDingDangPrice(quoteInterrogationId, name, id, merchantId);
                Page<MedicinalVO> page = new Page<>(pageNo, pageSize);
                List<MedicinalVO> results = medicinalService.getWesternMedicinalsDingDang(quoteInterrogationId, name, id, page,merchantId);
                for(MedicinalVO medicinalVO : results){
                    ShopProductListQueryResponse.ProductInfo productInfo = medicinalService.calcDingDangPriceSkuIdrealTime(medicinalVO.getCode(), Long.valueOf(merchantId));
                    if(productInfo != null){
                        result.add(medicinalVO);
                    }
                }

            }
        }
        if(result.size() > 0) {
            for (MedicinalVO medicinalVO : result) {
                MedicalRecord medicalRecord = iMedicalRecordService.getByInterrogationId(quoteInterrogationId);
                Familyfiles familyfiles = familyfilesService.getById(medicalRecord.getFamilyfilesId());
                LeftDoctorDto leftDoctorDto = new LeftDoctorDto();
                leftDoctorDto.setSex(familyfiles.getSex());
                leftDoctorDto.setIdCardType(familyfiles.getIdCardType());
                leftDoctorDto.setIdCardNo(AesEncryptUtil.desEncrypt(familyfiles.getIdCard()));
                List<String> diagnosis = new ArrayList<>();
                diagnosis.add(medicalRecord.getDiagnosis());
                CodexBase codexBase = new CodexBase();
                codexBase.setGeneralName(medicinalVO.getGeneralName());
                codexBase.setSpec(medicinalVO.getSpec());
                CalcuOrderDaysResponse.Drug drug = this.zyDrugDataAcquisition(leftDoctorDto, diagnosis, codexBase);
                //用药天数
                medicinalVO.setDays(drug.getOrderDays());
                //药物使用频次
                medicinalVO.setUseFrequency(drug.getFrequency());
                //药物使用剂量单位
                medicinalVO.setDoseUnit(drug.getSingleUnit());
                //用药途径
                medicinalVO.setWayTo(drug.getDelivery());
                //药物使用次剂量
                medicinalVO.setSecondaryDose(new BigDecimal(StringUtils.isBlank(drug.getSingleDose()) ? "0" : drug.getSingleDose()));

                BigDecimal b = medicinalVO.getPrice();
                BigDecimal displayPrice = null;
                if (b != null) {
                    displayPrice = b;
                }
                if (displayPrice != null) {
                    displayPrice = displayPrice.setScale(2, RoundingMode.HALF_UP);
                } else {
                    displayPrice = new BigDecimal("0.00");
                }
                medicinalVO.setDisplayPrice(displayPrice);
            }
        }
        // 管制药品过滤处理
        List<ZeroyDrugControl> zeroyDrugControls = zeroyDrugControlService.list();
        if (zeroyDrugControls != null && !zeroyDrugControls.isEmpty()) {
            result = result.stream()
                    .filter(record -> {
                        String generalName = record.getGeneralName(); // 获取药品通用名
                        // 如果药品没有通用名，则保留该药品
                        if (generalName == null || generalName.trim().isEmpty()) {
                            return true;
                        }
                        // 检查是否包含任何管制药品名称
                        for (ZeroyDrugControl control : zeroyDrugControls) {
                            String productName = control.getProductName(); // 管制药品通用名

                            // 如果管制药品名称为空，则跳过比较
                            if (productName == null || productName.trim().isEmpty()) {
                                continue;
                            }

                            // 模糊匹配检查：如果通用名包含管制药品名称则排除
                            if (generalName.toLowerCase().contains(productName.toLowerCase())) {
                                log.info("发现管制药品: {} 被过滤掉", generalName);
                                return false; // 过滤掉该药品
                            }
                        }
                        return true; // 保留该药品
                    })
                    .collect(Collectors.toList());
        }

        return Result.OK(result);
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
        JSONArray drugList = new JSONArray();
        JSONObject drug = new JSONObject();
        drug.put("name", codexBase.getGeneralName());
        drug.put("size", codexBase.getSpec());
        drugList.put(drug);
        requestBody.put("drug_list", drugList);
        CalcuOrderDaysResponse.Drug merged = PrescriptionRecommendationRequest.mergeCalls(requestBody);
        requestLogService.saveZyAiWz(suzhouAiUrl, requestBody.toJSONString(), JSON.toJSONString(merged), true);
        return merged;
    }

    /**
     * 获取全部药品
     */
    @GetMapping("/getAllMedicinals/{channelId}")
    public Result<List<MedicinalVO>> getAllMedicinals(@PathVariable("channelId") String channelId,
                                                      @RequestParam(value = "name", required = false) String name,
                                                      @RequestParam("medicinalType") Integer medicinalType,
                                                      @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
                                                      @RequestParam(value = "pageSize", defaultValue = "30") Integer pageSize) {
        codexBaseService.controlCategoryShop(name);
        return Result.OK(medicinalService.getAllMedicinals(channelId, name, medicinalType, pageNo, pageSize));
    }

}
