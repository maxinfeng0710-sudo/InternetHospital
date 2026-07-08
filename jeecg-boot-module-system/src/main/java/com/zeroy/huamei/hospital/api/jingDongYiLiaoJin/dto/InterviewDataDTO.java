package com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.dto;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.util.IdcardUtil;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.zeroy.huamei.hospital.api.common.dto.BaseDTO;
import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.util.AesUtil;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import lombok.Data;
import org.jeecg.common.util.encryption.AesEncryptUtil;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

//问诊数据
@Data
public class InterviewDataDTO extends BaseDTO {

    /**患者信息*/
    //患者手机号
    private String telephone;

    /**患者联系人电话*/
    //患者联系人电话
    private String patientTelephone;
    //患者
    //关系
    private String relationship;
    //姓名
    private String name;
    //身份证号
    private String idCard;
    /**
     * 1-身份证；2-护照；3-军官证；4-台胞证；5-同乡证；99-其它
     */
    private Integer idCardType;
    /**
     * 1-男；2-女
     */
    private Integer sex;
    // 生日
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date birthday;

    //监护人身份证号
    private String supervisionIdCard;
    //监护人姓名
    private String supervisionName;
    //监护人手机号
    private String supervisionPhone;

    //健康建议
    private String suggest;

    //主诉
    private String mainStatement;

    //现病史
    private String historyOfPresentIllness;

    //是否有肝肾功能异常
    private String renalIssues;

    //是否有药物过敏史
    private String allergyHistory;

    private String buyUrl;


    //药品信息
    private List<JingDongPharmaceuticalsDTO> pharmaceuticals;


    // 确诊疾病
    private List<String> diagnosis;
    private List<String> diagnosisCode;

    //合作方问诊单ID
    private String diagId;



    public String getTelephoneDesEncrypt(){
        return AesEncryptUtil.desEncrypt(this.telephone);
    }

    public InterviewDataDTO(){

    }

    public InterviewDataDTO(SplJdDataDTO splJdDataDTO,String key,String ivStr){
        /**京东用户ID*/
        this.telephone = splJdDataDTO.getUserId();
        /**关系默认本人*/
        this.relationship = "1";
        this.name = AesUtil.decrypt(splJdDataDTO.getPatientInfo().getPatientName(),key,ivStr);
        this.idCard = AesUtil.decrypt(splJdDataDTO.getPatientInfo().getIdCardNo(),key,ivStr);
        this.idCardType =splJdDataDTO.getPatientInfo().getIdCardType();
        this.sex = splJdDataDTO.getPatientInfo().getSex();
        if(StringUtils.isNotBlank(splJdDataDTO.getPatientInfo().getMobile())){
            this.patientTelephone =  AesUtil.decrypt(splJdDataDTO.getPatientInfo().getMobile(),key,ivStr);
        } else {
            this.patientTelephone = splJdDataDTO.getPatientInfo().getPatientTelephone();
        }
        if (this.getIdCardType() == Familyfiles.ID_CARD_TYPE_ID) {
            DateTime dateTime = IdcardUtil.getBirthDate(this.getIdCard());
            this.birthday = dateTime;//之后补充逻辑
        } else {
            String birthdayString = splJdDataDTO.getPatientInfo().getBirthday();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate localDate = LocalDate.parse(birthdayString, formatter);
            Date birthday = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
            this.birthday = birthday;
        }
        //监护人
        SplJdDataDTO.GuardianInfoDTO guardianInfo= splJdDataDTO.getGuardianInfo();
        if(guardianInfo != null && StringUtils.isNotBlank(guardianInfo.getGuardianName())){
            this.supervisionIdCard= AesUtil.decrypt(guardianInfo.getIdCardNo(),key,ivStr);
            this.supervisionName= AesUtil.decrypt(guardianInfo.getGuardianName(),key,ivStr);
        }
        this.mainStatement = splJdDataDTO.getChiefComplaint();
        this.renalIssues= "无";
        this.allergyHistory = "无";

        this.pharmaceuticals = new ArrayList<>();
        this.diagnosis = new ArrayList<>();
        this.diagnosisCode = new ArrayList<>();
        List<SplJdDataDTO.SplJdSkuInfoDTO> skuList = splJdDataDTO.getSkuList();
        List<String> healthAdvices = new ArrayList<>();
        for (SplJdDataDTO.SplJdSkuInfoDTO splJdSkuInfoDTO : skuList){
            if (StringUtils.isNotBlank(splJdSkuInfoDTO.getHealthAdvice())) {
                healthAdvices.add(splJdSkuInfoDTO.getHealthAdvice());
            }
            this.diagnosis.add(splJdSkuInfoDTO.getDiseaseName());
            this.diagnosisCode.add(splJdSkuInfoDTO.getDiseaseName());
            if(splJdSkuInfoDTO.getSkuType() == 3){
                continue;
            }
            JingDongPharmaceuticalsDTO jdSku = new JingDongPharmaceuticalsDTO();
            //药品编码
            jdSku.setCode(splJdSkuInfoDTO.getSkuId());
            //商品分类
            jdSku.setCustomNo("药品");
            //商品名
            jdSku.setChineseName(splJdSkuInfoDTO.getSkuName());
            //通用名
            jdSku.setGeneralName(splJdSkuInfoDTO.getGenericName());
            //剂型
            //规格
            jdSku.setSpec(splJdSkuInfoDTO.getSpec());
            //拆零单位
            //整包装单位
            jdSku.setPackingUnit(splJdSkuInfoDTO.getUnit());
            //是否阴凉
            jdSku.setNeedColdStorage("0");
            //是否冷藏
            jdSku.setNeedRefrigeratedStorage("0");
            //凭处方
            Integer skuType = splJdSkuInfoDTO.getSkuType();
            jdSku.setIsPrescription(skuType != 3 ? "是" : "否");
            //是否中药饮片
            jdSku.setIsChineseMedicine("0");
            //生产厂家
            jdSku.setProductArea(splJdSkuInfoDTO.getManufacturer());
            //批准文号
            jdSku.setApprovalNumber(splJdSkuInfoDTO.getAuthorizedNo());
            //库存
            jdSku.setStock(new BigDecimal(999999));
            //销售价  "还没给"
            jdSku.setPrice(new BigDecimal(0));
            //限制级抗生素
            jdSku.setIsRestrictedGradeAntibiotics("0");
            jdSku.setEachDose(String.valueOf(splJdSkuInfoDTO.getSkuNum()));
            this.pharmaceuticals.add(jdSku);
        }
        this.diagnosis = this.diagnosis.stream()
                .distinct()
                .collect(Collectors.toList());
        this.diagnosisCode = this.diagnosisCode.stream()
                .distinct()
                .collect(Collectors.toList());
        this.historyOfPresentIllness = this.diagnosis.stream()
                .collect(Collectors.joining("、", "", "\n"));
        //健康建议
        this.suggest = healthAdvices.stream()
                .distinct()
                .collect(Collectors.toList())
                .stream()
                .map(healthAdvice -> (healthAdvices.indexOf(healthAdvice) + 1) + "、" + healthAdvice)
                .collect(Collectors.joining("\n"));
        //健康建议
        this.buyUrl = splJdDataDTO.getBuyUrl();
    }

    public InterviewDataDTO(SplYlDataDTO splYlDataDTO,String key,String ivStr){
        /**京东用户ID*/
        this.telephone = splYlDataDTO.getUserId();
        /**关系默认本人*/
        this.relationship = "1";
        this.name = AesUtil.decrypt(splYlDataDTO.getPatientInfo().getPatientName(),key,ivStr);
        this.idCard = AesUtil.decrypt(splYlDataDTO.getPatientInfo().getIdCardNo(),key,ivStr);
        this.idCardType =splYlDataDTO.getPatientInfo().getIdCardType();
        this.sex = splYlDataDTO.getPatientInfo().getSex();
        this.patientTelephone = splYlDataDTO.getPatientInfo().getPatientTelephone();
        if (this.getIdCardType() == Familyfiles.ID_CARD_TYPE_ID) {
            DateTime dateTime = IdcardUtil.getBirthDate(this.getIdCard());
            this.birthday = dateTime;//之后补充逻辑
        } else {
            String birthdayString = splYlDataDTO.getPatientInfo().getBirthday();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate localDate = LocalDate.parse(birthdayString, formatter);
            Date birthday = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
            this.birthday = birthday;
        }
        //监护人
        SplYlDataDTO.GuardianInfoDTO guardianInfo= splYlDataDTO.getGuardianInfo();
        if(guardianInfo != null && StringUtils.isNotBlank(guardianInfo.getGuardianName())){
            this.supervisionIdCard= AesUtil.decrypt(guardianInfo.getIdCardNo(),key,ivStr);
            this.supervisionName= AesUtil.decrypt(guardianInfo.getGuardianName(),key,ivStr);
            this.supervisionPhone= null;//之后补充逻辑
        }
        this.mainStatement = splYlDataDTO.getChiefComplaint();
        //健康建议
        this.buyUrl = splYlDataDTO.getBuyUrl();
    }
}
