package com.zeroy.huamei.hospital.rpc.dingdang.dto.resp;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 根据经纬度查询店铺响应结果
 */
@Data
public class ShopByidResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 店铺资质信息
     */
    private CertificationDTO certification;

    @Data
    public static class CertificationDTO implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 资质截止日期
         */
        private String deadlineDate;

        /**
         * 经营范围
         */
        private String businessRange;

        /**
         * 联系人
         */
        private String linkMan;

        /**
         * 药品经营方式
         */
        private Integer drugModeOperation;

        /**
         * 医疗器械经营方式
         */
        private Integer medicalDeviceModeOperation;

        /**
         * 食品经营许可证号
         */
        private String foodBusinessLicenseNo;

        /**
         * 食品经营许可有效期至
         */
        private String foodManagePermitEnd;

        /**
         * 执业药师注册证号
         */
        private String pharmacistRegistrationCertificateNo;

        /**
         * 医生姓名列表
         */
        private List<String> doctorNameList;

        /**
         * 医疗器械经营备案凭证
         */
        private String medicalDeviceSalesRecord;

        /**
         * 资质图片URL列表
         */
        private List<String> zizhiImgUrls;
    }
}
