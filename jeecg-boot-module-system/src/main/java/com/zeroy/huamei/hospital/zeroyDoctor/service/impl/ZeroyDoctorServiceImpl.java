package com.zeroy.huamei.hospital.zeroyDoctor.service.impl;

import cn.hutool.core.util.IdcardUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.DoctorLabel.entity.DoctorLabel;
import com.zeroy.huamei.hospital.DoctorLabel.service.IDoctorLabelService;
import com.zeroy.huamei.hospital.doctor.service.IDoctorRegisterService;
import com.zeroy.huamei.hospital.doctor.vo.DoctorRegisterFileVO;
import com.zeroy.huamei.hospital.doctor.vo.DoctorRegisterPageVO;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.RDoctorChannel;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.ZeroyDoctor;
import com.zeroy.huamei.hospital.zeroyDoctor.mapper.ZeroyDoctorMapper;
import com.zeroy.huamei.hospital.zeroyDoctor.query.ZeroyDoctorListQuery;
import com.zeroy.huamei.hospital.zeroyDoctor.service.IDoctorService;
import com.zeroy.huamei.hospital.zeroyDoctor.service.IRDoctorChannelService;
import com.zeroy.huamei.hospital.zeroyDoctor.vo.ZeroyDoctorListExcelVO;
import com.zeroy.huamei.hospital.zeroyDoctor.vo.ZeroyDoctorListVO;
import com.zeroy.huamei.hospital.zeroyOrganization.entity.ZeroyOrganization;
import com.zeroy.huamei.hospital.zeroyOrganization.service.IZeroyOrganizationService;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import com.zeroy.huamei.hospital.zeroyUserinfo.mapper.ZeroyUserinfoMapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.system.vo.DictModel;
import org.jeecg.common.util.encryption.AesEncryptUtil;
import org.jeecg.modules.system.service.ISysDictService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: 医生信息
 * @Author: zeroy-cloud
 * @Date: 2021-07-04
 * @Version: V1.0
 */
@Service
@DS("hmService")
@RequiredArgsConstructor
public class ZeroyDoctorServiceImpl extends ServiceImpl<ZeroyDoctorMapper, ZeroyDoctor> implements IDoctorService {

    private final ZeroyUserinfoMapper userinfoMapper;
    private final IRDoctorChannelService rDoctorChannelService;
    private final IDoctorRegisterService iDoctorRegisterService;
    private final IZeroyOrganizationService organizationService;
    @Autowired
    private ISysDictService sysDictService;
    private final IDoctorLabelService iDoctorLabelService;

    @Override
    public IPage<ZeroyDoctorListVO> queryPageList(Page<ZeroyDoctorListVO> page, ZeroyDoctorListQuery query) {
        if(StringUtils.isNoneBlank(query.getTelephoneDesEncrypt())){
            query.setTelephoneDesEncrypt(AesEncryptUtil.encrypt(query.getTelephoneDesEncrypt()));
        }
        if(StringUtils.isNoneBlank(query.getUserCode())) {
            List<DoctorLabel> doctorLabels = iDoctorLabelService.list(new LambdaQueryWrapper<DoctorLabel>()
                    .like(DoctorLabel::getName, query.getUserCode()));
            if(doctorLabels.size() > 0){
                List<String> label = doctorLabels.stream()
                        .map(dl -> String.valueOf(dl.getId()))
                        .collect(Collectors.toList());
                query.setLabel(label);
            }
        }

        List<ZeroyDoctorListVO> list = this.getBaseMapper().findListByNewPage(page, query);
        for (ZeroyDoctorListVO vo : list) {
            if (StrUtil.isNotBlank(vo.getIdCard()) && IdcardUtil.isValidCard(vo.getIdCard())){
                vo.setAge(IdcardUtil.getAgeByIdCard(vo.getIdCard()));
                vo.setSex(IdcardUtil.getGenderByIdCard(vo.getIdCard()) == 1 ? "男" : "女");
            }
            if (StrUtil.isNotBlank(vo.getTelephone())){
                vo.setTelephone(AesEncryptUtil.desEncrypt(vo.getTelephone()));
            }
        }
        return page.setRecords(list);
    }


    @Override
    public List<ZeroyDoctor> listOnlineGpDoctors(String channel) {
        List<ZeroyDoctor> result = new ArrayList<>();

        List<ZeroyDoctor> doctors = this.list(new LambdaQueryWrapper<ZeroyDoctor>().eq(ZeroyDoctor::getLoginStatus, ZeroyDoctor.LOGIN_STATUS_ONLINE));
        for (ZeroyDoctor doctor : doctors) {
            ZeroyUserinfo userinfo = userinfoMapper.selectById(doctor.getUserId());
            if (!userinfo.getIsGp()) {
                continue;
            }
            List<RDoctorChannel> channelsList = rDoctorChannelService.listByDoctorId(doctor.getId());
            if (channelsList != null && channelsList.size() > 0) {
                Set<String> channels = channelsList.stream().map(RDoctorChannel::getChannel).collect(Collectors.toSet());
                if (channels.contains(channel)) {
                    result.add(doctor);
                }
            }
        }
        return result;
    }

    @Override
    public ZeroyDoctor getByUserId(Long userId) {
        return this.getOne(
                new LambdaQueryWrapper<ZeroyDoctor>()
                        .eq(ZeroyDoctor::getUserId,userId)
        );
    }

    @Override
    public ZeroyDoctor getByPhone(String phone) {
        ZeroyUserinfo userinfo = userinfoMapper.selectOne(new LambdaQueryWrapper<ZeroyUserinfo>().eq(ZeroyUserinfo::getTelephone, phone));
        return this.getByUserId(userinfo.getId());
    }


    @Override
    public List<ZeroyDoctorListVO> doctorEnrollDetail(ZeroyDoctorListQuery query) {
        List<ZeroyDoctorListVO> list = this.getBaseMapper().doctorEnrollDetail(query);
        for (ZeroyDoctorListVO vo : list) {
            if (StrUtil.isNotBlank(vo.getIdCard()) && IdcardUtil.isValidCard(vo.getIdCard())){
                vo.setAge(IdcardUtil.getAgeByIdCard(vo.getIdCard()));
                vo.setSex(IdcardUtil.getGenderByIdCard(vo.getIdCard()) == 1 ? "男" : "女");
            }
            if(StringUtils.isNoneBlank(vo.getTelephone())) {
                vo.setTelephone(AesEncryptUtil.desEncrypt(vo.getTelephone()));
            }
            if(StringUtils.isNoneBlank(vo.getIdCard())) {
                vo.setIdCard(AesEncryptUtil.desEncrypt(vo.getIdCard()));
            }
            DoctorRegisterPageVO doctorRegisterPageVO = iDoctorRegisterService.queryEnroll(vo.getTelephone());
            if(doctorRegisterPageVO != null) {
                vo.setDoctorRegister(doctorRegisterPageVO);
            } else {
                DoctorRegisterPageVO doctorRegisterPageVO1 = new DoctorRegisterPageVO();
                doctorRegisterPageVO1.setAvatar(new DoctorRegisterFileVO());
                doctorRegisterPageVO1.setIdCardBack(new DoctorRegisterFileVO());
                doctorRegisterPageVO1.setIdCardFront(new DoctorRegisterFileVO());
                List<DoctorRegisterFileVO> doctorRegisterFileVOS =new ArrayList<>();
                doctorRegisterPageVO1.setProfessionalCertificate(doctorRegisterFileVOS);
                doctorRegisterPageVO1.setQualificationCertificate(doctorRegisterFileVOS);
                doctorRegisterPageVO1.setTitleCertificate(doctorRegisterFileVOS);
                vo.setDoctorRegister(doctorRegisterPageVO1);
            }

            List<RDoctorChannel> channels = rDoctorChannelService.listByDoctorId(vo.getId());
            vo.setChannel(channels.stream().map(RDoctorChannel::getChannel).collect(Collectors.toList()));
            if(vo.getLabels() != null) {
                vo.setLabel(Arrays.stream(vo.getLabels().split(","))
                        .map(String::trim)
                        .collect(Collectors.toList()));
            }
        }
        return list;
    }

    @Override
    public IPage<ZeroyDoctorListExcelVO> queryPageListExportXls(Page<ZeroyDoctorListExcelVO> page, ZeroyDoctorListQuery query) {
        if(StringUtils.isNoneBlank(query.getTelephoneDesEncrypt())){
            query.setTelephoneDesEncrypt(AesEncryptUtil.encrypt(query.getTelephoneDesEncrypt()));
        }
        List<ZeroyDoctorListExcelVO> list = this.getBaseMapper().queryPageListExportXls(page, query);
        for (ZeroyDoctorListExcelVO vo : list) {
            if (StrUtil.isNotBlank(vo.getTelephone())){
                vo.setTelephone(AesEncryptUtil.desEncrypt(vo.getTelephone()));
            }
        }
        return page.setRecords(list);
    }
    @Override
    public List<ZeroyDoctorListExcelVO> doctorEnrollExportXls(List<ZeroyDoctorListExcelVO> list) {
        for (ZeroyDoctorListExcelVO vo : list) {
            if(StringUtils.isNoneBlank(vo.getTelephone())) {
                vo.setTelephone(AesEncryptUtil.desEncrypt(vo.getTelephone()));
            }
            if(StringUtils.isNoneBlank(vo.getIdCard())) {
                vo.setIdCard(AesEncryptUtil.desEncrypt(vo.getIdCard()));
            }
            if(vo.getOrganizationId() != null) {
                ZeroyOrganization organization = organizationService.getById(vo.getOrganizationId());
                vo.setDepartment(organization.getOrganizationName());
            }
            List<RDoctorChannel> channels = rDoctorChannelService.listByDoctorId(vo.getId());
            List<DictModel> channelDicts = sysDictService.queryDictItemsByCode("channel");
            Map<String, String> channelDictMap = channelDicts.stream()
                    .collect(Collectors.toMap(
                            DictModel::getValue,
                            DictModel::getText,
                            (existing, replacement) -> existing
                    ));
            String channel = channels.stream()
                    .map(RDoctorChannel::getChannel)
                    .filter(channelValue -> channelValue != null && !channelValue.isEmpty())
                    .map(channelValue -> channelDictMap.getOrDefault(channelValue, "未知渠道"))
                    .collect(Collectors.joining(","));
            vo.setChannel(channel);
            if(vo.getLabels() != null) {
                List<String> label = Arrays.stream(vo.getLabels().split(","))
                        .map(String::trim)
                        .collect(Collectors.toList());
                List<DoctorLabel> doctorLabels = iDoctorLabelService.list( new LambdaQueryWrapper<DoctorLabel>()
                        .in(DoctorLabel::getId, label));
                String labelNames = doctorLabels.stream()
                        .map(DoctorLabel::getName)
                        .filter(Objects::nonNull)
                        .collect(Collectors.joining(","));
                vo.setLabels(labelNames);
            }
        }
        return list;
    }
}
