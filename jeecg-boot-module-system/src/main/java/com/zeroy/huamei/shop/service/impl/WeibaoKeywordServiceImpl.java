package com.zeroy.huamei.shop.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.shop.entity.WeibaoKeyword;
import com.zeroy.huamei.shop.mapper.WeibaoKeywordMapper;
import com.zeroy.huamei.shop.service.IWeibaoKeywordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@DS("hmService")
@Slf4j
public class WeibaoKeywordServiceImpl extends ServiceImpl<WeibaoKeywordMapper, WeibaoKeyword> implements IWeibaoKeywordService {

}
