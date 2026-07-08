package com.zeroy.huamei.hospital.pharmacy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacySub;
import org.jeecg.common.api.vo.Result;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

public interface IPharmacySubService extends IService<PharmacySub> {

    Result<?> importPharmacySub(MultipartFile file, Long pharmacyId);

    ModelAndView exportPharmacySub(Long pharmacyId) throws Exception;
}
