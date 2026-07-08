package com.zeroy.huamei.hospital.hhzk.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.hhzk.entity.HhzkUser;
import com.zeroy.huamei.hospital.hhzk.vo.HhzkUserVo;
import org.jeecg.common.api.vo.Result;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @Author MXF
 * @Email **********@**
 * @since 2023/7/14
 */
public interface HhzkUserService extends IService<HhzkUser> {
    /**
     * 检查用户名是否唯一
     * @param username
     * @return
     */
    HhzkUser findByUsername(String username);


    Result<String> isUserNameAndPassword(HhzkUserVo hhztUserVo);

    void isUserUpdateState(HhzkUser hhzkUser);

    Result<String> loginDrugPermissions(HhzkUserVo hhztUserVo);

}
