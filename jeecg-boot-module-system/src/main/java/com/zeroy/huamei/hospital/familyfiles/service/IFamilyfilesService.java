package com.zeroy.huamei.hospital.familyfiles.service;

import com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.dto.InterviewDataDTO;
import com.zeroy.huamei.hospital.familyfiles.dto.FamilyfilesAddDTO;
import com.zeroy.huamei.hospital.familyfiles.entity.Familyfiles;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 患者档案关系
 * @Author: zeroy-cloud
 * @Date:   2021-07-14
 * @Version: V1.0
 */
public interface IFamilyfilesService extends IService<Familyfiles> {

    Familyfiles addFamily(FamilyfilesAddDTO info, String wechatId);

    Familyfiles addJDFamily(InterviewDataDTO info);

    Familyfiles addYLFamily(InterviewDataDTO info);
}
