package com.zeroy.huamei.hospital.doctor.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.hospital.doctor.entity.DoctorCommonPhrases;
import com.zeroy.huamei.hospital.doctor.service.DoctorCommonPhrasesService;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.ZeroyDoctor;
import com.zeroy.huamei.hospital.zeroyDoctor.service.IDoctorService;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.util.JwtUtil;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.List;

/**
 * 常用语
 *
 * @author Zeroy
 */
@RestController
@RequestMapping("/doctorCommonPhrases")
@Slf4j
@RequiredArgsConstructor
public class DoctorCommonPhrasesController {

    private final DoctorCommonPhrasesService doctorCommonPhrasesService;
    private final IDoctorService zeroyDoctorService;
    private final IZeroyUserinfoService zeroyUserinfoService;

    /**
     * 获取医生常用语
     *
     * @param req
     * @return
     */
    @GetMapping(value = "/getDoctorCommonPhrases")
    public Result<?> getDoctorDetails(HttpServletRequest req) {
        String phone = JwtUtil.getUserNameByToken(req);
        ZeroyDoctor zeroyDoctor = zeroyDoctorService.getByUserId(zeroyUserinfoService.getByTelephone(phone).getId());
        if(zeroyDoctor == null){
            return Result.error("常用语异常！");
        }
        List<DoctorCommonPhrases> commonPhrasesList= doctorCommonPhrasesService.list((new LambdaQueryWrapper<DoctorCommonPhrases>()
                .eq(DoctorCommonPhrases::getDoctorId, zeroyDoctor.getId())
                .eq(DoctorCommonPhrases::getStatue, ConstantUtil.DOCTOR_COMMON_PHRASES_STATUE_1)));
        return Result.OK(commonPhrasesList);
    }

    /**
     * 修改/添加 医生常用语
     * @param doctorCommonPhrases
     * @return
     */
    @PostMapping(value = "/updateDoctorCommonPhrases")
    public Result<?> updateDoctorCommonPhrases(@RequestBody DoctorCommonPhrases doctorCommonPhrases,HttpServletRequest req) {
        String phone = JwtUtil.getUserNameByToken(req);
        ZeroyDoctor zeroyDoctor = zeroyDoctorService.getByUserId(zeroyUserinfoService.getByTelephone(phone).getId());
        if(zeroyDoctor == null){
            return Result.error("常用语异常！");
        }
        if(doctorCommonPhrases.getId() == null){
            doctorCommonPhrases.setCreateTime(new Date());
            doctorCommonPhrases.setDoctorId(String.valueOf(zeroyDoctor.getId()));
            doctorCommonPhrasesService.save(doctorCommonPhrases);
        } else {
            doctorCommonPhrases.setUpdateTime(new Date());
            doctorCommonPhrasesService.updateById(doctorCommonPhrases);
        }
        return Result.OK("修改常用语成功！");
    }
}
