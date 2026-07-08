package com.zeroy.huamei.hospital.common.service;

import com.baomidou.dynamic.datasource.annotation.DS;
import lombok.RequiredArgsConstructor;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.system.entity.SysUser;
import org.jeecg.modules.system.service.ISysUserService;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@RequiredArgsConstructor
@DS("master")
public class HospitalSystemService {

    private final ISysBaseAPI sysBaseAPI;
	private final ISysUserService sysUserService;


    public boolean isHospitalAdmin(){
    	LoginUser sysUser = (LoginUser)SecurityUtils.getSubject().getPrincipal();
    	List<String> roles = sysBaseAPI.getRolesByUsername(sysUser.getUsername());
		for(String temp : roles) {
			if("hospital_admin".equals(temp)) {
				return true;
			}
		}
    	return false;
    }


    public String getUserDepartId(String code) {
    	return sysBaseAPI.getDepartIdsByOrgCode(code);
    }

    public Boolean checkUserByUserName(String userNmae) {
    	LoginUser userByName = sysBaseAPI.getUserByName(userNmae);
		return null!=userByName;
    }

	//@Transactional
    //public void addDoctor(SysUser user, String selectedRoles, String selectedDeparts) {
	//	selectedDeparts = getUserDepartId(selectedDeparts);
	//	sysUserService.addUserWithRole(user, selectedRoles);
    //    sysUserService.addUserWithDepart(user, selectedDeparts);
    //}

    public void editDoctor(String userId, String selectedRoles, boolean isEnabled) {
		SysUser user = sysUserService.getById(userId);
		if (user == null) {
			return;
		}
		if(isEnabled) {
			user.setStatus(1);
		}
		sysUserService.editUserWithRole(user, selectedRoles);
    }

    public void deleteDoctor(String userId) {
		SysUser user = sysUserService.getById(userId);
		user.setStatus(2);//逻辑删除
		sysUserService.updateById(user);
    }
}
