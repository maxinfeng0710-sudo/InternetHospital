package com.zeroy.huamei.hospital.zeroyDoctor.service.impl;

import cn.hutool.core.util.IdcardUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.DoctorLabel.entity.DoctorLabel;
import com.zeroy.huamei.hospital.DoctorLabel.service.IDoctorLabelService;
import com.zeroy.huamei.hospital.doctor.vo.DoctorRegisterPageVO;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.DoctorExportXls;
import com.zeroy.huamei.hospital.zeroyDoctor.mapper.DoctorExportXlsMapper;
import com.zeroy.huamei.hospital.zeroyDoctor.service.DoctorExportXlsService;
import com.zeroy.huamei.hospital.zeroyDoctor.vo.DoctorExportXlsVO;
import com.zeroy.huamei.hospital.zeroyDoctor.vo.ZeroyDoctorListVO;
import com.zeroy.huamei.hospital.zeroyOrganization.entity.ZeroyOrganization;
import com.zeroy.huamei.hospital.zeroyOrganization.service.IZeroyOrganizationService;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.api.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


@Service
@DS("hmService")
@Slf4j
public class DoctorExportXlsServiceImpl extends ServiceImpl<DoctorExportXlsMapper, DoctorExportXls> implements DoctorExportXlsService {

    @Autowired
    private IZeroyUserinfoService zeroyUserinfoService;

    @Autowired
    private IDoctorLabelService iDoctorLabelService;

    @Autowired
    private IZeroyOrganizationService zeroyOrganizationService;

    @Override
    public IPage<DoctorExportXlsVO> doctorExportXlsList(Page<DoctorExportXlsVO> page) {
        List<DoctorExportXlsVO> list = this.getBaseMapper().doctorExportXlsList(page);
        return page.setRecords(list);
    }

    @Override
    public void triggerEnroll(List<DoctorExportXls> pageList){
        for(DoctorExportXls doctorEx : pageList) {
            if (!IdcardUtil.isValidCard(doctorEx.getIdCard())) {
                doctorEx.setSendStatue("1");
                doctorEx.setStatue("0");
                doctorEx.setReasonFailure("请填写正确的身份证号");
                this.updateById(doctorEx);
                continue;
            }
            ZeroyDoctorListVO doctor = new ZeroyDoctorListVO();
            String userType = doctorEx.getUserType();
            if(StringUtils.isNoneBlank(userType)){
                if("西医医师".equals(doctorEx.getUserType())){
                    doctor.setUserType(2);
                } else if("中医医师".equals(doctorEx.getUserType())){
                    doctor.setUserType(1);
                } else if("西药师".equals(doctorEx.getUserType())){
                    doctor.setUserType(3);
                } else if("中药师".equals(doctorEx.getUserType())){
                    doctor.setUserType(4);
                }
            }
            doctor.setTelephone(doctorEx.getTelephone());
            doctor.setCertNumber(doctorEx.getCertNumber());
            doctor.setWorkNumber(doctorEx.getWorkNumber());
            doctor.setName(doctorEx.getName());
            doctor.setDepartment(doctorEx.getDepartment());
            doctor.setIdCard(doctorEx.getIdCard());
            doctor.setHospital(doctorEx.getHospital());
            doctor.setOperatingTime(doctorEx.getOperatingTime());
            doctor.setPolicyNo(doctorEx.getPolicyNo());
            doctor.setPolicyStartDate(doctorEx.getPolicyStartDate());
            doctor.setPolicyEndDate(doctorEx.getPolicyEndDate());
            doctor.setProfessionalTitle(doctorEx.getProfessionalTitle());
            doctor.setSmsAlerts("是".equals(doctorEx.getSmsAlerts()) ? true : false);
            doctor.setIsOpenTelephoneReminder("是".equals(doctorEx.getIsOpenTelephoneReminder()) ? true : false);
            doctor.setTelephoneReminderBeginMinute(doctorEx.getTelephoneReminderBeginMinute());
            doctor.setTelephoneReminderBeginHour(doctorEx.getTelephoneReminderBeginHour());
            doctor.setTelephoneReminderEndMinute(doctorEx.getTelephoneReminderEndMinute());
            doctor.setTelephoneReminderEndHour(doctorEx.getTelephoneReminderEndHour());
            doctor.setIsGp("是".equals(doctorEx.getIsGp()) ? true : false);
            doctor.setIsOpenGraphic("是".equals(doctorEx.getIsOpenGraphic()) ? true : false);
            BigDecimal imageFee =
                    (doctorEx.getImageFee() != null && doctorEx.getImageFee().trim().matches("^\\d+(\\.\\d+)?$"))
                            ? new BigDecimal(doctorEx.getImageFee().trim())
                            : BigDecimal.ZERO;
            doctor.setImageFee(imageFee);
            doctor.setIsOpenPhone("是".equals(doctorEx.getIsOpenPhone()) ? true : false);
            BigDecimal phoneFee =
                    (doctorEx.getPhoneFee() != null && doctorEx.getPhoneFee().trim().matches("^\\d+(\\.\\d+)?$"))
                            ? new BigDecimal(doctorEx.getPhoneFee().trim())
                            : BigDecimal.ZERO;
            doctor.setPhoneFee(phoneFee);
            doctor.setIsOpenVideo("是".equals(doctorEx.getIsOpenVideo()) ? true : false);
            BigDecimal videoFee =
                    (doctorEx.getVideoFee() != null && doctorEx.getVideoFee().trim().matches("^\\d+(\\.\\d+)?$"))
                            ? new BigDecimal(doctorEx.getVideoFee().trim())
                            : BigDecimal.ZERO;
            doctor.setVideoFee(videoFee);
            if(doctorEx.getLabels() != null) {
                LambdaQueryWrapper<DoctorLabel> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.in(DoctorLabel::getName,doctorEx.getLabels().split(","));
                List<DoctorLabel> doctorLabels = iDoctorLabelService.list(queryWrapper);
                List<String> label = doctorLabels.stream()
                        .map(dl -> String.valueOf(dl.getId()))
                        .collect(Collectors.toList());
                if(label.size() == 0){
                    doctorEx.setSendStatue("1");
                    doctorEx.setStatue("0");
                    doctorEx.setReasonFailure("标签不存在");
                    this.updateById(doctorEx);
                    continue;
                }
                doctor.setLabel(label);
            }
            doctor.setDoctorRegister(new DoctorRegisterPageVO());
            LambdaQueryWrapper<ZeroyOrganization> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.in(ZeroyOrganization::getOrganizationName,doctor.getDepartment());
            List<ZeroyOrganization> zeroyOrganizations =   zeroyOrganizationService.list(queryWrapper);
            if(zeroyOrganizations.size() == 0){
                doctorEx.setSendStatue("1");
                doctorEx.setStatue("0");
                doctorEx.setReasonFailure("科室未填写");
                this.updateById(doctorEx);
                continue;
            }
            doctor.setOrganizationId(zeroyOrganizations.get(0).getId());
            String result = "";
            //执行成功状态（1成功 0失败）
            doctorEx.setSendStatue("1");
            try {
                result = zeroyUserinfoService.addEnrollExportXls(doctor);
            } catch (Exception e) {
                log.error("导入失败：{}","业务逻辑错未知错误");
                doctorEx.setStatue("0");
                doctorEx.setReasonFailure("业务逻辑错未知错误!");
                this.updateById(doctorEx);
                continue;
            }
            if (!"添加成功".equals(result)) {
                log.info("添加失败");
                doctorEx.setStatue("0");
            } else {
                log.info("添加成功");
                doctorEx.setStatue("1");
            }
            doctorEx.setReasonFailure(result);
            this.updateById(doctorEx);
        }
    }

}
