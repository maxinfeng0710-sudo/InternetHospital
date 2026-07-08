package com.zeroy.huamei.hospital.quoteinterrogation.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.AnswerInfo;
import com.zeroy.huamei.hospital.quoteinterrogation.mapper.AnswerInfoMapper;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IAnswerInfoService;
import com.zeroy.huamei.hospital.quoteinterrogation.vo.AnswerInfoVO;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Descrtion: 咨询回答
 * @Author: jeecg-boot
 * @Date: 2021-07-14
 * @Version: V1.0
 */
@Service
@DS("hmService")
public class AnswerInfoServiceImpl extends ServiceImpl<AnswerInfoMapper, AnswerInfo> implements IAnswerInfoService {

    @Override
    public List<AnswerInfo> getByInterrogationId(Long quoteInterrogationId) {
        return this.getBaseMapper().selectByMainId(quoteInterrogationId);
    }

    @Override
    public List<AnswerInfoVO> getQuestions(Long hospitalId, Integer page) {
        return this.getBaseMapper().getQuestions(hospitalId, (page - 1) * 20, 20);
    }

    @Override
    public List<AnswerInfo> listByQuestionId(Long id) {
        return this.list(new LambdaQueryWrapper<AnswerInfo>().eq(AnswerInfo::getQuestionId, id));
    }
}
