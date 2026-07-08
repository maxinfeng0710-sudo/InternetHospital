package com.zeroy.huamei.hospital.doctor.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.doctor.entity.DoctorCommonPhrases;
import com.zeroy.huamei.hospital.doctor.mapper.DoctorCommonPhrasesMapper;
import com.zeroy.huamei.hospital.doctor.service.DoctorCommonPhrasesService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;


@Service
@DS("hmService")
@RequiredArgsConstructor
@Slf4j
public class DoctorCommonPhrasesServiceImpl extends ServiceImpl<DoctorCommonPhrasesMapper, DoctorCommonPhrases> implements DoctorCommonPhrasesService {

}
