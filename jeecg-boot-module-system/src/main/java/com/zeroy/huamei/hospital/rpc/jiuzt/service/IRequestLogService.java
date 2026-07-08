package com.zeroy.huamei.hospital.rpc.jiuzt.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.rpc.jiuzt.entity.RequestLog;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.dto.MKeyParamDTO;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.dto.SealSignParamDTO;

/**
 * @author lty
 */
public interface IRequestLogService extends IService<RequestLog> {

    void saveLog(String url, String param, JSONObject result);

    void saveCALog(String url, MKeyParamDTO param, JSONObject response);

    void saveCALog(String url, SealSignParamDTO param, JSONObject response);

    void saveJDLog(String urlPath, String body, String resp, boolean isSuccess);

    void saveNuanWaLog(String urlPath, String body, String resp, boolean isSuccess);

    void saveZhongJianLog(String urlPath, String body, String resp, boolean isSuccess);

    void savePrescriptionCenterLog(String urlPath, String body, String resp, boolean isSuccess);

    void saveWeiBao(String urlPath, String body, String resp, boolean isSuccess);

    void saveYf(String urlPath, String body, String resp, boolean isSuccess);

    void saveJdWz(String urlPath, String body, String resp, boolean isSuccess);

    void saveZyAiWz(String urlPath, String body, String resp, boolean isSuccess);

    void saveYanXiaoYi(String urlPath, String body, String resp, boolean isSuccess);

    void saveCALog(String url, JSONObject param, JSONObject response);

    void saveAiMedicationRecommendations(String url,JSONObject param,JSONObject response);

    void saveDingDang(String urlPath, String body, String resp, boolean isSuccess);

    void saveYiFeng(String urlPath, String body, String resp, boolean isSuccess);

}
