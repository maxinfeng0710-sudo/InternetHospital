package com.zeroy.huamei.hospital.patient.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.patient.entity.QuickQuestion;
import com.zeroy.huamei.hospital.patient.mapper.QuickQuestionMapper;
import com.zeroy.huamei.hospital.patient.service.IQuickQuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@DS("hmService")
@RequiredArgsConstructor
public class QuickQuestionServiceImpl extends ServiceImpl<QuickQuestionMapper, QuickQuestion> implements IQuickQuestionService {
}
