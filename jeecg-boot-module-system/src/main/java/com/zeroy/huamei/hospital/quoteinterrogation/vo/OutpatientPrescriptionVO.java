package com.zeroy.huamei.hospital.quoteinterrogation.vo;

import com.zeroy.huamei.hospital.prescription.vo.WesternPrescriptionItemForOutpatientVO;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 开方门诊对象
 */
@Data
public class OutpatientPrescriptionVO {
    // 地址ID
    private Long addressId;

    // 地址ID 商城选药的情况，微保药房处方药，不要求用户先选地址。所以先使用定位位置作为地址
    private Integer addressTmpId;

    // 就诊人ID
    @NotNull(message = "familyfilesId不可为空！")
    private Long familyfilesId;

    // 药品及数量
    @NotNull(message = "medicals不可为空！")
    private List<WesternPrescriptionItemForOutpatientVO> medicals;

    // 确诊疾病
    @NotNull(message = "diagnosis不可为空！")
    private List<String> diagnosis;

    // 确诊疾病
    @NotNull(message = "diagnosisCode不可为空！")
    private List<String> diagnosisCode;

    // 药物过敏史
    private String allergyHistory;

    // 肝肾功能问题
    private String renalIssues;

    private String source;

    private String thirdPartyId;

    private Long merchantId;

    //健康建议
    private String suggest;

    //主诉
    private String mainStatement;

    //现病史
    private String historyOfPresentIllness;

    // 购买链接示例：https://xxxxxx?diagId=供应商问诊单ID  京东
    private String buyUrl;

    private Long quoteInterrogationId;

    private Long doctorId;

    private String shopId;
}
