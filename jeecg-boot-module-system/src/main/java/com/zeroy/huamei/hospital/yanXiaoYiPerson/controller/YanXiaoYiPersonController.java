package com.zeroy.huamei.hospital.yanXiaoYiPerson.controller;

import com.zeroy.huamei.hospital.person.entity.Person;
import com.zeroy.huamei.hospital.person.service.IPersonService;
import com.zeroy.huamei.hospital.yanXiaoYiSession.entity.YanXiaoYiSession;
import com.zeroy.huamei.hospital.yanXiaoYiPerson.service.YanXiaoYiPersonService;
import io.swagger.annotations.Api;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.util.JwtUtil;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * @author MXF
 * @date 2024/7/30
 */
@Api(tags="眼小医Person")
@RestController
@RequestMapping("/yanxiaoyi/Person")
@Slf4j
@RequiredArgsConstructor
public class YanXiaoYiPersonController {

    private final YanXiaoYiPersonService yanXiaoYiPersonService;
    private final IPersonService personService;

    /**
     * 眼科：待审核、已审核数量
     *
     * @param req
     * @return
     */
    @GetMapping(value = "/findOphthalmology")
    public Result<?> findOphthalmology(HttpServletRequest req){
        String phone = JwtUtil.getUserNameByToken(req);
        return yanXiaoYiPersonService.findOphthalmology(phone);
    }

    @PostMapping("/updateById")
    public Result<?> updateById(@RequestBody YanXiaoYiSession session, HttpServletRequest req) {
        String phone = JwtUtil.getUserNameByToken(req);
        return yanXiaoYiPersonService.updateByIdAndUploadReport(session,phone);
    }


    @PostMapping("/createPatient")
    public Result<?> createPatient(HttpServletRequest req){
        String wechatId = JwtUtil.getUserNameByToken(req);
        Person person = personService.getByOpenId(wechatId);

        return yanXiaoYiPersonService.createPatient(person);
    }

    @GetMapping("/getPatientByIdList")
    public Result<?> getPatientByIdList(HttpServletRequest req){
        String wechatId = JwtUtil.getUserNameByToken(req);
        Person person = personService.getByOpenId(wechatId);

        return yanXiaoYiPersonService.getPatientByIdList(person);
    }

}
