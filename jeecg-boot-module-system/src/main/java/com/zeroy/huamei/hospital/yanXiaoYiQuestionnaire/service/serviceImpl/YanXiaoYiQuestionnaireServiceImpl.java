package com.zeroy.huamei.hospital.yanXiaoYiQuestionnaire.service.serviceImpl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import com.zeroy.huamei.hospital.familyfiles.service.IFamilyfilesService;
import com.zeroy.huamei.hospital.person.entity.Person;
import com.zeroy.huamei.hospital.yanXiaoYiQuestionnaire.dto.QuestionnaireDTO;
import com.zeroy.huamei.hospital.yanXiaoYiQuestionnaire.entity.YanXiaoYiQuestionnaire;
import com.zeroy.huamei.hospital.yanXiaoYiQuestionnaire.mapper.YanXiaoYiQuestionnaireMapper;
import com.zeroy.huamei.hospital.yanXiaoYiQuestionnaire.service.YanXiaoYiQuestionnaireService;
import com.zeroy.huamei.hospital.yanXiaoYiQuestionnaire.vo.QuestionnaireVo;
import com.zeroy.huamei.hospital.yanXiaoYiPerson.entity.YanXiaoYiPerson;
import com.zeroy.huamei.hospital.yanXiaoYiPerson.service.YanXiaoYiPersonService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author MXF
 * @date 2024/7/30
 */
@Service
@RequiredArgsConstructor
@Slf4j
@DS("hmService")
public class YanXiaoYiQuestionnaireServiceImpl extends ServiceImpl<YanXiaoYiQuestionnaireMapper, YanXiaoYiQuestionnaire> implements YanXiaoYiQuestionnaireService {

    private final IFamilyfilesService familyfilesService;

    @Override
    public Result<?> getQuestionnaireData(List<YanXiaoYiPerson> yanXiaoYiPeople) {

        if (CollectionUtils.isEmpty(yanXiaoYiPeople)){
            return Result.OK();
        }
//        把传进来的用户给去重
        // 去重
        List<YanXiaoYiPerson> distinctUsers = yanXiaoYiPeople.stream()
                .collect(Collectors.collectingAndThen(
                        Collectors.toMap(YanXiaoYiPerson::getUId, Function.identity(), (existing, replacement) -> existing),
                        map -> new ArrayList<>(map.values())
                ));
        List<QuestionnaireDTO> dtos = new ArrayList<>();
        distinctUsers.forEach(user -> {
            Familyfiles familyfiles = familyfilesService.getOne(
                    new LambdaQueryWrapper<Familyfiles>()
                            .eq(Familyfiles::getYanxiaoyiUid,user.getUId()));
            if (familyfiles != null){
                QuestionnaireDTO dto = new QuestionnaireDTO();
                dto.setPersonId(user.getId());
                dto.setUId(user.getUId());
                dto.setName(familyfiles.getName());
                dtos.add(dto);
            }
        });

        for (QuestionnaireDTO dto : dtos) {
            List<YanXiaoYiQuestionnaire> list = this.list(
                    new LambdaQueryWrapper<YanXiaoYiQuestionnaire>()
                            .eq(YanXiaoYiQuestionnaire::getUId, dto.getUId())
                            .eq(YanXiaoYiQuestionnaire::getStatus,"1")
                            .orderByDesc(YanXiaoYiQuestionnaire::getCreateTime)
                            .last("LIMIT 10"));
            List<QuestionnaireVo> questionnaireVoList = new ArrayList<>();
            for (YanXiaoYiQuestionnaire yanXiaoYiQuestionnaire : list) {
                QuestionnaireVo vo = new QuestionnaireVo();
                vo.setScore(yanXiaoYiQuestionnaire.getScore());
                vo.setTestingTime(yanXiaoYiQuestionnaire.getCreateTime());
                questionnaireVoList.add(vo);
            }
            dto.setQuestionnaireVoList(questionnaireVoList);
        }
        return Result.OK(dtos);
    }
}
