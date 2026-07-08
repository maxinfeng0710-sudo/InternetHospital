package com.zeroy.huamei.hospital.yanXiaoYiQuestionnaire.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.im.service.IMService;
import com.zeroy.huamei.hospital.person.entity.Person;
import com.zeroy.huamei.hospital.yanXiaoYiPerson.entity.YanXiaoYiPerson;
import com.zeroy.huamei.hospital.yanXiaoYiQuestionnaire.entity.YanXiaoYiQuestionnaire;
import org.jeecg.common.api.vo.Result;

import java.util.List;

/**
 * @author MXF
 * @date 2024/7/30
 */
public interface YanXiaoYiQuestionnaireService extends IService<YanXiaoYiQuestionnaire> {
    /**
     * 返回折线图数据
     * @param yanXiaoYiPeople
     * @return
     */
    Result<?> getQuestionnaireData(List<YanXiaoYiPerson> yanXiaoYiPeople);

}
