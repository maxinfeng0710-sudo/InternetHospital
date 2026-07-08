package com.zeroy.huamei.hospital.yanXiaoYiQuestionnaire.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zeroy.huamei.hospital.person.entity.Person;
import com.zeroy.huamei.hospital.person.service.IPersonService;
import com.zeroy.huamei.hospital.yanXiaoYiPerson.entity.YanXiaoYiPerson;
import com.zeroy.huamei.hospital.yanXiaoYiPerson.service.YanXiaoYiPersonService;
import com.zeroy.huamei.hospital.yanXiaoYiQuestionnaire.service.YanXiaoYiQuestionnaireService;
import io.swagger.annotations.Api;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.util.JwtUtil;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * @author MXF
 * @date 2024/7/30
 */
@Api(tags="眼小医api传输记录-type为Q的数据类型")
@RestController
@RequestMapping("/yanxiaoyi/Questionnaire")
@Slf4j
@RequiredArgsConstructor
public class YanXiaoYiQuestionnaireController {

    private final IPersonService iPersonService;
    private final YanXiaoYiQuestionnaireService yanXiaoYiQuestionnaireService;
    private final YanXiaoYiPersonService personService;

    @GetMapping("/getQuestionnaireData")
    public Result<?> getQuestionnaireData(HttpServletRequest req){
        String wechatId = JwtUtil.getUserNameByToken(req);
        Person person = iPersonService.getByOpenId(wechatId);
//        判断是否有用户
        String telephoneDesEncrypt = person.getTelephoneDesEncrypt();;
        List<YanXiaoYiPerson> yanXiaoYiPeople = personService.list(
                new LambdaQueryWrapper<YanXiaoYiPerson>()
                        .eq(YanXiaoYiPerson::getMobile, telephoneDesEncrypt)
                        .eq(YanXiaoYiPerson::getStatus,"1"));
        return yanXiaoYiQuestionnaireService.getQuestionnaireData(yanXiaoYiPeople);
    }
}
