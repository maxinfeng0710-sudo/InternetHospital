package com.zeroy.huamei.hospital.yanXiaoYiPerson.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.person.entity.Person;
import com.zeroy.huamei.hospital.yanXiaoYiSession.entity.YanXiaoYiSession;
import com.zeroy.huamei.hospital.yanXiaoYiPerson.entity.YanXiaoYiPerson;
import org.jeecg.common.api.vo.Result;

import javax.servlet.http.HttpServletRequest;

/**
 * @author MXF
 * @date 2024/7/30
 */
public interface YanXiaoYiPersonService extends IService<YanXiaoYiPerson> {
    /**
     * 查询出所有的审核以及未审核的数据
     * @param phone
     * @return
     */
    Result<?> findOphthalmology(String phone);
    /**
     * 修改改条订单并上传审核完成的信息
     * @param session
     * @param phone
     * @return
     */
    Result<?> updateByIdAndUploadReport(YanXiaoYiSession session, String phone);

    /**
     * 创建就诊人信息
     * @param person
     * @return
     */
    Result<?> createPatient(Person person);

    /**
     * 根据当前登录的患者获取眼小医数据
     * @param person
     * @return
     */
    Result<?> getPatientByIdList(Person person);
}
