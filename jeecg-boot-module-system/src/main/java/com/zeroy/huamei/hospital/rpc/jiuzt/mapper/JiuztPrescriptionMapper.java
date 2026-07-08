package com.zeroy.huamei.hospital.rpc.jiuzt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zeroy.huamei.hospital.rpc.jiuzt.entity.JiuztPrescription;
import org.apache.ibatis.annotations.Param;

/**
 * @author lty
 */
public interface JiuztPrescriptionMapper extends BaseMapper<JiuztPrescription> {
    JiuztPrescription getByOrderNo(@Param("orderNo") String orderNo);
}
