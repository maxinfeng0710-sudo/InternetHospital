package com.zeroy.huamei.hospital.rpc.jiuzt.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.rpc.jiuzt.entity.JiuztPrescription;
import com.zeroy.huamei.hospital.prescription.dto.PrescriptionDTO;
import org.jeecg.common.api.vo.Result;

/**
 * @author lty
 */
public interface IJiuztPrescriptionService extends IService<JiuztPrescription> {

    Result savePrescription(PrescriptionDTO jiuztPrescription, String downloadUrl);

    JiuztPrescription getByHmPrescriptionId(Long prescriptionId);

    JiuztPrescription getByOrderNo(String orderNo);
}
