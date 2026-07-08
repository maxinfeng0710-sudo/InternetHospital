package com.zeroy.huamei.hospital.api.qianbs.service;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.codex.entity.CodexJiuzt;
import com.zeroy.huamei.hospital.codex.mapper.CodexJiuztMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author lty
 */
@Slf4j
@Service
@DS("hmService")
@RequiredArgsConstructor
public class QianbsService extends ServiceImpl<CodexJiuztMapper, CodexJiuzt>{

    public void t(){
        log.info("ttt");
    }

}
