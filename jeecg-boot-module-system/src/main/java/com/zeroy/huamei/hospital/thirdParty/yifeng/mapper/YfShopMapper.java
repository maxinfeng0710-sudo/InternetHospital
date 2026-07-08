package com.zeroy.huamei.hospital.thirdParty.yifeng.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zeroy.huamei.hospital.thirdParty.yifeng.entity.YfShop;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface YfShopMapper extends BaseMapper<YfShop> {
    List<YfShop> selectfindPointsWithinDistance(@Param("longitude") String lng, @Param("latitude")String lat);

}
