package com.zeroy.huamei.hospital.api.prescriptionCenter.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PrescriptionCenterConstant {

    public static String APP_ID;
    public static String ORG_CODE;
    public static String APP_KEY;
    public static String MERCHANT_CODE;

    @Value("${prescription-center.app-id}")
    public void setAppId(String appId) {
        PrescriptionCenterConstant.APP_ID = appId;
    }

    @Value("${prescription-center.org-code}")
    public void setOrgCode(String orgCode) {
        PrescriptionCenterConstant.ORG_CODE = orgCode;
    }

    @Value("${prescription-center.app-key}")
    public void setAppKey(String appKey) {
        PrescriptionCenterConstant.APP_KEY = appKey;
    }

    @Value("${prescription-center.merchant-code}")
    public void setMerchantCode(String merchantCode) {
        PrescriptionCenterConstant.MERCHANT_CODE = merchantCode;
    }
}
