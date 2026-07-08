package com.zeroy.huamei.hospital.yanXiaoYiPerson.service.serviceImpl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.doctor.util.PDFUtil;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import com.zeroy.huamei.hospital.familyfiles.service.IFamilyfilesService;
import com.zeroy.huamei.hospital.ophthalmicReport.entity.OphthalmicReport;
import com.zeroy.huamei.hospital.ophthalmicReport.service.OphthalmicReportService;
import com.zeroy.huamei.hospital.person.entity.Person;
import com.zeroy.huamei.hospital.yanXiaoYiPerson.dto.ReportListDTO;
import com.zeroy.huamei.hospital.yanXiaoYiQuestionnaire.entity.YanXiaoYiQuestionnaire;
import com.zeroy.huamei.hospital.yanXiaoYiQuestionnaire.service.YanXiaoYiQuestionnaireService;
import com.zeroy.huamei.hospital.yanXiaoYiSession.entity.YanXiaoYiSession;
import com.zeroy.huamei.hospital.yanXiaoYiSession.service.YanXiaoYiSessionService;
import com.zeroy.huamei.hospital.yanXiaoYiSession.util.ImgToPdfUtil;
import com.zeroy.huamei.hospital.yanXiaoYiPerson.dto.OphthalmologyDTO;
import com.zeroy.huamei.hospital.yanXiaoYiPerson.entity.YanXiaoYiPerson;
import com.zeroy.huamei.hospital.yanXiaoYiPerson.mapper.YanXiaoYiPersonMapper;
import com.zeroy.huamei.hospital.yanXiaoYiPerson.service.YanXiaoYiPersonService;
import com.zeroy.huamei.hospital.yanXiaoYiPerson.vo.OphthalmologyVO;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.ZeroyDoctor;
import com.zeroy.huamei.hospital.zeroyDoctor.service.IDoctorService;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.util.RedisUtil;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * @author MXF
 * @date 2024/7/30
 */
@Service
@RequiredArgsConstructor
@DS("hmService")
@Slf4j
public class YanXiaoYiPersonServiceImpl extends ServiceImpl<YanXiaoYiPersonMapper, YanXiaoYiPerson> implements YanXiaoYiPersonService {

    private final IDoctorService doctorService;
    private final IZeroyUserinfoService zeroyUserinfoService;
    private final YanXiaoYiSessionService yanXiaoYiSessionService;
    private final OphthalmicReportService ophthalmicReportService;
    private final IFamilyfilesService familyfilesService;
    private final YanXiaoYiQuestionnaireService questionnaireService;
    private final RedisUtil redisUtil;

    @Override
    public Result<?> findOphthalmology(String phone) {
//        返回对象
        OphthalmologyDTO dto = new OphthalmologyDTO();
//        获取当前登录的对象
        ZeroyDoctor doctor = doctorService.getByUserId(zeroyUserinfoService.getByTelephone(phone).getId());
        ZeroyUserinfo userinfo = zeroyUserinfoService.getById(doctor.getUserId());
        // 过滤出未审核的数据并保存到VO中
        yanXiaoYiSessionService.list(
                new LambdaQueryWrapper<YanXiaoYiSession>()
                        .eq(YanXiaoYiSession::getStatus, 0))
                .stream()
                .map(session -> {
                    YanXiaoYiPerson user = this.getById(session.getPersonId());
                    return new OphthalmologyVO(user, session.getId(), session.getStatus());
                })
                .forEach(dto.getPendingReviewUser()::add);

        dto.getPendingReviewUser().removeIf(ophthalmologyVO -> redisUtil.get(ZeroyDoctor.YAN_XIAO_YI_REDIS_PREFIX + ophthalmologyVO.getSessionId()) != null);

        // 过滤出审核完成并且是当前登录的用户的数据并保存到VO中
        yanXiaoYiSessionService.list(
                new LambdaQueryWrapper<YanXiaoYiSession>()
                        .eq(YanXiaoYiSession::getStatus, 1)
                        .eq(YanXiaoYiSession::getDoctorId, userinfo.getId())
                        .orderByDesc(YanXiaoYiSession::getAuditTime))
                .stream()
                .filter(session -> {
                    YanXiaoYiPerson user = this.getById(session.getPersonId());
                    return user != null;
                })
                .map(session -> {
                    YanXiaoYiPerson user = this.getById(session.getPersonId());
                    return new OphthalmologyVO(user, session.getId(), session.getStatus());
                })
                .forEach(dto.getReviewUser()::add);
        return Result.OK(dto);
    }

    @Override
    public Result<?> updateByIdAndUploadReport(YanXiaoYiSession session, String phone) {
        // 获取当前登录的对象
        ZeroyDoctor doctor = doctorService.getByUserId(zeroyUserinfoService.getByTelephone(phone).getId());
        ZeroyUserinfo userinfo = zeroyUserinfoService.getById(doctor.getUserId());

//        因处理时间太长所以选择异步处理进行操作
        ExecutorService executor = Executors.newSingleThreadExecutor();
        CompletableFuture.runAsync(() -> {
            try {
                // 将图片的base64编码转换成pdf的base64编码
                String pdfBase64 = ImgToPdfUtil.imgBase64ToPdfBase64(session.getReportBase());
                // 存放到服务器中
                String base64StringToPdf = PDFUtil.base64StringToPdfZos(pdfBase64, session.getId() + session.getUId() + ".pdf");
                String pngUrl = PDFUtil.convertToPng(base64StringToPdf);

                // 修改session信息
                session.setReportUrl(base64StringToPdf);
                session.setImgRepostUrl(pngUrl);
                session.setUpdateTime(new Date());
                yanXiaoYiSessionService.updateById(session);

                LambdaQueryWrapper<OphthalmicReport> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(OphthalmicReport::getPersonId,session.getPersonId());

                OphthalmicReport report = ophthalmicReportService.list(queryWrapper).get(0);
                report.setReport(pngUrl);
                ophthalmicReportService.updateById(report);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, executor);

        session.setStatus(1);
        session.setSeaImg(doctor.getSeaImg());
        session.setDoctorId(userinfo.getId().toString());
        session.setAuditTime(new Date());
        yanXiaoYiSessionService.updateById(session);
        log.info("session数据,{}",session);


        YanXiaoYiPerson user = this.getById(session.getPersonId());
        user.setStatus(1);
        log.info("YanXiaoYiPerson数据,{}",user);
        this.updateById(user);
        YanXiaoYiQuestionnaire questionnaire = questionnaireService.getOne(new LambdaQueryWrapper<YanXiaoYiQuestionnaire>()
                .eq(YanXiaoYiQuestionnaire::getPersonId, user.getId()));
        if (questionnaire != null){
            questionnaire.setStatus(1);
            log.info("questionnaire数据,{}",questionnaire);
            questionnaireService.updateById(questionnaire);
        }
        OphthalmicReport report = new OphthalmicReport(user, session);
        ophthalmicReportService.save(report);

        // 关闭线程池
        executor.shutdown();

        return Result.OK();
    }

    @Override
    public Result<?> createPatient(Person person) {

        List<YanXiaoYiPerson> xiaoYiUserList = this.list(
                new LambdaQueryWrapper<YanXiaoYiPerson>()
                        .eq(YanXiaoYiPerson::getMobile, person.getTelephoneDesEncrypt()));
        if (CollectionUtils.isEmpty(xiaoYiUserList)) {
            return Result.OK();
        }
        // 去重
        List<YanXiaoYiPerson> distinctUsers = xiaoYiUserList.stream()
                .collect(Collectors.collectingAndThen(
                        Collectors.toMap(YanXiaoYiPerson::getUId, Function.identity(), (existing, replacement) -> existing),
                        map -> new ArrayList<>(map.values())
                ));
//        创建就诊人
        List<Familyfiles> list = familyfilesService.list(
                new LambdaQueryWrapper<Familyfiles>()
                        .eq(Familyfiles::getPersonId, person.getId()));
        for (Familyfiles familyfiles : list) {
            if (familyfiles.getYanxiaoyiUid() != null) {
                distinctUsers.removeIf(distinctUser -> familyfiles.getYanxiaoyiUid().equals(distinctUser.getUId()));
            }
        }
        for (YanXiaoYiPerson distinctUser : distinctUsers) {
            Familyfiles familyfiles = new Familyfiles();
            familyfiles.setName(distinctUser.getFirstName() + distinctUser.getLastName());
            familyfiles.setCreateTime(new Date());
            familyfiles.setPersonId(person.getId());
            familyfiles.setYanxiaoyiUid(distinctUser.getUId());
            familyfiles.setRelationship(distinctUser.getRelationship());
            familyfilesService.save(familyfiles);
        }
        return Result.OK();
    }

    @Override
    public Result<?> getPatientByIdList(Person person) {
        // 初始化要返回的 DTO 列表
        List<ReportListDTO> dtoList = new ArrayList<>();

        // 查询就诊人列表（家庭档案）
        List<Familyfiles> familyfilesList = familyfilesService.list(
                new LambdaQueryWrapper<Familyfiles>()
                        .eq(Familyfiles::getPersonId, person.getId()));

        // 遍历就诊人列表
        for (Familyfiles familyfiles : familyfilesList) {
            // 根据 Familyfiles 获取 YanXiaoYiPerson 列表
            List<YanXiaoYiPerson> personList = this.list(
                    new LambdaQueryWrapper<YanXiaoYiPerson>()
                            .eq(YanXiaoYiPerson::getUId, familyfiles.getYanxiaoyiUid())
                            .eq(YanXiaoYiPerson::getStatus, "1"));
            List<YanXiaoYiPerson> distinctPersonList = personList.stream()
                    .collect(Collectors.collectingAndThen(
                            Collectors.toMap(YanXiaoYiPerson::getUId, Function.identity(), (existing, replacement) -> existing),
                            map -> new ArrayList<>(map.values())
                    ));
            // 遍历 personList
            for (YanXiaoYiPerson yanXiaoYiPerson : distinctPersonList) {
                // 初始化报告列表 DTO
                ReportListDTO dto = new ReportListDTO();
                dto.setPersonId(yanXiaoYiPerson.getId());
                dto.setName(familyfiles.getName());
                dto.setUId(yanXiaoYiPerson.getUId());

                if (CollectionUtils.isEmpty(personList)) {
                    continue;
                }
                // 根据 DTO 中的 UID 查询 YanXiaoYiSession 数据
                List<YanXiaoYiSession> sessions = yanXiaoYiSessionService.list(
                        new LambdaQueryWrapper<YanXiaoYiSession>()
                                .in(YanXiaoYiSession::getPersonId, personList.stream().map(YanXiaoYiPerson::getId).collect(Collectors.toList())));

                // 构建 OphthalmologyVO 列表
                List<OphthalmologyVO> ophthalmologyVOList = sessions.stream()
                        .map(session -> new OphthalmologyVO(yanXiaoYiPerson, session.getId(), session.getStatus(), session.getCreateTime(), familyfiles.getName()))
                        .collect(Collectors.toList());

                dto.setPersonList(ophthalmologyVOList);

                // 将构建好的 DTO 添加到列表中
                dtoList.add(dto);
            }
        }
        // 返回包含 DTO 列表的 Result 对象
        return Result.OK(dtoList);
    }
}
