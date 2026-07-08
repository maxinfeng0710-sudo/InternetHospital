package com.zeroy.huamei.hospital.api.prescriptionCenter.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zeroy.huamei.hospital.api.common.aop.annotation.RpcLog;
import com.zeroy.huamei.hospital.api.prescriptionCenter.dto.ApplyPrescriptionResultDTO;
import com.zeroy.huamei.hospital.api.prescriptionCenter.dto.DeptDTO;
import com.zeroy.huamei.hospital.api.prescriptionCenter.dto.PrescriptionCenterApiResult;
import com.zeroy.huamei.hospital.api.prescriptionCenter.dto.UserDTO;
import com.zeroy.huamei.hospital.api.prescriptionCenter.util.PrescriptionCenterAES;
import com.zeroy.huamei.hospital.api.prescriptionCenter.util.SignUtil;
import com.zeroy.huamei.hospital.zeroyOrganization.entity.ZeroyOrganization;
import com.zeroy.huamei.hospital.zeroyOrganization.service.IZeroyOrganizationService;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import io.swagger.annotations.Api;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author jyc
 */
@Api(tags = "宁夏处方流转中心API接口")
@RestController
@AllArgsConstructor
@RequestMapping("/api/prescriptionCenter")
@Slf4j
public class PrescriptionCenterController {

    private final IZeroyOrganizationService organizationService;
    private final IZeroyUserinfoService userinfoService;


    /**
     * 3.2.1 科室
     */
    @RpcLog("处方中心同步科室信息")
    @GetMapping("/basedata/getdeptlist")
    public PrescriptionCenterApiResult getDeptList(@RequestParam("RequestId") String requestId,
                                                   @RequestParam("Sign") String sign,
                                                   @RequestParam("OrgCode") String orgCode,
                                                   @RequestParam("AppId") String appId) {
        JSONObject param = new JSONObject();
        param.put("RequestId", requestId);
        param.put("OrgCode", orgCode);
        param.put("AppId", appId);
        if (!SignUtil.checkSign(param, sign)) {
            return PrescriptionCenterApiResult.fail(PrescriptionCenterApiResult.CodeEnum.SIGN_ERROR);
        }

        List<ZeroyOrganization> list = organizationService.list(
                new LambdaQueryWrapper<ZeroyOrganization>()
                        .eq(ZeroyOrganization::getIsEnabled, true)
        );
        List<DeptDTO> result = list.stream().map(DeptDTO::new).collect(Collectors.toList());

        log.info("3.2.1 处方中心同步科室信息-------------------------");
        return PrescriptionCenterApiResult.success(PrescriptionCenterAES.encode(result));
    }

    /**
     * 3.2.2 ⼈员
     */
    @RpcLog("处方中心同步人员信息")
    @GetMapping("/basedata/getuserlist")
    public PrescriptionCenterApiResult getUserList(@RequestParam("RequestId") String requestId,
                                                   @RequestParam("Sign") String sign,
                                                   @RequestParam("OrgCode") String orgCode,
                                                   @RequestParam("AppId") String appId) {
        JSONObject param = new JSONObject();
        param.put("RequestId", requestId);
        param.put("OrgCode", orgCode);
        param.put("AppId", appId);
        if (!SignUtil.checkSign(param, sign)) {
            return PrescriptionCenterApiResult.fail(PrescriptionCenterApiResult.CodeEnum.SIGN_ERROR);
        }

        List<ZeroyUserinfo> list = userinfoService.list(
                new LambdaQueryWrapper<ZeroyUserinfo>()
                        .eq(ZeroyUserinfo::getIsEnabled, true)
                        .eq(ZeroyUserinfo::getIsShow, true)
                        .eq(ZeroyUserinfo::getIsBackUp, true)
        );

        List<UserDTO> result = list.stream().map(UserDTO::new).collect(Collectors.toList());

        log.info("3.2.2 处方中心同步人员信息-------------------------");
        return PrescriptionCenterApiResult.success(PrescriptionCenterAES.encode(result));
    }

    /**
     * 3.3.3 审⽅结果推送
     * 业务场景：处⽅经过药师⼈⼯审核通过或者超时通过以后，平台主动推送对应审核结果给院内系统
     * 目前互联网医院系统没有这种业务，记录日志即可，不用处理数据
     */
    @RpcLog("处方中心审⽅结果推送")
    @PostMapping("/prescriptionApplyResult")
    public PrescriptionCenterApiResult prescriptionApplyResult(@RequestBody ApplyPrescriptionResultDTO dto) {
        log.info("处方中心审⽅结果推送-------------------------");
        log.info("入参：{}", dto.toString());
        return PrescriptionCenterApiResult.success();
    }

}
