package com.zeroy.huamei.hospital.patient.controller;

import com.zeroy.huamei.hospital.patient.entity.QuickQuestion;
import com.zeroy.huamei.hospital.patient.service.IQuickQuestionService;
import com.zeroy.huamei.hospital.person.entity.Person;
import com.zeroy.huamei.hospital.person.service.IPersonService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.util.JwtUtil;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;

@RestController
@RequestMapping("/quickQuestion")
@RequiredArgsConstructor
@Slf4j
public class QuickQuestionController  {

    private final IQuickQuestionService quickQuestionService;
    private final IPersonService personService;

    /**
     * 快速提问
     * @param info
     * @return
     */
    @PostMapping(value = "/add")
    public Result<?> quickQuestions(@RequestBody QuickQuestion info, HttpServletRequest req) {
        String wechatId = JwtUtil.getUserNameByToken(req);
        Person p = personService.getByOpenId(wechatId);
        info.setPersonId(p.getId());
        info.setCreateTime(new Date());
        info.setLookNumber(0);
        if (quickQuestionService.save(info)) {
            return Result.OK();
        }
        return Result.error("失败");
    }



}
