package com.zeroy.huamei.hospital.api.common.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zeroy.huamei.common.ChuanglanUtil;
import com.zeroy.huamei.hospital.api.common.dto.OpenApiResult;
import com.zeroy.huamei.hospital.api.common.dto.yanxiaoyi.MedicalReport;
import com.zeroy.huamei.hospital.api.common.dto.yanxiaoyi.exam.OsdiExam;
import com.zeroy.huamei.hospital.api.common.dto.yanxiaoyi.exam.SelectedExam;
import com.zeroy.huamei.hospital.yanXiaoYiQuestionnaire.entity.YanXiaoYiQuestionnaire;
import com.zeroy.huamei.hospital.yanXiaoYiQuestionnaire.service.YanXiaoYiQuestionnaireService;
import com.zeroy.huamei.hospital.yanXiaoYiSession.entity.YanXiaoYiSession;
import com.zeroy.huamei.hospital.yanXiaoYiSession.service.YanXiaoYiSessionService;
import com.zeroy.huamei.hospital.yanXiaoYiPerson.entity.YanXiaoYiPerson;
import com.zeroy.huamei.hospital.yanXiaoYiPerson.service.YanXiaoYiPersonService;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author MXF
 * @date 2024/8/1
 */
@Service
@DS("hmService")
@Slf4j
@RequiredArgsConstructor
public class OpenApiServiceImpl {

    private final YanXiaoYiSessionService yanXiaoYiSessionService;
    private final YanXiaoYiPersonService yanXiaoYiPersonService;
    private final YanXiaoYiQuestionnaireService questionnaireService;
    private final IZeroyUserinfoService zeroyUserinfoService;



    @Transactional
    public OpenApiResult yanXiaoYiReceiveData(MedicalReport data) {
//        创建用户
        YanXiaoYiPerson user = new YanXiaoYiPerson(data.getPatient());
        yanXiaoYiPersonService.save(user);
        YanXiaoYiSession session = new YanXiaoYiSession(data.getSession(),user.getId());
//        关联用户id并且创建数据
        yanXiaoYiSessionService.save(session);
//        关联对应数据id 并且创建数据
        for (SelectedExam selectedExam : data.getSession().getSelectedExams()) {
            if (selectedExam instanceof OsdiExam){
                OsdiExam osdiExam = (OsdiExam) selectedExam;
                questionnaireService.save(new YanXiaoYiQuestionnaire(osdiExam,user.getId(),user.getUId()));
            }
        }
        List<ZeroyUserinfo> list = zeroyUserinfoService.list(new LambdaQueryWrapper<>(ZeroyUserinfo.class)
                .eq(ZeroyUserinfo::getIsOphthalmologyJurisdiction, 1));
        for (ZeroyUserinfo userinfo : list) {
            ChuanglanUtil.sendSMSByPhone("您有一个待审核眼科报告", userinfo.getUserAccount());
        }
        return OpenApiResult.success();
    }
}
