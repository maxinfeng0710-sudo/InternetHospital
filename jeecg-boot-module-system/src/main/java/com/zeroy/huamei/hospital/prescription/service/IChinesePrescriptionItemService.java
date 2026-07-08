package com.zeroy.huamei.hospital.prescription.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.prescription.entity.ChinesePrescriptionItem;
import com.zeroy.huamei.hospital.prescription.vo.ChinesePrescriptionItemVO;

import java.util.List;

public interface IChinesePrescriptionItemService extends IService<ChinesePrescriptionItem> {

    void removeByPrescriptionId(Long prescriptionId);

    List<ChinesePrescriptionItem> listByPrescriptionId(Long prescriptionId);

    List<ChinesePrescriptionItemVO> getByPrescriptionId(Long prescriptionId);
}
