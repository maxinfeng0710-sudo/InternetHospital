package com.zeroy.huamei.hospital.report.service.impl;

import cn.hutool.core.util.IdcardUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.prescription.service.IPrescriptionService;
import com.zeroy.huamei.hospital.report.entity.QuoEntity;
import com.zeroy.huamei.hospital.report.entity.QuoListEntity;
import com.zeroy.huamei.hospital.report.mapper.IHospitalReportMapper;
import com.zeroy.huamei.hospital.report.service.IHospitalReportService;
import com.zeroy.huamei.hospital.thirdParty.Channel;
import com.zeroy.huamei.hospital.thirdParty.nuanwa.entity.NuanWaReimbursement;
import com.zeroy.huamei.hospital.thirdParty.nuanwa.service.INuanWaReimbursementService;
import lombok.RequiredArgsConstructor;
import org.jeecg.common.util.encryption.AesEncryptUtil;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@DS("hmService")
@RequiredArgsConstructor
public class HospitalReportImpl extends ServiceImpl<IHospitalReportMapper, QuoEntity> implements IHospitalReportService {

    private final IHospitalReportMapper reportMapper;
    private final IPrescriptionService prescriptionService;
    private final INuanWaReimbursementService nuanWaReimbursementService;

    @Override
    public IPage<QuoEntity> newPage(Page<QuoEntity> page, QuoEntity quoEntity) {
        List<QuoEntity> list = reportMapper.findListByNewPage(page, quoEntity);
        for (QuoEntity entity : list) {
            entity.setPrescriptions(prescriptionService.getPrescriptionByInterrogationId(entity.getId()));
            if (entity.getSource() != null && Channel.NUAN_WA.equals(entity.getSource())) {
                for (Prescription prescription : entity.getPrescriptions()) {
                    NuanWaReimbursement reimbursement = nuanWaReimbursementService.getByPrescriptionId(prescription.getId());
                    if (reimbursement != null) {
                        prescription.setReimbursementAmount(reimbursement.getAmount());
                    }
                }
            }

            if (entity.getPatientSex() != null) {
                entity.setPatientSex(entity.getPatientSex().equals("1") ? "男" : "女");
            } else if (StrUtil.isNotBlank(entity.getPatientIdCard())
                    && IdcardUtil.isValidCard(AesEncryptUtil.desEncrypt(entity.getPatientIdCard()))) {
                entity.setPatientSex(IdcardUtil.getGenderByIdCard(AesEncryptUtil.desEncrypt(entity.getPatientIdCard())) == 1 ? "男" : "女");
            }
        }
        return page.setRecords(list);
    }

    @Override
    public List<QuoListEntity> departTotalPage(QuoListEntity quoListEntity) {
        return reportMapper.findListByTotalPage(quoListEntity.getHospitalId(), quoListEntity.getBeginTime(), quoListEntity.getEndTime());
    }

    @Override
    public List<QuoListEntity> departDoctorTotalPage(QuoListEntity quoListEntity) {
        return reportMapper.findListByDoctorTotalPage(quoListEntity.getHospitalId(), quoListEntity.getBeginTime(), quoListEntity.getEndTime());
    }

    @Override
    public Integer getQuoAll() {
        return reportMapper.getQuoAll();
    }

    @Override
    public Integer getQuoWestScriptAll() {
        return reportMapper.getQuoWestScriptAll();
    }

    @Override
    public Integer getQuoOnlineAll() {
        return reportMapper.getQuoOnlineAll();
    }

}
