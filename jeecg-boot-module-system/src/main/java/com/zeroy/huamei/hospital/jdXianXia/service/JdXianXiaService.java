package com.zeroy.huamei.hospital.jdXianXia.service;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.jdXianXia.entity.JdXianXia;
import com.zeroy.huamei.hospital.jdXianXia.vo.JdXianXiaVO;

import java.util.List;

public interface JdXianXiaService extends IService<JdXianXia> {

    List<JdXianXia> jdXianXias(String diagId);

    IPage<JdXianXiaVO> jdXianXiaVOList(Page<JdXianXiaVO> page);
}
