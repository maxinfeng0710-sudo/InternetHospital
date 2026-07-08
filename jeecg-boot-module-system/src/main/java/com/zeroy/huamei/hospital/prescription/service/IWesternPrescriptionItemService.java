package com.zeroy.huamei.hospital.prescription.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.prescription.entity.WesternPrescriptionItem;
import com.zeroy.huamei.hospital.prescription.vo.WesternPrescriptionItemVO;

import java.util.List;

/**
 * @Description: 西药处方明细
 * @Author: lty
 * @Date: 2023-03-13
 */
public interface IWesternPrescriptionItemService extends IService<WesternPrescriptionItem> {

    List<WesternPrescriptionItemVO> getByPrescriptionId(Long prescriptionId);

    List<WesternPrescriptionItemVO> getByInterrogationId(Long interrogationId);

    List<WesternPrescriptionItemVO> getByInterrogationIdJD(Long interrogationId);

    List<WesternPrescriptionItem> listByPrescriptionId(Long prescriptionId);

    List<WesternPrescriptionItem> listByInterrogationId(Long interrogationId);

    List<WesternPrescriptionItem> listByInterrogationJDId(Long interrogationId);

    List<WesternPrescriptionItemVO> getByPrescriptionsId(List<Long> prescriptionId);
}
