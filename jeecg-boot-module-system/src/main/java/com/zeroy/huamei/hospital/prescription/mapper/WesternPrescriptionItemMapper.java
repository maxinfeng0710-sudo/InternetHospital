package com.zeroy.huamei.hospital.prescription.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zeroy.huamei.hospital.prescription.entity.WesternPrescriptionItem;
import com.zeroy.huamei.hospital.prescription.vo.WesternPrescriptionItemVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 西药处方明细
 * @Author: lty
 * @Date: 2023-03-13
 */
public interface WesternPrescriptionItemMapper extends BaseMapper<WesternPrescriptionItem> {

    List<WesternPrescriptionItemVO> getByPrescriptionId(@Param("prescriptionId") Long prescriptionId);

    List<WesternPrescriptionItemVO> getByInterrogationId(@Param("interrogationId") Long interrogationId);

    List<WesternPrescriptionItemVO> getByInterrogationIdJD(@Param("interrogationId") Long interrogationId);

    List<WesternPrescriptionItemVO> getByPrescriptionIdList(@Param("prescriptionIds") List<Long> prescriptionIds);
}
