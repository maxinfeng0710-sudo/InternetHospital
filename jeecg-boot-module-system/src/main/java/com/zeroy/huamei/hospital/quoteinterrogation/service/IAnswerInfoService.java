package com.zeroy.huamei.hospital.quoteinterrogation.service;

import com.zeroy.huamei.hospital.quoteinterrogation.entity.AnswerInfo;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.quoteinterrogation.vo.AnswerInfoVO;

import java.util.List;

/**
 * @Descrtion: 咨询回答
 * @Author: jeecg-boot
 * @Date:   2021-07-14
 * @Version: V1.0
 */
public interface IAnswerInfoService extends IService<AnswerInfo> {

	List<AnswerInfo> getByInterrogationId(Long quoteInterrogationId);

    List<AnswerInfoVO> getQuestions(Long hospitalId, Integer page);

    List<AnswerInfo> listByQuestionId(Long id);
}
