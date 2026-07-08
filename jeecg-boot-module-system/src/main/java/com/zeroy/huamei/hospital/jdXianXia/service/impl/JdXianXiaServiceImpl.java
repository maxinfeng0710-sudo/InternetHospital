package com.zeroy.huamei.hospital.jdXianXia.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.jdXianXia.entity.JdXianXia;
import com.zeroy.huamei.hospital.jdXianXia.mapper.JdXianXiaMapper;
import com.zeroy.huamei.hospital.jdXianXia.service.JdXianXiaService;
import com.zeroy.huamei.hospital.jdXianXia.vo.JdXianXiaVO;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@DS("hmService")
public class JdXianXiaServiceImpl extends ServiceImpl<JdXianXiaMapper, JdXianXia> implements JdXianXiaService {

    @Override
    public List<JdXianXia> jdXianXias(String diagId) {
        List<JdXianXia> list = this.getBaseMapper().jdXianXias(diagId);
        return list;
    }

    @Override
    public IPage<JdXianXiaVO> jdXianXiaVOList(Page<JdXianXiaVO> page) {
        List<JdXianXiaVO> list = this.getBaseMapper().jdXianXiaVOList(page);
        return page.setRecords(list);
    }
}
