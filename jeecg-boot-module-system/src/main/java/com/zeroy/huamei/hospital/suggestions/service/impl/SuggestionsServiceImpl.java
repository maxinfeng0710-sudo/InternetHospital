package com.zeroy.huamei.hospital.suggestions.service.impl;

import com.zeroy.huamei.hospital.suggestions.entity.Suggestions;
import com.zeroy.huamei.hospital.suggestions.mapper.SuggestionsMapper;
import com.zeroy.huamei.hospital.suggestions.service.ISuggestionsService;
import org.springframework.stereotype.Service;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 用户意见
 * @Author: zeroy-cloud
 * @Date:   2022-03-28
 * @Version: V1.0
 */
@Service
@DS("hmService")
public class SuggestionsServiceImpl extends ServiceImpl<SuggestionsMapper, Suggestions> implements ISuggestionsService {

}
