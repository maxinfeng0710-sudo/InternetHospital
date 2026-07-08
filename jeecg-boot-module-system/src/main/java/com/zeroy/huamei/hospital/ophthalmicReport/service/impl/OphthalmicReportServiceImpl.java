package com.zeroy.huamei.hospital.ophthalmicReport.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.ophthalmicReport.entity.OphthalmicReport;
import com.zeroy.huamei.hospital.ophthalmicReport.mapper.OphthalmicReportMapper;
import com.zeroy.huamei.hospital.ophthalmicReport.service.OphthalmicReportService;
import org.springframework.stereotype.Service;

/**
 * @author MXF
 * @date 2024/7/8
 */
@Service
@DS("hmService")
public class OphthalmicReportServiceImpl extends ServiceImpl<OphthalmicReportMapper, OphthalmicReport> implements OphthalmicReportService {
}
