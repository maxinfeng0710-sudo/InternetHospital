package com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.dto;

import lombok.Data;
import java.util.List;

//问诊数据
@Data
public class SplJdDataDTO {

    /**京东用户ID*/
    private String userId;

    /**患者信息*/
    private SplJdPatientInfoDTO patientInfo;

    /**监护人信息**/
    private GuardianInfoDTO guardianInfo;

    /**主诉*/
    private String chiefComplaint;


    /**SKU清单*/
    private List<SplJdSkuInfoDTO> skuList;

    //合作方问诊单ID
    private String diagId;

    //购买链接示例：https://xxxxxx?diagId=供应商问诊单ID
    private String buyUrl;

    /**患者信息*/
    @Data
    public static class SplJdPatientInfoDTO {

        /**患者姓名 AES加密*/
        private String patientName;

        /**证件类型 1-身份证，3-护照（当做外籍护照使用），4-回乡证5-台胞证，6-警官证，7-士兵证，8-外籍护照（作废），9-港澳居民居住证，10-台湾居民居住证，11-外国人永久居留身份证，101-出生证*/
        private Integer idCardType;

        /**用户证件号 AES加密，*/
        private String idCardNo;

        /**出生日期日，格式 yyyy-MM-dd(非身份证场景必传）**/
        private String birthday;

        /**性别 1男、2女*/
        private Integer sex;

        /**患者联系人电话*/
        private String patientTelephone;

        /**手机号*/
        private String mobile;
    }

    /**监护人信息*/
    @Data
    public static class GuardianInfoDTO {

        /**监护人姓名 AES加密*/
        private String guardianName;

        /**证件类型 1-身份证，3-护照（当做外籍护照使用），4-回乡证5-台胞证，6-警官证，7-士兵证，8-外籍护照（作废），9-港澳居民居住证，10-台湾居民居住证，11-外国人永久居留身份证，101-出生证*/
        private Integer idCardType;

        /**用户证件号 AES加密，*/
        private String idCardNo;

        /**性别 1男、2女*/
        private Integer sex;
    }

    /**SKU清单*/
    @Data
    public static class SplJdSkuInfoDTO {

        /**SKUID*/
        private String skuId;

        /**SKU名称*/
        private String skuName;

        /**药品通用名*/
        private String genericName;

        /**购买数量*/
        private Integer skuNum;

        /**规格*/
        private String spec;

        /**单位*/
        private String unit;

        /**批准文号*/
        private String authorizedNo;

        /**生产厂家*/
        private String manufacturer;

        /**确诊疾病名称**/
        private String diseaseName;

        /**健康建议，非药场景必传*/
        private String healthAdvice;

        /**SKU 类型（1处方药，2OTC，3非药品）*/
        private Integer skuType;

    }
}

