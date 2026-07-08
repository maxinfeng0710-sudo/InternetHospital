package com.zeroy.huamei.hospital.rpc.prescriptionCenter;

import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.zeroy.huamei.hospital.api.prescriptionCenter.util.PrescriptionCenterAES;
import com.zeroy.huamei.hospital.api.prescriptionCenter.util.PrescriptionCenterConstant;
import com.zeroy.huamei.hospital.codex.service.ICodexBaseService;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import com.zeroy.huamei.hospital.familyfiles.service.IFamilyfilesService;
import com.zeroy.huamei.hospital.rpc.jiuzt.service.IRequestLogService;
import com.zeroy.huamei.hospital.medicalRecord.entity.MedicalRecord;
import com.zeroy.huamei.hospital.medicalRecord.service.IMedicalRecordService;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.prescription.service.IWesternPrescriptionItemService;
import com.zeroy.huamei.hospital.prescription.vo.WesternPrescriptionItemVO;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
import com.zeroy.huamei.hospital.rpc.prescriptionCenter.dto.PrescriptionCenterUploadDTO;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.ZeroyDoctor;
import com.zeroy.huamei.hospital.zeroyDoctor.service.IDoctorService;
import com.zeroy.huamei.hospital.zeroyOrganization.entity.ZeroyOrganization;
import com.zeroy.huamei.hospital.zeroyOrganization.service.IZeroyOrganizationService;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class PrescriptionCenterClient {

    private final IMedicalRecordService medicalRecordService;
    private final IQuoteInterrogationService quoteInterrogationService;
    private final IDoctorService doctorService;
    private final IZeroyUserinfoService userinfoService;
    private final IZeroyOrganizationService organizationService;
    private final IWesternPrescriptionItemService westernPrescriptionItemService;
    private final IFamilyfilesService familyfilesService;
    private final ICodexBaseService codexBaseService;

    private final IRequestLogService requestLogService;

    @Value("${prescription-center.upload-url}")
    private String uploadUrl;

    public void upload(Prescription prescription){
        // 中药处方不需要上报
        if (prescription.getRecipeType() != null && prescription.getRecipeType() == Prescription.RECIPE_TYPE_CHINESE) {
            return;
        }
        QuoteInterrogation quoteInterrogation = quoteInterrogationService.getById(prescription.getInterrogationId());
        MedicalRecord medicalRecord =  medicalRecordService.getByInterrogationId(quoteInterrogation.getId());
        ZeroyDoctor doctor = doctorService.getById(quoteInterrogation.getDoctorId());
        ZeroyUserinfo userinfo = userinfoService.getById(doctor.getUserId());
        //判断此处方医生是否备案
        if(!userinfo.getIsBackUp()){
            log.info("该医师处方备案信息无需备案：" + quoteInterrogation.getDoctorId());
            return;
        }
        ZeroyOrganization organization = organizationService.getById(userinfo.getOrganizationId());
        // 中药在上面已经return了，这里必然是西药
        List<WesternPrescriptionItemVO> items = westernPrescriptionItemService.getByPrescriptionId(prescription.getId());
        Familyfiles patient = familyfilesService.getById(quoteInterrogation.getFamilyfilesId());

        String requestId = UUID.randomUUID().toString();
        PrescriptionCenterUploadDTO dto = new PrescriptionCenterUploadDTO(prescription,
                userinfo,
                medicalRecord,
                organization,
                patient,
                items);
        String data = PrescriptionCenterAES.encode(dto);
        JSONObject requestBody = new JSONObject();
        requestBody.put("RequestId", requestId);
        requestBody.put("Data", data);


        log.info("url:{}", uploadUrl);
        log.info("body:{}", requestBody.toJSONString());
        String responseStr = HttpUtil.createPost(uploadUrl)
                .header("AppId", PrescriptionCenterConstant.APP_ID)
                .body(requestBody.toJSONString())
                .execute().body();
        log.info("resp:{}", responseStr);
        if (StrUtil.isBlank(responseStr) || !(JSON.parse(responseStr) instanceof JSONObject)) {
            requestLogService.savePrescriptionCenterLog(uploadUrl, requestBody.toJSONString(), responseStr, false);
            log.error("处方自动上传处方中心接口调用失败，{}", responseStr);
        }
        JSONObject response = JSON.parseObject(responseStr);
        if (response.getIntValue("Code") == 0) {
            requestLogService.savePrescriptionCenterLog(uploadUrl, requestBody.toJSONString(), responseStr, true);
            log.info("处方自动上传处方中心接口调用成功：{}", responseStr);
        } else {
            requestLogService.savePrescriptionCenterLog(uploadUrl, requestBody.toJSONString(), responseStr, false);
            log.error("处方自动上传处方中心接口调用失败：{}", responseStr);
        }
    }

    public static void main(String[] args) throws JsonProcessingException {
        System.out.println(PrescriptionCenterAES.decode("d7bvrOF3tw9hKpH8godshPzX5iljyrtxFrn4XSW8pt3CGwZ7gFtkGWLQB6T9PzzpipihggBCsZcU2oF797AJXkgvNIVjW0o03sntOVFfQrMUWE0WZOsJGy7oa2T4FHnOl/NOOcRrbwZztS84dhLkycTJFs1yuQclMEu6WQDw6E5HpxzspPGZWepZQKyy++cE7o7LlISX4bxV5onR0cfOkfxsb84hOyHh2LLYdhur3xHYTr0a4s2aykH2ij0U1UMKNiPieAMz+9L+L/7ndvGckMpLwdpSNmMjk0dTDWoyMviAq8Jph2kqVxMif/2ehUx240gOM7/aPVav4bU2d7+RCYnr1owR76+/M/f/NP7O6FheXnCbbmDLBtiTfNlL/eZtwpBoLwapxgjjDLlXDpsoY5xRSOKgMjD/ajGSBv8LibI4fQhfd/VraqDP+qgvunrBim5pj/1l1dF/YLYO5sk99G7yCY59spZPtEZYrm3t0VjNoX2WBvpfhDkb5a9ZHId6VRi8htGlXZNnJRYh456283vQF5J16PwzHOU/ngtToMC7j8FP4m2eoTta2ZxfrAy1ZGPGCGTAt0D+J7pOuYBS0PfofuanHmoz9Sg+4STWdygKRlPktPGI+fQpvpjBAZ16BlJMdQ/AArCvSk/HNpQRDP10CHYTDToGOOuyM6mw7YeW5xhlcZMma7WDFk089N4mlv/mA6mXAQclrDWf7WhnAG450Fg4Vqg6IsbAYYPj4Fcn6uqEkxrGBomNNdr12MXsgJADh8JIHLNMvB0V6i9NsKIASxcLWL4hLdDnEfgQatRMf+z5nZCSFm6AVyE+mpoFL/TwGf6E6HQpE8ooODUTYWh4Gx/+JWgFd4e+78llO9rOamdu8TfDBIQJ4w+XqcKNNvfP+Bymsj5jbAvcluAqQIoQ7fDLYhhJzbq/QC9aDj2+gnMhNKKrStKxJBrzs4BhnJvuUm38or6fy+15IpId9qlfBG6Tgt1Cj8ExZij6jsHGOuy4ERncu6OhOLAFN37aUgv0YE6XFgnwNvVn7RUF7DOIK3lP1IaRtofUankPhcvodYMig6iEOiWUSLz34YggaU7pDee5qb4aFwKexDXt+tckaUpOV+o8oHpi3yZda6P0zgAhXDA0MNu9XlzxTPOmkszYelqxOUxOUq7On52cqKg42EoRdkGs9AxZ+R3Pi7fkPkz3g/+bUJsxkZRKCmNUJVnmp1w1+OSMMb4wFevrCTrhsEy4W9f23XBLVGvJM/WhvwcsCoxfEKsLhnNXsGsnHH7WSCp3grog03wjV6isgqfedmBvLK/6l6I9jzjQjR5wDol76pjXrSU6Z5/WV7+gwjGAlx/6osSUyh8VkuUl/DWxY5q7lSW/JiDE/t8RCVAkemS723/DZq1Vr52Y9AO9dMmQ9sIOiDWsMiriqjpYf7ZGBSgc5kVa9b6uaQxcE4/34cMrqH4JlreY1+PzfwzqwexiuQgfxtnqwm89HqUDaaD4rMtqo+cuLFAtjyG5IOFle1M0SNsv+ZOP6/U6pgwpHXzhvhhA0iu5a9XKWLgftNrvhlUMhhZP4R5DSTV++URUv+zmBr7vJEDnrRDc96XtCxzvEOuiM4dziSELNhmFWCTnOxe13MaZVBHpaqzFlYNf3OagYwNFfnOziAGkvwftmW4BcQhqRRgJHHCFr1GYMg=="));
    }

}
