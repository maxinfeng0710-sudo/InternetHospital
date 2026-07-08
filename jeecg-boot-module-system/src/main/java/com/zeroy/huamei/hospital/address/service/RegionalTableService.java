package com.zeroy.huamei.hospital.address.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.address.entity.RegionalTable;
import com.zeroy.huamei.hospital.address.vo.RegionalTableVO;

import java.util.List;

public interface RegionalTableService extends IService<RegionalTable> {

    List<RegionalTableVO> regionalTableVOList(String code);

}
