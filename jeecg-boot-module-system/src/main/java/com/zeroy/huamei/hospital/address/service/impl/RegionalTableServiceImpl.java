package com.zeroy.huamei.hospital.address.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.address.entity.RegionalTable;
import com.zeroy.huamei.hospital.address.mapper.RegionalTableMapper;
import com.zeroy.huamei.hospital.address.service.RegionalTableService;
import com.zeroy.huamei.hospital.address.vo.RegionalTableVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@DS("hmService")
@RequiredArgsConstructor
@Slf4j
public class RegionalTableServiceImpl extends ServiceImpl<RegionalTableMapper, RegionalTable> implements RegionalTableService {

   private final RegionalTableMapper regionalTableMapper;
    @Override
    public List<RegionalTableVO> regionalTableVOList(String code) {
       return regionalTableMapper.regionalTableVOList(code);
    }
}
